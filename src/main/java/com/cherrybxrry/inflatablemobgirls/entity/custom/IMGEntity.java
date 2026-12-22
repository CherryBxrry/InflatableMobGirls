package com.cherrybxrry.inflatablemobgirls.entity.custom;

import com.google.common.collect.ImmutableMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraftforge.event.ForgeEventFactory;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.*;

public abstract class IMGEntity extends TamableAnimal implements NeutralMob {
    protected final Map<String, AnimationState> animStates = new HashMap<>();
    public int attackAnimationTimeout = 0;
    protected final int attackLength;

    private static final EntityDataAccessor<Integer> DATA_INFLATE_TIME;
    private static final EntityDataAccessor<Boolean> DATA_ATTACKING;
    private static final EntityDataAccessor<Integer> DATA_REMAINING_ANGER_TIME;
    private static final UniformInt PERSISTENT_ANGER_TIME;
    @Nullable
    private UUID persistentAngerTarget;

    private static final EntityDataAccessor<Integer> DATA_STAGE;

    protected final EntityDimensions STANDING_DIMENSIONS;
    protected final Map<Pose, EntityDimensions> POSES;

    public IMGEntity(EntityType<? extends TamableAnimal> entityType, Level level, float defaultHeight, float sittingHeight, float width, int attackLength) {
        super(entityType, level);
        this.setTame(false);
        this.attackLength = attackLength;

        STANDING_DIMENSIONS = EntityDimensions.scalable(width, defaultHeight);
        POSES = ImmutableMap.of(
                Pose.STANDING, STANDING_DIMENSIONS,
                Pose.SITTING, EntityDimensions.scalable(width, sittingHeight)
        );
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(DATA_INFLATE_TIME, 0);
        entityData.define(DATA_STAGE, 0);
        entityData.define(DATA_ATTACKING, false);
        entityData.define(DATA_REMAINING_ANGER_TIME, 0);
    }

    @Override
    public void onSyncedDataUpdated(@NotNull EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (key == DATA_STAGE) {
            this.refreshDimensions();
        }
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.addPersistentAngerSaveData(tag);
        tag.putInt("stage", getStage());
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.readPersistentAngerSaveData(this.level(), tag);
        setStage(tag.getInt("stage"));

        if (tag.contains("Health")) {
            this.setHealth(tag.getFloat("Health"));
        }
    }

    // Sounds
    protected float getSoundVolume() {
        return 0.4F;
    }

    @Override
    public void playSound(@NotNull SoundEvent sound) {
        if (!this.isSilent()) {
            this.playSound(sound, this.getSoundSource(), this.getSoundVolume(), this.getVoicePitch());
        }
    }

    public void playSound(SoundEvent sound, SoundSource soundSource, float volume, float pitch) {
        if (!this.isSilent()) {
            this.level().playSound(null, this, sound, soundSource, volume, pitch);
        }
    }

    @Override
    public void playAmbientSound() {
        SoundEvent soundevent = this.getAmbientSound();
        if (soundevent != null) {
            this.playSound(soundevent, this.getSoundSource(), this.getSoundVolume(), this.getVoicePitch());
        }
    }

    // Shared getters/setters
    public int getStage() {
        return entityData.get(DATA_STAGE);
    }

    public void setStage(int stage) {
        entityData.set(DATA_STAGE, stage);
        this.refreshDimensions();
    }

    public int getInflateTime() {
        return entityData.get(DATA_INFLATE_TIME);
    }

    public void setInflateTime(int time) {
        entityData.set(DATA_INFLATE_TIME, time);
    }

    public boolean isInflating() {
        return this.getInflateTime() > 0;
    }

    public boolean getAttacking() {
        return entityData.get(DATA_ATTACKING);
    }

    public void setAttacking(boolean attacking) {
        entityData.set(DATA_ATTACKING, attacking);
    }

    public int getRemainingPersistentAngerTime() {
        return entityData.get(DATA_REMAINING_ANGER_TIME);
    }

    public void setRemainingPersistentAngerTime(int time) {
        entityData.set(DATA_REMAINING_ANGER_TIME, time);
    }

    public void startPersistentAngerTimer() {
        setRemainingPersistentAngerTime(PERSISTENT_ANGER_TIME.sample(random));
    }

    @Nullable
    public UUID getPersistentAngerTarget() {
        return persistentAngerTarget;
    }

    public void setPersistentAngerTarget(@Nullable UUID target) {
        this.persistentAngerTarget = target;
    }

    @Override
    public void setInSittingPose(boolean sitting) {
        super.setInSittingPose(sitting);
        this.updateEntityPose();
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() && isInflating();
    }

    @Override
    public boolean onClimbable() {
        return false;
    }

