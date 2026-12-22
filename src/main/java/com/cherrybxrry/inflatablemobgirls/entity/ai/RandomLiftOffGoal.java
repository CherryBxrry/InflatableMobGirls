package com.cherrybxrry.inflatablemobgirls.entity.ai;

import com.cherrybxrry.inflatablemobgirls.entity.custom.IMGFlyingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.AABB;

import java.util.EnumSet;

public class RandomLiftOffGoal extends Goal {
    public static final int DEFAULT_INTERVAL = 600;
    protected final IMGFlyingEntity entity;
    protected int interval;
    private final boolean checkNoActionTime;

    public RandomLiftOffGoal(IMGFlyingEntity entity) {
        this(entity, DEFAULT_INTERVAL, true);
    }

    public RandomLiftOffGoal(IMGFlyingEntity entity, int interval, boolean checkNoActionTime) {
        this.entity = entity;
        this.interval = interval;
        this.checkNoActionTime = checkNoActionTime;
        this.setFlags(EnumSet.of(Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (this.entity.isVehicle()) return false;
        else {
            if (this.checkNoActionTime && this.entity.getNoActionTime() >= 100) return false;

            if (this.entity.getRandom().nextInt(reducedTickDelay(this.interval)) != 0) {
                return false;
            }
        }

        return this.entity.canFly() && this.entity.onGround() && this.enoughSpace() && this.canMove();
    }

    @Override
    public boolean canContinueToUse() {
        return this.entity.onGround() && this.entity.canFly();
    }

    private boolean canMove() {
        return !(this.entity.isOrderedToSit() || this.entity.isPassenger() || this.entity.isLeashed());
    }

    @Override
    public void start() {
        this.entity.getNavigation().stop();
        this.entity.launch();
    }

    @Override
    public void stop() {
        this.entity.getNavigation().stop();
        super.stop();
    }

    private boolean enoughSpace() {
        AABB hitbox = this.entity.getBoundingBox().move(0.0, 5.0, 0.0);
        return this.entity.level().noCollision(this.entity, hitbox);
    }

    public void setInterval(int newChance) {
        this.interval = newChance;
    }
}
