package com.cherrybxrry.inflatablemobgirls.entity.client.renderer;

import com.cherrybxrry.inflatablemobgirls.entity.client.ModModelLayers;
import com.cherrybxrry.inflatablemobgirls.entity.client.model.CreeperGirlMinionModel;
import com.cherrybxrry.inflatablemobgirls.entity.custom.CreeperGirlMinionEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import static com.cherrybxrry.inflatablemobgirls.InflatableMobGirls.MOD_ID;

public class CreeperGirlMinionRenderer extends MobRenderer<CreeperGirlMinionEntity, CreeperGirlMinionModel<CreeperGirlMinionEntity>> {

    public CreeperGirlMinionRenderer(EntityRendererProvider.Context context) {
        super(context, new CreeperGirlMinionModel<>(context.bakeLayer(ModModelLayers.CREEPER_GIRL_MINION_LAYER)), 0.5F);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull CreeperGirlMinionEntity creeperGirlMinionEntity) {
        ResourceLocation texture = ResourceLocation.tryParse(MOD_ID + ":textures/entity/creeper_girl_minion/creeper_girl_minion.png");
        if (texture == null) {
            throw new IllegalArgumentException("Invalid resource location");
        }
        return texture;
    }

    @Override
    public void render(@NotNull CreeperGirlMinionEntity entity, float entityYaw, float partialTicks,
                       @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        if (entity.isBaby()) {
            poseStack.scale(0.5F, 0.5F, 0.5F);
        }

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }
}
