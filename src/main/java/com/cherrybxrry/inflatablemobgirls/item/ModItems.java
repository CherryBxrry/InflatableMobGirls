package com.cherrybxrry.inflatablemobgirls.item;

import com.cherrybxrry.inflatablemobgirls.block.ModBlocks;
import com.cherrybxrry.inflatablemobgirls.entity.ModEntities;
import com.cherrybxrry.inflatablemobgirls.item.client.renderer.CreeperGirlHeadISTER;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

import static com.cherrybxrry.inflatablemobgirls.InflatableMobGirls.MOD_ID;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);

    public static final RegistryObject<Item> CREEPSPORE = ITEMS.register("creepspore",
            () -> new ItemNameBlockItem(ModBlocks.CREEPSPORE_BLOCK.get(),
                    new Item.Properties()));

    public static final RegistryObject<Item> SOUL_CHOCOLATE = ITEMS.register("soul_chocolate",
            () -> new Item(new Item.Properties().food(ModFoods.SOUL_CHOCOLATE)));

    public static final RegistryObject<Item> BELLOWS = ITEMS.register("bellows",
            () -> new Item(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<ForgeSpawnEggItem> CREEPER_GIRL_SPAWN_EGG = ITEMS.register("creeper_girl_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.CREEPER_GIRL, 0x119600, 0x81b500,
                    new Item.Properties()));

    public static final RegistryObject<ForgeSpawnEggItem> CREEPER_GIRL_MINION_SPAWN_EGG = ITEMS.register("creeper_girl_minion_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.CREEPER_GIRL_MINION, 0x16ad01, 0xa1f504,
                    new Item.Properties()));

    public static final RegistryObject<ForgeSpawnEggItem> BLAZE_GIRL_SPAWN_EGG = ITEMS.register("blaze_girl_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.BLAZE_GIRL, 0x8b3401, 0xfc9600,
                    new Item.Properties()));

    public static final RegistryObject<ForgeSpawnEggItem> GHAST_GIRL_SPAWN_EGG = ITEMS.register("ghast_girl_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.GHAST_GIRL, 0xfbf8f4, 0xd8c2b1,
                    new Item.Properties()));

    public static final RegistryObject<ForgeSpawnEggItem> ENDER_GIRL_SPAWN_EGG = ITEMS.register("ender_girl_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.ENDER_GIRL, 0x1e1b1d, 0x120d0f,
                    new Item.Properties()));

    public static final RegistryObject<Item> CREEPER_GIRL_HEAD = ITEMS.register("creeper_girl_head",
            () -> new StandingAndWallBlockItem(ModBlocks.CREEPER_GIRL_HEAD_BLOCK.get(), ModBlocks.CREEPER_GIRL_WALL_HEAD_BLOCK.get(),
                    (new Item.Properties()).rarity(Rarity.UNCOMMON), Direction.DOWN) {
                @OnlyIn(Dist.CLIENT)
                @Override
                public void initializeClient(@NotNull Consumer<IClientItemExtensions> consumer) {
                    consumer.accept(new IClientItemExtensions() {
                        private final BlockEntityWithoutLevelRenderer renderer = new CreeperGirlHeadISTER();

                        @Override
                        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                            return renderer;
                        }
                    });
                }
            });

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
