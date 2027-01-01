package io.github.cherrybxrry.inflatablemobgirls.entity.blazegirl;

import io.github.cherrybxrry.inflatablemobgirls.entity.InflatableFlyingMobGirl;
import io.github.cherrybxrry.inflatablemobgirls.entity.ai.goal.MeleeAttackAnimatedGoal;
import io.github.cherrybxrry.inflatablemobgirls.entity.transition.StageTransitionCause;
import io.github.cherrybxrry.inflatablemobgirls.entity.transition.StageTransitionDirection;
import io.github.cherrybxrry.inflatablemobgirls.init.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.entity.variant.SpawnContext;
import net.minecraft.world.entity.variant.VariantUtils;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.UseRemainder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class BlazeGirl extends InflatableFlyingMobGirl {
    private static final EntityDataAccessor<Byte> DATA_CHARGED;
    private static final EntityDataAccessor<Boolean> DATA_FLOATING;
    private static final EntityDataAccessor<Integer> DATA_FUEL_LEVEL;
    private static final EntityDataAccessor<Holder<BlazeGirlVariant>> DATA_VARIANT_ID;

    private static final String TAG_FLOATING = "Floating";
    private static final String TAG_FUEL = "Fuel";
    private static final String TAG_PENDING_INFLATE_ITEM_CONSUMPTION = "PendingInflateItemConsumption";

    private static final boolean DEFAULT_FLOATING = false;
    private static final int DEFAULT_FUEL_LEVEL = 0;
    private static final int FUEL_PER_STAGE = 20;

    // ==============================
    // Constants and configuration
    // ==============================

    // Taming
    private static final float START_HEALTH = 20.0F;
    private static final float TAME_HEALTH = 40.0F;

    // Hitbox
    public static final float STAND_HEIGHT = 2.4F;
    public static final float SIT_HEIGHT = 1.65F;
    public static final float EYE_OFFSET = 0.36F;
    public static final float WIDTH = 0.6F;
    public static final float LEASH_OFFSET = 0.24F;

    // Attack animation lengths (ticks)
    public static final int ATTACK_LENGTH = 10;
    public static final int ATTACK_DELAY = 5;

    private static final byte MAX_STAGE = (byte) 2;

    private @Nullable LivingEntity hoverTarget;
    private double hoverTargetY = Double.NaN;
    private float hoverHeightOffset;

    private boolean pendingInflateItemConsumption;

    // Animations
    public final AnimationState idleFloat0Animation = new AnimationState();
    public final AnimationState idleFloat1Animation = new AnimationState();
    public final AnimationState idleFloat2Animation = new AnimationState();

    public final AnimationState idleStand0Animation = new AnimationState();
    public final AnimationState idleStand1Animation = new AnimationState();
    public final AnimationState idleStand2Animation = new AnimationState();

    public final AnimationState sit0Animation = new AnimationState();
    public final AnimationState sit1Animation = new AnimationState();
    public final AnimationState sit2Animation = new AnimationState();

    public final AnimationState inflate1Animation = new AnimationState();
    public final AnimationState inflate2Animation = new AnimationState();

    public final AnimationState sitInflate1Animation = new AnimationState();
    public final AnimationState sitInflate2Animation = new AnimationState();

    public final AnimationState meleeAttackAnimation = new AnimationState();
    public final AnimationState meleeAttackFloatingAnimation = new AnimationState();
    public final AnimationState rangedAttackAnimation = new AnimationState();

    public final AnimationState blink0Animation = new AnimationState();
    public final AnimationState blink1Animation = new AnimationState();
    public final AnimationState blink2Animation = new AnimationState();

    // Animation lists for easier management
    public final List<AnimationState> idleAnimations = List.of(
            this.idleStand0Animation,
            this.idleStand1Animation,
            this.idleStand2Animation,
            this.idleFloat0Animation,
            this.idleFloat1Animation,
            this.idleFloat2Animation
    );

    public final List<AnimationState> sittingAnimations = List.of(
            this.sit0Animation,
            this.sit1Animation,
            this.sit2Animation
    );

    public final List<AnimationState> inflateAnimations = List.of(
            this.inflate1Animation,
            this.inflate2Animation,
            this.sitInflate1Animation,
            this.sitInflate2Animation
    );

    public final List<AnimationState> blinkAnimations = List.of(
            this.blink0Animation,
            this.blink1Animation,
            this.blink2Animation
    );

    /**
     * Primary constructor.
     *
     * @param entityType entity type
     * @param level      world level
     */
    public BlazeGirl(EntityType<BlazeGirl> entityType, Level level) {
        super(entityType, level);

        this.setTame(false, false);
        this.setPathfindingMalus(PathType.WATER, -1.0F);
        this.setPathfindingMalus(PathType.LAVA, 8.0F);
        this.setPathfindingMalus(PathType.FIRE_IN_NEIGHBOR, 0.0F);
        this.setPathfindingMalus(PathType.FIRE, 0.0F);
        this.xpReward = 10;

        this.moveControl = new BlazeGirlMoveControl<>(this, 10);
    }

    /**
     * Registers AI goals and target selectors.
     */
    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(0, new PanicGoal(this, 1.5D, DamageTypeTags.PANIC_ENVIRONMENTAL_CAUSES));
        this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(1, new StageTransitionGoal(this));
        this.goalSelector.addGoal(2, new BlazeGirlAttackGoal(this, 8));
        this.goalSelector.addGoal(3, new BlazeGirlMeleeAttackGoal(this, 1.2D, true));
        this.goalSelector.addGoal(4, new BlazeGirlFollowOwnerGoal(this, 1.0D, 10.0F, 2.0F));
        this.goalSelector.addGoal(5, new TemptGoal(this, 1.2D, this::isFood, false));
        this.goalSelector.addGoal(6, new BlazeGirlRandomWanderGoal(this, 1.0F));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, (new HurtByTargetGoal(this)).setAlertOthers());
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::isAngryAt));
        this.targetSelector.addGoal(5, new ResetUniversalAngerTargetGoal<>(this, true));
    }

    /**
     * Define synchronised entity data used for networking.
     */
    @Override
    protected void defineSynchedData(SynchedEntityData.@NonNull Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_CHARGED, (byte) 0);
        entityData.define(DATA_FLOATING, DEFAULT_FLOATING);
        entityData.define(DATA_FUEL_LEVEL, DEFAULT_FUEL_LEVEL);

        entityData.define(DATA_VARIANT_ID, VariantUtils.getDefaultOrAny(this.registryAccess(), BlazeGirlVariants.DEFAULT));
    }

    /**
     * Saves custom NBT data.
     */
    @Override
    protected void addAdditionalSaveData(@NonNull ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean(TAG_FLOATING, this.isFloating());
        output.putInt(TAG_FUEL, this.getFuelLevel());
        output.putBoolean(TAG_PENDING_INFLATE_ITEM_CONSUMPTION, this.pendingInflateItemConsumption);

        VariantUtils.writeVariant(output, this.getVariant());
    }

    /**
     * Loads custom NBT data.
     */
    @Override
    protected void readAdditionalSaveData(@NonNull ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setFloating(input.getBooleanOr(TAG_FLOATING, DEFAULT_FLOATING));
        this.setFuelLevel(input.getIntOr(TAG_FUEL, DEFAULT_FUEL_LEVEL));
        this.pendingInflateItemConsumption = input.getBooleanOr(TAG_PENDING_INFLATE_ITEM_CONSUMPTION, false);

        VariantUtils.readVariant(input, ModRegistries.BLAZE_GIRL_VARIANT).ifPresent(this::setVariant);
    }

    @Override
    protected void applyImplicitComponents(@NonNull DataComponentGetter components) {
        this.applyImplicitComponentIfPresent(components, ModDataComponents.BLAZE_GIRL_VARIANT.get());
        super.applyImplicitComponents(components);
    }

    @Override
    protected <T> boolean applyImplicitComponent(@NonNull DataComponentType<T> type, @NonNull T value) {
        if (type == ModDataComponents.BLAZE_GIRL_VARIANT) {
            this.setVariant(castComponentValue(ModDataComponents.BLAZE_GIRL_VARIANT.get(), value));
            return true;
        } else {
            return super.applyImplicitComponent(type, value);
        }
    }

    // ==============================
    //       Variant Handling
    // ==============================

    public Identifier getTexture() {
        return this.getVariant().value().texture().texturePath();
    }

    public Holder<BlazeGirlVariant> getVariant() {
        return this.entityData.get(DATA_VARIANT_ID);
    }

    public void setVariant(Holder<BlazeGirlVariant> variant) {
        this.entityData.set(DATA_VARIANT_ID, variant);
    }

    /**
     * Adjusts stats when tamed.
     */
    @Override
    protected void applyTamingSideEffects() {
        if (this.isTame()) {
            Objects.requireNonNull(this.getAttribute(Attributes.MAX_HEALTH)).setBaseValue(TAME_HEALTH);
            this.setHealth(TAME_HEALTH);
        } else {
            Objects.requireNonNull(this.getAttribute(Attributes.MAX_HEALTH)).setBaseValue(START_HEALTH);
        }
    }

    /**
     * Builds the attribute supplier for BlazeGirl.
     *
     * @return attribute builder
     */
    public static AttributeSupplier.Builder createAttributes() {
        return TamableAnimal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, START_HEALTH)
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.TEMPT_RANGE, 10.0D)
                .add(Attributes.STEP_HEIGHT, 1.0F)
                .add(Attributes.MOVEMENT_SPEED, 0.23F)
                .add(Attributes.FLYING_SPEED, 0.1F)
                .add(Attributes.ATTACK_KNOCKBACK, 0.5f)
                .add(Attributes.ATTACK_SPEED, 1.0F)
                .add(Attributes.ATTACK_DAMAGE, 6.0F);
    }

    protected SoundEvent getAmbientSound() {
        if (this.getStage() > 0) {
            return this.random.nextBoolean()
                    ? ModSounds.BLAZE_GIRL_BELLY_AMBIENT.get()
                    : ModSounds.BLAZE_GIRL_AMBIENT.get();
        }

        return ModSounds.BLAZE_GIRL_AMBIENT.get();
    }

    protected SoundEvent getHurtSound(@NonNull DamageSource source) {
        return SoundEvents.BLAZE_HURT;
    }

    protected SoundEvent getDeathSound() {
        return ModSounds.BLAZE_GIRL_DEATH.get();
    }

    public float getLightLevelDependentMagicValue() {
        return 1.0F;
    }

    @Override
    public int getMaxStage() {
        return MAX_STAGE;
    }

    /**
     * Adjusts leash placement.
     */
    public @NotNull Vec3 getLeashOffset() {
        return new Vec3(0.0F, (this.getEyeHeight() - LEASH_OFFSET), 0.0F);
    }

    @Override
    protected @NotNull EntityDimensions getStandingDimensions() {
        return EntityDimensions.scalable(WIDTH, STAND_HEIGHT).withEyeHeight(STAND_HEIGHT - EYE_OFFSET);
    }

    @Override
    protected @NotNull EntityDimensions getSittingDimensions() {
        return EntityDimensions.scalable(WIDTH, SIT_HEIGHT).withEyeHeight(SIT_HEIGHT - EYE_OFFSET);
    }

    private ItemStack getInflateRemainder(ItemStack stack) {
        // Filled buckets become empty buckets.
        if (stack.getItem() instanceof BucketItem) {
            return new ItemStack(Items.BUCKET);
        }

        // Automatically retrieve the item's configured
        // remainder, such as the glass bottle from a potion.
        UseRemainder remainder = stack.get(DataComponents.USE_REMAINDER);

        if (remainder != null) {
            return remainder.convertInto().create();
        }

        return ItemStack.EMPTY;
    }

    @Override
    public void aiStep() {
        if (this.isFloating() && this.getDeltaMovement().y < (double) 0.0F) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(1.0F, 0.6, 1.0F));
        }

        double targetY = Double.NaN;

        if (this.hoverTarget != null) {
            targetY = this.hoverTarget.getEyeY() - this.hoverHeightOffset;
        } else if (!Double.isNaN(this.hoverTargetY)) {
            targetY = this.hoverTargetY;
        }

        if (!Double.isNaN(targetY) && this.getEyeY() < targetY + (double) this.hoverHeightOffset) {
            Vec3 movement = this.getDeltaMovement();
            this.setDeltaMovement(this.getDeltaMovement().add(
                    0.0F,
                    ((double) 0.3F - movement.y) * (double) 0.3F,
                    0.0F)
            );
            this.needsSync = true;
        }

        if (this.level().isClientSide()) {
            if (this.random.nextInt(36) == 0 && !this.isSilent()) {
                this.level().playLocalSound(
                        this.getX() + (double) 0.5F,
                        this.getY() + (double) 0.5F,
                        this.getZ() + (double) 0.5F,
                        ModSounds.BLAZE_GIRL_BURN.get(),
                        this.getSoundSource(),
                        1.0F + this.random.nextFloat(),
                        this.random.nextFloat() * 0.7F + 0.3F,
                        false
                );
            }

            if (this.random.nextInt(12) == 0) {
                this.level().addParticle(
                        ParticleTypes.LARGE_SMOKE,
                        this.getRandomX(1.0F),
                        this.getRandomY(),
                        this.getRandomZ(0.75F),
                        0.0F, 0.0F, 0.0F);
            }
        }

        super.aiStep();
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide()) {
            ItemStack heldItem = this.getMainHandItem();

            if (this.pendingInflateItemConsumption) {
                if (this.isInflating() && this.getTransitionTime() >= 30) {
                    ItemStack remainder = this.getInflateRemainder(heldItem);

                    if (!remainder.isEmpty()) {
                        this.drop(remainder, false, true);
                    }

                    this.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                    this.pendingInflateItemConsumption = false;
                }
            } else if (this.isInflateItem(heldItem) && !this.isTransitioning()) {
                if (this.tryInflate(StageTransitionCause.ITEM)) {
                    this.pendingInflateItemConsumption = true;
                }
            }

            if (this.onGround()) this.setFloating(false);
        }
    }

    @Override
    protected void setupAnimationStates() {
        super.setupAnimationStates();

        int stage = this.getStage();
        boolean inflating = this.isVisuallyInflating();
        boolean sitting = this.isInSittingPose();
        boolean floating = this.isFloating();
        boolean charged = this.isCharged();

        if (inflating) {
            this.stopAllFromExcept(this.idleAnimations);
            this.stopAllFromExcept(this.sittingAnimations);

            int inflateIndex = Mth.clamp(stage + (sitting ? 1 : -1), 0, this.inflateAnimations.size() - 1);

            AnimationState inflateAnimation = this.inflateAnimations.get(inflateIndex);

            this.stopAllFromExcept(this.inflateAnimations, inflateAnimation);
            this.startTransitionAnimation(inflateAnimation);
        } else if (sitting) {
            this.stopAllFromExcept(this.inflateAnimations);
            this.stopAllFromExcept(this.idleAnimations);

            AnimationState sittingAnimation = this.sittingAnimations.get(stage);

            this.stopAllFromExcept(this.sittingAnimations, sittingAnimation);
            sittingAnimation.startIfStopped(this.tickCount);
        } else {
            this.stopAllFromExcept(this.inflateAnimations);
            this.stopAllFromExcept(this.sittingAnimations);

            int idleIndex = Mth.clamp(stage + (!floating ? 0 : 3), 0, this.idleAnimations.size() - 1);

            AnimationState idleAnimation = this.idleAnimations.get(idleIndex);

            this.stopAllFromExcept(this.idleAnimations, idleAnimation);
            idleAnimation.startIfStopped(this.tickCount);
        }

        if (!this.isVisuallyTransitioning()) {
            AnimationState blinkAnimation = this.blinkAnimations.get(stage);
            this.stopAllFromExcept(this.blinkAnimations, blinkAnimation);
            blinkAnimation.startIfStopped(this.tickCount);
        } else {
            this.stopAllFromExcept(this.blinkAnimations);
        }

        this.rangedAttackAnimation.animateWhen(charged, this.tickCount);
    }

    @Override
    protected @Nullable AnimationState getAttackAnimation() {
        return !this.isFloating() ? this.meleeAttackAnimation : this.meleeAttackFloatingAnimation;
    }

    @Override
    protected int getAttackLength() {
        return ATTACK_LENGTH;
    }

    @Override
    public int getAttackDelay() {
        return ATTACK_DELAY;
    }

    public void setFuelLevel(int fuelLevel) {
        this.entityData.set(DATA_FUEL_LEVEL, Math.clamp(fuelLevel, 0, FUEL_PER_STAGE * this.getMaxStage()));
    }

    public int getFuelLevel() {
        return this.entityData.get(DATA_FUEL_LEVEL);
    }

    private boolean isCharged() {
        return (this.entityData.get(DATA_CHARGED) & 1) != 0;
    }

    private void setCharged(boolean charged) {
        byte isCharged = this.entityData.get(DATA_CHARGED);
        if (charged) {
            isCharged = (byte) (isCharged | 1);
        } else {
            isCharged = (byte) (isCharged & -2);
        }

        this.entityData.set(DATA_CHARGED, isCharged);
    }

    public void setFloating(boolean floating) {
        this.entityData.set(DATA_FLOATING, floating);
    }

    public boolean isFloating() {
        return this.entityData.get(DATA_FLOATING);
    }

    @Override
    protected boolean isTameItem(ItemStack itemStack) {
        return itemStack.is(ModItemTags.TAMES_BLAZE_GIRL);
    }

    @Override
    protected boolean isInflateItem(ItemStack itemStack) {
        return itemStack.is(ModItemTags.INFLATES_BLAZE_GIRL);
    }

    @Override
    public boolean isFood(@NonNull ItemStack itemStack) {
        return itemStack.is(ModItemTags.BLAZE_GIRL_FOOD);
    }

    @Override
    public boolean isSensitiveToWater() {
        return true;
    }

    public boolean isOnFire() {
        return this.isCharged();
    }

    private void updateStageFromFuel() {
        int stage = (int) Math.ceil(
                (double) this.getFuelLevel() / FUEL_PER_STAGE
        );

        this.setStageImmediately(stage);
    }

    @Override
    protected boolean canChangeStage(int previousStage, int newStage, StageTransitionDirection direction, StageTransitionCause cause) {
        return direction != StageTransitionDirection.INFLATING || !this.isFlying();
    }

    @Override
    protected int getTransitionDuration(
            int previousStage,
            int newStage,
            StageTransitionDirection direction,
            StageTransitionCause cause
    ) {
        return direction == StageTransitionDirection.INFLATING ? 45 : 0;
    }

    @Override
    protected void onStageChanged(
            int previousStage,
            int newStage,
            StageTransitionDirection direction,
            StageTransitionCause cause
    ) {
        if (direction == StageTransitionDirection.INFLATING) {
            this.setFuelLevel(FUEL_PER_STAGE * newStage);
        } else if (direction == StageTransitionDirection.DEFLATING) {
            this.setFuelLevel(
                    Math.min(
                            this.getFuelLevel(),
                            FUEL_PER_STAGE * newStage
                    )
            );
        }
    }

    @Override
    protected void onStageTransitionStarted(
            int previousStage,
            int newStage,
            StageTransitionDirection direction,
            StageTransitionCause cause
    ) {
        if (direction == StageTransitionDirection.INFLATING) {
            this.playSound(ModSounds.BLAZE_GIRL_INFLATE.get());
        }
    }

    @Override
    public @NotNull InteractionResult mobInteract(Player player, @NotNull InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);

        if (!itemStack.isEmpty()) {
            if (this.isInflateItem(itemStack) && this.getMainHandItem().isEmpty() && this.tryInflate(StageTransitionCause.ITEM)) {
                if (!this.level().isClientSide()) {
                    this.setItemInHand(InteractionHand.MAIN_HAND, itemStack.split(1));
                    this.setGuaranteedDrop(EquipmentSlot.MAINHAND);
                    this.pendingInflateItemConsumption = true;

                    return InteractionResult.SUCCESS_SERVER;
                }
            }

            InteractionResult interactionResult = itemStack.interactLivingEntity(player, this, hand);
            if (interactionResult.consumesAction()) {
                return interactionResult;
            }
        }

        return super.mobInteract(player, hand);
    }

    @Override
    public boolean hurtServer(@NonNull ServerLevel level, @NonNull DamageSource source, float damage) {
        if (source.getDirectEntity() instanceof Snowball) damage = 3;

        return super.hurtServer(level, source, damage);
    }

    @Override
    protected int getRestrictionRadius() {
        return 32;
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(@NonNull ServerLevel serverLevel, @NonNull AgeableMob ageableMob) {
        return null;
    }

    @Override
    protected void pickUpItem(@NonNull ServerLevel level, @NonNull ItemEntity entity) {
        ItemStack itemStack = entity.getItem();
        if (this.canHoldItem(itemStack)) {
            this.onItemPickup(entity);
            this.setItemSlot(EquipmentSlot.MAINHAND, itemStack.split(1));
            this.setGuaranteedDrop(EquipmentSlot.MAINHAND);
            this.take(entity, 1);
        }
    }

    @Override
    public boolean canHoldItem(@NonNull ItemStack itemStack) {
        ItemStack heldItemStack = this.getMainHandItem();
        return heldItemStack.isEmpty() && this.isInflateItem(itemStack);
    }

    @Override
    public boolean canPickUpLoot() {
        return this.getMainHandItem().isEmpty() && !this.isMaxStage();
    }

    @Override
    protected boolean canBeABaby() {
        return false;
    }

    public void setHoverTarget(
            @Nullable LivingEntity target,
            float heightOffset
    ) {
        this.hoverTarget = target;
        this.hoverTargetY = Double.NaN;
        this.hoverHeightOffset = heightOffset;
    }

    public void setHoverTargetY(double y, float heightOffset) {
        this.hoverTarget = null;
        this.hoverTargetY = y;
        this.hoverHeightOffset = heightOffset;
    }

    public void clearHoverTarget() {
        this.hoverTarget = null;
        this.hoverTargetY = Double.NaN;
        this.hoverHeightOffset = 0.0F;
    }

    @Override
    public boolean canFly() {
        return this.isFloating();
    }

    @Override
    protected void setFlyingMovement() {
        this.moveControl = new BlazeGirlMoveControl<>(this, 10);
        this.navigation = new FlyingPathNavigation(this, this.level());
        this.navigation.setCanOpenDoors(false);
        this.navigation.setCanFloat(true);
    }

    @Override
    protected void travelFlying(@NonNull Vec3 input, float waterSpeed, float lavaSpeed, float airSpeed) {
        super.travelFlying(input, waterSpeed, lavaSpeed, airSpeed);
        if (!this.isNoGravity()) {
            Vec3 movement = this.getDeltaMovement();

            this.setDeltaMovement(
                    movement.x,
                    movement.y - this.getEffectiveGravity(),
                    movement.z
            );
        }
    }

    @Override
    public float getWalkTargetValue(@NonNull BlockPos pos, @NonNull LevelReader level) {
        return level.getBlockState(pos.below()).is(Blocks.NETHERRACK) ? 10.0F : -level.getPathfindingCostFromLightLevels(pos);
    }

    @Override
    protected int applyRandomStageOnSpawn() {
        int randomStage = super.applyRandomStageOnSpawn();
        this.setFuelLevel(FUEL_PER_STAGE * randomStage);
        return randomStage;
    }

    /**
     * Called when the entity is spawned naturally.
     * Assigns variant based on spawn biome.
     */
    @Override
    public SpawnGroupData finalizeSpawn(@NonNull ServerLevelAccessor level, @NonNull DifficultyInstance difficulty, @NonNull EntitySpawnReason spawnReason, SpawnGroupData groupData) {
        Optional<? extends Holder<BlazeGirlVariant>> selectedVariant = VariantUtils.selectVariantToSpawn(
                SpawnContext.create(level, this.blockPosition()), ModRegistries.BLAZE_GIRL_VARIANT
        );
        selectedVariant.ifPresent(this::setVariant);
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    static {
        DATA_CHARGED = SynchedEntityData.defineId(BlazeGirl.class, EntityDataSerializers.BYTE);
        DATA_FLOATING = SynchedEntityData.defineId(BlazeGirl.class, EntityDataSerializers.BOOLEAN);
        DATA_FUEL_LEVEL = SynchedEntityData.defineId(BlazeGirl.class, EntityDataSerializers.INT);
        DATA_VARIANT_ID = SynchedEntityData.defineId(BlazeGirl.class, ModEntityDataSerializers.BLAZE_GIRL_VARIANT.get());
    }

    private static class BlazeGirlAttackGoal extends Goal {
        protected static final long COOLDOWN_BETWEEN_CAN_USE_CHECKS = 20L;
        protected final BlazeGirl blazeGirl;
        protected final double attackDistanceSqr;
        protected long lastCanUseCheck;
        private float allowedHeightOffset;
        private int attackStep;
        private int attackTime;
        private int lastSeen;
        private int nextHeightOffsetChangeTick;

        public BlazeGirlAttackGoal(BlazeGirl blazeGirl, double attackDistance) {
            this.blazeGirl = blazeGirl;
            this.attackDistanceSqr = attackDistance * attackDistance;

            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        public boolean canUse() {
            long time = this.blazeGirl.level().getGameTime();
            if (time - this.lastCanUseCheck < COOLDOWN_BETWEEN_CAN_USE_CHECKS) {
                return false;
            } else {
                this.lastCanUseCheck = time;
                LivingEntity target = this.blazeGirl.getTarget();
                if (target == null) return false;
                else if (!target.isAlive()) return false;
                return this.blazeGirl.canAttack(target) &&
                        (target.distanceToSqr(this.blazeGirl) >= this.attackDistanceSqr
                                || !this.blazeGirl.onGround()
                                || this.cannotReachTargetForMelee(target)
                        ) &&
                        this.blazeGirl.getStage() > 0;
            }
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = this.blazeGirl.getTarget();
            if (target == null) return false;
            else if (!target.isAlive()) return false;

            return this.blazeGirl.canAttack(target) &&
                    (target.distanceToSqr(this.blazeGirl) >= this.attackDistanceSqr
                            || !this.blazeGirl.onGround()
                            || this.cannotReachTargetForMelee(target)
                    ) && this.blazeGirl.getStage() > 0;
        }

        private boolean cannotReachTargetForMelee(LivingEntity target) {
            Path path = this.blazeGirl.getNavigation().createPath(target, 0);
            return !(path != null && path.canReach());
        }

        public void start() {
            this.attackStep = 0;
            this.allowedHeightOffset = 0.5F;
        }

        public void stop() {
            this.blazeGirl.setCharged(false);
            this.blazeGirl.clearHoverTarget();
            this.lastSeen = 0;
        }

        public boolean requiresUpdateEveryTick() {
            return true;
        }

        public void tick() {
            --this.attackTime;
            --this.nextHeightOffsetChangeTick;

            if (!this.blazeGirl.onGround()) this.blazeGirl.setFloating(true);

            if (this.nextHeightOffsetChangeTick <= 0) {
                this.nextHeightOffsetChangeTick = 100;
                this.allowedHeightOffset = (float) this.blazeGirl.random.triangle(0.5F, 6.891);
            }

            LivingEntity target = this.blazeGirl.getTarget();
            if (target != null) {
                if (this.blazeGirl.canAttack(target)) {
                    this.blazeGirl.setHoverTarget(
                            target,
                            this.allowedHeightOffset
                    );
                }


                boolean hasLineOfSight = this.blazeGirl.getSensing().hasLineOfSight(target);
                if (hasLineOfSight) {
                    this.lastSeen = 0;
                } else {
                    ++this.lastSeen;
                }

                double distance = this.blazeGirl.distanceToSqr(target);
                if (distance < this.getFollowDistance() * this.getFollowDistance() && hasLineOfSight) {
                    double xd = target.getX() - this.blazeGirl.getX();
                    double yd = target.getY(0.5F) - this.blazeGirl.getY(0.5F);
                    double zd = target.getZ() - this.blazeGirl.getZ();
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
                            double sqd = Math.sqrt(Math.sqrt(distance)) * (double) 0.5F;
                            if (!this.blazeGirl.isSilent()) {
                                this.blazeGirl.level().playSound(
                                        null,
                                        this.blazeGirl.getX(),
                                        this.blazeGirl.getY(),
                                        this.blazeGirl.getZ(),
                                        ModSounds.BLAZE_GIRL_SHOOT.get(),
                                        this.blazeGirl.getSoundSource(),
                                        10.0F,
                                        (this.blazeGirl.random.nextFloat() - this.blazeGirl.random.nextFloat()) * 0.2F + 1.0F
                                );
                            }

                            Vec3 direction = new Vec3(this.blazeGirl.getRandom().triangle(xd, 2.297 * sqd), yd, this.blazeGirl.getRandom().triangle(zd, 2.297 * sqd));
                            SmallFireball entity = new SmallFireball(this.blazeGirl.level(), this.blazeGirl, direction.normalize());
                            entity.setPos(entity.getX(), this.blazeGirl.getY(0.5F) + (double) 0.5F, entity.getZ());
                            this.blazeGirl.level().addFreshEntity(entity);

                            int fuelLevel = this.blazeGirl.getFuelLevel() - 1;

                            this.blazeGirl.setFuelLevel(fuelLevel);
                            this.blazeGirl.updateStageFromFuel();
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

    private static class BlazeGirlFollowOwnerGoal extends HybridFollowOwnerGoal {
        protected final BlazeGirl blazeGirl;
        private boolean canReachOwnerByWalking = true;
        private float allowedHeightOffset;
        private int nextHeightOffsetChangeTick;
        private int nextWalkPathCheckTick;

        public BlazeGirlFollowOwnerGoal(BlazeGirl blazeGirl, double speedModifier, float startDistance, float stopDistance) {
            super(blazeGirl, speedModifier, startDistance, stopDistance);
            this.blazeGirl = blazeGirl;
        }

        @Override
        public void start() {
            this.canReachOwnerByWalking = true;
            this.allowedHeightOffset = 0.5F;
            this.nextWalkPathCheckTick = 0;
            super.start();
        }

        @Override
        public void stop() {
            this.blazeGirl.clearHoverTarget();
            super.stop();
        }

        @Override
        public void tick() {
            --this.nextHeightOffsetChangeTick;
            --this.nextWalkPathCheckTick;

            LivingEntity owner = this.blazeGirl.getOwner();
            if (owner == null) return;

            if (this.nextHeightOffsetChangeTick <= 0) {
                this.nextHeightOffsetChangeTick = this.adjustedTickDelay(100);
                this.allowedHeightOffset = (float) this.blazeGirl.random.triangle(0.5F, 6.891);
            }

            if (this.nextWalkPathCheckTick <= 0) {
                this.nextWalkPathCheckTick = this.adjustedTickDelay(20);

                if (this.blazeGirl.getNavigation().canNavigateGround()) {
                    Path path = this.blazeGirl.getNavigation().createPath(owner, 0);

                    this.canReachOwnerByWalking = path != null && path.canReach();
                } else {
                    this.canReachOwnerByWalking = false;
                }
            }

            if (!this.canReachOwnerByWalking) {
                this.blazeGirl.setHoverTarget(
                        owner,
                        this.allowedHeightOffset
                );
            } else {
                this.blazeGirl.clearHoverTarget();
            }

            if (!this.blazeGirl.onGround() && !this.canReachOwnerByWalking) {
                this.blazeGirl.setFloating(true);
            } else if (this.blazeGirl.onGround() && !this.canReachOwnerByWalking) {
                this.blazeGirl.jumpFromGround();
                this.blazeGirl.setOnGround(false);
            }

            super.tick();
        }
    }

    private static class BlazeGirlMeleeAttackGoal extends MeleeAttackAnimatedGoal {
        protected final BlazeGirl blazeGirl;
        private boolean canReachTargetByWalking = true;
        private float allowedHeightOffset;
        private int nextHeightOffsetChangeTick;
        private int nextWalkPathCheckTick;

        public BlazeGirlMeleeAttackGoal(BlazeGirl blazeGirl, double speedModifier, boolean followingTargetEvenIfNotSeen) {
            super(blazeGirl, speedModifier, followingTargetEvenIfNotSeen);
            this.blazeGirl = blazeGirl;
        }

        @Override
        public void start() {
            this.canReachTargetByWalking = true;
            this.allowedHeightOffset = 0.5F;
            this.nextWalkPathCheckTick = 0;
            super.start();
        }

        @Override
        public void stop() {
            this.blazeGirl.clearHoverTarget();
            super.stop();
        }

        @Override
        public void tick() {
            --this.nextHeightOffsetChangeTick;
            --this.nextWalkPathCheckTick;

            LivingEntity target = this.blazeGirl.getTarget();
            if (target == null) return;

            if (this.nextHeightOffsetChangeTick <= 0) {
                this.nextHeightOffsetChangeTick = this.adjustedTickDelay(100);
                this.allowedHeightOffset = (float) this.blazeGirl.random.triangle(0.5F, 6.891);
            }

            if (this.nextWalkPathCheckTick <= 0) {
                this.nextWalkPathCheckTick = this.adjustedTickDelay(20);

                if (this.blazeGirl.getNavigation().canNavigateGround()) {
                    Path path = this.blazeGirl.getNavigation().createPath(target, 0);

                    this.canReachTargetByWalking = path != null && path.canReach();
                } else {
                    this.canReachTargetByWalking = false;
                }
            }

            if (!this.canReachTargetByWalking) {
                this.blazeGirl.setHoverTarget(
                        target,
                        this.allowedHeightOffset
                );
            } else {
                this.blazeGirl.clearHoverTarget();
            }

            if (!this.blazeGirl.onGround() && !this.canReachTargetByWalking) {
                this.blazeGirl.setFloating(true);
            }

            super.tick();
        }
    }

    private static class BlazeGirlRandomWanderGoal extends WaterAvoidingHybridWanderGoal {
        protected final BlazeGirl blazeGirl;
        private float allowedHeightOffset;
        private int nextHeightOffsetChangeTick;

        public BlazeGirlRandomWanderGoal(BlazeGirl blazeGirl, double speedModifier) {
            super(blazeGirl, speedModifier);
            this.blazeGirl = blazeGirl;
        }

        @Override
        public void start() {
            this.allowedHeightOffset = 0.5F;
            super.start();
        }

        @Override
        public void stop() {
            this.blazeGirl.clearHoverTarget();
            super.stop();
        }

        @Override
        public void tick() {
            --this.nextHeightOffsetChangeTick;

            if (this.nextHeightOffsetChangeTick <= 0) {
                this.nextHeightOffsetChangeTick = this.adjustedTickDelay(100);
                this.allowedHeightOffset = (float) this.blazeGirl.random.triangle(0.5F, 6.891);
            }

            if (this.blazeGirl.isFloating())
                this.blazeGirl.setHoverTargetY(
                        this.wantedY,
                        this.allowedHeightOffset
                );
            else this.blazeGirl.clearHoverTarget();

            super.tick();
        }
    }

    private static class BlazeGirlMoveControl<T extends BlazeGirl> extends MoveControl<T> {
        private final int maxTurn;

        public BlazeGirlMoveControl(T blazeGirl, int maxTurn) {
            super(blazeGirl);
            this.maxTurn = maxTurn;
        }

        @Override
        public void tick() {
            if (this.operation == Operation.MOVE_TO) {
                this.operation = Operation.WAIT;

                double xd = this.wantedX - this.mob.getX();
                double yd = this.wantedY - this.mob.getY();
                double zd = this.wantedZ - this.mob.getZ();
                double dd = xd * xd + yd * yd + zd * zd;
                if (dd < (double) 2.5000003E-7F) {
                    this.mob.setYya(0.0F);
                    this.mob.setZza(0.0F);
                    return;
                }

                float yRotD = (float) (Mth.atan2(zd, xd) * (double) 180.0F / (double) (float) Math.PI) - 90.0F;
                this.mob.setYRot(this.rotlerp(this.mob.getYRot(), yRotD, 90.0F));
                float speed;
                if (this.mob.onGround()) {
                    speed = (float) (this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED));
                } else {
                    speed = (float) (this.speedModifier * this.mob.getAttributeValue(Attributes.FLYING_SPEED));
                }

                this.mob.setSpeed(speed);
                double sd = Math.sqrt(xd * xd + zd * zd);
                if (Math.abs(yd) > (double) 1.0E-5F || Math.abs(sd) > (double) 1.0E-5F) {
                    float xRotD = (float) (-(Mth.atan2(yd, sd) * (double) 180.0F / (double) (float) Math.PI));
                    this.mob.setXRot(this.rotlerp(this.mob.getXRot(), xRotD, (float) this.maxTurn));
                    this.mob.setYya(yd > (double) 0.0F ? speed : -speed);
                }
            } else {
                this.mob.setYya(0.0F);
                this.mob.setZza(0.0F);
            }
        }
    }
}
