package com.cherrybxrry.inflatablemobgirls.event;

import com.cherrybxrry.inflatablemobgirls.block.entity.ModBlockEntities;
import com.cherrybxrry.inflatablemobgirls.block.entity.client.model.CreepSporeBEM;
import com.cherrybxrry.inflatablemobgirls.block.entity.client.model.CreeperGirlHeadBEM;
import com.cherrybxrry.inflatablemobgirls.block.entity.client.renderer.CreepSporeBER;
import com.cherrybxrry.inflatablemobgirls.block.entity.client.renderer.CreeperGirlHeadBER;
import com.cherrybxrry.inflatablemobgirls.entity.ModEntities;
import com.cherrybxrry.inflatablemobgirls.entity.client.ModModelLayers;
import com.cherrybxrry.inflatablemobgirls.entity.client.model.*;
import com.cherrybxrry.inflatablemobgirls.entity.client.renderer.*;
import com.cherrybxrry.inflatablemobgirls.util.model.AnimationLoader;
import com.cherrybxrry.inflatablemobgirls.event.listener.GeometryReloadListener;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
import net.minecraft.client.KeyMapping;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;

import static com.cherrybxrry.inflatablemobgirls.InflatableMobGirls.MOD_ID;

@Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModEventBusClientEvents {
    private static final Logger LOGGER = LogUtils.getLogger();

    public static KeyMapping KEY_ASCEND;
    public static KeyMapping KEY_DESCEND;

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {

    }

    @SubscribeEvent
    public static void registerLayer(EntityRenderersEvent.RegisterLayerDefinitions event) {
        // Overworld
        event.registerLayerDefinition(ModModelLayers.CREEPER_GIRL_LAYER, CreeperGirlModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.CREEPER_GIRL_MINION_LAYER, CreeperGirlMinionModel::createBodyLayer);

        // Nether
        event.registerLayerDefinition(ModModelLayers.GHAST_GIRL_LAYER, GhastGirlModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.BLAZE_GIRL_LAYER, BlazeGirlModel::createBodyLayer);

        // End
        event.registerLayerDefinition(ModModelLayers.ENDER_GIRL_LAYER, EnderGirlModel::createBodyLayer);

        // Block Entities
        event.registerLayerDefinition(ModModelLayers.CREEP_SPORE_LAYER, CreepSporeBEM::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.CREEPER_GIRL_HEAD_LAYER, CreeperGirlHeadBEM::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event){
        // =================================
        //     Register Entity Renderers
        // =================================

        // Overworld Girls
        event.registerEntityRenderer(ModEntities.CREEPER_GIRL.get(), CreeperGirlRenderer::new);
        event.registerEntityRenderer(ModEntities.CREEPER_GIRL_MINION.get(), CreeperGirlMinionRenderer::new);

        // Nether Girls
        event.registerEntityRenderer(ModEntities.BLAZE_GIRL.get(), BlazeGirlRenderer::new);
        event.registerEntityRenderer(ModEntities.GHAST_GIRL.get(), GhastGirlRenderer::new);

        // End Girls
        event.registerEntityRenderer(ModEntities.ENDER_GIRL.get(), EnderGirlRenderer::new);

        // =================================
        //  Register Block Entity Renderers
        // =================================

        event.registerBlockEntityRenderer(ModBlockEntities.CREEPSPORE_BLOCK_ENTITY.get(), CreepSporeBER::new);
        event.registerBlockEntityRenderer(ModBlockEntities.CREEPER_GIRL_HEAD_BLOCK_ENTITY.get(), CreeperGirlHeadBER::new);
    }

    @SubscribeEvent
    public static void registerKeybindings(RegisterKeyMappingsEvent event) {
        // =================================
        //       Assign Keymappings
        // =================================

        KEY_ASCEND = new KeyMapping(
                "key.inflatablemobgirls.ascend",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_SPACE,
                "key.category.inflatablemobgirls.inflatablemobgirls"
        );
        KEY_DESCEND = new KeyMapping(
                "key.inflatablemobgirls.descend",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_LEFT_CONTROL,
                "key.category.inflatablemobgirls.inflatablemobgirls"
        );

        // =================================
        //          Register Keys
        // =================================

        event.register(KEY_ASCEND);
        event.register(KEY_DESCEND);
    }

    @SubscribeEvent
    public static void onRegisterClientReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new GeometryReloadListener());
        event.registerReloadListener((ResourceManagerReloadListener) AnimationLoader::loadAnimations);
    }
}
