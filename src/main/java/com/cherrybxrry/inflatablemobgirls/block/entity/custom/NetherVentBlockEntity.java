package com.cherrybxrry.inflatablemobgirls.block.entity.custom;

import com.cherrybxrry.inflatablemobgirls.block.custom.NetherVentBlock;
import com.cherrybxrry.inflatablemobgirls.block.entity.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import static com.cherrybxrry.inflatablemobgirls.block.custom.NetherVentBlock.HIGH_PRESSURE;

public class NetherVentBlockEntity extends BlockEntity {
    private static final double LAUNCH_STRENGTH = 0.25;
    private static final double LAUNCH_RANGE = 7;
    public NetherVentBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.NETHER_VENT_BLOCK_ENTITY.get(), pos, state);
    }

    public static <E extends BlockEntity> void particleTick(Level level, BlockPos pos, BlockState state, E e) {
        RandomSource random = level.random;
        boolean isHighPressure = state.getValue(HIGH_PRESSURE);

        float spawnProbability = isHighPressure ? 0.4F : 0.11F;

        if (random.nextFloat() < spawnProbability) {
            for(int i = 0; i < random.nextInt(2) + 2; ++i) {
                NetherVentBlock.makeParticles(level, pos.above(), isHighPressure);
            }
        }

        if (isHighPressure) {
            for (Entity entity : level.getEntitiesOfClass(LivingEntity.class, getAABB(pos))) {
                Vec3 movement = entity.getDeltaMovement();
                double dy = Math.max(LAUNCH_STRENGTH, movement.y + LAUNCH_STRENGTH);

                entity.setDeltaMovement(movement.x, dy, movement.z);
            }
        }
    }

    private static AABB getAABB(BlockPos blockPos) {
        return new AABB(blockPos).expandTowards(0, LAUNCH_RANGE, 0);
    }
}
