package com.cherrybxrry.inflatablemobgirls;

import com.cherrybxrry.inflatablemobgirls.block.ModBlocks;
import com.cherrybxrry.inflatablemobgirls.block.entity.ModBlockEntities;
import com.cherrybxrry.inflatablemobgirls.datagen.worldgen.ModFeatures;
import com.cherrybxrry.inflatablemobgirls.entity.ModEntities;
import com.cherrybxrry.inflatablemobgirls.item.ModCreativeModeTabs;
import com.cherrybxrry.inflatablemobgirls.item.ModItems;
import com.cherrybxrry.inflatablemobgirls.sound.ModSounds;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;

@SuppressWarnings("removal")
@Mod(InflatableMobGirls.MOD_ID)
public class InflatableMobGirls {
    // Define mod id in a common place for everything to reference
    public static final String MOD_ID = "inflatablemobgirls";
    // Directly reference a slf4j logger
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Marker REGISTRY_MARKER = MarkerFactory.getMarker("REGISTRIES");

    public InflatableMobGirls() {
        IEventBus modEventBus =  FMLJavaModLoadingContext.get().getModEventBus();

        LOGGER.info(REGISTRY_MARKER, "Registering Inflatable Mob Girl Blocks");
        ModBlocks.register(modEventBus);

        LOGGER.info(REGISTRY_MARKER, "Registering Inflatable Mob Girl Items");
        ModItems.register(modEventBus);

        LOGGER.info(REGISTRY_MARKER, "Registering Inflatable Mob Girl Block Entities");
        ModBlockEntities.register(modEventBus);

        LOGGER.info(REGISTRY_MARKER, "Registering Inflatable Mob Girl Entities");
        ModEntities.register(modEventBus);

        LOGGER.info(REGISTRY_MARKER, "Registering Inflatable Mob Girl Sounds");
        ModSounds.register(modEventBus);

        LOGGER.info(REGISTRY_MARKER, "Registering Inflatable Mob Girl Features");
        ModFeatures.register(modEventBus);

        LOGGER.info(REGISTRY_MARKER, "Registering Inflatable Mob Girl Tabs");
        ModCreativeModeTabs.register(modEventBus);

        MinecraftForge.EVENT_BUS.register(this);
    }
}
