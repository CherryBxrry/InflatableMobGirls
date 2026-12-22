package com.cherrybxrry.inflatablemobgirls.entity.custom;

import com.cherrybxrry.inflatablemobgirls.entity.ai.AttackGoal;
import com.cherrybxrry.inflatablemobgirls.event.custom.EnderGirlAngerEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Predicate;

public class EnderGirlEntity extends IMGEntity {
    private static final UUID SPEED_MODIFIER_ATTACKING_UUID = UUID.fromString("020E0DFB-87AE-4653-9556-831010E291A0");
    private static final AttributeModifier SPEED_MODIFIER_ATTACKING = new AttributeModifier(SPEED_MODIFIER_ATTACKING_UUID, "Attacking speed boost", 0.15F, AttributeModifier.Operation.ADDITION);
    private static final int DELAY_BETWEEN_CREEPY_STARE_SOUND = 400;
    private static final int MIN_DEAGGRESSION_TIME = 600;
    private static final EntityDataAccessor<Optional<BlockState>> DATA_CARRY_STATE;
    private static final EntityDataAccessor<Boolean> DATA_CREEPY;
    private static final EntityDataAccessor<Boolean> DATA_STARED_AT;
    private int lastStareSound = Integer.MIN_VALUE;
    private int targetChangeTime;

    // Hitbox scales
    public static final float SIT_HEIGHT = 1.7F;
    public static final float DEFAULT_HEIGHT = 2.9F;
    public static final float WIDTH = 0.7F;

    // Attack animation lengths (ticks)
    public static final int ATTACK_LENGTH = 10;
    public static final int ATTACK_DELAY = 5;

    // Constructor
    public EnderGirlEntity(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level, DEFAULT_HEIGHT, SIT_HEIGHT, WIDTH, ATTACK_LENGTH);

