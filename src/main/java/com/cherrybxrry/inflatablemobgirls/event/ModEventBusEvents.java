package com.cherrybxrry.inflatablemobgirls.event;

import com.cherrybxrry.inflatablemobgirls.block.ModBlocks;
import com.cherrybxrry.inflatablemobgirls.entity.ModEntities;
import com.cherrybxrry.inflatablemobgirls.entity.ModEntityDataSerializers;
import com.cherrybxrry.inflatablemobgirls.entity.custom.*;
import com.cherrybxrry.inflatablemobgirls.network.ModNetwork;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

import static com.cherrybxrry.inflatablemobgirls.InflatableMobGirls.MOD_ID;

@Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEventBusEvents {
    @SubscribeEvent
    public static void commonSetup(final FMLCommonSetupEvent event) {
        ModNetwork.register();
        ModEntityDataSerializers.register();

        event.enqueueWork(() -> {
            ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(
                    ModBlocks.CREEPSHROOM_BLOCK.getId(),
                    ModBlocks.POTTED_CREEPSHROOM);
        });
    }

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        // Overworld Girls
        event.put(ModEntities.CREEPER_GIRL.get(), CreeperGirlEntity.createAttributes().build());
        event.put(ModEntities.CREEPER_GIRL_MINION.get(), CreeperGirlMinionEntity.createAttributes().build());

        // Nether Girls
        event.put(ModEntities.BLAZE_GIRL.get(), BlazeGirlEntity.createAttributes().build());
        event.put(ModEntities.GHAST_GIRL.get(), GhastGirlEntity.createAttributes().build());

        // End Girls
        event.put(ModEntities.ENDER_GIRL.get(), EnderGirlEntity.createAttributes().build());
    }

    @SubscribeEvent
    public static void entitySpawnRestriction(SpawnPlacementRegisterEvent event) {
        // Overworld Girls
        event.register(ModEntities.CREEPER_GIRL.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.WORLD_SURFACE, IMGEntity::checkOverworldIMGSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);

        // Nether Girls
        event.register(ModEntities.BLAZE_GIRL.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, IMGEntity::checkNetherIMGSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);

        event.register(ModEntities.GHAST_GIRL.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, IMGEntity::checkNetherIMGSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);

        // End Girls
        event.register(ModEntities.ENDER_GIRL.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, IMGEntity::checkEndIMGSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
}
