package com.cherrybxrry.inflatablemobgirls.block.entity.custom;

import com.cherrybxrry.inflatablemobgirls.block.entity.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class CreeperGirlHeadBlockEntity extends BlockEntity {
    public static final String TAG_NOTE_BLOCK_SOUND = "note_block_sound";
    private ResourceLocation noteBlockSound;
    private int animationTickCount;
    private boolean isAnimating;

    public CreeperGirlHeadBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(ModBlockEntities.CREEPER_GIRL_HEAD_BLOCK_ENTITY.get(), pPos, pBlockState);
    }

    protected void saveAdditional(@NotNull CompoundTag pTag) {
        super.saveAdditional(pTag);

        if (this.noteBlockSound != null) {
            pTag.putString("note_block_sound", this.noteBlockSound.toString());
        }
    }

    public void load(@NotNull CompoundTag pTag) {
        super.load(pTag);

        if (pTag.contains("note_block_sound", 8)) {
            this.noteBlockSound = ResourceLocation.tryParse(pTag.getString(TAG_NOTE_BLOCK_SOUND));
        }
    }

    public static void animation(Level pLevel, BlockPos pPos, BlockState pState, CreeperGirlHeadBlockEntity pBlockEntity) {
        if (pLevel.hasNeighborSignal(pPos)) {
            pBlockEntity.isAnimating = true;
            ++pBlockEntity.animationTickCount;
        } else {
            pBlockEntity.isAnimating = false;
        }
    }

    public float getAnimation(float pPartialTick) {
        return this.isAnimating ? (float)this.animationTickCount + pPartialTick : (float)this.animationTickCount;
    }
}
