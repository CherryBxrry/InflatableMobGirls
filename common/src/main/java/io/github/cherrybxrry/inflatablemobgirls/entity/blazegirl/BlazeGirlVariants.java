package io.github.cherrybxrry.inflatablemobgirls.entity.blazegirl;

import io.github.cherrybxrry.inflatablemobgirls.Constants;
import io.github.cherrybxrry.inflatablemobgirls.init.ModRegistries;
import net.minecraft.core.ClientAsset;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.variant.BiomeCheck;
import net.minecraft.world.entity.variant.SpawnPrioritySelectors;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

public class BlazeGirlVariants {
    public static final ResourceKey<BlazeGirlVariant> WASTES = createKey("wastes");
    public static final ResourceKey<BlazeGirlVariant> SOUL_FIRE = createKey("soul_fire");
    public static final ResourceKey<BlazeGirlVariant> DEFAULT = WASTES;

    private static ResourceKey<BlazeGirlVariant> createKey(String name) {
        return ResourceKey.create(ModRegistries.BLAZE_GIRL_VARIANT, Constants.id(name));
    }

    private static void register(BootstrapContext<BlazeGirlVariant> context, ResourceKey<BlazeGirlVariant> name, String fileName, ResourceKey<Biome> spawnBiome) {
        register(context, name, fileName, highPrioBiome(HolderSet.direct(context.lookup(Registries.BIOME).getOrThrow(spawnBiome))));
    }

    private static void register(BootstrapContext<BlazeGirlVariant> context, ResourceKey<BlazeGirlVariant> name, String fileName, TagKey<Biome> spawnBiome) {
        register(context, name, fileName, highPrioBiome(context.lookup(Registries.BIOME).getOrThrow(spawnBiome)));
    }

    private static SpawnPrioritySelectors highPrioBiome(HolderSet<Biome> biomes) {
        return SpawnPrioritySelectors.single(new BiomeCheck(biomes), 1);
    }

    private static void register(BootstrapContext<BlazeGirlVariant> context, ResourceKey<BlazeGirlVariant> name, String fileName, SpawnPrioritySelectors selectors) {
        context.register(
                name,
                new BlazeGirlVariant(
                        new ClientAsset.ResourceTexture(
                                Constants.id("entity/blaze_girl/" + fileName)
                        ),
                        selectors
                )
        );
    }

    public static void bootstrap(BootstrapContext<BlazeGirlVariant> context) {
        register(context, WASTES, "blaze_girl", SpawnPrioritySelectors.fallback(0));
        register(context, SOUL_FIRE, "blaze_girl_soul_fire", Biomes.SOUL_SAND_VALLEY);
    }
}
