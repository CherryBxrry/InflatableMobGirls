package com.cherrybxrry.inflatablemobgirls.entity.ai;

import com.cherrybxrry.inflatablemobgirls.entity.custom.IMGFlyingEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.AABB;

import java.util.EnumSet;

public class HybridFollowOwnerGoal extends Goal{
    public final float teleportDistance;
    private final int horizontalOffset;
    private final int verticalOffset;
    private final IMGFlyingEntity entity;
    private LivingEntity owner;
    private final LevelReader level;
    private final double speedModifier;
    private int timeToRecalcPath;
    private final float stopDistance;
    private final float startDistance;
    private float oldWaterCost;

    public HybridFollowOwnerGoal(IMGFlyingEntity entity, double speedModifier, float startDistance, float stopDistance) {
        this(entity, speedModifier, startDistance, stopDistance, 24);
    }

    public HybridFollowOwnerGoal(IMGFlyingEntity entity, double speedModifier, float startDistance, float stopDistance, float teleportDistance) {
        this(entity, speedModifier, startDistance, stopDistance, teleportDistance, 3, 1);
    }

    public HybridFollowOwnerGoal(IMGFlyingEntity entity, double speedModifier, float startDistance, float stopDistance, float teleportDistance, int horizontalOffset, int verticalOffset) {
        this.entity = entity;
        this.level = entity.level();
        this.speedModifier = speedModifier;
        this.teleportDistance = teleportDistance;
        this.horizontalOffset = horizontalOffset;
        this.verticalOffset = verticalOffset;
        this.startDistance = startDistance;
        this.stopDistance = stopDistance;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        if (!(entity.getNavigation() instanceof GroundPathNavigation) && !(entity.getNavigation() instanceof FlyingPathNavigation)) {
            throw new IllegalArgumentException("Unsupported mob type for FollowOwnerGoal");
        }
    }

    public boolean canUse() {
        LivingEntity target = this.entity.getOwner();
        if (target == null) {
            return false;
        } else if (target.isSpectator()) {
            return false;
        } else if (this.unableToMove()) {
            return false;
        } else if (this.entity.distanceToSqr(target) < (double)(this.startDistance * this.startDistance)) {
            return false;
        } else {
            this.owner = target;
            return true;
        }
    }

    public boolean canContinueToUse() {
        if (this.entity.getNavigation().isDone()) {
            return false;
        } else if (this.owner == null) {
            return false;
        } else if (this.unableToMove()) {
            return false;
        } else {
            return !(this.entity.distanceToSqr(this.owner) <= (double)(this.stopDistance * this.stopDistance));
        }
    }

    private boolean unableToMove() {
        return this.entity.isOrderedToSit() || this.entity.isPassenger() || this.entity.isLeashed();
    }

    public void start() {
        this.timeToRecalcPath = 0;
        this.oldWaterCost = this.entity.getPathfindingMalus(BlockPathTypes.WATER);
        this.entity.setPathfindingMalus(BlockPathTypes.WATER, 0.0F);
    }

    public void stop() {
        this.owner = null;
        this.entity.getNavigation().stop();
        this.entity.setPathfindingMalus(BlockPathTypes.WATER, this.oldWaterCost);
    }

    public void tick() {
        this.entity.getLookControl().setLookAt(this.owner, 10.0F, (float)this.entity.getMaxHeadXRot());

        if (--this.timeToRecalcPath <= 0) {
            this.timeToRecalcPath = this.adjustedTickDelay(10);

            if (this.entity.distanceToSqr(this.owner) >= (this.teleportDistance * this.teleportDistance)) {
                this.teleportToOwner();
            } else if (!this.entity.isFlying() && this.entity.canFly() &&
                    (this.owner.blockPosition().getY() - this.entity.blockPosition().getY() >= this.startDistance)) {
                this.entity.launch();
            } if (!this.entity.onGround() && !this.entity.canFly()) {
                this.entity.getNavigation().stop();
                this.entity.setNoGravity(false);
            } else {
                this.entity.getNavigation().moveTo(this.owner, this.speedModifier);
            }
        }
    }

    private void teleportToOwner() {
        BlockPos ownerPos = this.owner.blockPosition();

        for(int i = 0; i < 10; ++i) {
            int randX = this.randomIntInclusive(-this.horizontalOffset, this.horizontalOffset);
            int randY = this.randomIntInclusive(-this.verticalOffset, this.verticalOffset);
            int randZ = this.randomIntInclusive(-this.horizontalOffset, this.horizontalOffset);
            boolean pos = this.maybeTeleportTo(ownerPos.getX() + randX, ownerPos.getY() + randY, ownerPos.getZ() + randZ);
            if (pos) {
                return;
            }
        }

    }

    private boolean maybeTeleportTo(int x, int y, int z) {
        double minOffset = 2;
        if (Math.abs((double)x - this.owner.getX()) < minOffset && Math.abs((double)z - this.owner.getZ()) < minOffset) {
            return false;
        } else if (!this.canTeleportTo(new BlockPos(x, y, z))) {
            return false;
        } else {
            this.entity.moveTo((double)x + (double)0.5F, y, (double)z + (double)0.5F, this.entity.getYRot(), this.entity.getXRot());
            this.entity.getNavigation().stop();
            return true;
        }
    }

    private boolean canTeleportTo(BlockPos pos) {
        if (!this.entity.canFly()) {
            BlockPathTypes blockPathTypes = WalkNodeEvaluator.getBlockPathTypeStatic(this.level, pos.mutable());
            if (blockPathTypes != BlockPathTypes.WALKABLE) {
                return false;
            }

            BlockState blockstate = this.level.getBlockState(pos.below());
            if (blockstate.getBlock() instanceof LeavesBlock) {
                return false;
            }
        }

        BlockPos posOffset = pos.subtract(this.entity.blockPosition());
        AABB boundingBox = this.entity.getBoundingBox().move(posOffset);
        if (!this.level.noCollision(this.entity, boundingBox)) {
            return false;
        }

        int entityHeight = Math.max(1, (int) Math.ceil(this.entity.getBbHeight()));
        for (int i = 1; i <= entityHeight; i++) {
            BlockPos checkPos = pos.above(i);
            if (!this.level.getBlockState(checkPos).canBeReplaced()) {
                return false;
            }
        }
        return !this.level.containsAnyLiquid(boundingBox);
    }

    private int randomIntInclusive(int min, int max) {
        return this.entity.getRandom().nextInt(max - min + 1) + min;
    }
}
