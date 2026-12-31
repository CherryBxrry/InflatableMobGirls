package io.github.cherrybxrry.inflatablemobgirls.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.cherrybxrry.inflatablemobgirls.client.model.entity.TwoHandedItemModel;
import io.github.cherrybxrry.inflatablemobgirls.client.renderer.entity.state.HoldingInflatableMobGirlRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.jspecify.annotations.NonNull;

public abstract class TwoHandedItemLayer<S extends HoldingInflatableMobGirlRenderState, M extends EntityModel<S> & TwoHandedItemModel> extends RenderLayer<S, @NonNull M> {
    protected TwoHandedItemLayer(final RenderLayerParent<S, @NonNull M> renderer) {
        super(renderer);
    }

    @Override
    public void submit(final @NonNull PoseStack poseStack, final @NonNull SubmitNodeCollector submitNodeCollector, final int lightCoords, final @NonNull S state, final float yRot, final float xRot) {
        ItemStackRenderState item = state.heldItem;

        if (item.isEmpty() || !shouldRender(state)) {
            return;
        }

        poseStack.pushPose();

        try {
            this.applyTranslation(poseStack);
            item.submit(
                    poseStack,
                    submitNodeCollector,
                    lightCoords,
                    OverlayTexture.NO_OVERLAY,
                    state.outlineColor
            );
        } finally {
            poseStack.popPose();
        }
    }

    protected abstract boolean shouldRender(S state);

    protected void applyTranslation(final PoseStack poseStack) {
        this.getParentModel().translateToBothHands(poseStack);
    }
}
