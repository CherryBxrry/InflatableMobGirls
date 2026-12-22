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

public class LandWhenOrderedToGoal extends Goal {
    private final IMGFlyingEntity entity;
    private Vec3 landingPos;
    private final float speedModifier = 2;

    public LandWhenOrderedToGoal(IMGFlyingEntity entity) {
        this.entity = entity;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.entity.isVehicle()) return false;
        return this.entity.isFlying() && this.entity.isOrderedToSit();
    }

    @Override
    public boolean canContinueToUse() {
        if (this.entity.getNavigation().isDone() && this.entity.onGround()) return false;
        return super.canContinueToUse() && this.landingPos != null;
    }

    @Override
    public void start() {
        this.landingPos = getTargetPos();
        if (this.landingPos != null) {
            Path path = this.entity.getNavigation().createPath(BlockPos.containing(this.landingPos), 0);
            if (path != null) {
                this.entity.getNavigation().moveTo(path, this.speedModifier);
            } else {
                this.entity.getNavigation().moveTo(this.landingPos.x, this.landingPos.y, this.landingPos.z, this.speedModifier);
            }
        }
    }

    @Override
    public void stop() {
        this.landingPos = null;
        this.entity.getNavigation().stop();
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
}
