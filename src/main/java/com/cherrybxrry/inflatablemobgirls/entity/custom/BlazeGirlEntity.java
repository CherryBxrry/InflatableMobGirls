package com.cherrybxrry.inflatablemobgirls.entity.custom;

import com.cherrybxrry.inflatablemobgirls.entity.ModEntityDataSerializers;
import com.cherrybxrry.inflatablemobgirls.entity.ai.*;
import com.cherrybxrry.inflatablemobgirls.entity.variant.BlazeGirlVariant;
import com.cherrybxrry.inflatablemobgirls.item.ModItems;
import com.cherrybxrry.inflatablemobgirls.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.Map;

public class BlazeGirlEntity extends IMGFlyingEntity {
    // Synced entity data
    private static final EntityDataAccessor<BlazeGirlVariant> DATA_VARIANT_ID;
    private static final EntityDataAccessor<Integer> DATA_FUEL_LEVEL;
    private static final EntityDataAccessor<Byte> DATA_CHARGED;

    // Hitbox scales
    public static final float SIT_HEIGHT = 1.6F;
    public static final float DEFAULT_HEIGHT = 2.4F;
    public static final float WIDTH = 0.7F;

    // Attack animation lengths (ticks)
    public static final int ATTACK_LENGTH = 10;
    public static final int ATTACK_DELAY = 5;

    // AI and movement variables
    private float allowedHeightOffset = 0.5F;
    private int nextHeightOffsetChangeTick;

    // Constructor
    public BlazeGirlEntity(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level, DEFAULT_HEIGHT, SIT_HEIGHT, WIDTH, ATTACK_LENGTH, false);

        this.setMaxUpStep(1.0F);

