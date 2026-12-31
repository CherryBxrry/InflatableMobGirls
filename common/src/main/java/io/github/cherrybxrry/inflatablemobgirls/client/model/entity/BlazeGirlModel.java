package io.github.cherrybxrry.inflatablemobgirls.client.model.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.cherrybxrry.inflatablemobgirls.client.animation.definitions.BlazeGirlAnimation;
import io.github.cherrybxrry.inflatablemobgirls.client.model.TwoHandedItemPose;
import io.github.cherrybxrry.inflatablemobgirls.client.renderer.entity.state.BlazeGirlRenderState;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.util.List;

public class BlazeGirlModel extends EntityModel<BlazeGirlRenderState> implements SpawnerModel, TwoHandedItemModel {
    private static final float MAX_WALK_ANIMATION_SPEED = 2.0F;
    private static final float WALK_ANIMATION_SCALE_FACTOR = 2.5F;

    private final ModelPart bucket;
    private final ModelPart neck;
    private final ModelPart head;

    private final ModelPart bodyRoot;
    private final ModelPart hips;
    private final ModelPart spine;
    private final ModelPart chest;

    private final ModelPart armL;
    private final ModelPart armL2;
    private final ModelPart handL;

    private final ModelPart armR;
    private final ModelPart armR2;
    private final ModelPart handR;

    private final TwoHandedItemPose heldItemPose;

    private final KeyframeAnimation idleFloat0Animation;
    private final KeyframeAnimation idleFloat1Animation;
    private final KeyframeAnimation idleFloat2Animation;

    private final KeyframeAnimation idleStand0Animation;
    private final KeyframeAnimation idleStand1Animation;
    private final KeyframeAnimation idleStand2Animation;

    private final KeyframeAnimation sit0Animation;
    private final KeyframeAnimation sit1Animation;
    private final KeyframeAnimation sit2Animation;

    private final KeyframeAnimation inflate1Animation;
    private final KeyframeAnimation inflate2Animation;

    private final KeyframeAnimation sitInflate1Animation;
    private final KeyframeAnimation sitInflate2Animation;

    private final KeyframeAnimation meleeAttackAnimation;
    private final KeyframeAnimation meleeAttackFloatingAnimation;
    private final KeyframeAnimation rangedAttackAnimation;

    private final KeyframeAnimation blink0Animation;
    private final KeyframeAnimation blink1Animation;
    private final KeyframeAnimation blink2Animation;

    private final KeyframeAnimation walk0Animation;
    private final KeyframeAnimation walk1Animation;
    private final KeyframeAnimation walk2Animation;

