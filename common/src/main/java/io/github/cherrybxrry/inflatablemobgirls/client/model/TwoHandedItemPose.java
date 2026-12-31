package io.github.cherrybxrry.inflatablemobgirls.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class TwoHandedItemPose {
    private static final float AVERAGE_WEIGHT = 0.5F;

    private final ModelPart modelRoot;

    private final List<ModelPart> leftHandPath;
    private final List<ModelPart> rightHandPath;

    public TwoHandedItemPose(
            ModelPart modelRoot,
            List<ModelPart> commonPath,
            List<ModelPart> leftHandPath,
            List<ModelPart> rightHandPath
    ) {
        this.modelRoot = Objects.requireNonNull(modelRoot);

        this.leftHandPath = validatePath(commonPath, leftHandPath);
        this.rightHandPath = validatePath(commonPath, rightHandPath);
    }

    private static List<ModelPart> validatePath(List<ModelPart> commonPath, List<ModelPart> path) {
        List<ModelPart> validated = new ArrayList<>(commonPath);
        validated.addAll(path);

        if (validated.isEmpty()) {
            throw new IllegalArgumentException(
                    "Hand transformation path cannot be empty."
            );
        }

        return validated;
    }

    /**
     * Applies the average transformation of both hands.
     */
    public void apply(PoseStack outputPoseStack) {
        PoseStack handPoseStack = new PoseStack();

        // Establish the model's root transformation.
        this.modelRoot.translateAndRotate(handPoseStack);

        // Calculate both hand transformations.
        HandTransform left = this.captureHand(
                handPoseStack,
                this.leftHandPath
        );

        HandTransform right = this.captureHand(
                handPoseStack,
                this.rightHandPath
        );

        // Average position.
        Vector3f averagePosition = new Vector3f(
                left.position()
        ).lerp(
                right.position(),
                AVERAGE_WEIGHT
        );

        // Average rotation.
        Quaternionf averageRotation = new Quaternionf(
                left.rotation()
        ).slerp(
                right.rotation(),
                AVERAGE_WEIGHT
        );

        // Apply the resulting transformation.
        outputPoseStack.translate(
                averagePosition.x,
                averagePosition.y,
                averagePosition.z
        );

        outputPoseStack.mulPose(averageRotation);
    }

    /**
     * Calculates a hand's complete transformation relative to model space.
     */
    private HandTransform captureHand(
            PoseStack poseStack,
            List<ModelPart> path
    ) {
        poseStack.pushPose();

        try {
            // Traverse the complete parent hierarchy.
            for (ModelPart part : path) {
                part.translateAndRotate(poseStack);
            }

            Matrix4f matrix = poseStack.last().pose();

            Vector3f position = matrix.getTranslation(
                    new Vector3f()
            );

            Quaternionf rotation = matrix.getUnnormalizedRotation(
                    new Quaternionf()
            );

            return new HandTransform(position, rotation);

        } finally {
            poseStack.popPose();
        }
    }

    private record HandTransform(
            Vector3f position,
            Quaternionf rotation
    ) {
    }
}