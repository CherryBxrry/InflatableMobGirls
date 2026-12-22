package com.cherrybxrry.inflatablemobgirls.entity.client.model;

import com.cherrybxrry.inflatablemobgirls.entity.ModEntities;
import com.cherrybxrry.inflatablemobgirls.entity.custom.GhastGirlEntity;
import com.cherrybxrry.inflatablemobgirls.util.model.AnimationLoader;
import com.cherrybxrry.inflatablemobgirls.util.model.DynamicModelParts;
import com.cherrybxrry.inflatablemobgirls.util.model.GeometryLayerBuilder;
import com.cherrybxrry.inflatablemobgirls.util.model.GeometryLoader;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

import java.util.Map;

public class GhastGirlModel<T extends GhastGirlEntity> extends HierarchicalModel<T> {
    private static final Vector3f ANIMATION_VECTOR_CACHE = new Vector3f();
    private static final String ID = "ghast_girl";

    private final DynamicModelParts parts;
    private final ModelPart root, hips, head;

    private float startAge = 0F;

    public GhastGirlModel(ModelPart root) {
        GeometryLoader.GeometryData geometry = GeometryLoader.getGeometry(ID);
        this.parts = new DynamicModelParts(root, geometry.parentByName());
        this.root = parts.root();

        this.hips = this.part("hips");
        this.head = this.part("head");
    }

    public static LayerDefinition createBodyLayer() {
        GeometryLoader.GeometryData geometry = GeometryLoader.getGeometry(ID);
        return GeometryLayerBuilder.build(geometry);
    }

    private ModelPart part(String name) {
        return parts.get(name);
    }

    @Override
    public void setupAnim(@NotNull GhastGirlEntity ghastGirl, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        this.applyHeadRotation(netHeadYaw, headPitch, ageInTicks);

        int stage = ghastGirl.getStage();

        ResourceLocation idLoc = ForgeRegistries.ENTITY_TYPES.getKey(ModEntities.GHAST_GIRL.get());
        String id = "entity/" + (idLoc != null ? idLoc.getPath() : "unknown");
        Map<String, AnimationDefinition> defMap = AnimationLoader.getEntityAnimations(id);

        String walkAnim = "walk_stand";
        String walkRideAnim = "walk_ride";
        String shootAnim = "attack";

        AnimationDefinition walkDef = defMap.get(walkAnim + stage);
        if (!ghastGirl.isVehicle()) {
            this.animateWalk(
                    walkDef,
                    limbSwing,
                    limbSwingAmount,
                    2.0F,
                    2.5F
            );
        }

        AnimationDefinition walkRideDef = defMap.get(walkRideAnim + stage);
        if (ghastGirl.isVehicle()) {
            this.animateWalk(
                    walkRideDef,
                    limbSwing,
                    limbSwingAmount,
                    2.0F,
                    2.5F
            );
        }

        for (Map.Entry<String, AnimationDefinition> entry : defMap.entrySet()) {
            String key = entry.getKey();
            if (key.startsWith(walkAnim) || key.equals(walkRideAnim) || (key.startsWith(shootAnim) && !key.endsWith("melee"))) continue;
            AnimationDefinition def = entry.getValue();
            AnimationState state = ghastGirl.getAnimState(key);

            this.animate(
                    state,
                    def,
                    ageInTicks,
                    1.0F
            );
        }

        AnimationDefinition shootDef = defMap.get(shootAnim + stage);
        if (ghastGirl.isCharging()) {
            this.animateShooting(
                    shootDef,
                    ghastGirl.getChargeTicks(),
                    ageInTicks
            );
        }

        float currentHipPivotY;
        try {
            currentHipPivotY = this.hips.y;
        } catch (NoSuchFieldError e) {
            try {
                currentHipPivotY = (float) ((double) this.hips.y);
            } catch (Throwable t) {
                currentHipPivotY = -42.0F;
            }
        }

        final float baselineHipPivotY = -42.0F;
        float hipYOffsetBlocks = (currentHipPivotY - baselineHipPivotY) / 16.0F;

        ghastGirl.setClientHipYOffset(hipYOffsetBlocks);
    }

    protected void animateShooting(AnimationDefinition animDef, int chargeTicks, float ageInTicks) {
        if (animDef == null) return;

        if (chargeTicks == 0) {
            startAge = ageInTicks;
        }

        float partialTicks = ageInTicks - startAge;
        float accumulated = chargeTicks + partialTicks;
        long animTime = (long)(accumulated * 50.0F);

        KeyframeAnimations.animate(this, animDef, animTime, 1, ANIMATION_VECTOR_CACHE);
    }

    @Override
    public void renderToBuffer(@NotNull PoseStack poseStack, @NotNull VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    private void applyHeadRotation(float netHeadYaw, float headPitch, float ageInTicks) {
        netHeadYaw = Mth.clamp(netHeadYaw, -30.0F, 30.0F);
        headPitch = Mth.clamp(headPitch, -25.0F, 45.0F);

        this.head.yRot = netHeadYaw * (float) (Math.PI / 180F);
        this.head.xRot = headPitch * (float) (Math.PI / 180F);
    }

    @Override
    public @NotNull ModelPart root() {
        return root;
    }
}