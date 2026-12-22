package com.cherrybxrry.inflatablemobgirls.entity.custom;

import com.cherrybxrry.inflatablemobgirls.block.ModBlocks;
import com.cherrybxrry.inflatablemobgirls.entity.ai.*;
import com.cherrybxrry.inflatablemobgirls.item.ModItems;
import com.cherrybxrry.inflatablemobgirls.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;

public class GhastGirlEntity extends IMGRideableFlyingEntity {

    private static final SoundEvent[] INFLATION_SOUNDS = new SoundEvent[]{
            ModSounds.GHAST_GIRL_INFLATE_PUMP1.get(),
            ModSounds.GHAST_GIRL_INFLATE_PUMP2.get(),
            ModSounds.GHAST_GIRL_INFLATE_PUMP3.get(),
            ModSounds.GHAST_GIRL_INFLATE_VENT1.get(),
            ModSounds.GHAST_GIRL_INFLATE_VENT2.get(),
            ModSounds.GHAST_GIRL_INFLATE_VENT3.get()
    };

    private static final EntityDataAccessor<Boolean> DATA_ON_VENT;
    private static final EntityDataAccessor<Integer> DATA_FUEL_LEVEL;
    private static final EntityDataAccessor<Boolean> DATA_IS_CHARGING;
    public static final EntityDataAccessor<Integer> DATA_CHARGE_TICKS;
    private int explosionPower = 1;

    // Hitbox scales
    public static final float SIT_HEIGHT = 2.8F;
    public static final float DEFAULT_HEIGHT = 4.8F;
    public static final float WIDTH = 2F;

    // Attack animation lengths (ticks)
    public static final int ATTACK_LENGTH = 10;
    public static final int ATTACK_DELAY = 5;
    public int kickTime = 0;

    private transient float clientHipYOffset = 0f;

    // Constructor
    public GhastGirlEntity(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level, DEFAULT_HEIGHT, SIT_HEIGHT, WIDTH, ATTACK_LENGTH, true);

