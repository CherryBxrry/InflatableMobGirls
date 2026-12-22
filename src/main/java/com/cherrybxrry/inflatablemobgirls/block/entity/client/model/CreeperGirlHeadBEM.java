package com.cherrybxrry.inflatablemobgirls.block.entity.client.model;// Made with Blockbench 4.12.5

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.RenderType;
import org.jetbrains.annotations.NotNull;

import java.util.function.BiFunction;

public class CreeperGirlHeadBEM extends Model {
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart eyes;
    private final ModelPart eyelash_r;
    private final ModelPart eyelash_l;
    private final ModelPart eye_r;
    private final ModelPart pupil_r;
    private final ModelPart eye_l;
    private final ModelPart pupil_l;
    private final ModelPart eyelid_l;
    private final ModelPart eyelid_r;
    private final ModelPart fringe;
    private final ModelPart pigtail_l;
    private final ModelPart pigtail_r;
    private final ModelPart mouth_happy;

    public CreeperGirlHeadBEM(ModelPart root) {
        super(RenderType::entityCutoutNoCull);

        this.root = root.getChild("root");
        this.head = this.root.getChild("head");
        this.eyes = this.head.getChild("eyes");
        this.eyelash_r = this.eyes.getChild("eyelash_r");
        this.eyelash_l = this.eyes.getChild("eyelash_l");
        this.eye_r = this.eyes.getChild("eye_r");
        this.pupil_r = this.eye_r.getChild("pupil_r");
        this.eye_l = this.eyes.getChild("eye_l");
        this.pupil_l = this.eye_l.getChild("pupil_l");
        this.eyelid_l = this.eyes.getChild("eyelid_l");
        this.eyelid_r = this.eyes.getChild("eyelid_r");
        this.fringe = this.head.getChild("fringe");
        this.pigtail_l = this.head.getChild("pigtail_l");
        this.pigtail_r = this.head.getChild("pigtail_r");
        this.mouth_happy = this.head.getChild("mouth_happy");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild(
                "root",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F)
        );

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 1).addBox(-4.0F, -7.0F, -4.0F, 8.0F, 7.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(0, 38).addBox(-4.0F, -7.0F, -4.5F, 8.0F, 7.0F, 9.0F, new CubeDeformation(0.0F))
                .texOffs(32, 0).addBox(4.0F, -7.0F, -4.5F, 1.0F, 7.0F, 9.0F, new CubeDeformation(0.0F))
                .texOffs(32, 0).addBox(-5.0F, -7.0F, -4.5F, 1.0F, 7.0F, 9.0F, new CubeDeformation(0.0F))
                .texOffs(26, 16).addBox(-4.0F, -8.0F, -4.5F, 8.0F, 1.0F, 9.0F, new CubeDeformation(0.0F))
                .texOffs(27, 22).addBox(-2.0F, -11.0F, -0.5F, 4.0F, 3.0F, 0.01F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 8.0F, 0.0F));

        PartDefinition eyes = head.addOrReplaceChild("eyes", CubeListBuilder.create(), PartPose.offset(0.0F, -2.0F, -4.01F));

        PartDefinition eyelash_r = eyes.addOrReplaceChild("eyelash_r", CubeListBuilder.create().texOffs(0, 7).addBox(-2.0F, -1.0F, -0.025F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, -2.0F, 0.0F));

        PartDefinition eyelash_l = eyes.addOrReplaceChild("eyelash_l", CubeListBuilder.create().texOffs(0, 7).addBox(-1.0F, -1.0F, -0.025F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(2.0F, -2.0F, 0.0F));

        PartDefinition eye_r = eyes.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(0, 4).addBox(-2.0F, -2.0F, 0.0F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, 0.0F, 0.0F));

        PartDefinition pupil_r = eye_r.addOrReplaceChild("pupil_r", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, -2.0F, -0.02F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(1.0F, -0.25F, 0.0F));

        PartDefinition eye_l = eyes.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(0, 4).mirror().addBox(-1.0F, -2.0F, 0.0F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(2.0F, 0.0F, 0.0F));

        PartDefinition pupil_l = eye_l.addOrReplaceChild("pupil_l", CubeListBuilder.create().texOffs(0, 16).addBox(0.0F, -2.0F, -0.02F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-1.0F, -0.25F, 0.0F));

        PartDefinition eyelid_l = eyes.addOrReplaceChild("eyelid_l", CubeListBuilder.create().texOffs(21, 16).mirror().addBox(-1.0F, 0.0F, -0.022F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(2.0F, -3.0F, 1.0F));

        PartDefinition eyelid_r = eyes.addOrReplaceChild("eyelid_r", CubeListBuilder.create().texOffs(21, 16).addBox(-1.0F, 0.0F, -0.022F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.0F, -3.0F, 1.0F));

        PartDefinition fringe = head.addOrReplaceChild("fringe", CubeListBuilder.create().texOffs(60, 25).addBox(-5.0F, 0.0F, 0.0F, 10.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, -7.0F, -4.5F, -0.0873F, 0.0F, 0.0F));

        PartDefinition pigtail_l = head.addOrReplaceChild("pigtail_l", CubeListBuilder.create().texOffs(20, 27).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(0, 0).addBox(-1.0F, 4.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.0F, -1.0F, 4.5F, 0.5236F, 0.0F, -0.5236F));

        PartDefinition pigtail_r = head.addOrReplaceChild("pigtail_r", CubeListBuilder.create().texOffs(20, 27).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(0, 0).mirror().addBox(-1.0F, 4.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-5.0F, -1.0F, 4.5F, 0.5236F, 0.0F, 0.5236F));

        PartDefinition mouth_happy = head.addOrReplaceChild("mouth_happy", CubeListBuilder.create().texOffs(34, 35).addBox(-4.0F, -3.5F, -2.0F, 8.0F, 8.0F, 5.0F, new CubeDeformation(-2.0F)), PartPose.offset(0.0F, -1.5F, -4.01F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    public void animSetup(float animationTick, float pYRot, float pXRot) {
        applyPoweredWobble(animationTick);

        this.root.yRot = pYRot * ((float) Math.PI / 180F);
        this.root.xRot = pXRot * ((float) Math.PI / 180F);
    }

    public void applyPoweredWobble(float ageInTicks) {
        float t = (ageInTicks % (1.25f * 20f)) / 20f;

        BiFunction<Float, Float, Float> lerp = (kfA, kfB) -> {
            float timeA = kfA, timeB = kfB;
            float angleA = getAngleForKeyframe(kfA), angleB = getAngleForKeyframe(kfB);
            float u = (t - timeA) / (timeB - timeA);
            return angleA + u * (angleB - angleA);
        };

        float deg;
        if (t < 0.9583f) deg = 0f;
        else if (t < 1.0417f) deg = lerp.apply(0.9583f, 1.0417f);
        else if (t < 1.125f) deg = lerp.apply(1.0417f, 1.125f);
        else if (t < 1.25f) deg = lerp.apply(1.125f, 1.25f);
        else deg = 0f;

        this.head.zRot = (float) Math.toRadians(deg);
    }

    private float getAngleForKeyframe(float keyTime) {
        if (keyTime == 0f) return 0f;
        else if (keyTime == 0.9583f) return 0f;
        else if (keyTime == 1.0417f) return -2.5f;
        else if (keyTime == 1.125f) return 2.5f;
        else if (keyTime == 1.25f) return 0f;
        return 0f;
    }

    @Override
    public void renderToBuffer(@NotNull PoseStack pPoseStack, @NotNull VertexConsumer pBuffer, int pPackedLight, int pPackedOverlay, float pRed, float pGreen, float pBlue, float pAlpha) {
        root.render(pPoseStack, pBuffer, pPackedLight, pPackedOverlay, pRed, pGreen, pBlue, pAlpha);
    }
}