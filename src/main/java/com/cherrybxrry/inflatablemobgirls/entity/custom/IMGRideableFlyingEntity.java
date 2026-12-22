package com.cherrybxrry.inflatablemobgirls.entity.custom;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public abstract class IMGRideableFlyingEntity extends IMGFlyingEntity implements PlayerRideableJumping {
    private static final EntityDataAccessor<Boolean> DATA_ASCENDING;
    private static final EntityDataAccessor<Boolean> DATA_DESCENDING;
    private static final EntityDataAccessor<Boolean> DATA_LEFT_CLICK;
    private static final EntityDataAccessor<Boolean> DATA_RIGHT_CLICK;

    private boolean wasJumping = false;
    protected boolean isJumping = false;
    protected float playerJumpPendingScale;

    public IMGRideableFlyingEntity(EntityType<? extends TamableAnimal> entityType, Level level, float defaultHeight, float sittingHeight, float width, int attackLength, boolean hoversInPlace) {
        super(entityType, level, defaultHeight, sittingHeight, width, attackLength, hoversInPlace);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(DATA_ASCENDING, false);
        entityData.define(DATA_DESCENDING, false);
        entityData.define(DATA_LEFT_CLICK, false);
        entityData.define(DATA_RIGHT_CLICK, false);
    }

    @Override
    public int getAmbientSoundInterval() {
        int interval = super.getAmbientSoundInterval();
        return this.isVehicle() ? interval * 6 : interval;
    }

    public void setShouldAscend(boolean shouldAscend) {
        this.entityData.set(DATA_ASCENDING, shouldAscend);
    }

    public boolean shouldAscend() {
        return this.entityData.get(DATA_ASCENDING);
    }

    public void setShouldDescend(boolean shouldDescend) {
        this.entityData.set(DATA_DESCENDING, shouldDescend);
    }

    public boolean shouldDescend() {
        return this.entityData.get(DATA_DESCENDING);
    }

    public void setLeftClicking(boolean leftClicking) {
        this.entityData.set(DATA_LEFT_CLICK, leftClicking);
    }

    public boolean isLeftClicking() {
        return this.entityData.get(DATA_LEFT_CLICK);
    }

    public void setRightClicking(boolean rightClicking) {
        this.entityData.set(DATA_RIGHT_CLICK, rightClicking);
    }

    public boolean isRightClicking() {
        return this.entityData.get(DATA_RIGHT_CLICK);
    }

    @Override
    public @NotNull InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);

        if (this.isOwnedBy(player) && !player.isSecondaryUseActive() && !player.isCrouching() && !this.isFood(itemStack)) {
            this.setOrderedToSit(false);
            this.jumping = false;
            this.navigation.stop();
            this.setTarget(null);
            this.doPlayerRide(player);
            return InteractionResult.SUCCESS;
        } else {
            return super.mobInteract(player, hand);
        }
    }

    private boolean isRider(DamageSource damageSource) {
        if (damageSource.getEntity() instanceof Player player && this.getControllingPassenger() != null) {
            return this.getControllingPassenger().is(player);
        }
        return false;
    }

    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        return !isRider(source) && super.hurt(source, amount);
    }

    private void doPlayerRide(Player player) {
        if (!this.level().isClientSide) {
            player.setYRot(this.getYRot());
            player.setXRot(this.getXRot());
            player.startRiding(this);
        }
    }

    @Override
    public LivingEntity getControllingPassenger() {
        Entity passenger = this.getFirstPassenger();
        return passenger instanceof Player ? (Player) passenger : super.getControllingPassenger();
    }

    @Override
    protected @NotNull Vec3 getRiddenInput(@NotNull Player player, @NotNull Vec3 travelVector) {
        if (this.isControlledByLocalInstance() && player instanceof LocalPlayer localPlayer) {
            boolean jumping = localPlayer.input.jumping;

            if (jumping && !wasJumping) {
                localPlayer.connection.send(
                        new ServerboundPlayerCommandPacket(this, ServerboundPlayerCommandPacket.Action.START_RIDING_JUMP)
                );
            } else if (!jumping && wasJumping) {
                localPlayer.connection.send(
                        new ServerboundPlayerCommandPacket(this, ServerboundPlayerCommandPacket.Action.STOP_RIDING_JUMP)
                );
            }
            wasJumping = jumping;
        }

        if (this.isFlying() && shouldFly()) {
            float dX = player.xxa;
            float dZ = 0.0F;
            float dY = 0.0F;
            if (player.zza != 0.0F) {
                float pitchCos = Mth.cos(player.getXRot() * (float) (Math.PI / 180.0));
                float pitchSin = -Mth.sin(player.getXRot() * (float) (Math.PI / 180.0));
                if (player.zza < 0.0F) {
                    pitchCos *= -0.5F;
                    pitchSin *= -0.5F;
                }

                dY = pitchSin;
                dZ = pitchCos;
            }

            if (this.level().isClientSide()) {
                final float VERTICAL_MOTION = 0.5F;

                if (this.shouldAscend() && !this.shouldDescend()) {
                    dY += VERTICAL_MOTION;
                } else if (!this.shouldAscend() && this.shouldDescend()) {
                    dY -= VERTICAL_MOTION;
                }
            }

            return new Vec3(dX, dY, dZ).scale(0.25F);
        } else {
            float dX = player.xxa * 0.5F;
            float dZ = player.zza;
            if (dZ <= 0.0F) {
                dZ *= 0.25F;
            }

            return new Vec3(dX, 0.0D, dZ);
        }
    }

    protected Vec2 getRiddenRotation(LivingEntity entity) {
        return new Vec2(entity.getXRot() * 0.5F, entity.getYRot());
    }

    protected float getRiddenSpeed(@NotNull Player player) {
        return (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) / 2;
    }

    protected void executeRidersJump(float playerJumpPendingScale, Vec3 travelVector) {
        double d0 = this.getCustomJump() * (double) playerJumpPendingScale * (double) this.getBlockJumpFactor();
        double d1 = d0 + (double) this.getJumpBoostPower();
        Vec3 vec3 = this.getDeltaMovement();
        this.setDeltaMovement(vec3.x, d1, vec3.z);
        this.setIsJumping(true);
        this.hasImpulse = true;
        net.minecraftforge.common.ForgeHooks.onLivingJump(this);
        if (travelVector.z > 0.0D) {
            float f = Mth.sin(this.getYRot() * ((float) Math.PI / 180F));
            float f1 = Mth.cos(this.getYRot() * ((float) Math.PI / 180F));
            this.setDeltaMovement(this.getDeltaMovement().add((-0.4F * f * playerJumpPendingScale), 0.0D, (0.4F * f1 * playerJumpPendingScale)));
        }

    }

    protected void tickRidden(@NotNull Player player, @NotNull Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        Vec2 riddenRotation = this.getRiddenRotation(player);
        if (this.isFlying()) {
            float yaw = this.getYRot();
            float degrees = Mth.wrapDegrees(riddenRotation.y - yaw);
            yaw += degrees * 0.08F;
            this.setRot(yaw, riddenRotation.x);
            this.yRotO = this.yBodyRot = this.yHeadRot = yaw;
        } else {
            this.setRot(riddenRotation.y, riddenRotation.x);
            this.yRotO = this.yBodyRot = this.yHeadRot = this.getYRot();
        }

        if (this.isControlledByLocalInstance() && this.onGround()) {
            this.setIsJumping(false);
            if (this.playerJumpPendingScale > 0.0F && !this.isJumping()) {
                this.executeRidersJump(this.playerJumpPendingScale, travelVector);
            }

            this.playerJumpPendingScale = 0.0F;
        } if (this.isControlledByLocalInstance() && this.isFlying()) {
            this.setIsJumping(false);
        }
    }

    protected void positionRider(@NotNull Entity passenger, Entity.@NotNull MoveFunction callback) {
        super.positionRider(passenger, callback);
        callback.accept(passenger, this.getX(), this.getY() + this.getPassengersRidingOffset() + passenger.getMyRidingOffset() - 0.4, this.getZ());
        if (passenger instanceof LivingEntity) {
            ((LivingEntity) passenger).yBodyRot = this.yBodyRot;
        }
    }

    private Vec3 getDismountLocationInDirection(Vec3 direction, LivingEntity passenger) {
        double d0 = this.getX() + direction.x;
        double d1 = this.getBoundingBox().minY;
        double d2 = this.getZ() + direction.z;
        BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();

        for(Pose pose : passenger.getDismountPoses()) {
            blockPos.set(d0, d1, d2);
            double d3 = this.getBoundingBox().maxY + 0.75D;

            while(true) {
                double d4 = this.level().getBlockFloorHeight(blockPos);
                if ((double)blockPos.getY() + d4 > d3) {
                    break;
                }

                if (DismountHelper.isBlockFloorValid(d4)) {
                    AABB aabb = passenger.getLocalBoundsForPose(pose);
                    Vec3 vec3 = new Vec3(d0, (double)blockPos.getY() + d4, d2);
                    if (DismountHelper.canDismountTo(this.level(), passenger, aabb.move(vec3))) {
                        passenger.setPose(pose);
                        return vec3;
                    }
                }

                blockPos.move(Direction.UP);
                if (!((double)blockPos.getY() < d3)) {
                    break;
                }
            }
        }

        return null;
    }

    public @NotNull Vec3 getDismountLocationForPassenger(LivingEntity livingEntity) {
        Vec3 vec3 = getCollisionHorizontalEscapeVector(this.getBbWidth(), livingEntity.getBbWidth(), this.getYRot() + (livingEntity.getMainArm() == HumanoidArm.RIGHT ? 90.0F : -90.0F));
        Vec3 vec31 = this.getDismountLocationInDirection(vec3, livingEntity);
        if (vec31 != null) {
            return vec31;
        } else {
            Vec3 vec32 = getCollisionHorizontalEscapeVector(this.getBbWidth(), livingEntity.getBbWidth(), this.getYRot() + (livingEntity.getMainArm() == HumanoidArm.LEFT ? 90.0F : -90.0F));
            Vec3 vec33 = this.getDismountLocationInDirection(vec32, livingEntity);
            return vec33 != null ? vec33 : this.position();
        }
    }

    public boolean isPushable() {
        return !this.isVehicle();
    }

    public boolean isJumping() {
        return this.isJumping;
    }

    public void setIsJumping(boolean pJumping) {
        this.isJumping = pJumping;
    }

    public double getCustomJump() {
        return this.getAttributeValue(Attributes.JUMP_STRENGTH);
    }

    @Override
    public void onPlayerJump(int jumpPower) {
        if (jumpPower >= 90) {
            this.playerJumpPendingScale = 1.0F;
        } else {
            this.playerJumpPendingScale = 0.4F + 0.4F * (float) jumpPower / 90.0F;
        }
    }

    @Override
    public boolean canJump() {
        return !this.isFlying();
    }

    @Override
    public void handleStartJump(int jumpPower) {
    }

    @Override
    public void handleStopJump() {
    }

    static {
        DATA_ASCENDING = SynchedEntityData.defineId(IMGRideableFlyingEntity.class, EntityDataSerializers.BOOLEAN);
        DATA_DESCENDING = SynchedEntityData.defineId(IMGRideableFlyingEntity.class, EntityDataSerializers.BOOLEAN);
        DATA_LEFT_CLICK = SynchedEntityData.defineId(IMGRideableFlyingEntity.class, EntityDataSerializers.BOOLEAN);
        DATA_RIGHT_CLICK = SynchedEntityData.defineId(IMGRideableFlyingEntity.class, EntityDataSerializers.BOOLEAN);
    }
}