package com.cherrybxrry.inflatablemobgirls.entity.client.renderer;

import com.cherrybxrry.inflatablemobgirls.entity.client.ModModelLayers;
import com.cherrybxrry.inflatablemobgirls.entity.client.model.BlazeGirlModel;
import com.cherrybxrry.inflatablemobgirls.entity.custom.BlazeGirlEntity;
import com.cherrybxrry.inflatablemobgirls.entity.variant.BlazeGirlVariant;
import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

import static com.cherrybxrry.inflatablemobgirls.InflatableMobGirls.MOD_ID;

public class BlazeGirlRenderer extends MobRenderer<BlazeGirlEntity, BlazeGirlModel<BlazeGirlEntity>> {
    public static final Map<BlazeGirlVariant, ResourceLocation> LOCATION_BY_VARIANT =
            Util.make(Maps.newEnumMap(BlazeGirlVariant.class), (blazeGirlVariants) -> {
                blazeGirlVariants.put(BlazeGirlVariant.DEFAULT,
                        ResourceLocation.tryParse(MOD_ID + ":textures/entity/blaze_girl/blaze_girl.png"));
                blazeGirlVariants.put(BlazeGirlVariant.SOUL_FIRE,
                        ResourceLocation.tryParse(MOD_ID + ":textures/entity/blaze_girl/blaze_girl_soul.png"));
            });

    public BlazeGirlRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new BlazeGirlModel<>(pContext.bakeLayer(ModModelLayers.BLAZE_GIRL_LAYER)), 0.7F);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull BlazeGirlEntity blazeGirlEntity) {
        BlazeGirlVariant variant = blazeGirlEntity.getVariant();
        ResourceLocation texture = LOCATION_BY_VARIANT.get(variant);
        if (texture == null) {
            throw new IllegalArgumentException("Invalid resource location");
        }
        return texture;
    }

    @Override
    public void render(@NotNull BlazeGirlEntity entity, float entityYaw, float partialTicks,
                       @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        if (entity.isBaby()) {
            poseStack.scale(0.5F, 0.5F, 0.5F);
        }

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);

        if (entity.isInflating()) {
            BlazeGirlModel<BlazeGirlEntity> model = this.getModel();
            ModelPart bucket = model.bucket();

            poseStack.pushPose();

            poseStack.mulPose(Axis.YP.rotationDegrees(-entity.yBodyRot));

            // Position
            poseStack.translate(
                    (-bucket.x / 16F),
                    ((-bucket.y / 16F) - 0.1),
                    ((-bucket.z / 16F) + 0.2)
            );

            // Rotation
            poseStack.mulPose(Axis.ZP.rotation(bucket.zRot));
            poseStack.mulPose(Axis.YP.rotation(bucket.yRot));
            poseStack.mulPose(Axis.XP.rotation(bucket.xRot));

            // Scaling
            poseStack.scale(
                    bucket.xScale,
                    bucket.yScale,
                    bucket.zScale
            );

            Minecraft.getInstance().getItemRenderer().renderStatic(
                    Items.LAVA_BUCKET.getDefaultInstance(),
                    ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
                    packedLight,
                    OverlayTexture.NO_OVERLAY,
                    poseStack,
                    buffer,
                    entity.level(),
                    0
            );

            poseStack.popPose();
        }
    }
}