    public BlazeGirlModel(ModelPart root) {
        super(root);

        this.bodyRoot = root.getChild("root");

        this.hips = this.bodyRoot.getChild("hips");
        this.spine = this.hips.getChild("spine");
        this.chest = this.spine.getChild("chest");

        this.neck = this.chest.getChild("neck");
        this.head = this.neck.getChild("head");

        this.bucket = root.getChild("bucket");

        // Left arm
        this.armL = this.chest.getChild("armL");
        this.armL2 = this.armL.getChild("armL2");
        this.handL = this.armL2.getChild("handL");

        // Right arm
        this.armR = this.chest.getChild("armR");
        this.armR2 = this.armR.getChild("armR2");
        this.handR = this.armR2.getChild("handR");

        this.heldItemPose = new TwoHandedItemPose(
                this.root,

                List.of(
                        this.bodyRoot,
                        this.hips,
                        this.spine,
                        this.chest
                ),

                // Left hand hierarchy
                List.of(
                        this.armL,
                        this.armL2,
                        this.handL
                ),

                // Right hand hierarchy
                List.of(
                        this.armR,
                        this.armR2,
                        this.handR
                )
        );

        this.idleFloat0Animation = BlazeGirlAnimation.IDLE_FLOAT0.bake(root);
        this.idleFloat1Animation = BlazeGirlAnimation.IDLE_FLOAT1.bake(root);
        this.idleFloat2Animation = BlazeGirlAnimation.IDLE_FLOAT2.bake(root);

        this.idleStand0Animation = BlazeGirlAnimation.IDLE_STAND0.bake(root);
        this.idleStand1Animation = BlazeGirlAnimation.IDLE_STAND1.bake(root);
        this.idleStand2Animation = BlazeGirlAnimation.IDLE_STAND2.bake(root);

        this.sit0Animation = BlazeGirlAnimation.SIT0.bake(root);
        this.sit1Animation = BlazeGirlAnimation.SIT1.bake(root);
        this.sit2Animation = BlazeGirlAnimation.SIT2.bake(root);

        this.inflate1Animation = BlazeGirlAnimation.INFLATE1.bake(root);
        this.inflate2Animation = BlazeGirlAnimation.INFLATE2.bake(root);

        this.sitInflate1Animation = BlazeGirlAnimation.SITTING_INFLATE1.bake(root);
        this.sitInflate2Animation = BlazeGirlAnimation.SITTING_INFLATE2.bake(root);

        this.meleeAttackAnimation = BlazeGirlAnimation.ATTACK_MELEE.bake(root);
        this.meleeAttackFloatingAnimation = BlazeGirlAnimation.ATTACK_FLOAT.bake(root);
        this.rangedAttackAnimation = BlazeGirlAnimation.ATTACK_RANGED.bake(root);

        this.blink0Animation = BlazeGirlAnimation.BLINK0.bake(root);
        this.blink1Animation = BlazeGirlAnimation.BLINK1.bake(root);
        this.blink2Animation = BlazeGirlAnimation.BLINK2.bake(root);

        this.walk0Animation = BlazeGirlAnimation.WALK0.bake(root);
        this.walk1Animation = BlazeGirlAnimation.WALK1.bake(root);
        this.walk2Animation = BlazeGirlAnimation.WALK2.bake(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition bucket = partdefinition.addOrReplaceChild("bucket", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition leg4 = root.addOrReplaceChild("leg4", CubeListBuilder.create().texOffs(0, 57).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 12.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.5F, -23.0F, 6.5F, 0.0F, -0.1745F, 0.0F));

        PartDefinition leg8 = leg4.addOrReplaceChild("leg8", CubeListBuilder.create().texOffs(22, 59).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 12.0F, 0.0F));

        PartDefinition leg3 = root.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(0, 57).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 12.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(6.5F, -23.0F, 6.5F, 0.0F, 0.1745F, 0.0F));

