package io.github.cherrybxrry.inflatablemobgirls.effect;

import io.github.cherrybxrry.inflatablemobgirls.entity.InflatableMobGirl;
import io.github.cherrybxrry.inflatablemobgirls.entity.transition.StageTransitionCause;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.NonNull;

public class InflationEffect extends MobEffect {
    public InflationEffect() {
        super(MobEffectCategory.NEUTRAL, 13565951);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int tickCount, int amplification) {
        return true;
    }

    @Override
    public boolean applyEffectTick(@NonNull ServerLevel serverLevel, @NonNull LivingEntity mob, int amplification) {
        if (mob instanceof InflatableMobGirl mobGirl) {
            int targetStage = Math.min(
                    amplification + 1,
                    mobGirl.getMaxStage()
            );

            if (mobGirl.getStage() < targetStage) {
                mobGirl.tryMoveTowardStage(
                        targetStage,
                        StageTransitionCause.MOB_EFFECT
                );
            }
        }

        return true;
    }
}
