package com.cherrybxrry.inflatablemobgirls.entity.custom;

import com.cherrybxrry.inflatablemobgirls.entity.ai.HybridMoveControl;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import org.jetbrains.annotations.NotNull;

public abstract class IMGFlyingEntity extends IMGEntity implements FlyingAnimal {
    private final GroundPathNavigation GROUND_NAV;
    private final FlyingPathNavigation FLY_NAV;
    private boolean flying;
    private boolean nearGround;

    public IMGFlyingEntity(EntityType<? extends TamableAnimal> entityType, Level level, float defaultHeight, float sittingHeight, float width, int attackLength, boolean hoversInPlace) {
        super(entityType, level, defaultHeight, sittingHeight, width, attackLength);

        moveControl = new HybridMoveControl(this, 2, hoversInPlace);

        FLY_NAV = new FlyingPathNavigation(this, this.level());
        GROUND_NAV = new GroundPathNavigation(this, this.level());

        FLY_NAV.setCanFloat(true);
        GROUND_NAV.setCanFloat(true);

        this.navigation = GROUND_NAV;
    }

    @Override
    public void tick() {
        if (this.isAlive()) {
            AABB hitbox = this.getBoundingBox();
            AABB belowHitbox = new AABB(
                    hitbox.minX, (this.getY() - 1.25), hitbox.minZ,
                    hitbox.maxX, this.getY(), hitbox.maxZ
            );

            this.nearGround = this.onGround() || (!this.level().noCollision(this, belowHitbox) && this.level().noCollision(this, hitbox));

            boolean shouldFly = this.shouldFly();
            if (shouldFly != this.isFlying()) {
                this.setFlying(shouldFly);
                this.setNavigation(shouldFly);
            }
        }
        super.tick();
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, @NotNull BlockState state, @NotNull BlockPos pos) {

    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, @NotNull DamageSource source) {
        return false;
    }

    @Override
    protected int calculateFallDamage(float distance, float damageMultiplier) {
        return 0;
    }

    public void launch() {
        double jumpPower = this.getJumpPower() * 2.5 + this.getJumpBoostPower();
        Vec3 vec3 = this.getDeltaMovement();
        this.setDeltaMovement(vec3.x, jumpPower, vec3.z);
        if (this.isSprinting()) {
            float f = this.getYRot() * 0.017453292F;
            this.setDeltaMovement(this.getDeltaMovement().add(-Mth.sin(f) * 0.2F, 0.0, Mth.cos(f) * 0.2F));
        }

        this.hasImpulse = true;
        ForgeHooks.onLivingJump(this);
    }

    public boolean canFly() {
        return true;
    }

    public boolean shouldFly() {
        return !(this.onGround() || (!this.isFlying() && this.nearGround())) && this.canFly() && !this.isInFluidType();
    }

    public boolean isFlying() {
        return this.flying;
    }

    public void setFlying(boolean flying) {
        this.flying = flying;
    }

    public boolean nearGround() {
        return this.nearGround;
    }

    public void setNavigation(boolean flying) {
        if (this.navigation != (flying ? this.FLY_NAV : this.GROUND_NAV)) {
            this.navigation.stop();

            this.navigation = flying ? this.FLY_NAV : this.GROUND_NAV;
        }
    }

    @Override
    public void travel(@NotNull Vec3 moveVec) {
        boolean isFlying = this.isFlying();
        float speed = (float) getAttributeValue(isFlying ? Attributes.FLYING_SPEED : Attributes.MOVEMENT_SPEED);

        speed = isFlying ? speed * 5.0F / 3.0F : speed * 0.25f;
        if (isFlying) {
            if (this.isInWater()) {
                this.moveRelative(speed, moveVec);
                this.move(MoverType.SELF, this.getDeltaMovement());
                this.setDeltaMovement(this.getDeltaMovement().scale(0.8F));
            } else if (this.isInLava()) {
                this.moveRelative(speed, moveVec);
                this.move(MoverType.SELF, this.getDeltaMovement());
                this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
            } else {
                this.moveRelative(speed, moveVec);
                this.move(MoverType.SELF, this.getDeltaMovement());
                this.setDeltaMovement(this.getDeltaMovement().scale(0.91F));
            }

            this.calculateEntityAnimation(true);
        } else {
            super.travel(moveVec);
        }
    }
}
