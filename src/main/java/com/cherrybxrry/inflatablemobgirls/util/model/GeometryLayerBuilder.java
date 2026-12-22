package com.cherrybxrry.inflatablemobgirls.util.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class GeometryLayerBuilder {
    private GeometryLayerBuilder() {}

    public static LayerDefinition build(GeometryLoader.GeometryData geometry) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition meshRoot = mesh.getRoot();

        Map<String, PartDefinition> built = new HashMap<>();
        Map<String, GeometryLoader.BoneData> boneByName = geometry.boneByName();

        for (GeometryLoader.BoneData bone : geometry.bones()) {
            buildBone(bone, boneByName, built, meshRoot);
        }

        return LayerDefinition.create(mesh, geometry.textureWidth(), geometry.textureHeight());
    }

    private static PartDefinition buildBone(
            GeometryLoader.BoneData bone,
            Map<String, GeometryLoader.BoneData> boneByName,
            Map<String, PartDefinition> built,
            PartDefinition meshRoot
    ) {
        PartDefinition existing = built.get(bone.name());
        if (existing != null) {
            return existing;
        }

        GeometryLoader.BoneData parentBone = null;
        PartDefinition parentDef;

        if (bone.parent() == null || bone.parent().isBlank()) {
            parentDef = meshRoot;
        } else {
            parentBone = boneByName.get(bone.parent());
            if (parentBone == null) {
                throw new IllegalStateException("Missing parent bone '" + bone.parent() + "' for '" + bone.name() + "'");
            }
            parentDef = buildBone(parentBone, boneByName, built, meshRoot);
        }

        CubeListBuilder baseBuilder = CubeListBuilder.create();
        List<GeometryLoader.CubeData> cubes = bone.cubes();

        // Plain cubes belong directly to the bone.
        for (GeometryLoader.CubeData cube : cubes) {
            boolean hasLocalTransform = cube.pivot() != null || cube.rotation() != null;
            if (!hasLocalTransform) {
                addCubeRelativeToPivot(baseBuilder, cube, bone.pivot());
            }
        }

        PartDefinition boneDef = parentDef.addOrReplaceChild(
                bone.name(),
                baseBuilder,
                bonePose(bone, parentBone)
        );
        built.put(bone.name(), boneDef);

        // Transformed cubes become child parts under the bone.
        int childIndex = 0;
        for (GeometryLoader.CubeData cube : cubes) {
            boolean hasLocalTransform = cube.pivot() != null || cube.rotation() != null;
            if (!hasLocalTransform) {
                continue;
            }

            float[] cubePivot = cube.pivot() != null ? cube.pivot() : bone.pivot();

            CubeListBuilder childBuilder = CubeListBuilder.create();
            addCubeRelativeToPivot(childBuilder, cube, cubePivot);

            boneDef.addOrReplaceChild(
                    bone.name() + "_cube_" + childIndex++,
                    childBuilder,
                    cubePoseRelativeToBone(cube, bone.pivot())
            );
        }

        return boneDef;
    }

    private static void addCubeRelativeToPivot(CubeListBuilder builder, GeometryLoader.CubeData cube, float[] pivot) {
        CubeListBuilder b = builder.texOffs(cube.uv()[0], cube.uv()[1]);

        if (cube.mirror()) {
            b = b.mirror();
        }

        float x = cube.origin()[0] - pivot[0];
        float y = pivot[1] - cube.origin()[1] - cube.size()[1];
        float z = cube.origin()[2] - pivot[2];

        b.addBox(
                x, y, z,
                cube.size()[0], cube.size()[1], cube.size()[2],
                new CubeDeformation(cube.inflate())
        );

        if (cube.mirror()) {
            b.mirror(false);
        }
    }

    private static PartPose bonePose(GeometryLoader.BoneData bone, GeometryLoader.BoneData parentBone) {
        float[] pivot = bone.pivot();
        float[] rotation = bone.rotation() != null ? bone.rotation() : new float[]{0.0F, 0.0F, 0.0F};

        float rx = (float) Math.toRadians(rotation[0]);
        float ry = (float) Math.toRadians(rotation[1]);
        float rz = (float) Math.toRadians(rotation[2]);

        // Top-level JSON bone: attach directly to mesh root.
        // This is what makes JSON root -> manual `root` at y=24.
        if (parentBone == null) {
            return PartPose.offsetAndRotation(
                    pivot[0],
                    24.0F - pivot[1],
                    pivot[2],
                    rx, ry, rz
            );
        }

        float[] parentPivot = parentBone.pivot();

        return PartPose.offsetAndRotation(
                pivot[0] - parentPivot[0],
                -(pivot[1] - parentPivot[1]),
                pivot[2] - parentPivot[2],
                rx, ry, rz
        );
    }

    private static PartPose cubePoseRelativeToBone(GeometryLoader.CubeData cube, float[] bonePivot) {
        float[] pivot = cube.pivot() != null ? cube.pivot() : bonePivot;
        float[] rotation = cube.rotation() != null ? cube.rotation() : new float[]{0.0F, 0.0F, 0.0F};

        float rx = (float) Math.toRadians(rotation[0]);
        float ry = (float) Math.toRadians(rotation[1]);
        float rz = (float) Math.toRadians(rotation[2]);

        return PartPose.offsetAndRotation(
                pivot[0] - bonePivot[0],
                -(pivot[1] - bonePivot[1]),
                pivot[2] - bonePivot[2],
                rx, ry, rz
        );
    }
}
