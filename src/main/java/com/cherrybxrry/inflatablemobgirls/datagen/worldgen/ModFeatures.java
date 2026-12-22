package com.cherrybxrry.inflatablemobgirls.datagen.worldgen;

import com.cherrybxrry.inflatablemobgirls.datagen.worldgen.feature.mushroom.HugeCreepshroomFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.HugeMushroomFeatureConfiguration;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import static com.cherrybxrry.inflatablemobgirls.InflatableMobGirls.MOD_ID;

public class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, MOD_ID);

    public static final RegistryObject<Feature<HugeMushroomFeatureConfiguration>> HUGE_CREEPSHROOM = FEATURES.register(
            "huge_creepshroom", () -> new HugeCreepshroomFeature(HugeMushroomFeatureConfiguration.CODEC));

    public static void register(IEventBus eventBus) {
        FEATURES.register(eventBus);
    }
}
