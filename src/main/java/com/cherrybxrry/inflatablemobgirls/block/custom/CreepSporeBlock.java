package com.cherrybxrry.inflatablemobgirls.block.custom;

import com.cherrybxrry.inflatablemobgirls.block.entity.custom.CreepSporeBlockEntity;
import com.cherrybxrry.inflatablemobgirls.entity.ModEntities;
import com.cherrybxrry.inflatablemobgirls.entity.custom.CreeperGirlMinionEntity;
import com.cherrybxrry.inflatablemobgirls.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.event.ForgeEventFactory;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.UUID;

@SuppressWarnings("deprecation")
public class CreepSporeBlock extends BaseEntityBlock implements BonemealableBlock, IPlantable {
    public static final int MAX_AGE = 4;
    public static final IntegerProperty AGE;
    private static final VoxelShape[] SHAPE_BY_AGE;
    public static final DirectionProperty FACING;

    public CreepSporeBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(this.getAgeProperty(), 0).setValue(FACING, Direction.NORTH));
    }


    // Crop Block

    @NotNull
    public VoxelShape getShape(BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return SHAPE_BY_AGE[state.getValue(this.getAgeProperty())];
    }

    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(Blocks.FARMLAND);
    }

    @Override
    public void setPlacedBy(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, @Nullable LivingEntity placer, @NotNull ItemStack stack) {
        if (placer != null && !level.isClientSide) {
            UUID uuid = placer.getUUID();
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof CreepSporeBlockEntity creepSpore) {
                creepSpore.setOwnerUUID(uuid);
            }
        }
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction placingDir = context.getHorizontalDirection().getOpposite();
        return this.defaultBlockState().setValue(FACING, placingDir);
    }

    public IntegerProperty getAgeProperty() {
        return AGE;
    }

    public int getMaxAge() {
        return MAX_AGE;
    }

    public int getAge(BlockState state) {
        return state.getValue(this.getAgeProperty());
    }

    public BlockState getStateForAge(int age) {
        return this.defaultBlockState().setValue(this.getAgeProperty(), age);
    }

    public boolean isMaxAge(BlockState stage) {
        return stage.getValue(this.getAgeProperty()) < this.getMaxAge();
    }

    public boolean isRandomlyTicking(@NotNull BlockState state) {
        return this.isMaxAge(state);
    }

    public void randomTick(@NotNull BlockState state, ServerLevel level, @NotNull BlockPos pos, @NotNull RandomSource random) {
        if (!level.isAreaLoaded(pos, 1))
            return; // Prevent loading unloaded chunks when checking neighbor's light
        if (level.getRawBrightness(pos, 0) >= 9) {
            int age = this.getAge(state);
            float speed = getGrowthSpeed(this, level, pos);
            if (ForgeHooks.onCropsGrowPre(level, pos, state,
                    random.nextInt((int) (25.0F / speed) + 1) == 0)) {
                if (age >= (this.getMaxAge() - 1)) {
                    spawnEntity(level, pos);
                    return;
                }

                level.setBlock(pos, this.getStateForAge(age + 1).setValue(FACING, state.getValue(FACING)), 2);
                ForgeHooks.onCropsGrowPost(level, pos, state);
            }
        }
    }

    public void growCrops(Level level, BlockPos pos, BlockState state) {
        int newAge = this.getAge(state) + this.getBonemealAgeIncrease(level);
        int maxAge = this.getMaxAge();

        if (newAge >= (maxAge - 1)) {

            level.setBlock(pos, this.getStateForAge(maxAge - 1).setValue(FACING, state.getValue(FACING)), 2);
            spawnEntity(level, pos);
            return;
        }

        level.setBlock(pos, this.getStateForAge(newAge).setValue(FACING, state.getValue(FACING)), 2);
    }

    public void spawnEntity(Level level, BlockPos pos) {
        UUID ownerUUID = null;

        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity == null) return;

        if (blockEntity instanceof CreepSporeBlockEntity creepSpore)
            ownerUUID = creepSpore.getOwnerUUID();
        CreeperGirlMinionEntity entity = new CreeperGirlMinionEntity(ModEntities.CREEPER_GIRL_MINION.get(), level);

        Direction facing = blockEntity.getBlockState().getValue(FACING);
        float yaw = facing.toYRot();

        entity.moveTo(pos, yaw, 0.0f);
        entity.setYBodyRot(yaw);
        entity.setYHeadRot(yaw);
        entity.setXRot(0.0f);
        entity.refreshDimensions();

        if (ownerUUID != null) {
            Player player = level.getPlayerByUUID(ownerUUID);
            if (player != null) {
                entity.tame(player);
                entity.getNavigation().recomputePath();
                entity.setTarget(null);
                entity.level().broadcastEntityEvent(entity, (byte) 7);
            }
        }
        level.addFreshEntity(entity);
        level.destroyBlock(pos, false, entity);
    }

    protected int getBonemealAgeIncrease(Level level) {
        return Mth.nextInt(level.random, 1, 3);
    }

    protected static float getGrowthSpeed(Block block, BlockGetter level, BlockPos pos) {
        float f = 1.0F;
        BlockPos blockpos = pos.below();

        for (int i = -1; i <= 1; ++i) {
            for (int j = -1; j <= 1; ++j) {
                float f1 = 0.0F;
                BlockState blockstate = level.getBlockState(blockpos.offset(i, 0, j));
                if (blockstate.canSustainPlant(level, blockpos.offset(i, 0, j), Direction.UP, (IPlantable) block)) {
                    f1 = 1.0F;
                    if (blockstate.isFertile(level, pos.offset(i, 0, j))) {
                        f1 = 3.0F;
                    }
                }

                if (i != 0 || j != 0) {
                    f1 /= 4.0F;
                }

                f += f1;
            }
        }

        BlockPos blockPos1 = pos.north();
        BlockPos blockPos2 = pos.south();
        BlockPos blockPos3 = pos.west();
        BlockPos blockPos4 = pos.east();
        boolean flag = level.getBlockState(blockPos3).is(block) || level.getBlockState(blockPos4).is(block);
        boolean flag1 = level.getBlockState(blockPos1).is(block) || level.getBlockState(blockPos2).is(block);
        if (flag && flag1) {
            f /= 2.0F;
        } else {
            boolean flag2 = level.getBlockState(blockPos3.north()).is(block) || level.getBlockState(blockPos4.north()).is(block) || level.getBlockState(blockPos4.south()).is(block) || level.getBlockState(blockPos3.south()).is(block);
            if (flag2) {
                f /= 2.0F;
            }
        }

        return f;
    }

    public boolean canSurvive(@NotNull BlockState state, @NotNull LevelReader level, BlockPos pos) {
        BlockPos blockpos = pos.below();
        boolean flag;
        if (state.getBlock() == this) {
            flag = level.getBlockState(blockpos).canSustainPlant(level, blockpos, Direction.UP, this);
        } else {
            flag = this.mayPlaceOn(level.getBlockState(blockpos), level, blockpos);
        }
        return (level.getRawBrightness(pos, 0) >= 8 || level.canSeeSky(pos)) && flag;
    }

    public void entityInside(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Entity entity) {
        if (entity instanceof Ravager && ForgeEventFactory.getMobGriefingEvent(level, entity)) {
            level.destroyBlock(pos, true, entity);
        }

        super.entityInside(state, level, pos, entity);
    }

    protected ItemLike getBaseSeedId() {
        return ModItems.CREEPSPORE.get();
    }

    @NotNull
    public ItemStack getCloneItemStack(@NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull BlockState state) {
        return new ItemStack(this.getBaseSeedId());
    }

    @Override
    public boolean isValidBonemealTarget(@NotNull LevelReader level, @NotNull BlockPos pos, @NotNull BlockState state, boolean isClient) {
        return this.isMaxAge(state);
    }

    @Override
    public boolean isBonemealSuccess(@NotNull Level level, @NotNull RandomSource random, @NotNull BlockPos pos, @NotNull BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(@NotNull ServerLevel level, @NotNull RandomSource random, @NotNull BlockPos pos, @NotNull BlockState state) {
        this.growCrops(level, pos, state);
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE, FACING);
    }

    // Bush Block

    @NotNull
    public BlockState updateShape(BlockState state, @NotNull Direction facing, @NotNull BlockState facingState, @NotNull LevelAccessor level, @NotNull BlockPos currentPos, @NotNull BlockPos facingPos) {
        return !state.canSurvive(level, currentPos) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, facing, facingState, level, currentPos, facingPos);
    }

    public boolean propagatesSkylightDown(BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos) {
        return state.getFluidState().isEmpty();
    }

    public boolean isPathfindable(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull PathComputationType type) {
        return type == PathComputationType.AIR && !this.hasCollision || super.isPathfindable(state, level, pos, type);
    }

    @Override
    public BlockState getPlant(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() != this) return defaultBlockState();
        return state;
    }

    @org.jetbrains.annotations.Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return new CreepSporeBlockEntity(pos, state);
    }

    @NotNull
    @Override
    public RenderShape getRenderShape(@NotNull BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    static {
        AGE = BlockStateProperties.AGE_3;
        SHAPE_BY_AGE = new VoxelShape[]{
                Block.box(6.0F, 0.0F, 6.0F, 10.0F, 3.0F, 10.0F),
                Block.box(4.0F, 0.0F, 4.0F, 12.0F, 9.0F, 12.0F),
                Block.box(4.0F, 0.0F, 4.0F, 12.0F, 16.0F, 12.0F),
                Block.box(4.0F, 0.0F, 4.0F, 12.0F, 16.0F, 12.0F)
        };
        FACING = HorizontalDirectionalBlock.FACING;
    }
}