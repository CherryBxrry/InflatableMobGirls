package io.github.cherrybxrry.inflatablemobgirls.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.cherrybxrry.inflatablemobgirls.client.model.entity.BlazeGirlModel;
import io.github.cherrybxrry.inflatablemobgirls.client.renderer.entity.state.BlazeGirlRenderState;
import net.minecraft.client.renderer.entity.RenderLayerParent;

public class BlazeGirlHeldItemLayer extends TwoHandedItemLayer<BlazeGirlRenderState, BlazeGirlModel> {
    public BlazeGirlHeldItemLayer(RenderLayerParent<BlazeGirlRenderState, BlazeGirlModel> renderer) {
        super(renderer);
    }

    @Override
    protected boolean shouldRender(BlazeGirlRenderState state) {
        return state.isInflating && state.transitionProgress > 0;
    }

    @Override
    protected void applyTranslation(PoseStack poseStack) {
        super.applyTranslation(poseStack);

        poseStack.scale(1.07F, 1.07F, 1.07F);
        poseStack.mulPose(Axis.XP.rotation((float)Math.PI * -0.5F));
    }
}
