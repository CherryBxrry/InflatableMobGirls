package com.cherrybxrry.inflatablemobgirls.item.client.renderer;

import com.cherrybxrry.inflatablemobgirls.block.entity.client.model.CreeperGirlHeadBEM;
import com.cherrybxrry.inflatablemobgirls.entity.client.ModModelLayers;
import com.cherrybxrry.inflatablemobgirls.util.SafeResourceLocation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import static com.cherrybxrry.inflatablemobgirls.InflatableMobGirls.MOD_ID;

public class CreeperGirlHeadISTER extends BlockEntityWithoutLevelRenderer {
    private CreeperGirlHeadBEM model;
    private static final ResourceLocation TEXTURE = SafeResourceLocation.of(MOD_ID, "textures/block/creeper_girl_head.png");

    public CreeperGirlHeadISTER() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(@NotNull ItemStack itemStack, @NotNull ItemDisplayContext context, @NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        super.renderByItem(itemStack, context, poseStack, bufferSource, packedLight, packedOverlay);

        if (model == null) {
            model = new CreeperGirlHeadBEM(
                    Minecraft.getInstance()
                            .getEntityModels()
                            .bakeLayer(ModModelLayers.CREEPER_GIRL_HEAD_LAYER)
            );
        }

        poseStack.pushPose();

        float yRot = 180F;

        switch (context) {
            case GUI:
                // center in the 2D slot
                poseStack.translate(0.5F, 0.5F, 0.5F);
                poseStack.scale(-1.0F, -1.0F, 1.0F);
                break;

            case GROUND:
                // flatten onto the ground
                poseStack.translate(0.5F, 0.5F, 0.5F);
                poseStack.scale(-1F, -1F, 1F);
                break;

            case FIXED:
                // item frame
                poseStack.translate(0.5F, 0.5F, 0.5F);
                poseStack.scale(-1F, -1F, 1F);
                break;

            case HEAD:
                poseStack.translate(0.5F, 0.95F, 0.5F);
                poseStack.scale(-1.75F, -1.75F, 1.75F);
                yRot = 0;
                break;

            default:
                // first‐ & third‐person hands
                poseStack.translate(0.5F, 0.5F, 0.5F);
                poseStack.scale(-1F, -1F, 1F);
                break;
        }

        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        model.animSetup(0, yRot, 0);
        model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        poseStack.popPose();
    }
}
