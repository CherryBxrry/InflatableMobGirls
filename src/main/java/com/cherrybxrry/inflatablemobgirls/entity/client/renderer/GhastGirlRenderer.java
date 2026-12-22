package com.cherrybxrry.inflatablemobgirls.entity.client.renderer;

import com.cherrybxrry.inflatablemobgirls.entity.client.ModModelLayers;
import com.cherrybxrry.inflatablemobgirls.entity.client.model.GhastGirlModel;
import com.cherrybxrry.inflatablemobgirls.entity.custom.GhastGirlEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import static com.cherrybxrry.inflatablemobgirls.InflatableMobGirls.MOD_ID;

public class GhastGirlRenderer extends MobRenderer<GhastGirlEntity, GhastGirlModel<GhastGirlEntity>> {

    public GhastGirlRenderer(EntityRendererProvider.Context context) {
        super(context, new GhastGirlModel<>(context.bakeLayer(ModModelLayers.GHAST_GIRL_LAYER)), 1.0F);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull GhastGirlEntity ghastGirlEntity) {
        ResourceLocation texture = ResourceLocation.tryParse(MOD_ID + ":textures/entity/ghast_girl/ghast_girl.png");
        if (texture == null) {
            throw new IllegalArgumentException("Invalid resource location");
        }
        return texture;
    }

    @Override
    public void render(@NotNull GhastGirlEntity entity, float entityYaw, float partialTicks,
                       @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        if (entity.isBaby()) {
            poseStack.scale(0.5F, 0.5F, 0.5F);
        }

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }
}
