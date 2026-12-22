package com.cherrybxrry.inflatablemobgirls.entity.client.renderer;

import com.cherrybxrry.inflatablemobgirls.entity.client.ModModelLayers;
import com.cherrybxrry.inflatablemobgirls.entity.client.model.EnderGirlModel;
import com.cherrybxrry.inflatablemobgirls.entity.client.renderer.layers.CarriedBlockLayer;
import com.cherrybxrry.inflatablemobgirls.entity.custom.EnderGirlEntity;
import com.cherrybxrry.inflatablemobgirls.util.SafeResourceLocation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import static com.cherrybxrry.inflatablemobgirls.InflatableMobGirls.MOD_ID;

public class EnderGirlRenderer extends MobRenderer<EnderGirlEntity, EnderGirlModel<EnderGirlEntity>> {
    private static final ResourceLocation EYES_TEXTURE = SafeResourceLocation.of(MOD_ID, "textures/entity/ender_girl/ender_girl_eyes.png");
    private final RandomSource random = RandomSource.create();

    public EnderGirlRenderer(EntityRendererProvider.Context context) {
        super(context, new EnderGirlModel<>(context.bakeLayer(ModModelLayers.ENDER_GIRL_LAYER)), 0.6F);
        this.addLayer(new EyesLayer<>(this) {
            @Override
            public @NotNull RenderType renderType() {
                return RenderType.eyes(EYES_TEXTURE);
            }
        });
        this.addLayer(new CarriedBlockLayer(this, context.getBlockRenderDispatcher()));
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull EnderGirlEntity enderGirlEntity) {
        ResourceLocation texture = ResourceLocation.tryParse(MOD_ID + ":textures/entity/ender_girl/ender_girl.png");
        if (texture == null) {
            throw new IllegalArgumentException("Invalid resource location");
        }
        return texture;
    }

    @Override
    public void render(@NotNull EnderGirlEntity entity, float entityYaw, float partialTicks,
                       @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        if (entity.isBaby()) {
            poseStack.scale(0.5F, 0.5F, 0.5F);
        }

        this.model.carrying = entity.getCarriedBlock() != null;
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    public @NotNull Vec3 getRenderOffset(EnderGirlEntity enderGirl, float partialTicks) {
        if (enderGirl.isCreepy()) {
            double offset = 0.02D;
            return new Vec3(this.random.nextGaussian() * offset, 0.0D, this.random.nextGaussian() * offset);
        } else {
            return super.getRenderOffset(enderGirl, partialTicks);
        }
    }
}
