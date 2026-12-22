package com.cherrybxrry.inflatablemobgirls.item;

import com.cherrybxrry.inflatablemobgirls.block.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import static com.cherrybxrry.inflatablemobgirls.InflatableMobGirls.MOD_ID;

public class ModCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final RegistryObject<CreativeModeTab> ITEMS_TAB = CREATIVE_MODE_TABS
            .register("items_tab", () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.SOUL_CHOCOLATE.get()))
                    .title(Component.translatable("creativemodetab.inflatablemobgirls_items_tab"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept(ModItems.CREEPSPORE.get());
                        output.accept(ModItems.BELLOWS.get());
                        output.accept(ModItems.SOUL_CHOCOLATE.get());

                        output.accept(ModBlocks.CREEPSHROOM_BLOCK.get());
                        output.accept(ModBlocks.HUGE_CREEPSHROOM_BLOCK.get());
                        output.accept(ModBlocks.HUGE_CREEPSHROOM_STEM_BLOCK.get());
                        output.accept(ModBlocks.NETHER_VENT.get());

                        output.accept(ModItems.CREEPER_GIRL_HEAD.get());
                    })
                    .build());

    public static final RegistryObject<CreativeModeTab> MOBS_TAB = CREATIVE_MODE_TABS
            .register("mobs_tab", () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.CREEPER_GIRL_SPAWN_EGG.get()))
                    .title(Component.translatable("creativemodetab.inflatablemobgirls_mobs_tab"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept(ModItems.CREEPER_GIRL_SPAWN_EGG.get());
                        output.accept(ModItems.CREEPER_GIRL_MINION_SPAWN_EGG.get());
                        output.accept(ModItems.BLAZE_GIRL_SPAWN_EGG.get());
                        output.accept(ModItems.GHAST_GIRL_SPAWN_EGG.get());
                        output.accept(ModItems.ENDER_GIRL_SPAWN_EGG.get());
                    })
                    .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
