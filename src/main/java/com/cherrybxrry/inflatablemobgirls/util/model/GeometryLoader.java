package com.cherrybxrry.inflatablemobgirls.util.model;

import com.google.gson.*;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

public final class GeometryLoader {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Marker LOADING_MARKER = MarkerFactory.getMarker("LOADING");
    private static final Marker ERROR_MARKER = MarkerFactory.getMarker("ERROR");

    private static final Map<String, GeometryData> GEOMETRIES = new HashMap<>();

    private GeometryLoader() {}

    public static synchronized void loadGeometry(ResourceManager resourceManager) {
        Map<String, GeometryData> next = new HashMap<>();

        var geometryFiles = resourceManager.listResources(
                "models/entity",
                path -> path.getPath().endsWith(".geo.json") && path.getNamespace().equals("inflatablemobgirls")
        );

        LOGGER.info(LOADING_MARKER, "[Loading]: Loading {} models", geometryFiles.size());

        for (Map.Entry<ResourceLocation, Resource> entry : geometryFiles.entrySet()) {
            ResourceLocation resLoc = entry.getKey();
            String path = resLoc.getPath();

            try (var reader = new InputStreamReader(entry.getValue().open(), StandardCharsets.UTF_8)) {
                JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
                GeometryData geometry = parseGeometry(root);

                String key = path
                        .replaceFirst("^models/entity/", "")
                        .replaceFirst("\\.geo\\.json$", "");

                next.put(key, geometry);
                LOGGER.info(LOADING_MARKER, "Loaded {}'s model", key);
            } catch (Exception ex) {
                LOGGER.error(ERROR_MARKER, "Failed to load geometry in {}", resLoc, ex);
            }
        }

        GEOMETRIES.clear();
        GEOMETRIES.putAll(next);
    }

    public static GeometryData getGeometry(String key) {
        GeometryData geometry = GEOMETRIES.get(key);
        if (geometry != null) {
            return geometry;
        }

        ResourceManager resourceManager = Minecraft.getInstance().getResourceManager();
        loadGeometry(resourceManager);
        geometry = GEOMETRIES.get(key);
        if (geometry != null) {
            return geometry;
        }

        throw new IllegalStateException("No geometry loaded for key: " + key + ". Loaded keys: " + GEOMETRIES.keySet());
    }

    private static GeometryData parseGeometry(JsonObject root) {
        if (!root.has("minecraft:geometry") || !root.get("minecraft:geometry").isJsonArray()) {
            throw new IllegalArgumentException("Missing minecraft:geometry array");
        }

        JsonArray geometries = root.getAsJsonArray("minecraft:geometry");
        if (geometries.isEmpty()) {
            throw new IllegalArgumentException("minecraft:geometry is empty");
        }

        JsonObject geometryObj = geometries.get(0).getAsJsonObject();

        JsonObject desc = geometryObj.has("description") && geometryObj.get("description").isJsonObject()
                ? geometryObj.getAsJsonObject("description")
                : new JsonObject();

        int textureWidth = desc.has("texture_width") ? desc.get("texture_width").getAsInt() : 64;
        int textureHeight = desc.has("texture_height") ? desc.get("texture_height").getAsInt() : 64;
        String identifier = desc.has("identifier") ? desc.get("identifier").getAsString() : "";

        if (!geometryObj.has("bones") || !geometryObj.get("bones").isJsonArray()) {
            throw new IllegalArgumentException("Geometry has no bones array");
        }

        JsonArray bonesArray = geometryObj.getAsJsonArray("bones");
        List<BoneData> bones = new ArrayList<>();
        Map<String, BoneData> boneByName = new LinkedHashMap<>();
        Map<String, String> parentByName = new LinkedHashMap<>();

        for (var element : bonesArray) {
            JsonObject boneObj = element.getAsJsonObject();
            BoneData bone = parseBone(boneObj);
            bones.add(bone);
            boneByName.put(bone.name(), bone);
            parentByName.put(bone.name(), bone.parent());
        }

        return new GeometryData(identifier, textureWidth, textureHeight, bones, boneByName, parentByName);
    }

