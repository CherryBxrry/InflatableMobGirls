package com.cherrybxrry.inflatablemobgirls.entity.custom;

import com.cherrybxrry.inflatablemobgirls.block.ModBlocks;
import com.cherrybxrry.inflatablemobgirls.entity.ModEntityDataSerializers;
import com.cherrybxrry.inflatablemobgirls.entity.ai.AttackGoal;
import com.cherrybxrry.inflatablemobgirls.entity.variant.CreeperGirlVariant;
import com.cherrybxrry.inflatablemobgirls.item.ModItems;
import com.cherrybxrry.inflatablemobgirls.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Map;

public class CreeperGirlEntity extends IMGEntity {

    // Synced entity data
    private static final EntityDataAccessor<CreeperGirlVariant> DATA_VARIANT_ID;
    private static final EntityDataAccessor<Boolean> DATA_CHARGED;
    private static final EntityDataAccessor<Boolean> DATA_REGEN;

    // Hitbox scales
    public static final float SIT_HEIGHT = 1.4F;
    public static final float DEFAULT_HEIGHT = 1.7F;
    public static final float WIDTH = 0.6F;

    // Attack animation lengths (ticks)
    public static final int ATTACK_LENGTH = 10;
    public static final int ATTACK_DELAY = 5;

    // Constructor
    public CreeperGirlEntity(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level, DEFAULT_HEIGHT, SIT_HEIGHT, WIDTH, ATTACK_LENGTH);