    protected abstract void setupAnimationStates();

    protected abstract String getAttackAnimationNames();

    protected void handleAttackAnimation() {
        String attackAnims = getAttackAnimationNames();

        if (this.getAttacking() && this.attackAnimationTimeout <= 0) {
            this.attackAnimationTimeout = getAttackLength();
            this.getAnimState(attackAnims).start(this.tickCount);
        } else if (this.attackAnimationTimeout > 0) {
            --this.attackAnimationTimeout;
        }

        if (!this.getAttacking() && this.attackAnimationTimeout == 0) {
            for (Map.Entry<String, AnimationState> anim : this.animStates.entrySet()) {
                String name = anim.getKey();
                AnimationState state = anim.getValue();

                if (name.contains("attack")) {
                    state.stop();
                }
            }
        }
    }

    protected int getAttackLength() {
        return attackLength;
    }

    public AnimationState getAnimState(String key) {
        return animStates.computeIfAbsent(key, k -> new AnimationState());
    }

    @Override
    protected void updateWalkAnimation(float partialTick) {
        float f;
        if (this.getPose() == Pose.STANDING) {
            f = Math.min(partialTick * 6.0F, 1.0F);
        } else {
            f = 0.0F;
        }

        this.walkAnimation.update(f, 0.2F);
    }

    @Override
    @NotNull
    public EntityDimensions getDimensions(@NotNull Pose pose) {
        return POSES.getOrDefault(pose, STANDING_DIMENSIONS);
    }

    protected void updateEntityPose() {
        Pose pose;
        if (this.isInSittingPose()) {
            pose = Pose.SITTING;
        } else {
            pose = Pose.STANDING;
        }

        this.setPose(pose);
    }

    /**
     * Defines the item for the entity to be tamed by.
     */
    protected boolean isTameItem(ItemStack itemStack) {
        return false;
    }

    /**
     * Defines the item for the entity to be inflated by.
     */
    protected boolean isInflateItem(ItemStack itemStack) {
        return false;
    }

