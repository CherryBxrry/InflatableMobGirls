package com.cherrybxrry.inflatablemobgirls.entity.custom;

import com.cherrybxrry.inflatablemobgirls.block.ModBlocks;
import com.cherrybxrry.inflatablemobgirls.entity.ai.AttackGoal;
import com.cherrybxrry.inflatablemobgirls.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class CreeperGirlMinionEntity extends IMGEntity {

    // Hitbox scales
    public static final float SIT_HEIGHT = 0.8F;
    public static final float DEFAULT_HEIGHT = 1.0F;
    public static final float WIDTH = 0.5F;

    // Attack animation lengths (ticks)
    public static final int ATTACK_LENGTH = 10;
    public static final int ATTACK_DELAY = 5;

    // Constructor
    public CreeperGirlMinionEntity(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level, DEFAULT_HEIGHT, SIT_HEIGHT, WIDTH, ATTACK_LENGTH);

        this.setPathfindingMalus(BlockPathTypes.POWDER_SNOW, -1.0F);
        this.setPathfindingMalus(BlockPathTypes.DANGER_POWDER_SNOW, -1.0F);
    }

    /**
     * Defines the entity's base attributes.
     */
    public static AttributeSupplier.Builder createAttributes() {
        return TamableAnimal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 12.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3F)
                .add(Attributes.ATTACK_KNOCKBACK, 0.5f)
                .add(Attributes.ATTACK_SPEED, 1.0F)
                .add(Attributes.ATTACK_DAMAGE, 0.5D);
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
        this.goalSelector.addGoal(2, new AttackGoal(this, 1.2D, ATTACK_LENGTH, ATTACK_DELAY, true));
        this.goalSelector.addGoal(3, new FollowOwnerGoal(this, 1.0D, 10.0F, 2.0F, false));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.2D, Ingredient.of(ModBlocks.CREEPSHROOM_BLOCK.get().asItem()), false));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0F));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, (new HurtByTargetGoal(this)).setAlertOthers());
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::isAngryAt));
        this.targetSelector.addGoal(5, new ResetUniversalAngerTargetGoal<>(this, true));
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
        return SoundEvents.CREEPER_HURT;
    }

    /**
     * Sound when killed.
     */
    protected SoundEvent getDeathSound() {
        return SoundEvents.CREEPER_DEATH;
    }

    /**
     * Ambient sound.
     */
    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return this.getStage() > 0 ? ModSounds.CREEPER_GIRL_MINION_BELLY_AMBIENCE.get() : null;
    }

    @Override
    public boolean isInvulnerable() {
        if (this.isInflating() && this.isTame()) {
            return true;
        }
        return super.isInvulnerable();
    }

    /**
     * Called every tick. Handles inflating, and deflating.
     */
    @Override
    public void tick() {
        if (this.isAlive() && !this.level().isClientSide()) {
            if (this.isInflating()) {
                this.setInflateTime(this.getInflateTime() - 1);

                if (!this.isInflating() && this.getStage() == 3) {
                    this.explode();
                }
            }

            if (!this.isInflating()) {
                if (this.getHealth() <= Math.floor(this.getMaxHealth() * 0.75) && this.getStage() == 0) {
                    this.setStage(1);
                    this.playSound(ModSounds.CREEPER_GIRL_MINION_INFLATE.get());
                    this.setInflateTime(16);
                }
                if (this.getHealth() <= Math.floor(this.getMaxHealth() * 0.5) && this.getStage() == 1) {
                    this.setStage(2);
                    this.playSound(ModSounds.CREEPER_GIRL_MINION_INFLATE.get());
                    this.setInflateTime(16);
                }
                if (this.getHealth() <= Math.floor(this.getMaxHealth() * 0.25) && this.getStage() == 2) {
                    this.setStage(3);
                    this.playSound(ModSounds.CREEPER_GIRL_MINION_INFLATE.get());
                    this.playSound(ModSounds.CREEPER_GIRL_MINION_POPPING.get());
                    this.setInflateTime(46);
                }
                if (this.getHealth() > Math.floor(this.getMaxHealth() * 0.25) && this.getStage() == 3) {
                    this.setStage(2);
                    this.playSound(ModSounds.CREEPER_GIRL_MINION_DEFLATE.get());
                }
                if (this.getHealth() > Math.floor(this.getMaxHealth() * 0.5) && this.getStage() == 2) {
                    this.setStage(1);
                    this.playSound(ModSounds.CREEPER_GIRL_MINION_DEFLATE.get());
                }
                if (this.getHealth() > Math.floor(this.getMaxHealth() * 0.75) && this.getStage() == 1) {
                    this.setStage(0);
                    this.playSound(ModSounds.CREEPER_GIRL_MINION_DEFLATE.get());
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
        boolean sitting = isInSittingPose();

        String animation;

        if (inflating) {
            animation = "inflate";

            if (sitting) {
                animation = "sitting_" + animation;
            }
            animation += stage;
        } else {
            if (sitting) {
                animation = "sitting" + stage;
            } else {
                animation = "idle" + stage;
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

            if (state.isStarted() && !(name.contains("walk")) && !(name.contains("attack"))) {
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
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(24.0F);
            this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(1.0F);
            this.setHealth(30.0F);
        } else {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(12.0F);
            this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(0.5F);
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
        if (this.isInflating()) {
            return InteractionResult.PASS;
        }

        return super.mobInteract(player, hand);
    }

    /**
     * Adjusts leash placement.
     */
    public @NotNull Vec3 getLeashOffset() {
        return new Vec3(0.0D, this.getEyeHeight() - 0.25, 0);
    }

    /**
     * Makes entity explode.
     */
    private void explode() {
        if (!this.level().isClientSide) {
            float f = 0.5F;
            int explosionRadius = 2;
            this.level().explode(this, this.getX(), this.getY(), this.getZ(), (float) explosionRadius * f, Level.ExplosionInteraction.NONE);

            if (this.isTame()) {
                LivingEntity owner = this.getOwner();
                String name = this.getDisplayName().getString();
                if (owner instanceof ServerPlayer serverPlayer) {
                    serverPlayer.sendSystemMessage(Component.literal(name + " popped!"));
                }
            }

            this.discard();
        }
    }
}
