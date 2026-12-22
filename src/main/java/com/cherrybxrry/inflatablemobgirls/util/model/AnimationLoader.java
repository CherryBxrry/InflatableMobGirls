package com.cherrybxrry.inflatablemobgirls.util.model;

import com.google.gson.*;
import com.mojang.logging.LogUtils;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.joml.Vector3f;
import org.slf4j.Logger;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;

import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleUnaryOperator;

import static net.minecraft.client.animation.AnimationChannel.Targets.*;

public class AnimationLoader {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Marker LOADING_MARKER = MarkerFactory.getMarker("LOADING");
    private static final Marker ERROR_MARKER = MarkerFactory.getMarker("ERROR");
    private static final Map<String, Map<String, AnimationDefinition>> ANIMATIONS = new HashMap<>();

    public static void loadAnimations(ResourceManager resourceManager) {
        ANIMATIONS.clear();

        var animationFiles = resourceManager.listResources(
                "animations",
                path -> path.getPath().endsWith(".animation.json") &&
                        path.getNamespace().equals("inflatablemobgirls")
        );
        LOGGER.info(LOADING_MARKER, "[Loading]: Loading {} animations", animationFiles.size());

        for (Map.Entry<ResourceLocation, Resource> entry : animationFiles.entrySet()) {
            ResourceLocation resLoc = entry.getKey();
            String path = resLoc.getPath();

            String animName = "";
            String entity = "";
            try (var reader = new InputStreamReader(entry.getValue().open())) {
                entity = path
                        .replaceFirst("^animations/", "")
                        .replaceFirst("\\.animation\\.json$", "");
                JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();

                if (!root.has("animations")) {
                    LOGGER.error(ERROR_MARKER, "No animations in: {}", resLoc);
                    continue;
                }

                LOGGER.info(LOADING_MARKER, "{}'s animations", entity);

                JsonObject anims = root.getAsJsonObject("animations");
                Map<String, AnimationDefinition> map = new HashMap<>();

                for (Map.Entry<String, JsonElement> animEntry : anims.entrySet()) {
                    animName = animEntry.getKey();
                    JsonObject animObj = animEntry.getValue().getAsJsonObject();

                    float animLength = animObj.has("animation_length")
                            ? animObj.get("animation_length").getAsFloat()
                            : 1.0f;

                    AnimationDefinition.Builder builder =
                            AnimationDefinition.Builder.withLength(animLength);

                    if (animObj.has("loop") && animObj.get("loop").getAsBoolean()) {
                        builder.looping();
                    }

                    JsonObject bones = animObj.has("bones") && animObj.get("bones").isJsonObject()
                            ? animObj.getAsJsonObject("bones")
                            : null;

                    if (bones == null || bones.entrySet().isEmpty()) {
                        LOGGER.warn(ERROR_MARKER, "Animation '{}' in {} has no bones; skipping", animName, resLoc);
                        continue;
                    }

                    for (Map.Entry<String, JsonElement> boneEntry : bones.entrySet()) {
                        String boneName = boneEntry.getKey();
                        JsonObject chanVals = boneEntry.getValue().getAsJsonObject();

                        for (String type : new String[]{"rotation", "position", "scale"}) {
                            JsonElement chanElem = chanVals.get(type);
                            if (chanElem == null) continue;

                            List<Keyframe> keyframes = new ArrayList<>();

                            if (chanElem.isJsonArray()) {
                                JsonArray arr = chanElem.getAsJsonArray();
                                boolean hasExpr = arr.get(0).isJsonPrimitive() && arr.get(0).getAsJsonPrimitive().isString();
                                if (hasExpr) {
                                    // sample N frames across [0,animLength]
                                    int steps = 60;
                                    for (int i = 0; i <= steps; i++) {
                                        float sampleT = (animLength * i) / steps;
                                        float[] xyz = new float[3];
                                        for (int j = 0; j < 3; j++) {
                                            JsonElement e = arr.get(j);
                                            xyz[j] = e.getAsJsonPrimitive().isString()
                                                    ? evalExpressionAtTime(e.getAsString(), sampleT)
                                                    : e.getAsFloat();
                                        }
                                        keyframes.add(createKeyframe(type, sampleT, xyz[0], xyz[1], xyz[2],
                                                AnimationChannel.Interpolations.LINEAR));
                                    }
                                } else {
                                    // for each component, if it's a string expression → eval, otherwise just get float
                                    float[] xyz = new float[3];
                                    for (int i = 0; i < 3; i++) {
                                        JsonElement e = arr.get(i);
                                        if (e.isJsonPrimitive() && e.getAsJsonPrimitive().isString()) {
                                            xyz[i] = evalExpressionAtTime(e.getAsString(), 0f);
                                        } else {
                                            xyz[i] = e.getAsFloat();
                                        }
                                    }
                                    keyframes.add(createKeyframe(
                                            type, 0f,
                                            xyz[0], xyz[1], xyz[2],
                                            AnimationChannel.Interpolations.LINEAR
                                    ));
                                }
                            } else if (chanElem.isJsonPrimitive()) {
                                JsonPrimitive prim = chanElem.getAsJsonPrimitive();

                                if (prim.isString()) {
                                    float value = evalExpressionAtTime(prim.getAsString(), 0f);
                                    keyframes.add(createKeyframe(type, 0f, value, AnimationChannel.Interpolations.LINEAR));
                                } else {
                                    float v = prim.getAsFloat();
                                    keyframes.add(createKeyframe(type, 0f, v, AnimationChannel.Interpolations.LINEAR));
                                }
                            } else {
                                JsonObject obj = chanElem.getAsJsonObject();

                                if (obj.has("vector")) {
                                    JsonArray vec = obj.getAsJsonArray("vector");
                                    AnimationChannel.Interpolation interp = parseEasing(obj);

                                    // evaluate at t=0
                                    float[] start = new float[3];
                                    for (int i = 0; i < 3; i++) {
                                        JsonElement e = vec.get(i);
                                        start[i] = e.isJsonPrimitive() && e.getAsJsonPrimitive().isString()
                                                ? evalExpressionAtTime(e.getAsString(), 0f)
                                                : e.getAsFloat();
                                    }
                                    keyframes.add(createKeyframe(type, 0f, start[0], start[1], start[2], interp));

                                    float[] end = new float[3];
                                    for (int i = 0; i < 3; i++) {
                                        JsonElement e = vec.get(i);
                                        end[i] = e.isJsonPrimitive() && e.getAsJsonPrimitive().isString()
                                                ? evalExpressionAtTime(e.getAsString(), animLength)
                                                : e.getAsFloat();
                                    }
                                    keyframes.add(createKeyframe(type, animLength, end[0], end[1], end[2], interp));
                                } else {
                                    for (Map.Entry<String, JsonElement> fe : obj.entrySet()) {
                                        float t = Float.parseFloat(fe.getKey());
                                        JsonElement val = fe.getValue();

                                        if (val.isJsonArray()) {
                                            JsonArray vec = val.getAsJsonArray();
                                            float[] xyz = new float[3];
                                            for (int i = 0; i < 3; i++) {
                                                JsonElement elem = vec.get(i);
                                                if (elem.isJsonPrimitive() && elem.getAsJsonPrimitive().isString()) {
                                                    xyz[i] = evalExpressionAtTime(elem.getAsString(), t);
                                                } else {
                                                    xyz[i] = elem.getAsFloat();
                                                }
                                            }

                                            keyframes.add(createKeyframe(
                                                    type, t,
                                                    xyz[0], xyz[1], xyz[2],
                                                    AnimationChannel.Interpolations.LINEAR
                                            ));

                                        } else if (val.isJsonPrimitive()) {
                                            JsonPrimitive prim = val.getAsJsonPrimitive();

                                            if (prim.isString()) {
                                                String exprStr = prim.getAsString();
                                                int steps = 60;
                                                for (int i = 0; i <= steps; i++) {
                                                    float sampleT = (animLength * i) / steps;
                                                    float raw = evalExpressionAtTime(exprStr, sampleT);
                                                    keyframes.add(createKeyframe(
                                                            type, sampleT, raw, AnimationChannel.Interpolations.LINEAR
                                                    ));
                                                }

                                            } else {
                                                float v = prim.getAsFloat();
                                                keyframes.add(createKeyframe(
                                                        type, t, v, AnimationChannel.Interpolations.LINEAR
                                                ));
                                            }

                                        } else if (val.isJsonObject()) {
                                            JsonObject frameObj = val.getAsJsonObject();

                                            // easing: parse either "easing" or "lerp_mode"
                                            AnimationChannel.Interpolation interp = AnimationChannel.Interpolations.LINEAR;
                                            if (frameObj.has("easing")) {
                                                interp = parseEasing(frameObj);
                                            } else if (frameObj.has("lerp_mode")) {
                                                // treat "lerp_mode" as "easing"
                                                JsonObject tmp = new JsonObject();
                                                tmp.addProperty("easing", frameObj.get("lerp_mode").getAsString());
                                                interp = parseEasing(tmp);
                                            }

                                            // prefer explicit 'vector', but also accept 'post' / 'pre' which Blockbench sometimes emits
                                            JsonArray vec = null;
                                            if (frameObj.has("vector")) {
                                                vec = frameObj.getAsJsonArray("vector");
                                            } else if (frameObj.has("post")) {
                                                vec = frameObj.getAsJsonArray("post");
                                            } else if (frameObj.has("pre")) {
                                                vec = frameObj.getAsJsonArray("pre");
                                            }

                                            if (vec != null) {
                                                // vector found: use it as single keyframe at time t
                                                keyframes.add(createKeyframe(
                                                        type, t, vec.get(0).getAsFloat(), vec.get(1).getAsFloat(), vec.get(2).getAsFloat(), interp
                                                ));
                                            } else {
                                                // Some exporters may embed the x,y,z directly as named fields
                                                if (frameObj.has("x") && frameObj.has("y") && frameObj.has("z")) {
                                                    keyframes.add(createKeyframe(
                                                            type, t,
                                                            frameObj.get("x").getAsFloat(),
                                                            frameObj.get("y").getAsFloat(),
                                                            frameObj.get("z").getAsFloat(),
                                                            interp
                                                    ));
                                                } else {
                                                    // Nothing recognized: log and skip (we'll add a fallback later to avoid empty arrays)
                                                    LOGGER.warn(ERROR_MARKER, "Unrecognized frame object for bone '{}' at time {}: {}", boneName, t, frameObj);
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            AnimationChannel.Target target = switch (type) {
                                case "rotation" -> ROTATION;
                                case "position" -> POSITION;
                                case "scale" -> SCALE;
                                default -> throw new IllegalArgumentException(type);
                            };
                            builder.addAnimation(boneName,
                                    new AnimationChannel(target, keyframes.toArray(Keyframe[]::new)));
                        }
                    }

                    map.put(animName, builder.build());
                }

                ANIMATIONS.put(entity, map);
            } catch (Exception ex) {
                LOGGER.error(ERROR_MARKER, "Failed to load animation {} for entity {} in: {}", animName, entity, path);
                ex.printStackTrace();
            }
        }
    }

    private static float evalExpressionAtTime(String rawExpr, float t) {
        if (rawExpr.equalsIgnoreCase("linear") || rawExpr.equalsIgnoreCase("catmullrom"))
            throw new IllegalArgumentException("[ERROR]: Tried to evaluate easing name as expression: " + rawExpr);

        // normalize: drop "math." and rename query.anim_time → t, remove whitespace
        String s = rawExpr
                .replace("math.", "")
                .replace("query.anim_time", "t")
                .replaceAll("\\s+", "");

        return (float) new ExprParser(s).parse().eval(t);
    }

    private interface Node {
        double eval(double t);
    }

    private record NumberNode(double value) implements Node {
        public double eval(double t) {
            return value;
        }
    }

    private static class VarNode implements Node {
        public double eval(double t) {
            return t;
        }
    }

    private record UnaryNode(DoubleUnaryOperator op, Node child) implements Node {
        public double eval(double t) {
            return op.applyAsDouble(child.eval(t));
        }
    }

    private record BinaryNode(Node left, char op, Node right) implements Node {
        public double eval(double t) {
            double a = left.eval(t), b = right.eval(t);
            return switch (op) {
                case '+' -> a + b;
                case '-' -> a - b;
                case '*' -> a * b;
                case '/' -> a / b;
                default -> 0;
            };
        }
    }

    private static class ExprParser {
        private final String s;
        private int pos = 0;

        ExprParser(String str) {
            s = str;
        }

        Node parse() {
            Node expr = parseAddSub();
            if (pos < s.length()) throw new IllegalArgumentException("Unexpected: " + s.charAt(pos));
            return expr;
        }

        // lowest precedence +-
        private Node parseAddSub() {
            Node node = parseMulDiv();
            while (pos < s.length()) {
                char c = s.charAt(pos);
                if (c == '+' || c == '-') {
                    pos++;
                    Node right = parseMulDiv();
                    node = new BinaryNode(node, c, right);
                } else break;
            }
            return node;
        }

        // next precedence */
        private Node parseMulDiv() {
            Node node = parseUnary();
            while (pos < s.length()) {
                char c = s.charAt(pos);
                if (c == '*' || c == '/') {
                    pos++;
                    Node right = parseUnary();
                    node = new BinaryNode(node, c, right);
                } else break;
            }
            return node;
        }

        // handle unary + - , functions *and* the variable t
        private Node parseUnary() {
            if (pos < s.length()) {
                char c = s.charAt(pos);

                // unary + or -
                if (c == '+' || c == '-') {
                    pos++;
                    Node child = parseUnary();
                    return (c == '-')
                            ? new UnaryNode(d -> -d, child)
                            : child;
                }

                // letter-start: either function or variable
                if (Character.isLetter(c)) {
                    int start = pos;
                    while (pos < s.length() && Character.isLetter(s.charAt(pos))) pos++;
                    String name = s.substring(start, pos);

                    // if it's followed by '(', it's a function call
                    if (pos < s.length() && s.charAt(pos) == '(') {
                        // delegate to parseFunction, but we've already advanced past name
                        return parseFunction(name);
                    }

                    // otherwise, expect it to be the variable 't'
                    if (name.equals("t")) {
                        return new VarNode();
                    }

                    throw new IllegalArgumentException("Unknown identifier: " + name);
                }
            }

            return parsePrimary();
        }

        // before: parseFunction reads name itself—replace with this:
        private Node parseFunction(String name) {
            // we're already past the letters and at '('
            pos++; // skip '('
            Node arg = parseAddSub();
            if (pos >= s.length() || s.charAt(pos) != ')')
                throw new IllegalArgumentException("Expected ')' after " + name);
            pos++; // skip ')'

            DoubleUnaryOperator op = switch (name) {
                case "sin" -> v -> Math.sin(Math.toRadians(v));
                case "cos" -> v -> Math.cos(Math.toRadians(v));
                case "tan" -> v -> Math.tan(Math.toRadians(v));
                case "abs" -> Math::abs;
                case "sqrt" -> Math::sqrt;
                case "log" -> Math::log;
                default -> throw new IllegalArgumentException("Unknown function: " + name);
            };
            return new UnaryNode(op, arg);
        }

        // numbers, variable t, or parenthesis
        private Node parsePrimary() {
            if (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) {
                // parse number
                int start = pos;
                while (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) pos++;
                double val = Double.parseDouble(s.substring(start, pos));
                return new NumberNode(val);
            }
            if (pos < s.length() && s.charAt(pos) == 't') {
                pos++;
                return new VarNode();
            }
            if (pos < s.length() && s.charAt(pos) == '(') {
                pos++;
                Node inside = parseAddSub();
                if (pos >= s.length() || s.charAt(pos) != ')')
                    throw new IllegalArgumentException("Expected ')'");
                pos++;
                return inside;
            }
            throw new IllegalArgumentException("Unexpected char: " + s.charAt(pos));
        }
    }

    // Easing parser
    private static AnimationChannel.Interpolation parseEasing(JsonObject o) {
        if (!o.has("easing")) return AnimationChannel.Interpolations.LINEAR;
        return o.get("easing").getAsString().equalsIgnoreCase("catmullrom") ?
                AnimationChannel.Interpolations.CATMULLROM : AnimationChannel.Interpolations.LINEAR;
    }

    // Keyframe builder overloads
    private static Keyframe createKeyframe(String type, float time,
                                           float x, float y, float z,
                                           AnimationChannel.Interpolation interp) {
        Vector3f value = switch (type) {
            case "rotation" -> KeyframeAnimations.degreeVec(x, y, z);
            case "position" -> KeyframeAnimations.posVec(x, y, z);
            case "scale" -> KeyframeAnimations.scaleVec(x, y, z);
            default -> throw new IllegalArgumentException(type);
        };
        return new Keyframe(time, value, interp);
    }

    private static Keyframe createKeyframe(String type, float time,
                                           float v,
                                           AnimationChannel.Interpolation interp) {
        return createKeyframe(type, time, v, v, v, interp);
    }

    public static AnimationDefinition getAnimation(String entity, String animation) {
        return ANIMATIONS.getOrDefault(entity, Map.of()).get(animation);
    }

    public static Map<String, AnimationDefinition> getEntityAnimations(String entity) {
        return ANIMATIONS.getOrDefault(entity, Map.of());
    }
}
