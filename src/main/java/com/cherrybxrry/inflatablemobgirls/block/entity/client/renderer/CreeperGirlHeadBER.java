package com.cherrybxrry.inflatablemobgirls.block.entity.client.renderer;

import com.cherrybxrry.inflatablemobgirls.block.custom.CustomWallSkullBlock;
import com.cherrybxrry.inflatablemobgirls.block.entity.client.model.CreeperGirlHeadBEM;
import com.cherrybxrry.inflatablemobgirls.block.entity.custom.CreeperGirlHeadBlockEntity;
import com.cherrybxrry.inflatablemobgirls.entity.client.ModModelLayers;
import com.cherrybxrry.inflatablemobgirls.util.SafeResourceLocation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

import static com.cherrybxrry.inflatablemobgirls.InflatableMobGirls.MOD_ID;
import static com.cherrybxrry.inflatablemobgirls.block.custom.CustomSkullBlock.ROTATION;
import static net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY;

public class CreeperGirlHeadBER implements BlockEntityRenderer<CreeperGirlHeadBlockEntity> {
    private final CreeperGirlHeadBEM model;
    private static final ResourceLocation TEXTURE = SafeResourceLocation.of(MOD_ID, "textures/block/creeper_girl_head.png");

    public CreeperGirlHeadBER(BlockEntityRendererProvider.Context context) {
        this.model = new CreeperGirlHeadBEM(
                context.bakeLayer(ModModelLayers.CREEPER_GIRL_HEAD_LAYER)
        );
    }

    @Override
    public void render(@NotNull CreeperGirlHeadBlockEntity blockEntity, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource multiBufferSource, int packedLight, int packedOverlay) {
        float animationTick = blockEntity.getAnimation(partialTick);
        BlockState blockstate = blockEntity.getBlockState();
        boolean onWall = blockstate.getBlock() instanceof CustomWallSkullBlock;
        Direction direction = onWall ? blockstate.getValue(CustomWallSkullBlock.FACING) : null;
        int segment = onWall ? RotationSegment.convertToSegment(direction.getOpposite()) : blockstate.getValue(ROTATION);
        float rotation = RotationSegment.convertToDegrees(segment);
        renderSkull(blockEntity, direction, rotation, animationTick, poseStack, multiBufferSource, packedLight, model);
    }

    public static void renderSkull(@NotNull CreeperGirlHeadBlockEntity blockEntity, @Nullable Direction direction, float yRot, float animationTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, CreeperGirlHeadBEM model) {
        poseStack.pushPose();
        if (direction == null) {
            poseStack.translate(0.5F, 0.5F, 0.5F);
        } else {
            poseStack.translate(0.5F - (float)direction.getStepX() * 0.25F, 0.75F, 0.5F - (float)direction.getStepZ() * 0.25F);
        }

        poseStack.scale(-1.0F, -1.0F, 1.0F);
        VertexConsumer vertexconsumer = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        model.animSetup(animationTick, yRot, 0.0F);
        model.renderToBuffer(poseStack, vertexconsumer, packedLight, NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
    }
}
