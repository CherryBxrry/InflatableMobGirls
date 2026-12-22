package com.cherrybxrry.inflatablemobgirls.datagen.worldgen;

import com.cherrybxrry.inflatablemobgirls.util.SafeResourceLocation;
import com.google.common.collect.ImmutableList;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.*;

import javax.annotation.Nullable;
import java.util.List;

import static com.cherrybxrry.inflatablemobgirls.InflatableMobGirls.MOD_ID;

public class ModPlacedFeatures {

    public static final ResourceKey<PlacedFeature> NETHER_VENT_PLACED_KEY = createKey("nether_vent_placed");
    public static final ResourceKey<PlacedFeature> CREEPSHROOM_PLACED_KEY = createKey("creepshroom_placed");

    public static void bootstrap(BootstapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);

        register(context, NETHER_VENT_PLACED_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.NETHER_VENT_KEY),
                List.of(
                        CountPlacement.of(UniformInt.of(0, 5)),
                        InSquarePlacement.spread(),
                        PlacementUtils.RANGE_4_4,
                        BiomeFilter.biome()
                ));

        register(context, CREEPSHROOM_PLACED_KEY, configuredFeatures.getOrThrow(
                ModConfiguredFeatures.CREEPSHROOM_KEY),
                getMushroomPlacement(256, null)
        );
    }

    private static List<PlacementModifier> getMushroomPlacement(int rarity, @Nullable PlacementModifier placement) {
        ImmutableList.Builder<PlacementModifier> builder = ImmutableList.builder();
        if (placement != null) {
            builder.add(placement);
        }

        if (rarity != 0) {
            builder.add(RarityFilter.onAverageOnceEvery(rarity));
        }

        builder.add(InSquarePlacement.spread());
        builder.add(PlacementUtils.HEIGHTMAP);
        builder.add(BiomeFilter.biome());
        return builder.build();
    }

    private static ResourceKey<PlacedFeature> createKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, SafeResourceLocation.of(MOD_ID, name));
    }

    private static void register(BootstapContext<PlacedFeature> context, ResourceKey<PlacedFeature> key,
                                 Holder<ConfiguredFeature<?, ?>> configuration,
                                 List<PlacementModifier> modifiers) {
        context.register(key, new PlacedFeature(configuration, List.copyOf(modifiers)));
    }

    private static void register(BootstapContext<PlacedFeature> context, ResourceKey<PlacedFeature> key,
                                 Holder<ConfiguredFeature<?, ?>> configuration,
                                 PlacementModifier... modifiers) {
        context.register(key, new PlacedFeature(configuration, List.of(modifiers)));
    }
}
