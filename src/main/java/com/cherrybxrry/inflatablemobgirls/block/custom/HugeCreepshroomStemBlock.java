package com.cherrybxrry.inflatablemobgirls.block.custom;

import com.cherrybxrry.inflatablemobgirls.block.ModBlocks;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.NotNull;

import java.util.function.BiConsumer;

@SuppressWarnings("deprecation")
public class HugeCreepshroomStemBlock extends RotatedPillarBlock {
    public static final BooleanProperty UP = BooleanProperty.create("up");
    public static final BooleanProperty DOWN = BooleanProperty.create("down");
    public static final BooleanProperty LEFT = BooleanProperty.create("left");
    public static final BooleanProperty RIGHT = BooleanProperty.create("right");

    public HugeCreepshroomStemBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(AXIS, Direction.Axis.Y));
        this.registerDefaultState(this.defaultBlockState().setValue(UP, false)
                .setValue(DOWN, false).setValue(LEFT, false)
                .setValue(RIGHT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS, UP, DOWN, LEFT, RIGHT);
    }

    @Override
    public void neighborChanged(@NotNull BlockState state, Level level, @NotNull BlockPos pos, @NotNull Block block, @NotNull BlockPos neighbour, boolean isMoving) {
        if (level.isClientSide()) return;


        int dx = neighbour.getX() - pos.getX();
        int dy = neighbour.getY() - pos.getY();
        int dz = neighbour.getZ() - pos.getZ();


        BlockState nState = level.getBlockState(neighbour);
        boolean isSame = nState.is(ModBlocks.HUGE_CREEPSHROOM_STEM_BLOCK.get())
                && nState.getValue(AXIS) == state.getValue(AXIS);

        Pair<? extends Property<Boolean>, ? extends Property<Boolean>> horizontal;
        Pair<? extends Property<Boolean>, ? extends Property<Boolean>> vertical;
        int horizonComp, vertComp;

        switch (state.getValue(AXIS)) {
            case X -> {
                // X axis stem: horiz along Z, vert along Y
                horizontal = Pair.of(RIGHT, LEFT);
                vertical  = Pair.of(UP,    DOWN);
                horizonComp = dz;
                vertComp  = dy;
            }
            case Y -> {
                // Y axis stem: horiz along -X, vert along Z
                horizontal = Pair.of(RIGHT, LEFT);
                vertical  = Pair.of(UP,    DOWN);
                horizonComp = -dx;
                vertComp  = dz;
            }
            case Z -> {
                // Z axis stem: horiz along X, vert along Y
                horizontal = Pair.of(RIGHT, LEFT);
                vertical  = Pair.of(UP,    DOWN);
                horizonComp = dx;
                vertComp  = dy;
            }
            default -> {
                return;
            }
        }

        BiConsumer<Property<Boolean>, Boolean> setProp = (prop, value) ->
                level.setBlock(pos, state.setValue(prop, value), 3);

        if (horizonComp > 0) {
            setProp.accept(horizontal.getFirst(), isSame);
        } else if (horizonComp < 0) {
            setProp.accept(horizontal.getSecond(), isSame);
        }

        if (vertComp > 0) {
            setProp.accept(vertical.getFirst(), isSame);
        } else if (vertComp < 0) {
            setProp.accept(vertical.getSecond(), isSame);
        }
    }
}
