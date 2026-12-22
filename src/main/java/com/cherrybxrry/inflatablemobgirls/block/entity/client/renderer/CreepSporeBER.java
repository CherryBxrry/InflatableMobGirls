package com.cherrybxrry.inflatablemobgirls.block.entity.client.renderer;

import com.cherrybxrry.inflatablemobgirls.block.entity.client.model.CreepSporeBEM;
import com.cherrybxrry.inflatablemobgirls.block.entity.custom.CreepSporeBlockEntity;
import com.cherrybxrry.inflatablemobgirls.entity.client.ModModelLayers;
import com.cherrybxrry.inflatablemobgirls.util.SafeResourceLocation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import static com.cherrybxrry.inflatablemobgirls.InflatableMobGirls.MOD_ID;
import static com.cherrybxrry.inflatablemobgirls.block.custom.CreepSporeBlock.FACING;
import static com.mojang.math.Axis.XP;

public class CreepSporeBER implements BlockEntityRenderer<CreepSporeBlockEntity> {
    private final CreepSporeBEM model;
    private static final ResourceLocation TEXTURE = SafeResourceLocation.of(MOD_ID, "textures/block/creepspore.png");

    public CreepSporeBER(BlockEntityRendererProvider.Context context) {
        this.model = new CreepSporeBEM(
                context.bakeLayer(ModModelLayers.CREEP_SPORE_LAYER)
        );
    }

    @Override
    public void render(@NotNull CreepSporeBlockEntity creepSporeBlockEntity, float partialTick, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource multiBufferSource, int packedLight, int packedOverlay) {
        poseStack.pushPose();

        poseStack.translate(0.5f, 1.45f, 0.5f);

        Direction facing = creepSporeBlockEntity.getBlockState().getValue(FACING);
        float yaw = -facing.toYRot();

        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
        poseStack.mulPose(XP.rotationDegrees(180));

        model.animSetup(creepSporeBlockEntity, partialTick);

        VertexConsumer vertexBuffer = multiBufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        model.renderToBuffer(poseStack, vertexBuffer, packedLight, packedOverlay, 1f, 1f, 1f, 1f);
        poseStack.popPose();
    }
}
