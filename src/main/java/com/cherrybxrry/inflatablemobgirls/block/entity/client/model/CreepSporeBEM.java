package com.cherrybxrry.inflatablemobgirls.block.entity.client.model;

import com.cherrybxrry.inflatablemobgirls.block.custom.CreepSporeBlock;
import com.cherrybxrry.inflatablemobgirls.block.entity.custom.CreepSporeBlockEntity;
import com.cherrybxrry.inflatablemobgirls.util.model.AnimationLoader;
import com.cherrybxrry.inflatablemobgirls.util.ModelWrapper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.AnimationState;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

public class CreepSporeBEM extends Model {
    private static final Vector3f ANIMATION_VECTOR_CACHE = new Vector3f();

    private final ModelPart root;
    private final ModelPart hips;
    private final ModelPart chest;
    private final ModelPart tits;
    private final ModelPart tit_r;
    private final ModelPart tit_l;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart smile;
    private final ModelPart eyes;
    private final ModelPart eye_r;
    private final ModelPart pupil_r;
    private final ModelPart eye_l;
    private final ModelPart pupil_l;
    private final ModelPart ahoge;
    private final ModelPart pigtails;
    private final ModelPart pigtail_l;
    private final ModelPart pigtail_r;

    public CreepSporeBEM(ModelPart root) {
        super(RenderType::entityCutoutNoCull);

        this.root = root.getChild("root");
        this.hips = this.root.getChild("hips");
        this.chest = this.hips.getChild("chest");
        this.tits = this.chest.getChild("tits");
        this.tit_r = this.tits.getChild("tit_r");
        this.tit_l = this.tits.getChild("tit_l");
        this.neck = this.chest.getChild("neck");
        this.head = this.neck.getChild("head");
        this.smile = this.head.getChild("smile");
        this.eyes = this.head.getChild("eyes");
        this.eye_r = this.eyes.getChild("eye_r");
        this.pupil_r = this.eye_r.getChild("pupil_r");
        this.eye_l = this.eyes.getChild("eye_l");
        this.pupil_l = this.eye_l.getChild("pupil_l");
        this.ahoge = this.head.getChild("ahoge");
        this.pigtails = this.head.getChild("pigtails");
        this.pigtail_l = this.pigtails.getChild("pigtail_l");
        this.pigtail_r = this.pigtails.getChild("pigtail_r");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild(
                "root",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 27.0F, 0.0F)
        );

        PartDefinition hips = root.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(0, 26).addBox(-2.0F, -3.0F, -5.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(0, 20).addBox(-0.5F, -2.75F, -5.002F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -2.5F, 3.0F));

        PartDefinition chest = hips.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(16, 24).addBox(-1.4F, -3.0F, -2.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(-0.1F, -3.0F, -2.5F));

        PartDefinition tits = chest.addOrReplaceChild("tits", CubeListBuilder.create(), PartPose.offsetAndRotation(0.1F, -2.5F, -2.0F, 0.1309F, 0.0F, 0.0F));

        PartDefinition tit_r = tits.addOrReplaceChild("tit_r", CubeListBuilder.create().texOffs(24, 15).mirror().addBox(-2.0F, 0.0F, -2.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1309F, 0.0F));

        PartDefinition tit_l = tits.addOrReplaceChild("tit_l", CubeListBuilder.create().texOffs(24, 15).addBox(0.0F, 0.0F, -2.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1309F, 0.0F));

        PartDefinition neck = chest.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.1F, -3.0F, -0.5F));

        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 1).addBox(-3.0F, -5.0F, -2.5F, 6.0F, 5.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(0, 11).addBox(-3.5F, -5.0F, -2.5F, 7.0F, 5.0F, 5.0F, new CubeDeformation(0.25F))
                .texOffs(0, 21).addBox(-2.5F, -5.75F, -2.0F, 5.0F, 1.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offset(0.0F, -0.5F, 0.0F));

        PartDefinition smile = head.addOrReplaceChild("smile", CubeListBuilder.create().texOffs(19, 8).addBox(-2.0F, -9.25F, -4.502F, 4.0F, 4.0F, 3.0F, new CubeDeformation(-1.5F)), PartPose.offset(0.0F, 6.75F, 0.5F));

        PartDefinition eyes = head.addOrReplaceChild("eyes", CubeListBuilder.create(), PartPose.offset(0.0F, -2.5F, -2.002F));

        PartDefinition eye_r = eyes.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(25, 23).mirror().addBox(-2.75F, -10.75F, -3.002F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 9.25F, 2.502F));

        PartDefinition pupil_r = eye_r.addOrReplaceChild("pupil_r", CubeListBuilder.create().texOffs(0, 13).mirror().addBox(-0.5F, -1.0F, -0.502F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-1.25F, -8.75F, -2.502F));

        PartDefinition eye_l = eyes.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(25, 23).addBox(0.75F, -1.5F, -0.5F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition pupil_l = eye_l.addOrReplaceChild("pupil_l", CubeListBuilder.create().texOffs(0, 13).addBox(-0.5F, -1.0F, -0.502F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(1.25F, 0.5F, 0.0F));

        PartDefinition ahoge = head.addOrReplaceChild("ahoge", CubeListBuilder.create().texOffs(15, 21).addBox(-2.0F, -3.0F, 0.0F, 4.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -6.0F, 0.0F));

        PartDefinition pigtails = head.addOrReplaceChild("pigtails", CubeListBuilder.create(), PartPose.offset(1.0F, 6.5F, 0.0F));

        PartDefinition pigtail_l = pigtails.addOrReplaceChild("pigtail_l", CubeListBuilder.create().texOffs(17, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(24, 19).addBox(-1.0F, 2.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.5F, -7.0F, 2.5F, 0.48F, 0.1309F, -0.48F));

        PartDefinition pigtail_r = pigtails.addOrReplaceChild("pigtail_r", CubeListBuilder.create().texOffs(17, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(24, 19).addBox(-1.0F, 2.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.5F, -7.0F, 2.5F, 0.48F, -0.1309F, 0.48F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }


    public void animSetup(@NotNull CreepSporeBlockEntity tile, float partialTicks) {
        this.root.getAllParts().forEach(ModelPart::resetPose);

        int age = tile.getBlockState().getValue(CreepSporeBlock.AGE);

        float tickCount = tile.getLevel() != null ? tile.getLevel().getGameTime() : 0.0f;
        float ageInTicks = tickCount + partialTicks;

        String id = "block/creepspore";
        String animType = "idle" + age;
        AnimationDefinition def = AnimationLoader.getAnimation(id, animType);
        if (def == null) return;

        AnimationState state = tile.getAnimState(animType);
        ModelWrapper wrapper = new ModelWrapper(this.root);

        if (!state.isStarted()) {
            state.start(0);
        }

        state.updateTime(ageInTicks, 1.0F);
        KeyframeAnimations.animate(wrapper, def, state.getAccumulatedTime(), 1.0F, ANIMATION_VECTOR_CACHE);
    }

    @Override
    public void renderToBuffer(@NotNull PoseStack poseStack, @NotNull VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}