    private static BoneData parseBone(JsonObject boneObj) {
        String name = getRequiredString(boneObj, "name");
        String parent = boneObj.has("parent") && !boneObj.get("parent").isJsonNull()
                ? boneObj.get("parent").getAsString()
                : null;

        float[] pivot = readVec3(boneObj, "pivot", new float[]{0.0F, 0.0F, 0.0F});
        float[] rotation = boneObj.has("rotation") && boneObj.get("rotation").isJsonArray()
                ? readVec3(boneObj, "rotation", new float[]{0.0F, 0.0F, 0.0F})
                : new float[]{0.0F, 0.0F, 0.0F};

        List<CubeData> cubes = new ArrayList<>();
        if (boneObj.has("cubes") && boneObj.get("cubes").isJsonArray()) {
            for (var cubeElement : boneObj.getAsJsonArray("cubes")) {
                cubes.add(parseCube(cubeElement.getAsJsonObject()));
            }
        }

        return new BoneData(name, parent, pivot, rotation, cubes);
    }

    private static CubeData parseCube(JsonObject cubeObj) {
        float[] origin = readVec3(cubeObj, "origin", null);
        float[] size = readVec3(cubeObj, "size", null);

        if (origin == null) throw new IllegalArgumentException("Cube is missing origin");
        if (size == null) throw new IllegalArgumentException("Cube is missing size");

        float[] pivot = cubeObj.has("pivot") && cubeObj.get("pivot").isJsonArray()
                ? readVec3(cubeObj, "pivot", null)
                : null;

        float[] rotation = cubeObj.has("rotation") && cubeObj.get("rotation").isJsonArray()
                ? readVec3(cubeObj, "rotation", null)
                : null;

        int[] uv = readUv(cubeObj);

        float inflate = cubeObj.has("inflate") ? cubeObj.get("inflate").getAsFloat() : 0.0F;
        boolean mirror = cubeObj.has("mirror") && cubeObj.get("mirror").getAsBoolean();

        return new CubeData(origin, size, pivot, rotation, uv, inflate, mirror);
    }

    private static int[] readUv(JsonObject cubeObj) {
        if (!cubeObj.has("uv")) {
            return new int[]{0, 0};
        }

        JsonElement uvElement = cubeObj.get("uv");
        if (!uvElement.isJsonArray()) {
            throw new IllegalArgumentException("Unsupported uv format; expected [u, v]");
        }

        JsonArray uv = uvElement.getAsJsonArray();
        if (uv.size() < 2) {
            throw new IllegalArgumentException("uv array must have 2 elements");
        }

        return new int[]{uv.get(0).getAsInt(), uv.get(1).getAsInt()};
    }

    private static float[] readVec3(JsonObject obj, String key, float[] defaultValue) {
        if (!obj.has(key) || !obj.get(key).isJsonArray()) {
            return defaultValue;
        }

        JsonArray arr = obj.getAsJsonArray(key);
        if (arr.size() < 3) {
            throw new IllegalArgumentException(key + " must have 3 elements");
        }

        return new float[]{
                arr.get(0).getAsFloat(),
                arr.get(1).getAsFloat(),
                arr.get(2).getAsFloat()
        };
    }

    private static String getRequiredString(JsonObject obj, String key) {
        if (!obj.has(key) || obj.get(key).isJsonNull()) {
            throw new IllegalArgumentException("Missing required field: " + key);
        }
        return obj.get(key).getAsString();
    }

    public record GeometryData(
            String identifier,
            int textureWidth,
            int textureHeight,
            List<BoneData> bones,
            Map<String, BoneData> boneByName,
            Map<String, String> parentByName
    ) {}

    public record BoneData(
            String name,
            String parent,
            float[] pivot,
            float[] rotation,
            List<CubeData> cubes
    ) {}

    public record CubeData(
            float[] origin,
            float[] size,
            float[] pivot,
            float[] rotation,
            int[] uv,
            float inflate,
            boolean mirror
    ) {}
}
