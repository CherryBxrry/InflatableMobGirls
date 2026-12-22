package io.github.cherrybxrry.inflatablemobgirls.client.renderer.entity;

import io.github.cherrybxrry.inflatablemobgirls.client.model.entity.BlazeGirlModel;
import io.github.cherrybxrry.inflatablemobgirls.client.renderer.entity.layers.BlazeGirlHeldItemLayer;
import io.github.cherrybxrry.inflatablemobgirls.client.renderer.entity.state.BlazeGirlRenderState;
import io.github.cherrybxrry.inflatablemobgirls.entity.blazegirl.BlazeGirl;
import io.github.cherrybxrry.inflatablemobgirls.init.client.ModModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public class BlazeGirlRenderer extends MobRenderer<BlazeGirl, BlazeGirlRenderState, BlazeGirlModel> {
    public BlazeGirlRenderer(EntityRendererProvider.Context context) {
        super(context, new BlazeGirlModel(context.bakeLayer(ModModelLayers.BLAZE_GIRL)), BlazeGirl.WIDTH);
        this.addLayer(new BlazeGirlHeldItemLayer<>(this));
    }

    @Override
    public @NonNull Identifier getTextureLocation(@NonNull BlazeGirlRenderState state) {
        return state.texture;
    }

    @Override
    public @NonNull BlazeGirlRenderState createRenderState() {
        return new BlazeGirlRenderState();
    }

    @Override
    public void extractRenderState(@NonNull BlazeGirl entity, @NonNull BlazeGirlRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        BlazeGirlRenderState.extractInflatableMobGirlRenderState(entity, state);
        BlazeGirlRenderState.extractHoldingInflatableMobGirlRenderState(entity, state, this.itemModelResolver);

        state.idleFloat0Animation.copyFrom(entity.idleFloat0Animation);
        state.idleFloat1Animation.copyFrom(entity.idleFloat1Animation);
        state.idleFloat2Animation.copyFrom(entity.idleFloat2Animation);

        state.idleStand0Animation.copyFrom(entity.idleStand0Animation);
        state.idleStand1Animation.copyFrom(entity.idleStand1Animation);
        state.idleStand2Animation.copyFrom(entity.idleStand2Animation);

        state.sit0Animation.copyFrom(entity.sit0Animation);
        state.sit1Animation.copyFrom(entity.sit1Animation);
        state.sit2Animation.copyFrom(entity.sit2Animation);

        state.inflate1Animation.copyFrom(entity.inflate1Animation);
        state.inflate2Animation.copyFrom(entity.inflate2Animation);

        state.sitInflate1Animation.copyFrom(entity.sitInflate1Animation);
        state.sitInflate2Animation.copyFrom(entity.sitInflate2Animation);

        state.meleeAttackAnimation.copyFrom(entity.meleeAttackAnimation);
        state.meleeAttackFloatingAnimation.copyFrom(entity.meleeAttackFloatingAnimation);
        state.rangedAttackAnimation.copyFrom(entity.rangedAttackAnimation);

        state.blink0Animation.copyFrom(entity.blink0Animation);
        state.blink1Animation.copyFrom(entity.blink1Animation);
        state.blink2Animation.copyFrom(entity.blink2Animation);

        state.isFloating = entity.isFloating();
        state.texture = entity.getTexture();
    }
}
