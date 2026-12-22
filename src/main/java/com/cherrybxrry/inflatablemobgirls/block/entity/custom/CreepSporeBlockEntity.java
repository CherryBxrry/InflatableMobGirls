package com.cherrybxrry.inflatablemobgirls.block.entity.custom;

import com.cherrybxrry.inflatablemobgirls.block.entity.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CreepSporeBlockEntity extends BlockEntity {
    @Nullable
    private UUID ownerUUID = null;
    protected final Map<String, AnimationState> animStates = new HashMap<>();
    public CreepSporeBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(ModBlockEntities.CREEPSPORE_BLOCK_ENTITY.get(), pPos, pBlockState);
    }

    public AnimationState getAnimState(String key) {
        return animStates.computeIfAbsent(key, k -> new AnimationState());
    }

    public @Nullable UUID getOwnerUUID() {
        return this.ownerUUID;
    }

    public void setOwnerUUID(@javax.annotation.Nullable UUID uuid) {
        this.ownerUUID = uuid;
    }


    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        if (tag.hasUUID("ownerUUID")) {
            setOwnerUUID(tag.getUUID("ownerUUID"));
        } else {
            setOwnerUUID(null);
        }
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        if (ownerUUID != null) {
            tag.putUUID("ownerUUID", ownerUUID);
        }
    }
}
