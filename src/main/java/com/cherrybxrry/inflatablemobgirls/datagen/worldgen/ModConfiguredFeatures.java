package com.cherrybxrry.inflatablemobgirls.datagen.worldgen;

import com.cherrybxrry.inflatablemobgirls.block.ModBlocks;
import com.cherrybxrry.inflatablemobgirls.util.SafeResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.data.worldgen.features.FeatureUtils;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.HugeMushroomFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

import java.util.List;

import static com.cherrybxrry.inflatablemobgirls.InflatableMobGirls.MOD_ID;

public class ModConfiguredFeatures {
    public static final ResourceKey<ConfiguredFeature<?, ?>> HUGE_CREEPSHROOM_KEY = registerKey("huge_creepshroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CREEPSHROOM_KEY = registerKey("creepshroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> NETHER_VENT_KEY = registerKey("nether_vent");

    public static void bootstrap(BootstapContext<ConfiguredFeature<?, ?>> context) {

        register(context, HUGE_CREEPSHROOM_KEY, ModFeatures.HUGE_CREEPSHROOM.get(), new HugeMushroomFeatureConfiguration(
                BlockStateProvider.simple(ModBlocks.HUGE_CREEPSHROOM_BLOCK.get().defaultBlockState()),
                BlockStateProvider.simple(ModBlocks.HUGE_CREEPSHROOM_STEM_BLOCK.get().defaultBlockState()), 2));

        register(context, CREEPSHROOM_KEY, Feature.RANDOM_PATCH, FeatureUtils.simplePatchConfiguration(
                Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(
                        ModBlocks.CREEPSHROOM_BLOCK.get()))));

        register(
                context,
                NETHER_VENT_KEY,
                Feature.RANDOM_PATCH,
                new RandomPatchConfiguration(16, 7, 3, PlacementUtils.filtered(
                        Feature.SIMPLE_BLOCK,
                        new SimpleBlockConfiguration(BlockStateProvider.simple(ModBlocks.NETHER_VENT.get())),
                        BlockPredicate.allOf(
                                BlockPredicate.matchesBlocks(new BlockPos(0, -1, 0), List.of(Blocks.NETHERRACK, Blocks.MAGMA_BLOCK)),
                                BlockPredicate.matchesBlocks(new BlockPos(0, 0, 0), List.of(Blocks.AIR))
                        )
                )));
    }

    public static ResourceKey<ConfiguredFeature<?, ?>> registerKey(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, SafeResourceLocation.of(MOD_ID, name));
    }

    private static <FC extends FeatureConfiguration, F extends Feature<FC>> void register(
            BootstapContext<ConfiguredFeature<?, ?>> context, ResourceKey<ConfiguredFeature<?, ?>> key,
            F feature, FC configuration) {
        context.register(key, new ConfiguredFeature<>(feature, configuration));
    }
}