        PartDefinition leg7 = leg3.addOrReplaceChild("leg7", CubeListBuilder.create().texOffs(22, 59).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 12.0F, 0.0F));

        PartDefinition leg2 = root.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(0, 57).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 12.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.5F, -23.0F, -6.5F, 0.0F, 0.1745F, 0.0F));

        PartDefinition leg6 = leg2.addOrReplaceChild("leg6", CubeListBuilder.create().texOffs(22, 59).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 12.0F, 0.0F));

        PartDefinition leg = root.addOrReplaceChild("leg", CubeListBuilder.create().texOffs(0, 57).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 12.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(6.5F, -23.0F, -6.5F, 0.0F, -0.1745F, 0.0F));

        PartDefinition leg5 = leg.addOrReplaceChild("leg5", CubeListBuilder.create().texOffs(22, 59).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 12.0F, 0.0F));

        PartDefinition hips = root.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(0, 39).addBox(-4.0F, -4.0F, -2.5F, 8.0F, 4.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(0, 50).addBox(-3.0F, 0.0F, -2.0F, 6.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -16.0F, -0.5F));

        PartDefinition ass = hips.addOrReplaceChild("ass", CubeListBuilder.create(), PartPose.offset(0.0F, -2.0F, 2.0F));

        PartDefinition ass3 = ass.addOrReplaceChild("ass3", CubeListBuilder.create().texOffs(0, 100).addBox(0.0F, 0.0F, -3.5F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5F, -2.5F, 0.5F, -0.0436F, -0.0436F, 0.0873F));

        PartDefinition ass2 = ass.addOrReplaceChild("ass2", CubeListBuilder.create().texOffs(0, 100).mirror().addBox(-5.0F, 0.0F, -3.5F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-0.5F, -2.5F, 0.5F, -0.0436F, 0.0436F, -0.0873F));

        PartDefinition spine = hips.addOrReplaceChild("spine", CubeListBuilder.create().texOffs(0, 27).addBox(-3.5F, -5.0F, -2.0F, 7.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -4.0F, 0.0F));

        PartDefinition belly1 = spine.addOrReplaceChild("belly1", CubeListBuilder.create().texOffs(10, 109).addBox(-5.0F, -3.5F, -9.25F, 10.0F, 9.0F, 10.0F, new CubeDeformation(-0.3F)), PartPose.offsetAndRotation(0.0F, -1.0F, 0.5F, 0.1309F, 0.0F, 0.0F));

        PartDefinition belly2 = spine.addOrReplaceChild("belly2", CubeListBuilder.create().texOffs(35, 27).addBox(-6.0F, -5.5F, -12.25F, 12.0F, 12.0F, 13.0F, new CubeDeformation(0.0F))
                .texOffs(38, 52).addBox(-7.0F, -4.5F, -11.25F, 1.0F, 10.0F, 11.0F, new CubeDeformation(0.0F))
                .texOffs(38, 52).mirror().addBox(6.0F, -4.5F, -11.25F, 1.0F, 10.0F, 11.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(22, 14).addBox(-1.5F, 0.0F, -13.25F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.0F, 0.25F, 0.1745F, 0.0F, 0.0F));

        PartDefinition chest = spine.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(0, 16).addBox(-4.0F, -5.0F, -2.5F, 8.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -4.0F, 0.0F));

        PartDefinition breasts = chest.addOrReplaceChild("breasts", CubeListBuilder.create(), PartPose.offset(0.0F, -2.0F, -2.0F));

        PartDefinition breast_l = breasts.addOrReplaceChild("breast_l", CubeListBuilder.create().texOffs(0, 92).addBox(0.0F, 0.0F, -4.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(17, 96).addBox(1.0F, 1.0F, -4.75F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.0F, -0.5F, 0.1745F, -0.1745F, 0.0F));

        PartDefinition breast_r = breasts.addOrReplaceChild("breast_r", CubeListBuilder.create().texOffs(0, 92).mirror().addBox(-4.0F, 0.0F, -4.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(17, 96).mirror().addBox(-3.0F, 1.0F, -4.75F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.0F, -0.5F, 0.1745F, 0.1745F, 0.0F));

        PartDefinition neck = chest.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(23, 2).addBox(-1.0F, -2.25F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -5.0F, 0.5F));

        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -7.0F, -4.0F, 8.0F, 7.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -0.5F, 0.0F));

        PartDefinition eyes = head.addOrReplaceChild("eyes", CubeListBuilder.create(), PartPose.offset(0.0F, 26.0F, -0.5F));

        PartDefinition eyelash_l = eyes.addOrReplaceChild("eyelash_l", CubeListBuilder.create().texOffs(0, 14).addBox(-1.0F, -1.0F, -0.035F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(2.0F, -30.0F, -3.5F));

        PartDefinition eyelash_r = eyes.addOrReplaceChild("eyelash_r", CubeListBuilder.create().texOffs(0, 14).addBox(-2.0F, -1.0F, -0.035F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, -30.0F, -3.5F));

        PartDefinition eye_l = eyes.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(20, 28).mirror().addBox(-1.0F, -2.0F, -0.01F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(2.0F, -28.0F, -3.5F));

        PartDefinition pupil_l = eye_l.addOrReplaceChild("pupil_l", CubeListBuilder.create().texOffs(22, 18).addBox(0.0F, -2.0F, -0.02F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-1.0F, -0.25F, 0.0F));

        PartDefinition eye_r = eyes.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(20, 28).addBox(-2.0F, -2.0F, -0.01F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, -28.0F, -3.5F));

        PartDefinition pupil_r = eye_r.addOrReplaceChild("pupil_r", CubeListBuilder.create().texOffs(22, 18).addBox(-1.0F, -2.0F, -0.02F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(1.0F, -0.25F, 0.0F));

        PartDefinition eyelid_l = eyes.addOrReplaceChild("eyelid_l", CubeListBuilder.create().texOffs(26, 19).addBox(-1.5F, 0.0F, -0.032F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(2.5F, -31.0F, -2.5F));

        PartDefinition eyelid_r = eyes.addOrReplaceChild("eyelid_r", CubeListBuilder.create().texOffs(26, 19).mirror().addBox(-1.5F, 0.0F, -0.032F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-2.5F, -31.0F, -2.5F));

        PartDefinition blush = head.addOrReplaceChild("blush", CubeListBuilder.create().texOffs(24, 33).addBox(-4.0F, 0.5F, 1.0F, 8.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -2.5F, -4.01F));

        PartDefinition mouth1 = head.addOrReplaceChild("mouth1", CubeListBuilder.create().texOffs(43, 17).addBox(-1.5F, -2.5F, -1.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(-1.0F)), PartPose.offset(-0.5F, -0.5F, -4.01F));

        PartDefinition mouth2 = head.addOrReplaceChild("mouth2", CubeListBuilder.create().texOffs(51, 52).addBox(-2.5F, -3.5F, -1.5F, 6.0F, 6.0F, 4.0F, new CubeDeformation(-1.5F)), PartPose.offset(-0.5F, -0.5F, -3.01F));

        PartDefinition mouth3 = head.addOrReplaceChild("mouth3", CubeListBuilder.create().texOffs(28, 26).addBox(-1.5F, -2.5F, -1.0F, 4.0F, 4.0F, 3.0F, new CubeDeformation(-1.0F)), PartPose.offset(-0.5F, -0.5F, -3.01F));

        PartDefinition hair = head.addOrReplaceChild("hair", CubeListBuilder.create().texOffs(30, 1).addBox(-4.5F, -33.75F, -4.0F, 9.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(28, 17).addBox(-3.5F, -34.75F, -4.0F, 7.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 26.0F, -0.5F));

        PartDefinition ponytailL = hair.addOrReplaceChild("ponytailL", CubeListBuilder.create().texOffs(64, 0).addBox(0.0F, -3.0F, -3.0F, 6.0F, 8.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.5F, -33.75F, 4.0F, 0.2182F, -0.6109F, -0.4363F));

        PartDefinition PonytailL2 = ponytailL.addOrReplaceChild("PonytailL2", CubeListBuilder.create().texOffs(88, 0).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, 5.0F, 0.0F, 0.0F, 0.0F, 0.1745F));

        PartDefinition PonytailL3 = PonytailL2.addOrReplaceChild("PonytailL3", CubeListBuilder.create().texOffs(104, 0).addBox(-1.5F, -0.25F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.0F, 0.0F, -0.1309F));

        PartDefinition PonytailR = hair.addOrReplaceChild("PonytailR", CubeListBuilder.create().texOffs(64, 0).mirror().addBox(-6.0F, -3.0F, -3.0F, 6.0F, 8.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-3.5F, -33.75F, 4.0F, 0.2182F, 0.6109F, 0.4363F));

        PartDefinition PonytailR2 = PonytailR.addOrReplaceChild("PonytailR2", CubeListBuilder.create().texOffs(88, 0).mirror().addBox(-2.0F, -1.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-3.0F, 5.0F, 0.0F, 0.0F, 0.0F, -0.1745F));

        PartDefinition PonytailR3 = PonytailR2.addOrReplaceChild("PonytailR3", CubeListBuilder.create().texOffs(104, 0).mirror().addBox(-1.5F, -0.25F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.0F, 0.0F, 0.1309F));

        PartDefinition armL = chest.addOrReplaceChild("armL", CubeListBuilder.create().texOffs(0, 84).addBox(0.0F, -1.5F, -1.5F, 9.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(4.0F, -3.5F, 0.5F));

        PartDefinition armL2 = armL.addOrReplaceChild("armL2", CubeListBuilder.create().texOffs(0, 76).addBox(0.0F, -1.5F, -1.5F, 9.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(10.0F, 0.0F, 0.0F));

        PartDefinition handL = armL2.addOrReplaceChild("handL", CubeListBuilder.create(), PartPose.offset(9.0F, 0.0F, 0.0F));

        PartDefinition armR = chest.addOrReplaceChild("armR", CubeListBuilder.create().texOffs(0, 84).mirror().addBox(-9.0F, -1.5F, -1.5F, 9.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-4.0F, -3.5F, 0.5F));

        PartDefinition armR2 = armR.addOrReplaceChild("armR2", CubeListBuilder.create().texOffs(0, 76).mirror().addBox(-9.0F, -1.5F, -1.5F, 9.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-10.0F, 0.0F, 0.0F));

        PartDefinition handR = armR2.addOrReplaceChild("handR", CubeListBuilder.create(), PartPose.offset(-9.0F, 0.0F, 0.0F));

        PartDefinition lower_armL = chest.addOrReplaceChild("lower_armL", CubeListBuilder.create().texOffs(0, 84).addBox(0.0F, -1.5F, -1.5F, 9.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(3.0F, 0.5F, 0.5F));

        PartDefinition lower_armL2 = lower_armL.addOrReplaceChild("lower_armL2", CubeListBuilder.create().texOffs(0, 76).addBox(0.0F, -1.5F, -1.5F, 9.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(10.0F, 0.0F, 0.0F));

        PartDefinition lower_armR = chest.addOrReplaceChild("lower_armR", CubeListBuilder.create().texOffs(0, 84).mirror().addBox(-9.0F, -1.5F, -1.5F, 9.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-3.0F, 0.5F, 0.5F));

        PartDefinition lower_armR2 = lower_armR.addOrReplaceChild("lower_armR2", CubeListBuilder.create().texOffs(0, 76).mirror().addBox(-9.0F, -1.5F, -1.5F, 9.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-10.0F, 0.0F, 0.0F));

        PartDefinition rod = spine.addOrReplaceChild("rod", CubeListBuilder.create(), PartPose.offset(0.0F, 2.0F, 0.0F));

        PartDefinition rod_r1 = rod.addOrReplaceChild("rod_r1", CubeListBuilder.create().texOffs(0, 76).mirror().addBox(-2.5F, 12.5F, -3.0F, 9.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-14.0F, -2.5F, 1.5F, 0.0F, 0.0F, -1.5708F));

        PartDefinition rod2 = spine.addOrReplaceChild("rod2", CubeListBuilder.create(), PartPose.offset(0.0F, 2.0F, 0.0F));

        PartDefinition rod_r2 = rod2.addOrReplaceChild("rod_r2", CubeListBuilder.create().texOffs(0, 76).mirror().addBox(-2.5F, 12.5F, -3.0F, 9.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-14.0F, -2.5F, 1.5F, 0.0F, 0.0F, -1.5708F));

        PartDefinition rod3 = spine.addOrReplaceChild("rod3", CubeListBuilder.create(), PartPose.offset(0.0F, 2.0F, 0.0F));

        PartDefinition rod_r3 = rod3.addOrReplaceChild("rod_r3", CubeListBuilder.create().texOffs(0, 76).mirror().addBox(-2.5F, 12.5F, -3.0F, 9.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-14.0F, -2.5F, 1.5F, 0.0F, 0.0F, -1.5708F));

        PartDefinition rod4 = spine.addOrReplaceChild("rod4", CubeListBuilder.create(), PartPose.offset(0.0F, 2.0F, 0.0F));

        PartDefinition rod_r4 = rod4.addOrReplaceChild("rod_r4", CubeListBuilder.create().texOffs(0, 76).mirror().addBox(-2.5F, 12.5F, -3.0F, 9.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-14.0F, -2.5F, 1.5F, 0.0F, 0.0F, -1.5708F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(@NonNull BlazeGirlRenderState state) {
        super.setupAnim(state);
        this.applyHeadRotation(state.yRot, state.xRot);
        this.applySpawnerAnimation(this.idleStand0Animation, state.isSpawner);

        this.idleFloat0Animation.apply(state.idleFloat0Animation, state.ageInTicks);
        this.idleFloat1Animation.apply(state.idleFloat1Animation, state.ageInTicks);
        this.idleFloat2Animation.apply(state.idleFloat2Animation, state.ageInTicks);

        this.idleStand0Animation.apply(state.idleStand0Animation, state.ageInTicks);
        this.idleStand1Animation.apply(state.idleStand1Animation, state.ageInTicks);
        this.idleStand2Animation.apply(state.idleStand2Animation, state.ageInTicks);

        this.sit0Animation.apply(state.sit0Animation, state.ageInTicks);
        this.sit1Animation.apply(state.sit1Animation, state.ageInTicks);
        this.sit2Animation.apply(state.sit2Animation, state.ageInTicks);

        this.inflate1Animation.apply(state.inflate1Animation, state.ageInTicks);
        this.inflate2Animation.apply(state.inflate2Animation, state.ageInTicks);

        this.sitInflate1Animation.apply(state.sitInflate1Animation, state.ageInTicks);
        this.sitInflate2Animation.apply(state.sitInflate2Animation, state.ageInTicks);

        this.meleeAttackAnimation.apply(state.meleeAttackAnimation, state.ageInTicks);
        this.meleeAttackFloatingAnimation.apply(state.meleeAttackFloatingAnimation, state.ageInTicks);
        this.rangedAttackAnimation.apply(state.rangedAttackAnimation, state.ageInTicks);

        this.blink0Animation.apply(state.blink0Animation, state.ageInTicks);
        this.blink1Animation.apply(state.blink1Animation, state.ageInTicks);
        this.blink2Animation.apply(state.blink2Animation, state.ageInTicks);

        if (!state.isFloating) switch (state.stage) {
            case 1 ->
                    this.walk1Animation.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, MAX_WALK_ANIMATION_SPEED, WALK_ANIMATION_SCALE_FACTOR);
            case 2 ->
                    this.walk2Animation.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, MAX_WALK_ANIMATION_SPEED, WALK_ANIMATION_SCALE_FACTOR);
            default ->
                    this.walk0Animation.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, MAX_WALK_ANIMATION_SPEED, WALK_ANIMATION_SCALE_FACTOR);
        }
    }

    private void applyHeadRotation(float yRot, float xRot) {
        yRot = Mth.clamp(yRot, -30.0F, 30.0F);
        xRot = Mth.clamp(xRot, -25.0F, 45.0F);

        this.getNeck().yRot = (yRot * ((float) Math.PI / 180F)) / 2;
        this.getNeck().xRot = (xRot * ((float) Math.PI / 180F)) / 2;
        this.getHead().yRot = (yRot * ((float) Math.PI / 180F)) / 2;
        this.getHead().xRot = (xRot * ((float) Math.PI / 180F)) / 2;
    }

    protected @NotNull ModelPart getHead() {
        return this.head;
    }

    protected @NotNull ModelPart getNeck() {
        return this.neck;
    }

    @Override
    public void translateToBothHands(PoseStack poseStack) {
        this.heldItemPose.apply(poseStack);

        // Preserve the bucket's appearance animation.
        poseStack.scale(
                this.bucket.xScale,
                this.bucket.yScale,
                this.bucket.zScale
        );
    }
}