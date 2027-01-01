package io.github.cherrybxrry.inflatablemobgirls.client.renderer.entity.state;

import io.github.cherrybxrry.inflatablemobgirls.entity.InflatableMobGirl;
import io.github.cherrybxrry.inflatablemobgirls.entity.transition.StageTransitionCause;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public abstract class InflatableMobGirlRenderState extends LivingEntityRenderState {
    public int stage;

    public boolean isInflating;
    public boolean isDeflating;
    public boolean isSpawner;

    public StageTransitionCause transitionCause;
    public float transitionProgress;

    public static void extractInflatableMobGirlRenderState(InflatableMobGirl entity, InflatableMobGirlRenderState state) {
        state.stage = entity.getStage();

        state.isInflating = entity.isVisuallyInflating();
        state.isDeflating = entity.isVisuallyDeflating();

        state.transitionCause = entity.getTransitionCause();
        state.transitionProgress = entity.getTransitionProgress();

        state.isSpawner =
                entity.level().getEntity(entity.getUUID()) == null
                        && entity.isAlive()
                        && entity.tickCount <= 0;
    }
}