        this.setMaxUpStep(1.0F);
        this.setPathfindingMalus(BlockPathTypes.WATER, -1.0F);
    }

    /**
     * Defines the entity's base attributes.
     */
    public static AttributeSupplier.Builder createAttributes() {
        return TamableAnimal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3F)
                .add(Attributes.ATTACK_DAMAGE, 7.0D);
    }

    /**
     * Registers entity AI goals.
     */
    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(0, new IMGPanicGoal(1.5D));
        this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(1, new IMGTransitioningGoal(this));
        this.goalSelector.addGoal(1, new EnderGirlFreezeWhenLookedAt(this));
        this.goalSelector.addGoal(3, new AttackGoal(this, 1.2D, ATTACK_LENGTH, ATTACK_DELAY, true));
        this.goalSelector.addGoal(4, new EnderGirlFollowOwnerGoal(this, 1.0D, 10.0F, 2.0F, false));
        this.goalSelector.addGoal(5, new TemptGoal(this, 1.2D, Ingredient.of(Items.CHORUS_FRUIT), false));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0F));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.goalSelector.addGoal(8, new EnderGirlLeaveBlockGoal(this));
        this.goalSelector.addGoal(9, new EnderGirlTakeBlockGoal(this));

        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(1, new EnderGirlLookForPlayerGoal(this, this::isAngryAt));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, (new HurtByTargetGoal(this)).setAlertOthers());
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Endermite.class, true, false));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::isAngryAt));
        this.targetSelector.addGoal(5, new ResetUniversalAngerTargetGoal<>(this, false));
    }

    /**
     * Defines synchronized data for networking.
     */
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_CARRY_STATE, Optional.empty());
        this.entityData.define(DATA_CREEPY, false);
        this.entityData.define(DATA_STARED_AT, false);
    }

    /**
     * Defines synchronized data for networking.
     */
    public void onSyncedDataUpdated(@NotNull EntityDataAccessor<?> key) {
        if (DATA_CREEPY.equals(key) && this.hasBeenStaredAt() && this.level().isClientSide) {
            this.playStareSound();
        }

        super.onSyncedDataUpdated(key);
    }

    /**
     * Saves custom NBT data.
     */
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        BlockState blockstate = this.getCarriedBlock();
        if (blockstate != null) {
            tag.put("carriedBlockState", NbtUtils.writeBlockState(blockstate));
        }

        this.addPersistentAngerSaveData(tag);
    }

    /**
     * Loads custom NBT data.
     */
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        BlockState blockstate = null;
        if (tag.contains("carriedBlockState", 10)) {
            blockstate = NbtUtils.readBlockState(this.level().holderLookup(Registries.BLOCK), tag.getCompound("carriedBlockState"));
            if (blockstate.isAir()) {
                blockstate = null;
            }
        }

        this.setCarriedBlock(blockstate);
    }

    /**
     * Sets the active target.
     */
    @Override
    public void setTarget(@Nullable LivingEntity target) {
        AttributeInstance attributeinstance = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (attributeinstance != null) {
            if (target == null) {
                this.targetChangeTime = 0;
                this.entityData.set(DATA_CREEPY, false);
                this.entityData.set(DATA_STARED_AT, false);
                attributeinstance.removeModifier(SPEED_MODIFIER_ATTACKING);
            } else {
                this.targetChangeTime = this.tickCount;
                this.entityData.set(DATA_CREEPY, true);
                if (!attributeinstance.hasModifier(SPEED_MODIFIER_ATTACKING)) {
                    attributeinstance.addTransientModifier(SPEED_MODIFIER_ATTACKING);
                }
            }
        }

        super.setTarget(target);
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
    protected SoundEvent getHurtSound(@NotNull DamageSource pDamageSource) {
        return SoundEvents.ENDERMAN_HURT;
    }

    /**
     * Sound when killed.
     */
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENDERMAN_DEATH;
    }

    /**
     * Ambient sounds.
     */
    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return this.isCreepy() ? SoundEvents.ENDERMAN_SCREAM : SoundEvents.ENDERMAN_AMBIENT;
    }

    /**
     * Play sound when stared at.
     */
    public void playStareSound() {
        if (this.tickCount >= this.lastStareSound + DELAY_BETWEEN_CREEPY_STARE_SOUND) {
            this.lastStareSound = this.tickCount;
            if (!this.isSilent()) {
                this.level().playLocalSound(this.getX(), this.getEyeY(), this.getZ(), SoundEvents.ENDERMAN_STARE, this.getSoundSource(), 2.5F, 1.0F, false);
            }
        }
    }

    /**
     * Called when the entity is attacked.
     */
    public boolean hurt(@NotNull DamageSource source, float amount) {
        if (this.isInvulnerableTo(source)) {
            return false;
        } else {
            boolean thrownPotion = source.getDirectEntity() instanceof ThrownPotion;
            if (!source.is(DamageTypeTags.IS_PROJECTILE) && !thrownPotion) {
                boolean hurt = super.hurt(source, amount);
                if (!this.level().isClientSide() && !(source.getEntity() instanceof LivingEntity) && this.random.nextInt(10) != 0) {
                    this.teleport();
                }

                return hurt;
            } else {
                boolean hurt = thrownPotion && this.hurtWithCleanWater(source, (ThrownPotion) source.getDirectEntity(), amount);

                if (!this.isOrderedToSit()) {
                    for (int i = 0; i < 64; ++i) {
                        if (this.teleport()) {
                            return true;
                        }
                    }
                }

                return hurt;
            }
        }
    }

    private boolean hurtWithCleanWater(DamageSource source, ThrownPotion thrownPotion, float amount) {
        ItemStack itemstack = thrownPotion.getItem();
        Potion potion = PotionUtils.getPotion(itemstack);
        List<MobEffectInstance> mobEffects = PotionUtils.getMobEffects(itemstack);
        boolean isWater = potion == Potions.WATER && mobEffects.isEmpty();
        return isWater && super.hurt(source, amount);
    }

    // ==============================
    //          State Logic
    // ==============================

    public void aiStep() {
        if (this.level().isClientSide) {
            for (int i = 0; i < 2; ++i) {
                this.level().addParticle(ParticleTypes.PORTAL, this.getRandomX(0.5D), this.getRandomY() - 0.25D, this.getRandomZ(0.5D), (this.random.nextDouble() - 0.5D) * 2.0D, -this.random.nextDouble(), (this.random.nextDouble() - 0.5D) * 2.0D);
            }
        }

        this.jumping = false;

        super.aiStep();
    }

    protected void customServerAiStep() {
        if (this.level().isDay() && this.tickCount >= this.targetChangeTime + MIN_DEAGGRESSION_TIME && !this.isTame() && !this.isOrderedToSit()) {
            float magicValue = this.getLightLevelDependentMagicValue();
            if (magicValue > 0.5F && this.level().canSeeSky(this.blockPosition()) && this.random.nextFloat() * 30.0F < (magicValue - 0.4F) * 2.0F) {
                this.setTarget(null);
                this.teleport();
            }
        }

        super.customServerAiStep();
    }

    /**
     * Teleport the enderwoman to a random nearby position
     */
    protected boolean teleport() {
        if (!this.level().isClientSide() && this.isAlive()) {
            double x = this.getX() + (this.random.nextDouble() - 0.5D) * 64.0D;
            double y = this.getY() + (double) (this.random.nextInt(64) - 32);
            double z = this.getZ() + (this.random.nextDouble() - 0.5D) * 64.0D;
            return this.teleport(x, y, z);
        } else {
            return false;
        }
    }

    /**
     * Teleport the enderwoman to another entity
     */
    boolean teleportTowards(Entity target) {
        Vec3 direction = new Vec3(this.getX() - target.getX(), this.getY(0.5D) - target.getEyeY(), this.getZ() - target.getZ());
        direction = direction.normalize();
        double distance = 16.0D;
        double x = this.getX() + (this.random.nextDouble() - 0.5D) * 8.0D - direction.x * distance;
        double y = this.getY() + (double) (this.random.nextInt(16) - 8) - direction.y * distance;
        double z = this.getZ() + (this.random.nextDouble() - 0.5D) * 8.0D - direction.z * distance;
        return this.teleport(x, y, z);
    }

    /**
     * Teleport the enderwoman
     */
    private boolean teleport(double x, double y, double z) {
        BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos(x, y, z);

        while (blockPos.getY() > this.level().getMinBuildHeight() && !this.level().getBlockState(blockPos).blocksMotion()) {
            blockPos.move(Direction.DOWN);
        }

        BlockState blockstate = this.level().getBlockState(blockPos);
        boolean motion = blockstate.blocksMotion();
        boolean isWater = blockstate.getFluidState().is(FluidTags.WATER);
        if (motion && !isWater) {
            net.minecraftforge.event.entity.EntityTeleportEvent.EnderEntity event = net.minecraftforge.event.ForgeEventFactory.onEnderTeleport(this, x, y, z);
            if (event.isCanceled()) return false;
            Vec3 vec3 = this.position();
            boolean teleported = this.randomTeleport(event.getTargetX(), event.getTargetY(), event.getTargetZ(), true);
            if (teleported) {
                this.level().gameEvent(GameEvent.TELEPORT, vec3, GameEvent.Context.of(this));
                if (!this.isSilent()) {
                    this.level().playSound(null, this.xo, this.yo, this.zo, SoundEvents.ENDERMAN_TELEPORT, this.getSoundSource(), 1.0F, 1.0F);
                    this.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);
                }
            }

            return teleported;
        } else {
            return false;
        }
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
        boolean inflating = (this.isInflating());
        boolean sitting = this.isInSittingPose();
        boolean creepy = this.isCreepy();

        String animation;

        if (inflating) {
            animation = (sitting ? "sitting_inflate" : "inflate") + stage;
        } else {
            if (sitting) {
                animation = "sitting" + stage;
            } else {
                animation = "idle" + stage;
            }
        }

        AnimationState animState = this.getAnimState(animation);
        AnimationState standState = this.getAnimState("stand" + stage);
        AnimationState blinkState = this.getAnimState("blink");
        AnimationState creepyState = this.getAnimState("creepy");

        if (!animState.isStarted()) {
            this.stopAllAnimations();
            animState.start(this.tickCount);
        }

        if (!standState.isStarted() && !(sitting || inflating)) {
            for (int i = 0; i <= 3; i++) {
                this.getAnimState("stand" + i).stop();
            }

            standState.start(this.tickCount);
        } else if (sitting || inflating) {
            for (int i = 0; i <= 3; i++) {
                this.getAnimState("stand" + i).stop();
            }
        }

        if (!this.isInflating() && !this.isCreepy()) {
            blinkState.startIfStopped(this.tickCount);
        } else if (blinkState.isStarted()) {
            blinkState.stop();
        }

        if (creepy) {
            creepyState.startIfStopped(this.tickCount);
        } else if (creepyState.isStarted()) {
            creepyState.stop();
        }

        this.handleAttackAnimation();
    }

    /**
     * Attack animation logic.
     */
    @Override
    protected String getAttackAnimationNames() {
        return this.getCarriedBlock() == null ? "attack" : "attack_carry";
    }

    /**
     * Helper to stop all animations except walk, and attack animations.
     */
    private void stopAllAnimations() {
        for (Map.Entry<String, AnimationState> anim : this.animStates.entrySet()) {
            String name = anim.getKey();
            AnimationState state = anim.getValue();

            if (state.isStarted()
                    && !(name.contains("walk"))
                    && !(name.contains("stand"))
                    && !(name.contains("attack"))
                    && !(name.contains("blink"))
                    && !(name.equals("creepy"))
            ) {
                state.stop();
            }
        }
    }

    public void setCarriedBlock(@Nullable BlockState pState) {
        this.entityData.set(DATA_CARRY_STATE, Optional.ofNullable(pState));
    }

    @Nullable
    public BlockState getCarriedBlock() {
        return this.entityData.get(DATA_CARRY_STATE).orElse(null);
    }

    public boolean isCreepy() {
        return this.entityData.get(DATA_CREEPY);
    }

    public boolean hasBeenStaredAt() {
        return this.entityData.get(DATA_STARED_AT);
    }

    public void setBeingStaredAt() {
        this.entityData.set(DATA_STARED_AT, true);
    }

    /**
     * Checks to see if this enderwoman should be attacking this player
     */
    boolean isLookingAtMe(Player player) {
        ItemStack headSlot = player.getInventory().armor.get(3);
        if (shouldSuppressAnger(this, player, headSlot) || (this.getOwner() != null && this.getOwner().is(player))) {
            return false;
        } else {
            Vec3 playerLook = player.getViewVector(1.0F).normalize();
            Vec3 distance = new Vec3(this.getX() - player.getX(), this.getEyeY() - player.getEyeY(), this.getZ() - player.getZ());
            double d0 = distance.length();
            distance = distance.normalize();
            double playerLookDot = playerLook.dot(distance);
            return playerLookDot > 1.0D - 0.025D / d0 && player.hasLineOfSight(this);
        }
    }

    boolean shouldSuppressAnger(EnderGirlEntity enderWoman, Player player, ItemStack mask) {
        boolean isEnderMask = mask.getItem() == Blocks.CARVED_PUMPKIN.asItem();
        boolean enderAngerEvent = MinecraftForge.EVENT_BUS.post(new EnderGirlAngerEvent(enderWoman, player));
        return isEnderMask || enderAngerEvent;
    }

    @Override
    public boolean requiresCustomPersistence() {
        return super.requiresCustomPersistence() || this.getCarriedBlock() != null;
    }

    /**
     * Adjusts stats when tamed.
     */
    public void setTame(boolean tamed) {
        super.setTame(tamed);
        if (tamed) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(60.0F);
            this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(10.0F);
            this.setHealth(60.0F);
        } else {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(40.0F);
            this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(7.0F);
        }
    }

    /**
     * Defines the food for the entity to follow and use to heal.
     */
    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(Items.CHORUS_FRUIT);
    }

    /**
     * Defines the item for the entity to be tamed by.
     */
    @Override
    protected boolean isTameItem(ItemStack itemStack) {
        return itemStack.is(Items.CHORUS_FRUIT);
    }

    /**
     * Defines the item for the entity to be inflated by.
     */
    @Override
    public boolean isInflateItem(ItemStack itemStack) {
        return itemStack.is(Items.POTION) && PotionUtils.getPotion(itemStack) == Potions.WATER;
    }

    /**
     * Handles player interaction.
     */
    public @NotNull InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);

        if (this.isInflating()) {
            return InteractionResult.PASS;
        }

        if (this.isInflateItem(itemStack) && this.getStage() < 1) {
            if (this.level().isClientSide()) {
                return InteractionResult.CONSUME;
            }
            if (!player.getAbilities().instabuild) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(itemStack, player, new ItemStack(Items.GLASS_BOTTLE)));
            }
            this.playSound(SoundEvents.GENERIC_DRINK);
            this.setStage(this.getStage() + 1);
            this.setInflateTime(20);

            return InteractionResult.SUCCESS;
        }

        if (!this.level().isClientSide) {
            if (!itemStack.isEmpty()) {
                if (this.getCarriedBlock() == null && itemStack.getItem() instanceof BlockItem blockItem) {
                    Block block = blockItem.getBlock();
                    this.setCarriedBlock(block.defaultBlockState());

                    if (!player.getAbilities().instabuild) {
                        itemStack.shrink(1);
                    }
                    return InteractionResult.SUCCESS;
                }
            } else if (this.getCarriedBlock() != null) {
                ItemStack heldItem = new ItemStack(this.getCarriedBlock().getBlock());
                this.setCarriedBlock(null);
                player.setItemInHand(hand, ItemUtils.createFilledResult(itemStack, player, heldItem));

                return InteractionResult.SUCCESS;
            }
        }

        return super.mobInteract(player, hand);
    }

    /**
     * Adjusts leash placement.
     */
    public @NotNull Vec3 getLeashOffset() {
        return new Vec3(0.0F, (this.getEyeHeight() - 0.23), 0);
    }

    /**
     * Adjusts eye height.
     */
    protected float getStandingEyeHeight(@NotNull Pose pose, @NotNull EntityDimensions size) {
        return pose.equals(Pose.SITTING) ? 1.2F : 2.5F;
    }

    public boolean isSensitiveToWater() {
        return true;
    }

    /**
     * Drops block that the enderwoman is holding.
     */
    protected void dropCustomDeathLoot(@NotNull DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        BlockState blockstate = this.getCarriedBlock();
        if (blockstate != null) {
            ItemStack itemstack = new ItemStack(Items.DIAMOND_AXE);
            itemstack.enchant(Enchantments.SILK_TOUCH, 1);
            LootParams.Builder lootparams$builder = (new LootParams.Builder((ServerLevel) this.level())).withParameter(LootContextParams.ORIGIN, this.position()).withParameter(LootContextParams.TOOL, itemstack).withOptionalParameter(LootContextParams.THIS_ENTITY, this);

            for (ItemStack itemstack1 : blockstate.getDrops(lootparams$builder)) {
                this.spawnAtLocation(itemstack1);
            }
        }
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
        DATA_CARRY_STATE = SynchedEntityData.defineId(EnderGirlEntity.class, EntityDataSerializers.OPTIONAL_BLOCK_STATE);
        DATA_CREEPY = SynchedEntityData.defineId(EnderGirlEntity.class, EntityDataSerializers.BOOLEAN);
        DATA_STARED_AT = SynchedEntityData.defineId(EnderGirlEntity.class, EntityDataSerializers.BOOLEAN);
    }

    // Goals

    static class EnderGirlFreezeWhenLookedAt extends Goal {
        private final EnderGirlEntity enderGirl;
        @Nullable
        private LivingEntity target;

        public EnderGirlFreezeWhenLookedAt(EnderGirlEntity enderGirl) {
            this.enderGirl = enderGirl;
            this.setFlags(EnumSet.of(Goal.Flag.JUMP, Goal.Flag.MOVE));
        }

        public boolean canUse() {
            this.target = this.enderGirl.getTarget();
            if (!(this.target instanceof Player)) {
                return false;
            } else {
                double distanceToSqr = this.target.distanceToSqr(this.enderGirl);
                return !(distanceToSqr > 256.0D) && this.enderGirl.isLookingAtMe((Player) this.target);
            }
        }

        public void start() {
            this.enderGirl.getNavigation().stop();
        }

        public void tick() {
            if (target == null) return;
            this.enderGirl.getLookControl().setLookAt(this.target.getX(), this.target.getEyeY(), this.target.getZ());
        }
    }

    static class EnderGirlLeaveBlockGoal extends Goal {
        private final EnderGirlEntity enderGirl;

        public EnderGirlLeaveBlockGoal(EnderGirlEntity enderGirl) {
            this.enderGirl = enderGirl;
        }

        public boolean canUse() {
            if (this.enderGirl.getCarriedBlock() == null || this.enderGirl.isTame()) {
                return false;
            } else if (!net.minecraftforge.event.ForgeEventFactory.getMobGriefingEvent(this.enderGirl.level(), this.enderGirl)) {
                return false;
            } else {
                return this.enderGirl.getRandom().nextInt(reducedTickDelay(2000)) == 0;
            }
        }

        public void tick() {
            RandomSource randomsource = this.enderGirl.getRandom();
            Level level = this.enderGirl.level();

            int x = Mth.floor(this.enderGirl.getX() - 1.0D + randomsource.nextDouble() * 2.0D);
            int y = Mth.floor(this.enderGirl.getY() + randomsource.nextDouble() * 2.0D);
            int z = Mth.floor(this.enderGirl.getZ() - 1.0D + randomsource.nextDouble() * 2.0D);

            BlockPos blockpos = new BlockPos(x, y, z);
            BlockState blockstate = level.getBlockState(blockpos);
            BlockPos below = blockpos.below();
            BlockState belowState = level.getBlockState(below);
            BlockState carriedBlock = this.enderGirl.getCarriedBlock();

            if (carriedBlock != null) {
                carriedBlock = Block.updateFromNeighbourShapes(carriedBlock, this.enderGirl.level(), blockpos);
                if (this.canPlaceBlock(level, blockpos, carriedBlock, blockstate, belowState, below) && !net.minecraftforge.event.ForgeEventFactory.onBlockPlace(enderGirl, net.minecraftforge.common.util.BlockSnapshot.create(level.dimension(), level, below), net.minecraft.core.Direction.UP)) {
                    level.setBlock(blockpos, carriedBlock, 3);
                    level.gameEvent(GameEvent.BLOCK_PLACE, blockpos, GameEvent.Context.of(this.enderGirl, carriedBlock));
                    this.enderGirl.setCarriedBlock(null);
                }

            }
        }

        private boolean canPlaceBlock(Level level, BlockPos pos, BlockState state, BlockState destinationState, BlockState belowDestinationState, BlockPos belowPos) {
            return destinationState.isAir() && !belowDestinationState.isAir() && !belowDestinationState.is(Blocks.BEDROCK) && !belowDestinationState.is(net.minecraftforge.common.Tags.Blocks.ENDERMAN_PLACE_ON_BLACKLIST) && belowDestinationState.isCollisionShapeFullBlock(level, belowPos) && state.canSurvive(level, pos) && level.getEntities(this.enderGirl, AABB.unitCubeFromLowerCorner(Vec3.atLowerCornerOf(pos))).isEmpty();
        }
    }

    static class EnderGirlLookForPlayerGoal extends NearestAttackableTargetGoal<Player> {
        private final EnderGirlEntity enderGirl;
        /**
         * The player
         */
        @Nullable
        private Player pendingTarget;
        private int aggroTime;
        private int teleportTime;
        private final TargetingConditions startAggroTargetConditions;
        private final TargetingConditions continueAggroTargetConditions = TargetingConditions.forCombat().ignoreLineOfSight();
        private final Predicate<LivingEntity> isAngerInducing;

        public EnderGirlLookForPlayerGoal(EnderGirlEntity enderGirl, @Nullable Predicate<LivingEntity> predicate) {
            super(enderGirl, Player.class, 10, false, false, predicate);
            this.enderGirl = enderGirl;
            this.isAngerInducing = (target) -> (enderGirl.isLookingAtMe((Player) target) || enderGirl.isAngryAt(target)) && !enderGirl.hasIndirectPassenger(target);
            this.startAggroTargetConditions = TargetingConditions.forCombat().range(this.getFollowDistance()).selector(this.isAngerInducing);
        }

        public boolean canUse() {
            this.pendingTarget = this.enderGirl.level().getNearestPlayer(this.startAggroTargetConditions, this.enderGirl);
            return this.pendingTarget != null;
        }

        public void start() {
            this.aggroTime = this.adjustedTickDelay(5);
            this.teleportTime = 0;
            this.enderGirl.setBeingStaredAt();
        }

        public void stop() {
            this.pendingTarget = null;
            super.stop();
        }

        public boolean canContinueToUse() {
            if (this.pendingTarget != null) {
                if (!this.isAngerInducing.test(this.pendingTarget)) {
                    return false;
                } else {
                    this.enderGirl.lookAt(this.pendingTarget, 10.0F, 10.0F);
                    return true;
                }
            } else {
                if (this.target != null) {
                    if (this.enderGirl.hasIndirectPassenger(this.target)) {
                        return false;
                    }

                    if (this.continueAggroTargetConditions.test(this.enderGirl, this.target)) {
                        return true;
                    }
                }

                return super.canContinueToUse();
            }
        }

        public void tick() {
            if (this.enderGirl.getTarget() == null) {
                super.setTarget(null);
            }

            if (this.pendingTarget != null) {
                if (--this.aggroTime <= 0) {
                    this.target = this.pendingTarget;
                    this.pendingTarget = null;
                    super.start();
                }
            } else {
                if (this.target != null && !this.enderGirl.isPassenger()) {
                    if (this.enderGirl.isLookingAtMe((Player) this.target)) {
                        if (this.target.distanceToSqr(this.enderGirl) < 16.0D) {
                            this.enderGirl.teleport();
                        }

                        this.teleportTime = 0;
                    } else if (this.target.distanceToSqr(this.enderGirl) > 256.0D && this.teleportTime++ >= this.adjustedTickDelay(30) && this.enderGirl.teleportTowards(this.target)) {
                        this.teleportTime = 0;
                    }
                }

                super.tick();
            }
        }
    }

    static class EnderGirlTakeBlockGoal extends Goal {
        private final EnderGirlEntity enderGirl;

        public EnderGirlTakeBlockGoal(EnderGirlEntity enderGirl) {
            this.enderGirl = enderGirl;
        }

        public boolean canUse() {
            if (this.enderGirl.getCarriedBlock() != null || this.enderGirl.isTame()) {
                return false;
            } else if (!net.minecraftforge.event.ForgeEventFactory.getMobGriefingEvent(this.enderGirl.level(), this.enderGirl)) {
                return false;
            } else {
                return this.enderGirl.getRandom().nextInt(reducedTickDelay(20)) == 0;
            }
        }

        public void tick() {
            RandomSource randomsource = this.enderGirl.getRandom();
            Level level = this.enderGirl.level();
            int x = Mth.floor(this.enderGirl.getX() - 2.0D + randomsource.nextDouble() * 4.0D);
            int y = Mth.floor(this.enderGirl.getY() + randomsource.nextDouble() * 3.0D);
            int z = Mth.floor(this.enderGirl.getZ() - 2.0D + randomsource.nextDouble() * 4.0D);
            BlockPos blockpos = new BlockPos(x, y, z);
            BlockState blockstate = level.getBlockState(blockpos);
            Vec3 from = new Vec3((double) this.enderGirl.getBlockX() + 0.5D, (double) y + 0.5D, (double) this.enderGirl.getBlockZ() + 0.5D);
            Vec3 to = new Vec3((double) x + 0.5D, (double) y + 0.5D, (double) z + 0.5D);
            BlockHitResult blockhitresult = level.clip(new ClipContext(from, to, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, this.enderGirl));
            boolean canReach = blockhitresult.getBlockPos().equals(blockpos);
            if (blockstate.is(BlockTags.ENDERMAN_HOLDABLE) && canReach) {
                level.removeBlock(blockpos, false);
                level.gameEvent(GameEvent.BLOCK_DESTROY, blockpos, GameEvent.Context.of(this.enderGirl, blockstate));
                this.enderGirl.setCarriedBlock(blockstate.getBlock().defaultBlockState());
            }
        }
    }

    static class EnderGirlFollowOwnerGoal extends FollowOwnerGoal {
        private final EnderGirlEntity enderGirl;
        private LivingEntity owner;
        private int timeToRecalcPath;

        public EnderGirlFollowOwnerGoal(EnderGirlEntity enderGirl, double speedModifier, float startDistance, float stopDistance, boolean canFly) {
            super(enderGirl, speedModifier, startDistance, stopDistance, canFly);

            this.enderGirl = enderGirl;
        }

        @Override
        public boolean canUse() {
            this.owner = this.enderGirl.getOwner();
            return super.canUse();
        }

        @Override
        public void stop() {
            this.owner = null;
            super.stop();
        }

        @Override
        public void tick() {
            if (--this.timeToRecalcPath <= 0) {
                this.timeToRecalcPath = this.adjustedTickDelay(10);
                if (this.enderGirl.distanceToSqr(this.owner) >= 144.0D) {
                    this.enderGirl.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);
                }
            }

            super.tick();
        }
    }
}
