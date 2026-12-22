package com.cherrybxrry.inflatablemobgirls.datagen.loot;

import com.cherrybxrry.inflatablemobgirls.block.ModBlocks;
import com.cherrybxrry.inflatablemobgirls.block.custom.CreepSporeBlock;
import com.cherrybxrry.inflatablemobgirls.item.ModItems;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyNameFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class ModBlockLootTables extends BlockLootSubProvider {
    public ModBlockLootTables() {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags());
    }

    @Override
    protected void generate() {
        dropSelf(ModBlocks.CREEPSHROOM_BLOCK.get());
        dropSelf(ModBlocks.NETHER_VENT.get());

        add(ModBlocks.CREEPER_GIRL_HEAD_BLOCK.get(), this::createMobSkullDrop);
        add(ModBlocks.HUGE_CREEPSHROOM_BLOCK.get(), createMushroomBlockDrop(ModBlocks.HUGE_CREEPSHROOM_BLOCK.get(),
                ModBlocks.CREEPSHROOM_BLOCK.get()));
        add(ModBlocks.HUGE_CREEPSHROOM_STEM_BLOCK.get(), createMushroomBlockDrop(ModBlocks.HUGE_CREEPSHROOM_STEM_BLOCK.get(),
                ModBlocks.CREEPSHROOM_BLOCK.get()));
        add(ModBlocks.POTTED_CREEPSHROOM.get(), createPotFlowerItemTable(ModBlocks.CREEPSHROOM_BLOCK.get()));

        LootItemCondition.Builder creepsporePlantConditions = LootItemBlockStatePropertyCondition
                .hasBlockStateProperties(ModBlocks.CREEPSPORE_BLOCK.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(CreepSporeBlock.AGE, 4));
        add(ModBlocks.CREEPSPORE_BLOCK.get(), createCropDrops(ModBlocks.CREEPSPORE_BLOCK.get(),
                Blocks.AIR.asItem(), ModItems.CREEPSPORE.get(), creepsporePlantConditions));
    }

    private LootTable.Builder createMobSkullDrop(Block block) {
        return LootTable.lootTable()
                .withPool(
                        this.applyExplosionCondition(
                                block,
                                LootPool.lootPool()
                                        .setRolls(ConstantValue.exactly(1.0F))
                                        .add(
                                                LootItem.lootTableItem(block)
                                                        .apply(
                                                                CopyNameFunction.copyName(
                                                                        CopyNameFunction.NameSource.BLOCK_ENTITY
                                                                )
                                                        )
                                        )
                        )
                );
    }

    @Override
    protected @NotNull Iterable<Block> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream().map(RegistryObject::get)::iterator;
    }
}