        this.setPathfindingMalus(BlockPathTypes.POWDER_SNOW, -1.0F);
        this.setPathfindingMalus(BlockPathTypes.DANGER_POWDER_SNOW, -1.0F);
    }

    /**
     * Defines the entity's base attributes.
     */
    public static AttributeSupplier.Builder createAttributes() {
        return TamableAnimal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25F)
                .add(Attributes.ATTACK_KNOCKBACK, 0.5f)
                .add(Attributes.ATTACK_SPEED, 1.0F)
                .add(Attributes.ATTACK_DAMAGE, 1.0D);
    }

    /**
     * Registers entity AI goals.
     */
    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(0, new CreeperGirlPanicGoal(1.5D));
        this.goalSelector.addGoal(1, new CreeperGirlSitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(1, new IMGTransitioningGoal(this));
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Ocelot.class, 6.0F, 1.0D, 1.2D));
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Cat.class, 6.0F, 1.0D, 1.2D));
        this.goalSelector.addGoal(3, new AttackGoal(this, 1.2D, ATTACK_LENGTH, ATTACK_DELAY, true));
        this.goalSelector.addGoal(4, new FollowOwnerGoal(this, 1.0D, 10.0F, 2.0F, false));
        this.goalSelector.addGoal(5, new TemptGoal(this, 1.2D, Ingredient.of(ModBlocks.CREEPSHROOM_BLOCK.get().asItem()), false));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0F));
        this.goalSelector.addGoal(7, new CreeperGirlLookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new CreeperGirlRandomLookAroundGoal(this));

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
        this.entityData.define(DATA_CHARGED, false);
        this.entityData.define(DATA_REGEN, false);
        this.entityData.define(DATA_VARIANT_ID, CreeperGirlVariant.DEFAULT);
    }

    /**
     * Saves custom NBT data.
     */
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("isCharged", this.isCharged());
        tag.putBoolean("isRegenerating", this.isRegen());
        tag.putString("variant", getVariant().name());
    }

    /**
     * Loads custom NBT data.
     */
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setCharged(tag.getBoolean("isCharged"));
        setRegen(tag.getBoolean("isRegenerating"));

        CreeperGirlVariant variant;
        if (tag.contains("variant")) {
            variant = CreeperGirlVariant.valueOf(tag.getString("variant"));
        } else {
            variant = CreeperGirlVariant.DEFAULT;
        }
        this.setVariant(variant);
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
        return SoundEvents.CREEPER_HURT;
    }

    /**
     * Sound when killed.
     */
    protected SoundEvent getDeathSound() {
        return SoundEvents.CREEPER_DEATH;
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

    /**
     * Logic for when entity is hurt.
     */
    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        if (this.isInflating()) return false;
        boolean hurt = super.hurt(source, amount);

        if (!this.level().isClientSide && this.getStage() == 3) {
            this.setOrderedToSit(true);
            this.jumping = false;
            this.navigation.stop();
            this.setTarget(null);
        }

        return hurt;
    }

    // ==============================
    //  Regen and Charged State Logic
    // ==============================

    public void setCharged(boolean charged) {
        this.entityData.set(DATA_CHARGED, charged);
        if (charged) {
            if (this.getVariant().getId() % 2 == 0)
                this.setVariant(CreeperGirlVariant.byId(this.getVariant().getId() + 1));
        } else {
            if (this.getVariant().getId() % 2 == 1)
                this.setVariant(CreeperGirlVariant.byId(this.getVariant().getId() - 1));
        }
    }

    public boolean isCharged() {
        return this.entityData.get(DATA_CHARGED);
    }

    public void setRegen(boolean regen) {
        this.entityData.set(DATA_REGEN, regen);
    }

    public boolean isRegen() {
        return this.entityData.get(DATA_REGEN);
    }

    /**
     * Called every tick. Handles inflating, deflating, and regenerating.
     */
    @Override
    public void tick() {
        if (this.isAlive() && !this.level().isClientSide()) {
            if (this.isInflating() && !this.level().isClientSide()) {
                this.setInflateTime(this.getInflateTime() - 1);

                if (!this.isInflating() && this.getStage() == 3) {
                    this.setOrderedToSit(true);
                    this.jumping = false;
                    this.navigation.stop();
                    this.setTarget(null);
                    this.setRegen(true);
                    this.explode();
                }
            }

            if (!this.isInflating()) {
                if (!this.isRegen()) {
                    if (this.getHealth() <= Math.floor(this.getMaxHealth() * 0.75) && this.getStage() == 0) {
                        this.setStage(1);
                        this.playSound(ModSounds.CREEPER_GIRL_INFLATE.get());
                        this.setInflateTime(32);
                    }
                    if (this.getHealth() <= Math.floor(this.getMaxHealth() * 0.5) && this.getStage() == 1) {
                        this.setStage(2);
                        this.playSound(ModSounds.CREEPER_GIRL_INFLATE.get());
                        this.setInflateTime(32);
                    }
                    if (this.getHealth() <= Math.floor(this.getMaxHealth() * 0.25) && this.getStage() == 2) {
                        this.setStage(3);
                        SoundEvent sound = this.isCharged() ? ModSounds.CREEPER_GIRL_POPPING_CHARGED.get() : ModSounds.CREEPER_GIRL_POPPING.get();
                        this.playSound(sound);
                        this.setInflateTime(this.isCharged() ? 52 : 46);
                    }
                    if (this.getHealth() > Math.floor(this.getMaxHealth() * 0.25) && this.getStage() == 3) {
                        this.setStage(2);
                        this.playSound(ModSounds.CREEPER_GIRL_DEFLATE.get());
                    }
                    if (this.getHealth() > Math.floor(this.getMaxHealth() * 0.5) && this.getStage() == 2) {
                        this.setStage(1);
                        this.playSound(ModSounds.CREEPER_GIRL_DEFLATE.get());
                    }
                    if (this.getHealth() > Math.floor(this.getMaxHealth() * 0.75) && this.getStage() == 1) {
                        this.setStage(0);
                        this.playSound(ModSounds.CREEPER_GIRL_DEFLATE.get());
                    }
                } else {
                    if (this.getHealth() > Math.floor(this.getMaxHealth() * 0.25) && this.getStage() == 3) {
                        this.setStage(4);
                    }
                    if (this.getHealth() > Math.floor(this.getMaxHealth() * 0.5) && this.getStage() == 4) {
                        this.setStage(5);
                    }
                    if (this.getHealth() > Math.floor(this.getMaxHealth() * 0.75) && this.getStage() == 5) {
                        this.setStage(0);
                        this.setRegen(false);
                    }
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
        boolean charged = isCharged();
        boolean sitting = isInSittingPose();

        String animation;

        if (inflating) {
            animation = "inflate";
            if (charged) {
                animation += "_charged";
            }

            if (sitting) {
                animation = "sitting_" + animation;
            }
            animation += stage;
        } else {
            if (charged) {
                if (sitting) {
                    switch (stage) {
                        case 1 -> animation = "sitting2";
                        case 2 -> animation = "sitting_charged";
                        default -> animation = "sitting" + stage;
                    }
                } else {
                    switch (stage) {
                        case 1 -> animation = "idle2";
                        case 2 -> animation = "idle_charged";
                        case 3 -> animation = "sitting3";
                        default -> animation = "idle" + stage;
                    }
                }
            } else {
                if (sitting) {
                    animation = "sitting" + stage;
                } else {
                    if (stage != 3) {
                        animation = "idle" + stage;
                    } else {
                        animation = "sitting3";
                    }
                }
            }
        }

        if (!this.getAnimState(animation).isStarted()) {
            this.stopAllAnimations();
            this.getAnimState(animation).start(this.tickCount);
        }

        this.handleAttackAnimation();
    }

    /**
     * Attack animation logic.
     */
    @Override
    protected String getAttackAnimationNames() {
        return "attack";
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
                    && !(name.contains("attack"))) {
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
            this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(2.0F);
            this.setHealth(30.0F);
        } else {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(20.0F);
            this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(1.0F);
        }
    }

    /**
     * Defines the food for the entity to follow and use to heal.
     */
    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(Items.BONE_MEAL);
    }

    /**
     * Defines the item for the entity to be tamed by.
     */
    @Override
    protected boolean isTameItem(ItemStack itemStack) {
        return itemStack.is(ModBlocks.CREEPSHROOM_BLOCK.get().asItem());
    }

    /**
     * Handles player interaction.
     */
    public @NotNull InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        Item item = itemStack.getItem();

        Item dischargingItem = Items.LIGHTNING_ROD.asItem();

        if (item == dischargingItem && !this.level().isClientSide) {
            this.setCharged(false);
            return InteractionResult.SUCCESS;
        }

        if ((this.getStage() == 3 && !this.isFood(itemStack)) || this.isInflating()) {
            return InteractionResult.PASS;
        }

        return super.mobInteract(player, hand);
    }

    /**
     * Adjusts leash placement.
     */
    public @NotNull Vec3 getLeashOffset() {
        return new Vec3(0.0F, (this.getEyeHeight() - 0.25), 0);
    }

    /**
     * Charges entity when hit by thunder.
     */
    public void thunderHit(@NotNull ServerLevel level, @NotNull LightningBolt lightning) {
        super.thunderHit(level, lightning);
        this.setCharged(true);
    }

    /**
     * Makes entity explode.
     */
    private void explode() {
        if (!this.level().isClientSide) {
            float f = this.isCharged() ? 2.0F : 1.0F;
            int explosionRadius = 3;
            this.level().explode(this, this.getX(), this.getY(), this.getZ(), (float) explosionRadius * f, Level.ExplosionInteraction.NONE);
            this.spawnLingeringCloud();
            this.spawnAtLocation(ModItems.CREEPSPORE.get());
        }
    }

    private void spawnLingeringCloud() {
        Collection<MobEffectInstance> collection = this.getActiveEffects();
        if (!collection.isEmpty()) {
            AreaEffectCloud areaeffectcloud = new AreaEffectCloud(this.level(), this.getX(), this.getY(), this.getZ());
            areaeffectcloud.setRadius(2.5F);
            areaeffectcloud.setRadiusOnUse(-0.5F);
            areaeffectcloud.setWaitTime(10);
            areaeffectcloud.setDuration(areaeffectcloud.getDuration() / 2);
            areaeffectcloud.setRadiusPerTick(-areaeffectcloud.getRadius() / (float)areaeffectcloud.getDuration());

            for(MobEffectInstance mobeffectinstance : collection) {
                areaeffectcloud.addEffect(new MobEffectInstance(mobeffectinstance));
            }

            this.level().addFreshEntity(areaeffectcloud);
        }
    }

    protected void dropCustomDeathLoot(@NotNull DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        Entity entity = source.getEntity();
        if (entity instanceof Creeper creeper) {
            if (creeper.canDropMobsSkull()) {
                creeper.increaseDroppedSkulls();
                this.spawnAtLocation(ModItems.CREEPER_GIRL_HEAD.get());
            }
        }

    }

    /**
     * Called when the entity is spawned naturally.
     * Assigns variant randomly.
     */
    @Override
    public @NotNull SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty, @NotNull MobSpawnType reason, @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        data = super.finalizeSpawn(level, difficulty, reason, data, tag);
        this.setVariant(CreeperGirlVariant.byId(level.getRandom().nextBoolean() ? 0 : 2));
        return data;
    }

    // ==============================
    //       Variant Handling
    // ==============================

    public void setVariant(CreeperGirlVariant variant) {
        this.entityData.set(DATA_VARIANT_ID, variant);
    }

    public CreeperGirlVariant getVariant() {
        return this.entityData.get(DATA_VARIANT_ID);
    }

    // ==============================
    //   Synced Data Registration
    // ==============================

    static {
        DATA_VARIANT_ID = SynchedEntityData.defineId(CreeperGirlEntity.class, ModEntityDataSerializers.CREEPER_GIRL_VARIANT);

        DATA_CHARGED = SynchedEntityData.defineId(CreeperGirlEntity.class, EntityDataSerializers.BOOLEAN);
        DATA_REGEN = SynchedEntityData.defineId(CreeperGirlEntity.class, EntityDataSerializers.BOOLEAN);
    }

    /**
     * Custom panic behaviour for CreeperGirl.
     */
    class CreeperGirlPanicGoal extends IMGPanicGoal {
        public CreeperGirlPanicGoal(double speedModifier) {
            super(speedModifier);
        }

        protected boolean shouldPanic() {
            if (((CreeperGirlEntity) this.mob).getStage() == 3) return false;
            return super.shouldPanic();
        }
    }

    static class CreeperGirlSitWhenOrderedToGoal extends SitWhenOrderedToGoal {
        private final CreeperGirlEntity creeperGirl;

        public CreeperGirlSitWhenOrderedToGoal(CreeperGirlEntity creeperGirl) {
            super(creeperGirl);
            this.creeperGirl = creeperGirl;
        }

        public boolean canContinueToUse() {
            return this.creeperGirl.isOrderedToSit() || this.creeperGirl.getStage() == 3;
        }

        public boolean canUse() {
            if (this.creeperGirl.isInWaterOrBubble()) {
                return false;
            } else if (!this.creeperGirl.onGround()) {
                return false;
            } else {
                LivingEntity owner = this.creeperGirl.getOwner();
                if (owner == null) {
                    return !this.creeperGirl.isInflating() && this.creeperGirl.getStage() == 3;
                } else {
                    return (!(this.creeperGirl.distanceToSqr(owner) < 144.0D) || owner.getLastHurtByMob() == null)
                            && (this.creeperGirl.isOrderedToSit()
                            || (!this.creeperGirl.isInflating() && this.creeperGirl.getStage() == 3));
                }
            }
        }

        public void start() {
            this.creeperGirl.getNavigation().stop();
            this.creeperGirl.setInSittingPose(true);
        }

        public void stop() {
            this.creeperGirl.setInSittingPose(false);
        }
    }

    static class CreeperGirlLookAtPlayerGoal extends LookAtPlayerGoal {
        private final CreeperGirlEntity creeperGirl;

        public CreeperGirlLookAtPlayerGoal(CreeperGirlEntity creeperGirl, Class<Player> lookAtType, float lookDistance) {
            super(creeperGirl, lookAtType, lookDistance);
            this.creeperGirl = creeperGirl;
        }

        public boolean canContinueToUse() {
            return super.canContinueToUse() && !(this.creeperGirl.getStage() == 3);
        }

        public boolean canUse() {
            return super.canUse() && !(this.creeperGirl.getStage() == 3);
        }
    }

    static class CreeperGirlRandomLookAroundGoal extends RandomLookAroundGoal {
        private final CreeperGirlEntity creeperGirl;

        public CreeperGirlRandomLookAroundGoal(CreeperGirlEntity creeperGirl) {
            super(creeperGirl);
            this.creeperGirl = creeperGirl;
        }

        public boolean canContinueToUse() {
            return super.canContinueToUse() && !(this.creeperGirl.getStage() == 3);
        }

        public boolean canUse() {
            return super.canUse() && !(this.creeperGirl.getStage() == 3);
        }
    }
}