        this.setMaxUpStep(1.0F);
        this.getNavigation().setCanFloat(true);
        this.setPathfindingMalus(BlockPathTypes.DANGER_FIRE, 0.0F);
        this.setPathfindingMalus(BlockPathTypes.DAMAGE_FIRE, 0.0F);
        this.xpReward = 5;
    }

    /**
     * Defines the entity's base attributes.
     */
    public static AttributeSupplier.Builder createAttributes() {
        return TamableAnimal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.FOLLOW_RANGE, 100.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25F)
                .add(Attributes.FLYING_SPEED, 0.1F)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0f)
                .add(Attributes.ATTACK_SPEED, 1.0F)
                .add(Attributes.ATTACK_DAMAGE, 1.0F)
                .add(Attributes.JUMP_STRENGTH, 1.0F);
    }

    /**
     * Registers entity AI goals.
     */
    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(0, new IMGPanicGoal(1.0D));
        this.goalSelector.addGoal(1, new GhastGirlSitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(1, new LandWhenOrderedToGoal(this));
        this.goalSelector.addGoal(1, new IMGTransitioningGoal(this));
        this.goalSelector.addGoal(2, new GhastGirlAttackGoal(this, 1.2D, ATTACK_LENGTH, ATTACK_DELAY, true));
        this.goalSelector.addGoal(2, new GhastGirlRangedAttackGoal(this, 1.2D));
        this.goalSelector.addGoal(3, new HybridFollowOwnerGoal(this, 1.0, 8.0F, 5.0F));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.2D, Ingredient.of(ModItems.SOUL_CHOCOLATE.get()), false));
        this.goalSelector.addGoal(5, new GhastGirlSitOnVentGoal(this, 1.1D, 8));
        this.goalSelector.addGoal(5, new RandomLiftOffGoal(this));
        this.goalSelector.addGoal(5, new RandomLandGoal(this, 1.0D));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0F));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomFlyingGoal(this, 1.0F));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, LivingEntity.class, 16.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, (new HurtByTargetGoal(this)).setAlertOthers());
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::isAngryAt));
        this.targetSelector.addGoal(5, new ResetUniversalAngerTargetGoal<>(this, true));
    }

    /**
     * Defines synchronized data for networking.
     */
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_FUEL_LEVEL, 0);
        this.entityData.define(DATA_IS_CHARGING, false);
        this.entityData.define(DATA_CHARGE_TICKS, 0);
        this.entityData.define(DATA_ON_VENT, false);
    }

    /**
     * Saves custom NBT data.
     */
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("fuelLevel", this.getFuelLevel());
        tag.putByte("ExplosionPower", (byte) this.explosionPower);
        tag.putBoolean("OnVent", this.onVent());
    }

    /**
     * Loads custom NBT data.
     */
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setFuelLevel(tag.getInt("fuelLevel"));
        if (tag.contains("ExplosionPower", 99)) {
            this.explosionPower = tag.getByte("ExplosionPower");
            this.setOnVent(tag.getBoolean("OnVent"));
        }
    }

    /**
     * Custom footstep sound.
     */
    protected void playStepSound(@NotNull BlockPos pos, @NotNull BlockState blockIn) {
        this.playSound(SoundEvents.WOLF_STEP, 0.15f, 1.0f);
    }

    /**
     * Sound when hurt.
     */
    protected SoundEvent getHurtSound(@NotNull DamageSource damageSource) {
        return SoundEvents.GHAST_HURT;
    }

    /**
     * Sound when killed.
     */
    protected SoundEvent getDeathSound() {
        return SoundEvents.GHAST_DEATH;
    }

    /**
     * Ambient sounds.
     */
    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return this.getStage() > 0 ? ModSounds.GHAST_GIRL_BELLY_AMBIENCE.get() : null;
    }

    private static boolean isReflectedFireball(DamageSource damageSource) {
        return damageSource.getDirectEntity() instanceof LargeFireball && damageSource.getEntity() instanceof Player;
    }

    public boolean isInvulnerableTo(@NotNull DamageSource source) {
        return !isReflectedFireball(source) && super.isInvulnerableTo(source);
    }

    /**
     * Make Ghast Girl immediately die when hit by reflected fireball.
     */
    public boolean hurt(@NotNull DamageSource source, float amount) {
        if (isReflectedFireball(source)) {
            super.hurt(source, 1000.0F);
            return true;
        } else {
            return !this.isInvulnerableTo(source) && super.hurt(source, amount);
        }
    }

    // ==============================
    //          State Logic
    // ==============================

    /**
     * Called every tick. Handles transition timing.
     */
    @Override
    public void tick() {
        if (this.isAlive() && !this.level().isClientSide()) {
            if (this.isInflating()) {
                if (this.getInflateTime() > 0) {
                    this.setInflateTime(this.getInflateTime() - 1);
                }
            }

            if (this.isVehicle() && this.getControllingPassenger() instanceof Player controllingPlayer) {
                if (this.getStage() < 3) {
                    if (this.isLeftClicking() && this.kickTime == 0) {
                        this.setAttacking(true);
                    }

                    if (this.getAttacking()) {
                        ++this.kickTime;

                        if (this.kickTime == ATTACK_LENGTH - ATTACK_DELAY) {
                            float yaw = this.getYRot();
                            double rad = Math.toRadians(yaw);

                            double xOff = -Math.sin(rad);
                            double zOff = Math.cos(rad);

                            AABB kickHitbox = this.getBoundingBox().setMaxY(this.getY() + 2).move(xOff, 0, zOff);

                            List<LivingEntity> targets = this.level().getEntitiesOfClass(LivingEntity.class, kickHitbox,
                                    target -> {
                                        if (target instanceof TamableAnimal pet && this.getOwner() != null && this.wantsToAttack(pet, this.getOwner())) {
                                            return false;
                                        }
                                        return target.isAlive() && target != this && target != controllingPlayer;
                                    });

                            for (LivingEntity target : targets) {
                                target.hurt(damageSources().mobAttack(this), (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE));
                            }
                        }
                    }

                    if (this.kickTime >= ATTACK_LENGTH) {
                        ;
                        this.setAttacking(false);
                    }

                    if (this.kickTime >= ATTACK_LENGTH && !this.isLeftClicking()) {
                        this.kickTime = 0;
                    }
                }

                if (this.getStage() > 0) {
                    if (this.isRightClicking()) {
                        this.setChargeTicks(Math.min(this.getChargeTicks() + 1, 10));
                        this.setCharging(this.getChargeTicks() > 0);
                    } else if (this.getChargeTicks() > 0) {
                        this.setChargeTicks(Math.min(this.getChargeTicks() + 1, 10));

                        if (this.getChargeTicks() == ATTACK_LENGTH) {
                            this.setChargeTicks(0);
                        }
                    }

                    if (this.getChargeTicks() == ATTACK_DELAY) {
                        double offset = 2.0D;
                        Vec3 look = this.getControllingPassenger().getViewVector(1.0F).normalize();
                        if (!this.isSilent()) {
                            this.level().levelEvent(null, 1016, this.blockPosition(), 0);
                        }

                        LargeFireball largefireball = new LargeFireball(this.level(), this, look.x, look.y, look.z, this.getExplosionPower());
                        largefireball.setPos(this.getX() + look.x * offset, this.getEyeY() + look.y * offset, largefireball.getZ() + look.z * offset);
                        this.level().addFreshEntity(largefireball);

                        this.setFuelLevel(this.getFuelLevel() - 10);
                        if (this.getFuelLevel() <= (this.getStage() - 1) * 150) {
                            this.setStage(this.getStage() - 1);
                        }
                    }
                }
            }

            if (this.onVent() && !this.isInflating()) {
                if (!this.level().getBlockState(this.blockPosition().below()).is(ModBlocks.NETHER_VENT.get())) {
                    this.setOnVent(false);
                    this.setInSittingPose(false);
                } else if (this.getStage() < 3) {
                    this.setStage(this.getStage() + 1);

                    this.playSound(INFLATION_SOUNDS[this.getStage() + 2]);

                    this.setInflateTime(this.getStage() < 3 ? 45 : 53);
                } else {
                    this.setOnVent(false);
                    this.setInSittingPose(false);
                }
            }
        }

        super.tick();
    }

    /**
     * Controls all animation logic
     */
    @Override
    protected void setupAnimationStates() {
        int stage = this.getStage();
        boolean inflating = this.isInflating();
        boolean sitting = this.isInSittingPose();

        String animation;

        if (inflating) {
            animation = (this.onVent() ? "vent_" : sitting ? "sitting_" : "") + "inflate" + stage;
        } else {
            if (sitting) {
                animation = "sitting" + stage;
            } else {
                animation = "idle_stand" + stage;
            }
        }

        AnimationState animState = this.getAnimState(animation);
        AnimationState blinkState = this.getAnimState("blink");
        AnimationState standState = this.getAnimState("stand" + stage);
        AnimationState rideState = this.getAnimState("ride" + stage);

        if (!animState.isStarted()) {
            this.stopAllAnimations();
            animState.start(this.tickCount);
        }

        if (!standState.isStarted() && !(sitting || inflating || this.isVehicle())) {
            for (int i = 0; i <= 3; i++) {
                this.getAnimState("stand" + i).stop();
            }

            standState.start(this.tickCount);
        } else if (sitting || inflating || this.isVehicle()) {
            for (int i = 0; i <= 3; i++) {
                this.getAnimState("stand" + i).stop();
            }
        }

        if (!rideState.isStarted() && !(sitting || inflating || !this.isVehicle())) {
            for (int i = 0; i <= 3; i++) {
                this.getAnimState("ride" + i).stop();
            }

            rideState.start(this.tickCount);
        } else if (sitting || inflating || !this.isVehicle()) {
            for (int i = 0; i <= 3; i++) {
                this.getAnimState("ride" + i).stop();
            }
        }

        if (!blinkState.isStarted() && stage >= 3) {
            this.getAnimState("blink").stop();

            if (!this.isInflating())
                blinkState.start(this.tickCount);
        }

        this.handleAttackAnimation();
    }

    /**
     * Attack animation logic.
     */
    @Override
    protected String getAttackAnimationNames() {
        return "attack_melee";
    }

    /**
     * Helper to stop all animations except walk, float, blink, and attack animations.
     */
    private void stopAllAnimations() {
        for (Map.Entry<String, AnimationState> anim : this.animStates.entrySet()) {
            String name = anim.getKey();
            AnimationState state = anim.getValue();

            if (state.isStarted()
                    && !(name.startsWith("walk"))
                    && !(name.contains("attack"))
                    && !(name.startsWith("stand"))
            ) {
                state.stop();
            }
        }
    }

    public void setFuelLevel(int fuelLevel) {
        this.entityData.set(DATA_FUEL_LEVEL, fuelLevel);
    }

    public int getFuelLevel() {
        return this.entityData.get(DATA_FUEL_LEVEL);
    }

    public boolean isCharging() {
        return this.entityData.get(DATA_IS_CHARGING);
    }

    public void setCharging(boolean charging) {
        this.entityData.set(DATA_IS_CHARGING, charging);
    }

    public int getChargeTicks() {
        return this.entityData.get(DATA_CHARGE_TICKS);
    }

    public void setChargeTicks(int ticks) {
        this.entityData.set(DATA_CHARGE_TICKS, ticks);
    }

    public int getExplosionPower() {
        return this.explosionPower;
    }

    public void setClientHipYOffset(float yOffset) {
        this.clientHipYOffset = yOffset;
    }

    public float getClientHipYOffset() {
        return this.clientHipYOffset;
    }

    public void setOnVent(boolean onVent) {
        entityData.set(DATA_ON_VENT, onVent);
    }

    public boolean onVent() {
        return entityData.get(DATA_ON_VENT);
    }

    /**
     * Adjusts stats when tamed.
     */
    public void setTame(boolean tamed) {
        super.setTame(tamed);
        if (tamed) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(20.0F);
            this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(2.0F);
            this.setHealth(30.0F);
        } else {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(10.0F);
            this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(1.0F);
        }
    }

    /**
     * Defines the food for the entity to follow and use to heal.
     */
    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(ModItems.SOUL_CHOCOLATE.get());
    }

    /**
     * Defines the item for the entity to be tamed by.
     */
    @Override
    protected boolean isTameItem(ItemStack itemStack) {
        return isFood(itemStack);
    }

    /**
     * Defines the item for the entity to be inflated by.
     */
    @Override
    public boolean isInflateItem(ItemStack itemStack) {
        return itemStack.is(ModItems.BELLOWS.get());
    }

    /**
     * Handles player interaction.
     */
    public @NotNull InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (this.isInflating() || this.isVehicle()) {
            return InteractionResult.PASS;
        }

        if (this.isInflateItem(stack) && this.getStage() < 3 && !this.isFlying()) {
            if (this.level().isClientSide()) {
                return InteractionResult.CONSUME;
            }
            this.setStage(this.getStage() + 1);
            this.setFuelLevel(this.getStage() * 150);
            this.playSound(INFLATION_SOUNDS[getStage() - 1]);
            this.setInflateTime(this.getStage() < 3 ? 45 : 53);

            return InteractionResult.SUCCESS;
        }

        return super.mobInteract(player, hand);
    }

    @Override
    public boolean canFly() {
        return this.getStage() == 3;
    }

    /**
     * Adjusts leash placement.
     */
    public @NotNull Vec3 getLeashOffset() {
        return !this.isInSittingPose() ? new Vec3(0.0D, this.getEyeHeight() - 0.24, 0) :
                new Vec3(0.0D, this.getEyeHeight() - 0.7, 0);
    }

    @Override
    protected float getStandingEyeHeight(@NotNull Pose pose, @NotNull EntityDimensions dimensions) {
        float eyeHeight;

        if (pose.equals(Pose.SITTING)) {
            eyeHeight = dimensions.height * (this.getStage() < 3 ? 0.75F : 0.5F);
        } else {
            eyeHeight = dimensions.height * (this.getStage() < 3 ? 0.85F : 0.75F);
        }

        return eyeHeight;
    }

    /**
     * Adjusts rider position.
     */
    protected void positionRider(@NotNull Entity passenger, Entity.@NotNull MoveFunction callback) {
        super.positionRider(passenger, callback);
        double horizontalOffset, verticalOffset;
        double yRot = Math.toRadians((this.yBodyRot + 90) % 360);

        switch (this.getStage()) {
            case 1 -> {
                verticalOffset = 0.8;
                horizontalOffset = 0.7;
            }
            case 2 -> {
                verticalOffset = 0.7;
                horizontalOffset = 0.7;
            }
            case 3 -> {
                verticalOffset = 0.9;
                horizontalOffset = -0.5;
            }
            default -> {
                verticalOffset = 1.5;
                horizontalOffset = 0.6;
            }
        }

        double posX = this.getX() + horizontalOffset * Math.cos(yRot);
        double posZ = this.getZ() + horizontalOffset * Math.sin(yRot);

        verticalOffset += this.getClientHipYOffset();

        callback.accept(passenger, posX, this.getY() + this.getPassengersRidingOffset() + passenger.getMyRidingOffset() - verticalOffset, posZ);

        if (passenger instanceof LivingEntity) {
            ((LivingEntity) passenger).yBodyRot = this.yBodyRot;
        }
    }

    /**
     * Returns whether the entity takes damage to fire.
     */
    @Override
    public boolean fireImmune() {
        return true;
    }

    public int getMaxSpawnClusterSize() {
        return 1;
    }

    /**
     * Allows Entity to Spawn Anywhere
     */
    @Override
    public float getWalkTargetValue(@NotNull BlockPos pos, @NotNull LevelReader level) {
        return 0.5F;
    }

    // ==============================
    //   Synced Data Registration
    // ==============================

    static {
        DATA_FUEL_LEVEL = SynchedEntityData.defineId(GhastGirlEntity.class, EntityDataSerializers.INT);
        DATA_IS_CHARGING = SynchedEntityData.defineId(GhastGirlEntity.class, EntityDataSerializers.BOOLEAN);
        DATA_CHARGE_TICKS = SynchedEntityData.defineId(GhastGirlEntity.class, EntityDataSerializers.INT);
        DATA_ON_VENT = SynchedEntityData.defineId(GhastGirlEntity.class, EntityDataSerializers.BOOLEAN);
    }

    // Goals

    static class GhastGirlSitWhenOrderedToGoal extends SitWhenOrderedToGoal {
        private final GhastGirlEntity ghastGirl;

        public GhastGirlSitWhenOrderedToGoal(GhastGirlEntity ghastGirl) {
            super(ghastGirl);
            this.ghastGirl = ghastGirl;
        }

        public boolean canContinueToUse() {
            return this.ghastGirl.isOrderedToSit() || (this.ghastGirl.onVent() && (this.ghastGirl.getStage() < 3 || this.ghastGirl.isInflating()));
        }

        public boolean canUse() {
            if (this.ghastGirl.isInWaterOrBubble()) {
                return false;
            } else if (!this.ghastGirl.onGround()) {
                return false;
            } else {
                LivingEntity owner = this.ghastGirl.getOwner();
                if (owner == null) {
                    return this.ghastGirl.onVent() && (this.ghastGirl.getStage() < 3 || this.ghastGirl.isInflating());
                } else {
                    return (!(this.ghastGirl.distanceToSqr(owner) < 144.0D) || owner.getLastHurtByMob() == null)
                            && (this.ghastGirl.isOrderedToSit()
                            || (this.ghastGirl.onVent() && (this.ghastGirl.getStage() < 3 || this.ghastGirl.isInflating())));
                }
            }
        }
    }

    public static class GhastGirlSitOnVentGoal extends MoveToBlockGoal {
        private final GhastGirlEntity ghastGirl;
        public static final int DEFAULT_INTERVAL = 120;
        protected int interval;
        protected boolean forceTrigger;

        public GhastGirlSitOnVentGoal(GhastGirlEntity ghastGirl, double speedModifier, int searchRange) {
            this(ghastGirl, DEFAULT_INTERVAL, speedModifier, searchRange);
        }

        public GhastGirlSitOnVentGoal(GhastGirlEntity ghastGirl, int interval, double speedModifier, int searchRange) {
            super(ghastGirl, speedModifier, searchRange, 6);
            this.ghastGirl = ghastGirl;
            this.interval = interval;
            this.verticalSearchStart = 0;
            this.setFlags(EnumSet.of(Flag.JUMP, Flag.MOVE));
        }

        public void trigger() {
            this.forceTrigger = true;
        }

        @Override
        public boolean canUse() {
            BlockPos beneath = this.ghastGirl.blockPosition().below();
            if (this.ghastGirl.getStage() < 3 &&
                    this.ghastGirl.level().getBlockState(beneath).is(ModBlocks.NETHER_VENT.get())) {
                trigger();
            }

            if (!this.forceTrigger) {
                if (this.ghastGirl.getRandom().nextInt(this.interval) != 0) {
                    return false;
                }
            }

            return !this.ghastGirl.isOrderedToSit() && this.ghastGirl.getStage() < 3 && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return super.canContinueToUse() || (this.ghastGirl.isInflating() && this.ghastGirl.isInSittingPose() && this.ghastGirl.getStage() < 3);
        }

        @Override
        protected int nextStartTick(@NotNull PathfinderMob pCreature) {
            return 0;
        }

        @Override
        public void start() {
            this.forceTrigger = false;
        }

        @Override
        public void stop() {
            super.stop();
        }

        @Override
        public void tick() {
            super.tick();

            if (this.isReachedTarget()) {
                this.ghastGirl.setOnVent(true);
                this.ghastGirl.setInSittingPose(true);
            } else {
                if (this.blockPos.closerToCenterThan(this.ghastGirl.position(), 3)) {
                    this.ghastGirl.getNavigation().stop();
                    this.ghastGirl.getMoveControl().setWantedPosition((double) ((float) blockPos.getX()) + 0.5D, blockPos.getY(), (double) ((float) blockPos.getZ()) + 0.5D, this.speedModifier);
                }
            }
        }

        @Override
        public double acceptedDistance() {
            return 0.5D;
        }

        @Override
        protected boolean isReachedTarget() {
            BlockPos target = this.blockPos;
            double centerDistX = Math.abs(this.ghastGirl.getX() - (target.getX() + 0.5));
            double centerDistZ = Math.abs(this.ghastGirl.getZ() - (target.getZ() + 0.5));

            return centerDistX <= acceptedDistance() && centerDistZ <= acceptedDistance()
                    && Math.abs(this.ghastGirl.getY() - target.above().getY()) <= acceptedDistance();
        }

        @Override
        protected boolean isValidTarget(LevelReader level, @NotNull BlockPos pos) {
            if (!level.getBlockState(pos).is(ModBlocks.NETHER_VENT.get()) || !level.isEmptyBlock(pos.above()))
                return false;

            Vec3 bbPos = new Vec3(
                    pos.getX() + 0.5,
                    pos.getY() + 1.0 + this.ghastGirl.getBbHeight() / 2.0,
                    pos.getZ() + 0.5
            );

            AABB bb = this.ghastGirl.getDimensions(this.ghastGirl.getPose()).makeBoundingBox(bbPos);

            return this.ghastGirl.level().noCollision(bb);
        }
    }

    static class GhastGirlAttackGoal extends AttackGoal {
        private final double maxRange;

        public GhastGirlAttackGoal(GhastGirlEntity ghastGirl, double speedModifier, int animationLength, int animationDelay, boolean followingTargetEvenIfNotSeen) {
            super(ghastGirl, speedModifier, animationLength, animationDelay, followingTargetEvenIfNotSeen);
            this.maxRange = 8;
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.entity.getTarget();
            if (target == null) return false;
            return (this.entity.getStage() < 3 && this.entity.distanceToSqr(target) < Mth.square(this.maxRange)) && super.canUse();
        }
    }

    static class GhastGirlRangedAttackGoal extends Goal {
        private final GhastGirlEntity ghastGirl;
        private final double attackRadiusSqr;
        private final double speed;
        public int chargeTime;

        private int seeTime;
        private boolean strafingClockwise;
        private boolean strafingBackwards;
        private int strafingTime = -1;

        public GhastGirlRangedAttackGoal(GhastGirlEntity ghastGirl, double speed) {
            this(ghastGirl, 8, speed);
        }

        public GhastGirlRangedAttackGoal(GhastGirlEntity ghastGirl, double attackRadius, double speed) {
            this.ghastGirl = ghastGirl;
            this.attackRadiusSqr = attackRadius * attackRadius;
            this.speed = speed;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.ghastGirl.getTarget();
            if (target == null) return false;
            else if (this.ghastGirl.isVehicle()) return false;
            else if (this.unableToMove()) return false;
            else if (this.ghastGirl.getStage() == 0) return false;
            else
                return this.ghastGirl.getStage() == 3 || !(this.ghastGirl.distanceToSqr(target) < this.attackRadiusSqr);
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = this.ghastGirl.getTarget();
            if (target == null) return false;
            else if (this.ghastGirl.isVehicle()) return false;
            else if (this.unableToMove()) return false;
            else return this.ghastGirl.getStage() != 0;
        }

        private boolean unableToMove() {
            return this.ghastGirl.isOrderedToSit() || this.ghastGirl.isPassenger();
        }

        @Override
        public void start() {
            this.chargeTime = 0;
        }

        public void stop() {
            this.seeTime = 0;
            this.ghastGirl.setCharging(false);
        }

        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity target = this.ghastGirl.getTarget();
            if (target == null) return;

            // Always face target
            this.ghastGirl.getLookControl().setLookAt(target, 10, this.ghastGirl.getMaxHeadXRot());

            boolean canSee = this.ghastGirl.getSensing().hasLineOfSight(target);
            boolean hasSeen = this.seeTime > 0;
            double distanceToSqr = this.ghastGirl.distanceToSqr(target);

            if (canSee != hasSeen) {
                this.seeTime = 0;
            }

            if (canSee) {
                ++this.seeTime;
            } else {
                --this.seeTime;
            }

            if (!(distanceToSqr > this.attackRadiusSqr) && this.seeTime >= 20) {
                this.ghastGirl.getNavigation().stop();
                ++this.strafingTime;
            } else if (distanceToSqr > this.attackRadiusSqr) {
                this.ghastGirl.getNavigation().moveTo(target, this.speed);
                this.strafingTime = -1;
            } else {
                this.ghastGirl.getMoveControl().strafe(-0.5F, 0.0F);
            }

            if (this.strafingTime >= 20) {
                if ((double) this.ghastGirl.getRandom().nextFloat() < 0.3D) {
                    this.strafingClockwise = !this.strafingClockwise;
                }

                if ((double) this.ghastGirl.getRandom().nextFloat() < 0.3D) {
                    this.strafingBackwards = !this.strafingBackwards;
                }

                this.strafingTime = 0;
            }

            if (this.strafingTime > -1) {
                if (distanceToSqr > this.attackRadiusSqr * 0.75F) {
                    this.strafingBackwards = false;
                } else if (distanceToSqr < this.attackRadiusSqr * 0.25F) {
                    this.strafingBackwards = true;
                }

                this.ghastGirl.getMoveControl().strafe(this.strafingBackwards ? -0.5F : 0.5F, this.strafingClockwise ? 0.5F : -0.5F);
                Entity entity = this.ghastGirl.getControlledVehicle();
                if (entity instanceof Mob vehicle) {
                    vehicle.lookAt(target, 30.0F, 30.0F);
                }

                this.ghastGirl.lookAt(target, 30.0F, 30.0F);
            } else {
                this.ghastGirl.getLookControl().setLookAt(target, 30.0F, 30.0F);
            }

            if (target.distanceToSqr(this.ghastGirl) < 4096.0D && this.ghastGirl.hasLineOfSight(target)) {
                Level level = this.ghastGirl.level();
                ++this.chargeTime;
                if (this.chargeTime == 10 && !this.ghastGirl.isSilent()) {
                    level.levelEvent(null, 1015, this.ghastGirl.blockPosition(), 0);
                }

                if (this.chargeTime == 20) {
                    double offset = 2.0D;
                    Vec3 look = this.ghastGirl.getViewVector(1.0F);
                    double dx = target.getX() - (this.ghastGirl.getX() + look.x * offset);
                    double dy = target.getY(0.5D) - (this.ghastGirl.getEyeY() + look.y * offset);
                    double dz = target.getZ() - (this.ghastGirl.getZ() + look.z * offset);
                    if (!this.ghastGirl.isSilent()) {
                        level.levelEvent(null, 1016, this.ghastGirl.blockPosition(), 0);
                    }

                    LargeFireball largefireball = new LargeFireball(level, this.ghastGirl, dx, dy, dz, this.ghastGirl.getExplosionPower());
                    largefireball.setPos(this.ghastGirl.getX() + look.x * offset, this.ghastGirl.getEyeY() + look.y * offset, largefireball.getZ() + look.z * offset);
                    level.addFreshEntity(largefireball);

                    this.ghastGirl.setFuelLevel(ghastGirl.getFuelLevel() - 10);
                    if (this.ghastGirl.getFuelLevel() <= (this.ghastGirl.getStage() - 1) * 150) {
                        this.ghastGirl.setStage(this.ghastGirl.getStage() - 1);
                    }

                    this.chargeTime = -40;
                }
            } else if (this.chargeTime > 0) {
                --this.chargeTime;
            }

            this.ghastGirl.setChargeTicks(getNormalisedTicks());

            this.ghastGirl.setCharging(this.chargeTime > 10);
        }

        private int getNormalisedTicks() {
            int halfLength = this.ghastGirl.getAttackLength() / 2;
            int start = 20 - halfLength;
            int shoot = 20;
            int cooldownStart = -40;
            int cooldownEnd = -40 + halfLength;

            int norm;
            if (this.chargeTime >= start && this.chargeTime <= shoot) {
                norm = this.chargeTime - start;
            } else if (this.chargeTime >= cooldownStart && this.chargeTime <= cooldownEnd) {
                norm = this.chargeTime - cooldownEnd + this.ghastGirl.getAttackLength();
            } else {
                norm = 0;
            }
            return norm;
        }
    }
}
