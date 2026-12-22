package io.github.cherrybxrry.inflatablemobgirls.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.cherrybxrry.inflatablemobgirls.client.model.entity.BlazeGirlModel;
import io.github.cherrybxrry.inflatablemobgirls.client.renderer.entity.state.BlazeGirlRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.jspecify.annotations.NonNull;

public class BlazeGirlHeldItemLayer<M extends BlazeGirlModel> extends RenderLayer<BlazeGirlRenderState, M> {
    public BlazeGirlHeldItemLayer(final RenderLayerParent<BlazeGirlRenderState, M> renderer) {
        super(renderer);
    }

    @Override
    public void submit(final @NonNull PoseStack poseStack, final @NonNull SubmitNodeCollector submitNodeCollector, final int lightCoords, final @NonNull BlazeGirlRenderState state, final float yRot, final float xRot) {
        ItemStackRenderState item = state.heldItem;
        if (!item.isEmpty() && state.isInflating) {
            poseStack.pushPose();
            this.applyTranslation(state, poseStack);
            item.submit(poseStack, submitNodeCollector, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
            poseStack.popPose();
        }
    }

    protected void applyTranslation(final BlazeGirlRenderState state, final PoseStack poseStack) {
        this.getParentModel().translateToArms(state, poseStack);
        poseStack.scale(1.07F, 1.07F, 1.07F);
        poseStack.translate(0.F, 0.15F, 0.075F);
        poseStack.mulPose(Axis.XP.rotation((float)Math.PI));
    }
}
