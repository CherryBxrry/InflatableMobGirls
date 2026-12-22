package com.cherrybxrry.inflatablemobgirls.entity.client.renderer;

import com.cherrybxrry.inflatablemobgirls.entity.client.ModModelLayers;
import com.cherrybxrry.inflatablemobgirls.entity.client.model.CreeperGirlModel;
import com.cherrybxrry.inflatablemobgirls.entity.custom.CreeperGirlEntity;
import com.cherrybxrry.inflatablemobgirls.entity.variant.CreeperGirlVariant;
import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.Util;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

import static com.cherrybxrry.inflatablemobgirls.InflatableMobGirls.MOD_ID;

public class CreeperGirlRenderer extends MobRenderer<CreeperGirlEntity, CreeperGirlModel<CreeperGirlEntity>> {
    public static final Map<CreeperGirlVariant, ResourceLocation> LOCATION_BY_VARIANT =
            Util.make(Maps.newEnumMap(CreeperGirlVariant.class), (creeperGirlVariants) -> {
                creeperGirlVariants.put(CreeperGirlVariant.DEFAULT,
                        ResourceLocation.tryParse(MOD_ID + ":textures/entity/creeper_girl/creeper_girl.png"));
                creeperGirlVariants.put(CreeperGirlVariant.CHARGED,
                        ResourceLocation.tryParse(MOD_ID + ":textures/entity/creeper_girl/creeper_girl_charged.png"));
                creeperGirlVariants.put(CreeperGirlVariant.KOPIA,
                        ResourceLocation.tryParse(MOD_ID + ":textures/entity/creeper_girl/creeper_girl_kopia.png"));
                creeperGirlVariants.put(CreeperGirlVariant.KOPIA_CHARGED,
                        ResourceLocation.tryParse(MOD_ID + ":textures/entity/creeper_girl/creeper_girl_kopia_charged.png"));
            });

    public CreeperGirlRenderer(EntityRendererProvider.Context context) {
        super(context, new CreeperGirlModel<>(context.bakeLayer(ModModelLayers.CREEPER_GIRL_LAYER)), 0.6F);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull CreeperGirlEntity creeperGirlEntity) {
        CreeperGirlVariant variant = creeperGirlEntity.getVariant();
        ResourceLocation texture = LOCATION_BY_VARIANT.get(variant);
        if (texture == null) {
            throw new IllegalArgumentException("Invalid resource location");
        }
        return texture;
    }

    @Override
    public void render(@NotNull CreeperGirlEntity entity, float entityYaw, float partialTicks,
                       @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        if (entity.isBaby()) {
            poseStack.scale(0.5F, 0.5F, 0.5F);
        }

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }
}