        this.setPathfindingMalus(BlockPathTypes.WATER, -1.0F);
        this.setPathfindingMalus(BlockPathTypes.LAVA, 8.0F);
        this.setPathfindingMalus(BlockPathTypes.DANGER_FIRE, 0.0F);
        this.setPathfindingMalus(BlockPathTypes.DAMAGE_FIRE, 0.0F);
        this.xpReward = 10;
    }

    /**
     * Defines the entity's base attributes.
     */
    public static AttributeSupplier.Builder createAttributes() {
        return TamableAnimal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25F)
                .add(Attributes.FLYING_SPEED, 0.1F)
                .add(Attributes.ATTACK_KNOCKBACK, 0.5f)
                .add(Attributes.ATTACK_SPEED, 1.0F)
                .add(Attributes.ATTACK_DAMAGE, 6.0F);
    }

    /**
     * Registers entity AI goals.
     */
    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(0, new IMGPanicGoal(1.0D));
        this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(1, new LandWhenOrderedToGoal(this));
        this.goalSelector.addGoal(1, new IMGTransitioningGoal(this));
        this.goalSelector.addGoal(2, new AttackGoal(this, 1.2D, ATTACK_LENGTH, ATTACK_DELAY, true));
        this.goalSelector.addGoal(2, new BlazeGirlRangedAttackGoal(this));
        this.goalSelector.addGoal(3, new HybridFollowOwnerGoal(this, 1.0, 8.0F, 5.0F));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.2D, Ingredient.of(ModItems.SOUL_CHOCOLATE.get()), false));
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
        this.entityData.define(DATA_VARIANT_ID, BlazeGirlVariant.DEFAULT);
        this.entityData.define(DATA_FUEL_LEVEL, 0);
        this.entityData.define(DATA_CHARGED, (byte) 0);
    }

    /**
     * Saves custom NBT data.
     */
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("variant", getVariant().name());
        tag.putInt("fuelLevel", this.getFuelLevel());
    }

    /**
     * Loads custom NBT data.
     */
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        BlazeGirlVariant variant;
        if (tag.contains("variant")) {
            variant = BlazeGirlVariant.valueOf(tag.getString("variant"));
        } else {
            variant = BlazeGirlVariant.DEFAULT;
        }
        this.setVariant(variant);

        this.setFuelLevel(tag.getInt("fuelLevel"));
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
        return SoundEvents.BLAZE_HURT;
    }

    /**
     * Sound when killed.
     */
    protected SoundEvent getDeathSound() {
        return SoundEvents.BLAZE_DEATH;
    }

    /**
     * Ambient sounds.
     */
    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return switch (this.getStage()) {
            case 1 -> ModSounds.CREEPER_GIRL_BELLY_AMBIENCE1.get();
            case 2 -> ModSounds.CREEPER_GIRL_BELLY_AMBIENCE2.get();
            default -> null;
        };
    }

    // ==============================
    //  Fuel and Charged State Logic
    // ==============================

    public void setFuelLevel(int fuelLevel) {
        this.entityData.set(DATA_FUEL_LEVEL, fuelLevel);
    }

    public int getFuelLevel() {
        return this.entityData.get(DATA_FUEL_LEVEL);
    }

    public boolean isOnFire() {
        return this.isCharged();
    }

    private boolean isCharged() {
        return (this.entityData.get(DATA_CHARGED) & 1) != 0;
    }

    void setCharged(boolean charged) {
        byte state = this.entityData.get(DATA_CHARGED);
        if (charged) {
            state |= 1;
        } else {
            state &= -2;
        }

        this.entityData.set(DATA_CHARGED, state);
    }

    // ==============================
    //         AI Step Logic
    // ==============================

    public void aiStep() {
        if (!(this.onGround() || this.nearGround()) && this.getDeltaMovement().y < (double) 0.0F) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(1.0F, 0.6, 1.0F));
        }

        if (this.level().isClientSide()) {
            if (this.random.nextInt(24) == 0 && !this.isSilent()) {
                this.level().playLocalSound(this.getX() + (double) 0.5F, this.getY() + (double) 0.5F, this.getZ() + (double) 0.5F, SoundEvents.BLAZE_BURN, this.getSoundSource(), 1.0F + this.random.nextFloat(), this.random.nextFloat() * 0.7F + 0.3F, false);
            }

            for (int i = 0; i < 2; ++i) {
                this.level().addParticle(ParticleTypes.SMOKE, this.getRandomX(0.7F), this.getRandomY(), this.getRandomZ(0.7F), 0.0F, 0.0F, 0.0F);
            }
        }

        super.aiStep();
    }

    /**
     * Server-side AI logic (especially for floating behavior).
     */
    protected void customServerAiStep() {
        --this.nextHeightOffsetChangeTick;
        if (this.nextHeightOffsetChangeTick <= 0) {
            this.nextHeightOffsetChangeTick = 100;
            this.allowedHeightOffset = (float) this.random.triangle(0.5F, 6.891);
        }

        LivingEntity target = this.getTarget();
        if (target != null && target.getEyeY() > this.getEyeY() + (double) this.allowedHeightOffset && this.canAttack(target)) {
            Vec3 movement = this.getDeltaMovement();
            this.setDeltaMovement(this.getDeltaMovement().add(0.0F, ((double) 0.3F - movement.y) * (double) 0.3F, 0.0F));
            this.hasImpulse = true;
        }

        super.customServerAiStep();
    }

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
        boolean flying = this.isFlying();

        String animation;
        if (inflating) {
            animation = (sitting ? "sitting_inflate" : "inflate") + stage;
        } else {
            if (sitting) {
                animation = "sitting" + stage;
            } else if (flying) {
                animation = "idle_float" + stage;
            } else {
                animation = "idle_stand" + stage;
            }
        }

        AnimationState animState = this.getAnimState(animation);
        AnimationState blinkState = this.getAnimState("blink" + stage);
        AnimationState standState = this.getAnimState("stand" + stage);
        AnimationState floatState = this.getAnimState("float");

        if (!animState.isStarted()) {
            this.stopAllAnimations();
            animState.start(this.tickCount);
        }

        if (!standState.isStarted() && !(sitting || inflating || flying)) {
            for (int i = 0; i <= 3; i++) {
                this.getAnimState("stand" + i).stop();
            }

            standState.start(this.tickCount);
        } else if (sitting || inflating || flying) {
            for (int i = 0; i <= 3; i++) {
                this.getAnimState("stand" + i).stop();
            }
        }

        if (!floatState.isStarted() && flying) {
            floatState.start(this.tickCount);
        } else if (floatState.isStarted() && !flying) {
            floatState.stop();
        }

        if (!blinkState.isStarted()) {
            for (int i = 0; i < 3; i++) {
                this.getAnimState("blink" + i).stop();
            }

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
        return this.isFlying() ? "float_attack" : "melee_attack";
    }

    /**
     * Helper to stop all animations except walk, float, blink, and attack animations.
     */
    private void stopAllAnimations() {
        for (Map.Entry<String, AnimationState> anim : this.animStates.entrySet()) {
            String name = anim.getKey();
            AnimationState state = anim.getValue();

            if (state.isStarted() && !(name.startsWith("walk"))
                    && !(name.contains("attack"))
                    && !(name.equals("float"))
                    && !(name.startsWith("stand"))
                    && !(name.startsWith("blink")))
            {
                state.stop();
            }
        }
    }

    /**
     * Adjusts stats when tamed.
     */
    public void setTame(boolean tamed) {
        super.setTame(tamed);
        if (tamed) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(30.0F);
            this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(8.0F);
            this.setHealth(30.0F);
        } else {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(20.0F);
            this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(6.0F);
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
        return itemStack.is(Items.LAVA_BUCKET);
    }

    /**
     * Handles player interaction.
     */
    public @NotNull InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);

        if (this.isInflating()) {
            return InteractionResult.PASS;
        }

        if (this.isInflateItem(itemStack) && this.getStage() < 2 && !this.isFlying()) {
            if (this.level().isClientSide()) {
                return InteractionResult.CONSUME;
            }
            if (!player.getAbilities().instabuild) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(itemStack, player, new ItemStack(Items.BUCKET)));
            }
            this.playSound(SoundEvents.BUCKET_EMPTY);
            this.setStage(this.getStage() + 1);
            this.setFuelLevel(this.getStage() * 150);
            this.setInflateTime(20);

            return InteractionResult.SUCCESS;
        }

        return super.mobInteract(player, hand);
    }

    /**
     * Adjusts leash placement.
     */
    public @NotNull Vec3 getLeashOffset() {
        return new Vec3(0.0D, this.getEyeHeight() - 0.24, 0);
    }

    /**
     * Returns whether the entity takes damage in water.
     */
    public boolean isSensitiveToWater() {
        return true;
    }

    /**
     * Returns whether the entity takes damage to fire.
     */
    @Override
    public boolean fireImmune() {
        return true;
    }

    /**
     * Called when the entity is spawned naturally.
     * Assigns variant based on biome.
     */
    @Override
    public @NotNull SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty, @NotNull MobSpawnType reason, @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        ResourceKey<Biome> biome = level.getBiome(this.blockPosition()).unwrapKey().orElse(null);
        if (biome != null) {
            if (biome.equals(Biomes.SOUL_SAND_VALLEY)) {
                this.setVariant(BlazeGirlVariant.SOUL_FIRE);
            } else {
                this.setVariant(BlazeGirlVariant.DEFAULT);
            }
        }
        return super.finalizeSpawn(level, difficulty, reason, data, tag);
    }

    /**
     * Allows Entity to Spawn Anywhere
     */
    @Override
    public float getWalkTargetValue(@NotNull BlockPos pos, @NotNull LevelReader level) {
        return 0.5F;
    }

    // ==============================
    //       Variant Handling
    // ==============================

    public void setVariant(BlazeGirlVariant variant) {
        this.entityData.set(DATA_VARIANT_ID, variant);
    }

    public BlazeGirlVariant getVariant() {
        return this.entityData.get(DATA_VARIANT_ID);
    }

    // ==============================
    //   Synced Data Registration
    // ==============================

    static {
        DATA_VARIANT_ID = SynchedEntityData.defineId(BlazeGirlEntity.class, ModEntityDataSerializers.BLAZE_GIRL_VARIANT);
        DATA_FUEL_LEVEL = SynchedEntityData.defineId(BlazeGirlEntity.class, EntityDataSerializers.INT);
        DATA_CHARGED = SynchedEntityData.defineId(BlazeGirlEntity.class, EntityDataSerializers.BYTE);
    }

    /**
     * Custom ranged attack behaviour for BlazeGirl.
     */
    static class BlazeGirlRangedAttackGoal extends Goal {
        private final BlazeGirlEntity blazeGirl;
        private int attackStep;
        private int attackTime;
        private int lastSeen;

        public BlazeGirlRangedAttackGoal(BlazeGirlEntity blazeGirl) {
            this.blazeGirl = blazeGirl;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        public boolean canUse() {
            LivingEntity target = this.blazeGirl.getTarget();
            return target != null && target.isAlive() && this.blazeGirl.canAttack(target) && this.blazeGirl.getFuelLevel() > 0;
        }

        public void start() {
            this.attackStep = 0;
        }

        public void stop() {
            this.blazeGirl.setCharged(false);
            this.lastSeen = 0;
        }

        public boolean requiresUpdateEveryTick() {
            return true;
        }

        public void tick() {
            --this.attackTime;
            LivingEntity target = this.blazeGirl.getTarget();
            if (target != null) {
                boolean hasLineOfSight = this.blazeGirl.getSensing().hasLineOfSight(target);
                if (hasLineOfSight) {
                    this.lastSeen = 0;
                } else {
                    ++this.lastSeen;
                }

                double distSqr = this.blazeGirl.distanceToSqr(target);
                if (distSqr < (double) 4.0F) {
                    if (!hasLineOfSight) {
                        return;
                    }

                    if (this.attackTime <= 0) {
                        this.attackTime = 20;
                        this.blazeGirl.doHurtTarget(target);
                    }

                    this.blazeGirl.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), 1.0F);
                } else if (distSqr < this.getFollowDistance() * this.getFollowDistance() && hasLineOfSight) {
                    double dX = target.getX() - this.blazeGirl.getX();
                    double dY = target.getY(0.5F) - this.blazeGirl.getY(0.5F);
                    double dZ = target.getZ() - this.blazeGirl.getZ();
                    if (this.attackTime <= 0) {
                        ++this.attackStep;
                        if (this.attackStep == 1) {
                            this.attackTime = 60;
                            this.blazeGirl.setCharged(true);
                        } else if (this.attackStep <= 4) {
                            this.attackTime = 6;
                        } else {
                            this.attackTime = 100;
                            this.attackStep = 0;
                            this.blazeGirl.setCharged(false);
                        }

                        if (this.attackStep > 1) {
                            double offset = Math.sqrt(Math.sqrt(distSqr)) * (double) 0.5F;
                            if (!this.blazeGirl.isSilent()) {
                                this.blazeGirl.level().levelEvent(null, 1018, this.blazeGirl.blockPosition(), 0);
                            }

                            for (int i = 0; i < 1; ++i) {
                                SmallFireball fireball = new SmallFireball(this.blazeGirl.level(), this.blazeGirl, this.blazeGirl.getRandom().triangle(dX, 2.297 * offset), dY, this.blazeGirl.getRandom().triangle(dZ, 2.297 * offset));
                                fireball.setPos(fireball.getX(), this.blazeGirl.getY(0.5F) + (double) 0.5F, fireball.getZ());
                                this.blazeGirl.level().addFreshEntity(fireball);

                                this.blazeGirl.setFuelLevel(blazeGirl.getFuelLevel() - 10);
                                if (this.blazeGirl.getFuelLevel() <= (this.blazeGirl.getStage() - 1) * 150) {
                                    this.blazeGirl.setStage(this.blazeGirl.getStage() - 1);
                                }
                            }
                        }
                    }

                    this.blazeGirl.getLookControl().setLookAt(target, 10.0F, 10.0F);
                } else if (this.lastSeen < 5) {
                    this.blazeGirl.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), 1.0F);
                }

                super.tick();
            }
        }

        private double getFollowDistance() {
            return this.blazeGirl.getAttributeValue(Attributes.FOLLOW_RANGE);
        }
    }
}