    @Override
    public @NotNull InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
        return mobInteract(player, hand, true);
    }

    public @NotNull InteractionResult mobInteract(Player player, @NotNull InteractionHand hand, boolean toggleSitting) {
        ItemStack itemStack = player.getItemInHand(hand);

        if (this.level().isClientSide) {
            boolean flag = this.isOwnedBy(player) || this.isTame() || this.isTameItem(itemStack) && !this.isTame() && !this.isAngry();
            return flag ? InteractionResult.CONSUME : InteractionResult.PASS;
        } else if (this.isTame()) {
            if (this.isFood(itemStack) && this.getHealth() < this.getMaxHealth()) {
                if (itemStack.isEdible()) {
                    FoodProperties food = itemStack.getFoodProperties(null);
                    if (food != null) {
                        this.heal(food.getNutrition());
                    }
                } else {
                    this.heal(3);
                }

                if (!player.getAbilities().instabuild) {
                    itemStack.shrink(1);
                }

                this.gameEvent(GameEvent.EAT, this);
                return InteractionResult.SUCCESS;
            } else {
                InteractionResult interactionresult = super.mobInteract(player, hand);
                if (!interactionresult.consumesAction() && this.isOwnedBy(player) && toggleSitting) {
                    this.setOrderedToSit(!this.isOrderedToSit());
                    this.jumping = false;
                    this.navigation.stop();
                    this.setTarget(null);
                    return InteractionResult.SUCCESS;
                } else {
                    return interactionresult;
                }
            }
        } else if (this.isTameItem(itemStack) && !this.isAngry()) {
            if (!player.getAbilities().instabuild) {
                itemStack.shrink(1);
            }

            if (this.random.nextInt(3) == 0 && !ForgeEventFactory.onAnimalTame(this, player)) {
                this.tame(player);
                this.navigation.stop();
                this.setTarget(null);
                this.setOrderedToSit(true);
                this.level().broadcastEntityEvent(this, (byte) 7);
            } else {
                this.level().broadcastEntityEvent(this, (byte) 6);
            }

            return InteractionResult.SUCCESS;
        } else {
            return super.mobInteract(player, hand);
        }
    }

    @Override
    public void tick() {
        super.tick();

        if (this.isPassenger() && !this.isInSittingPose()) {
            this.setOrderedToSit(true);
            this.setInSittingPose(true);
        }

        if (level().isClientSide) this.setupAnimationStates();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide) {
            this.updatePersistentAnger((ServerLevel) this.level(), true);
        }
    }

    // Damage
    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        if (this.isInvulnerableTo(source)) {
            return false;
        } else {
            Entity entity = source.getEntity();
            if (!this.level().isClientSide) {
                this.setOrderedToSit(false);
            }

            if (entity != null && !(entity instanceof Player) && !(entity instanceof AbstractArrow)) {
                amount = (amount + 1.0F) / 2.0F;
            }

            return super.hurt(source, amount);
        }
    }

    public boolean wantsToAttack(@NotNull LivingEntity target, @NotNull LivingEntity owner) {
        if (!(target instanceof Creeper) && !(target instanceof Ghast) && target != this) {
            if (target instanceof IMGEntity imgEntity) {
                return !imgEntity.isTame() || imgEntity.getOwner() != owner;
            } else if (target instanceof Player && owner instanceof Player && !((Player) owner).canHarmPlayer((Player) target)) {
                return false;
            } else if (target instanceof AbstractHorse && ((AbstractHorse) target).isTamed()) {
                return false;
            } else {
                return !(target instanceof TamableAnimal) || !((TamableAnimal) target).isTame();
            }
        } else {
            return false;
        }
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target instanceof TamableAnimal tamableTarget) {
            if (this.isTame() && tamableTarget.isTame() && Objects.equals(this.getOwner(), tamableTarget.getOwner())) {
                return;
            }
        }

        super.setTarget(target);
    }

    public boolean doHurtTarget(Entity entity) {
        boolean flag = entity.hurt(this.damageSources().mobAttack(this), (float) ((int) this.getAttributeValue(Attributes.ATTACK_DAMAGE)));
        if (flag) {
            this.doEnchantDamageEffects(this, entity);
        }

        return flag;
    }

    @Override
    public void die(@NotNull DamageSource cause) {
        super.die(cause);
    }

    public boolean canBeLeashed(@NotNull Player player) {
        return !this.isAngry() && super.canBeLeashed(player);
    }

    static {
        DATA_INFLATE_TIME = SynchedEntityData.defineId(IMGEntity.class, EntityDataSerializers.INT);
        DATA_ATTACKING = SynchedEntityData.defineId(IMGEntity.class, EntityDataSerializers.BOOLEAN);
        DATA_REMAINING_ANGER_TIME = SynchedEntityData.defineId(IMGEntity.class, EntityDataSerializers.INT);
        PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(20, 39);
        DATA_STAGE = SynchedEntityData.defineId(IMGEntity.class, EntityDataSerializers.INT);
    }

    // Spawning
    public static boolean checkOverworldIMGSpawnRules(EntityType<? extends IMGEntity> imgEntity, LevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return level.getBlockState(pos.below()).is(BlockTags.ANIMALS_SPAWNABLE_ON) && isBrightEnoughToSpawn(level, pos);
    }

    public static boolean checkNetherIMGSpawnRules(EntityType<? extends IMGEntity> imgEntity, LevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        BlockPos blockpos = pos.below();
        return spawnType == MobSpawnType.SPAWNER || level.getBlockState(blockpos).isValidSpawn(level, blockpos, imgEntity);
    }

    public static boolean checkEndIMGSpawnRules(EntityType<? extends IMGEntity> imgEntity, LevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        BlockPos blockpos = pos.below();
        return spawnType == MobSpawnType.SPAWNER || level.getBlockState(blockpos).isValidSpawn(level, blockpos, imgEntity);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(@NotNull ServerLevel level, @NotNull AgeableMob otherParent) {
        return null;
    }

    @Override
    public boolean isBaby() {
        return false;
    }

    @Override
    public @NotNull SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty, @NotNull MobSpawnType reason, @org.jetbrains.annotations.Nullable SpawnGroupData data, @org.jetbrains.annotations.Nullable CompoundTag tag) {
        SpawnGroupData spawnData = super.finalizeSpawn(level, difficulty, reason, data, tag);
        this.setBaby(false);
        return spawnData;
    }

    /**
     * Called once when added to the world. Starts default animations.
     */
    @Override
    public void onAddedToWorld() {
        super.onAddedToWorld();

        // Prevent the 1st frame glitch
        this.setupAnimationStates();
    }

    // Goals
    class IMGPanicGoal extends PanicGoal {
        public IMGPanicGoal(double speedModifier) {
            super(IMGEntity.this, speedModifier);
        }

        protected boolean shouldPanic() {
            return (this.mob.isFreezing() || this.mob.isOnFire());
        }
    }

    static class IMGTransitioningGoal extends Goal {
        private final IMGEntity entity;

        public IMGTransitioningGoal(IMGEntity entity) {
            this.entity = entity;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return this.entity.isInflating() && !this.entity.isOrderedToSit();
        }

        @Override
        public void start() {
            this.entity.getNavigation().stop();
        }
    }
}
