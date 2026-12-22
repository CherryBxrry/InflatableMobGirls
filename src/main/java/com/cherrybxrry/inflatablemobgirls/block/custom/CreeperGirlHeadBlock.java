package com.cherrybxrry.inflatablemobgirls.block.custom;

import com.cherrybxrry.inflatablemobgirls.block.entity.ModBlockEntities;
import com.cherrybxrry.inflatablemobgirls.block.entity.custom.CreeperGirlHeadBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CreeperGirlHeadBlock extends CustomSkullBlock {
    protected static final VoxelShape CREEPER_GIRL = Block.box(
            3.0D, 0.0D, 3.0D,
            13.0D, 8.0D, 13.0D
    );

    public CreeperGirlHeadBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return CREEPER_GIRL;
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> blockEntityType) {
        if (level.isClientSide) {
            return createTickerHelper(blockEntityType, ModBlockEntities.CREEPER_GIRL_HEAD_BLOCK_ENTITY.get(), CreeperGirlHeadBlockEntity::animation);
        }

        return null;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return new CreeperGirlHeadBlockEntity(pos, state);
    }
}
