package com.cherrybxrry.inflatablemobgirls.entity.client.model;

import com.cherrybxrry.inflatablemobgirls.entity.custom.EnderGirlEntity;
import com.cherrybxrry.inflatablemobgirls.util.model.AnimationLoader;
import com.cherrybxrry.inflatablemobgirls.util.model.DynamicModelParts;
import com.cherrybxrry.inflatablemobgirls.util.model.GeometryLayerBuilder;
import com.cherrybxrry.inflatablemobgirls.util.model.GeometryLoader;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

public class EnderGirlModel<T extends EnderGirlEntity> extends HierarchicalModel<T> {
    private static final String ID = "ender_girl";

    public boolean carrying;

    private final DynamicModelParts parts;
    private final ModelPart root, hip, spine, chest, arm_r, arm_l, arm_r2, arm_l2, hand_r, hand_l, head;

    public EnderGirlModel(ModelPart root) {
        GeometryLoader.GeometryData geometry = GeometryLoader.getGeometry(ID);
        this.parts = new DynamicModelParts(root, geometry.parentByName());
        this.root = parts.root();

        this.hip = this.part("hip");
        this.spine = this.part("spine");
        this.chest = this.part("chest");
        this.arm_r = this.part("arm_r");
        this.arm_l = this.part("arm_l");
        this.arm_r2 = this.part("arm_r2");
        this.arm_l2 = this.part("arm_l2");
        this.hand_r = this.part("hand_r");
        this.hand_l = this.part("hand_l");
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
	public void setupAnim(@NotNull EnderGirlEntity enderGirl, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        this.applyHeadRotation(netHeadYaw, headPitch, ageInTicks);

        int stage = enderGirl.getStage();

        String id = "entity/" + ID;
        Map<String, AnimationDefinition> defMap = AnimationLoader.getEntityAnimations(id);

        String walkAnim = "walk";

        this.animateWalk(defMap.get(walkAnim), limbSwing, limbSwingAmount, 2.0F, 2.5F);

        for (Map.Entry<String, AnimationDefinition> entry : defMap.entrySet()) {
            String key = entry.getKey();
            if (key.startsWith(walkAnim)) continue;
            AnimationDefinition def = entry.getValue();
            AnimationState state = enderGirl.getAnimState(key);

            this.animate(
                    state,
                    def,
                    ageInTicks,
                    1.0F
            );
        }


        String sittingKey = "sitting" + stage;
        AnimationState sittingState = enderGirl.getAnimState(sittingKey);
        boolean sittingAnimActive = sittingState != null && sittingState.isStarted();

        if (this.carrying) {
            if (!sittingAnimActive) {
                this.arm_r.setRotation(-0.05F, -0.5F, (float) -Math.toRadians(90.0F));
                this.arm_l.setRotation(-0.05F, 0.5F, (float) Math.toRadians(90.0F));
                this.arm_r2.setRotation(0.0F, 0.0F, 0.0F);
                this.arm_l2.setRotation(0.0F, 0.0F, 0.0F);
            } else {
                this.arm_r.setRotation(-0.05F, -0.5F, (float) -Math.toRadians(80.0F));
                this.arm_l.setRotation(-0.05F, 0.5F, (float) Math.toRadians(80.0F));
                this.arm_r2.setRotation(0.0F, -2.15F, 0.0F);
                this.arm_l2.setRotation(0.0F, 2.15F, 0.0F);
            }
        }
	}

    private void applyHeadRotation(float netHeadYaw, float headPitch, float ageInTicks) {
        netHeadYaw = Mth.clamp(netHeadYaw, -30.0F, 30.0F);
        headPitch = Mth.clamp(headPitch, -25.0F, 45.0F);

        this.head.yRot = netHeadYaw * (float) (Math.PI / 180F);
        this.head.xRot = headPitch * (float) (Math.PI / 180F);
    }

	@Override
	public void renderToBuffer(@NotNull PoseStack poseStack, @NotNull VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}

    @Override
    public @NotNull ModelPart root() {
        return root;
    }

    public List<ModelPart> leftChain() {
        return List.of(root, hip, spine, chest, arm_l, arm_l2, hand_l);
    }

    public List<ModelPart> rightChain() {
        return List.of(root, hip, spine, chest, arm_r, arm_r2, hand_r);
    }
}