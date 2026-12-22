package com.cherrybxrry.inflatablemobgirls.entity.ai;

import com.cherrybxrry.inflatablemobgirls.entity.custom.IMGFlyingEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class RandomLandGoal  extends Goal {
    public static final int DEFAULT_INTERVAL = 600;
    private final IMGFlyingEntity entity;
    protected final double speedModifier;
    protected int interval;
    private final boolean checkNoActionTime;

    public RandomLandGoal(IMGFlyingEntity entity, double speedModifier) {
        this(entity, speedModifier, DEFAULT_INTERVAL, true);
    }

    public RandomLandGoal(IMGFlyingEntity entity, double speedModifier, int interval, boolean checkNoActionTime) {
        this.entity = entity;
        this.speedModifier = speedModifier;
        this.interval = interval;
        this.checkNoActionTime = checkNoActionTime;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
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

        return this.entity.isFlying() && canMove();
    }

    @Override
    public boolean canContinueToUse() {
        return !this.entity.getNavigation().isDone() && !this.entity.isVehicle();
    }

    private boolean canMove() {
        return !(this.entity.isOrderedToSit() || this.entity.isPassenger());
    }

    @Override
    public void start() {
        Vec3 targetPos = getTargetPos();
        if (targetPos != null) {
            Path path = this.entity.getNavigation().createPath(BlockPos.containing(targetPos), 0);
            if (path != null) {
                this.entity.getNavigation().moveTo(path, this.speedModifier);
            } else {
                this.entity.getNavigation().moveTo(targetPos.x, targetPos.y, targetPos.z, this.speedModifier);
            }
        }
    }

    @Override
    public void stop() {
        this.entity.getNavigation().stop();
        super.stop();
    }

    private Vec3 getTargetPos() {
        // Feet position when landing
        Vec3 target = LandRandomPos.getPos(this.entity, 5, 10);
        if (target != null) {
            if (!isValidTarget(target)) {
                while (target.y >= this.entity.level().getMinBuildHeight() && !isValidTarget(target)) {
                    target = target.subtract(0, 1, 0);
                }
            }
            return target;
        }

        Vec3 below = Vec3.atBottomCenterOf(this.entity.blockPosition());
        if (!isValidTarget(below)) {
            while (below.y >= this.entity.level().getMinBuildHeight() && !isValidTarget(below)) {
                below = below.subtract(0, 1, 0);
            }
        }
        return isValidTarget(below) ? below : target;
    }

    private boolean isValidTarget(Vec3 target) {
        BlockPos below = BlockPos.containing(target).below();
        if (!entity.level().getBlockState(below).isRedstoneConductor(entity.level(), below)
                && !entity.level().getBlockState(below).is(BlockTags.SLABS)
                && !entity.level().getBlockState(below).is(BlockTags.FENCES)) {
            return false;
        }

        AABB entityBB = entity.getBoundingBox();
        Vec3 feet = new Vec3(entity.getX(), entityBB.minY, entity.getZ());

        Vec3 offset = target.subtract(feet);

        AABB hitbox = this.entity.getBoundingBox().move(offset);
        return this.entity.level().noCollision(this.entity, hitbox);
    }

    public void setInterval(int newChance) {
        this.interval = newChance;
    }
}
