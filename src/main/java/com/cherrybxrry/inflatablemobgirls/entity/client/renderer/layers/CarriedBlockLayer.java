package com.cherrybxrry.inflatablemobgirls.entity.client.renderer.layers;

import com.cherrybxrry.inflatablemobgirls.entity.client.model.EnderGirlModel;
import com.cherrybxrry.inflatablemobgirls.entity.custom.EnderGirlEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.model.data.ModelData;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class CarriedBlockLayer extends RenderLayer<EnderGirlEntity, EnderGirlModel<EnderGirlEntity>> {
    private final BlockRenderDispatcher blockRenderer;

    public CarriedBlockLayer(RenderLayerParent<EnderGirlEntity, EnderGirlModel<EnderGirlEntity>> renderer, BlockRenderDispatcher blockRenderer) {
        super(renderer);
        this.blockRenderer = blockRenderer;
    }

    @Override
    public void render(@NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight, @NotNull EnderGirlEntity enderGirl, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        BlockState blockstate = enderGirl.getCarriedBlock();
        if (blockstate != null) {
            poseStack.pushPose();

            EnderGirlModel<EnderGirlEntity> model = this.getParentModel();
            List<ModelPart> leftChain = model.leftChain();
            List<ModelPart> rightChain = model.rightChain();

            Vec3 leftHand = getTransformedPos(leftChain);
            Vec3 rightHand = getTransformedPos(rightChain);

            Vec3 offset = leftHand.add(rightHand).scale(0.5F).scale((double) 1 / 16);

            float standingHeight = enderGirl.getDimensions(Pose.STANDING).height;
            poseStack.translate(offset.x, standingHeight / 2 - offset.y, offset.z);

            poseStack.mulPose(Axis.XP.rotationDegrees(20.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(45.0F));
            poseStack.translate(0.25F, 0.25F, 0.25F);
            float scale = 0.5F;
            poseStack.scale(-scale, -scale, scale);
            poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
            this.blockRenderer.renderSingleBlock(blockstate, poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);

            poseStack.popPose();
        }
    }

    private Vec3 getTransformedPos(List<ModelPart> chain) {
        Vec3 pos = Vec3.ZERO;
        Vec3 rot = Vec3.ZERO;

        for (ModelPart part : chain) {
            if (part == null) continue;

            Vec3 pivot = new Vec3(part.x, part.equals(this.getParentModel().root()) ? 0 : -part.y, part.z);
            Vec3 rotation = new Vec3(part.xRot, part.yRot, part.zRot);

            pos = pos.add(rotateVector(pivot, (float) rot.x, (float) rot.y, (float) rot.z));
            rot = rot.add(rotation);
        }
        return pos;
    }

    private Vec3 rotateVector(Vec3 vec, float xRot, float yRot, float zRot) {
        vec = vec.xRot(xRot);
        vec = vec.yRot(yRot);
        vec = vec.zRot(zRot);

        return vec;
    }
}
