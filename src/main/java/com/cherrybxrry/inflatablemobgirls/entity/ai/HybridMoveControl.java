package com.cherrybxrry.inflatablemobgirls.entity.ai;

import com.cherrybxrry.inflatablemobgirls.entity.custom.IMGFlyingEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class HybridMoveControl extends MoveControl {
    private final IMGFlyingEntity entity;
    private final int maxTurn;
    private final boolean hoversInPlace;

    public HybridMoveControl(Mob entity, int maxTurn, boolean hoversInPlace) {
        super(entity);
        this.entity = (IMGFlyingEntity) entity;
        this.maxTurn = maxTurn;
        this.hoversInPlace = hoversInPlace;
    }

    public void tick() {
        if (this.entity.canFly() && this.entity.shouldFly()) {
            if (this.operation == Operation.MOVE_TO) {
                Vec3 offset = new Vec3(
                        this.wantedX - this.entity.getX(),
                        this.wantedY - this.entity.getY(),
                        this.wantedZ - this.entity.getZ());
                AABB bb = this.entity.getBoundingBox();
                boolean bigHitbox = bb.getXsize() >= 1.0D && bb.getYsize() >= 2.0D && bb.getZsize() >= 1.0D;

                if (bigHitbox && !this.canReach(offset)) {
                    this.operation = Operation.WAIT;
                    return;
                }

                this.operation = Operation.WAIT;
                this.entity.setNoGravity(true);

                double dX = this.wantedX - this.entity.getX();
                double dY = this.wantedY - this.entity.getY();
                double dZ = this.wantedZ - this.entity.getZ();
                double distSqr = dX * dX + dY * dY + dZ * dZ;
                if (distSqr < (double) 2.5000003E-7F) {
                    this.entity.setYya(0.0F);
                    this.entity.setZza(0.0F);
                    return;
                }

                float yaw = (float) (Mth.atan2(dZ, dX) * (double) (180F / (float) Math.PI)) - 90.0F;
                this.entity.setYRot(this.rotlerp(this.entity.getYRot(), yaw, 90.0F));
                float speed;
                if (this.entity.onGround()) {
                    speed = (float) (this.speedModifier * this.entity.getAttributeValue(Attributes.MOVEMENT_SPEED));
                } else {
                    speed = (float) (this.speedModifier * this.entity.getAttributeValue(Attributes.FLYING_SPEED));
                }

                this.entity.setSpeed(speed);
                double distHorizontal = Math.sqrt(dX * dX + dZ * dZ);
                if (Math.abs(dY) > (double) 1.0E-5F || Math.abs(distHorizontal) > (double) 1.0E-5F) {
                    float pitch = (float) (-(Mth.atan2(dY, distHorizontal) * (double) (180F / (float) Math.PI)));
                    this.entity.setXRot(this.rotlerp(this.entity.getXRot(), pitch, (float) this.maxTurn));
                    this.entity.setYya(dY > (double) 0.0F ? speed : -speed);
                }
            } else {
                if (!this.hoversInPlace) {
                    this.entity.setNoGravity(false);
                }

                this.entity.setYya(0.0F);
                this.entity.setZza(0.0F);
            }
        } else {
            this.entity.setNoGravity(false);
            super.tick();
        }
    }

    private boolean canReach(Vec3 offset) {
        AABB current = this.entity.getBoundingBox();
        AABB moved = current.move(offset);

        AABB movedInflated = moved.inflate(1.0D);
        BlockPos min = BlockPos.containing(movedInflated.minX, movedInflated.minY, movedInflated.minZ);
        BlockPos max = BlockPos.containing(movedInflated.maxX, movedInflated.maxY, movedInflated.maxZ);

        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            if (this.blockTraversalImpossible(this.entity.level(), null, null, pos, this.entity.isInWater(), this.entity.isInLava())) {
                return false;
            }
        }

        Vec3 start = this.entity.position();
        Vec3 end = start.add(offset);

        BlockPos startPos = BlockPos.containing(start);
        BlockPos endPos = BlockPos.containing(end);

        int x = startPos.getX();
        int y = startPos.getY();
        int z = startPos.getZ();
        final int endX = endPos.getX();
        final int endY = endPos.getY();
        final int endZ = endPos.getZ();

        final double dx = end.x - start.x;
        final double dy = end.y - start.y;
        final double dz = end.z - start.z;

        final int stepX = (int) Math.signum(dx);
        final int stepY = (int) Math.signum(dy);
        final int stepZ = (int) Math.signum(dz);

        double tMaxX, tMaxY, tMaxZ;
        double tDeltaX, tDeltaY, tDeltaZ;

        if (stepX != 0) {
            final double nextBoundaryX = x + (stepX > 0 ? 1.0 : 0.0);
            tMaxX = (nextBoundaryX - start.x) / dx;
            tDeltaX = 1.0 / Math.abs(dx);
        } else {
            tMaxX = Double.POSITIVE_INFINITY;
            tDeltaX = Double.POSITIVE_INFINITY;
        }

        if (stepY != 0) {
            final double nextBoundaryY = y + (stepY > 0 ? 1.0 : 0.0);
            tMaxY = (nextBoundaryY - start.y) / dy;
            tDeltaY = 1.0 / Math.abs(dy);
        } else {
            tMaxY = Double.POSITIVE_INFINITY;
            tDeltaY = Double.POSITIVE_INFINITY;
        }

        if (stepZ != 0) {
            final double nextBoundaryZ = z + (stepZ > 0 ? 1.0 : 0.0);
            tMaxZ = (nextBoundaryZ - start.z) / dz;
            tDeltaZ = 1.0 / Math.abs(dz);
        } else {
            tMaxZ = Double.POSITIVE_INFINITY;
            tDeltaZ = Double.POSITIVE_INFINITY;
        }

        final int MAX_STEPS = 2000;
        int steps = 0;

        // Create a single AABB and reuse it by mutating its bounds each loop iteration.
        final AABB reusableBlockAABB = new AABB(0, 0, 0, 0, 0, 0);

        while (true) {
            final BlockPos pos = new BlockPos(x, y, z);

            // mutate reusableBlockAABB to represent this block's AABB
            reusableBlockAABB.setMinX(pos.getX());
            reusableBlockAABB.setMinY(pos.getY());
            reusableBlockAABB.setMinZ(pos.getZ());
            reusableBlockAABB.setMaxX(pos.getX() + 1.0);
            reusableBlockAABB.setMaxY(pos.getY() + 1.0);
            reusableBlockAABB.setMaxZ(pos.getZ() + 1.0);

            if (!current.intersects(reusableBlockAABB)) {
                if (this.blockTraversalImpossible(this.entity.level(), start, end, pos, this.entity.isInWater(), this.entity.isInLava())) {
                    return false;
                }
            }

            if (x == endX && y == endY && z == endZ) {
                break;
            }

            if (tMaxX <= tMaxY && tMaxX <= tMaxZ) {
                x += stepX;
                tMaxX += tDeltaX;
            } else if (tMaxY <= tMaxX && tMaxY <= tMaxZ) {
                y += stepY;
                tMaxY += tDeltaY;
            } else {
                z += stepZ;
                tMaxZ += tDeltaZ;
            }

            if (++steps > MAX_STEPS) {
                return false;
            }
        }

        return true;
    }

    private boolean blockTraversalImpossible(BlockGetter level, Vec3 from, Vec3 to, BlockPos pos, boolean inWater, boolean inLava) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) {
            return false;
        } else {
            boolean hasFromTo = from != null && to != null;
            boolean shapeEmpty = hasFromTo
                    ? !collidedWithShapeMovingFrom(from, to, state.getCollisionShape(level, pos).move(pos.getX(), pos.getY(), pos.getZ()).toAabbs())
                    : state.getCollisionShape(level, pos).isEmpty();

            if (shapeEmpty) {
                return false;
            }

            FluidState fluid = level.getFluidState(pos);
            if (!fluid.isEmpty() && (!hasFromTo || collidedWithFluid(fluid, pos, from, to))) {
                if (fluid.is(FluidTags.WATER)) {
                    return !inWater;
                }
                if (fluid.is(FluidTags.LAVA)) {
                    return !inLava;
                }
            }

            return true;
        }
    }

    public boolean collidedWithFluid(FluidState fluidState, BlockPos pos, Vec3 from, Vec3 to) {
        AABB bb = getFluidAABB(fluidState, this.entity.level(), pos);
        return bb != null && collidedWithShapeMovingFrom(from, to, List.of(bb));
    }

    public AABB getFluidAABB(FluidState fluidState, BlockGetter level, BlockPos pos) {
        if (fluidState.isEmpty()) {
            return null;
        } else {
            float $$3 = fluidState.getHeight(level, pos);
            return new AABB(
                    pos.getX(), pos.getY(), pos.getZ(), (double)pos.getX() + 1.0, ((float)pos.getY() + $$3), (double)pos.getZ() + 1.0
            );
        }
    }

    public boolean collidedWithShapeMovingFrom(Vec3 from, Vec3 to, List<AABB> bbList) {
        AABB bb = this.entity.getDimensions(this.entity.getPose()).makeBoundingBox(from);
        Vec3 pos = to.subtract(from);
        return collidedAlongVector(bb, pos, bbList);
    }

    public boolean collidedAlongVector(AABB bb, Vec3 pos, List<AABB> bbList) {
        Vec3 center = bb.getCenter();
        Vec3 posCenter = center.add(pos);

        for(AABB boundingBox : bbList) {
            AABB bbInflated = boundingBox.inflate(bb.getXsize() * 0.5, bb.getYsize() * 0.5, bb.getZsize() * 0.5);
            if (bbInflated.contains(posCenter) || bbInflated.contains(center)) {
                return true;
            }

            if (bbInflated.clip(center, posCenter).isPresent()) {
                return true;
            }
        }

        return false;
    }
}
