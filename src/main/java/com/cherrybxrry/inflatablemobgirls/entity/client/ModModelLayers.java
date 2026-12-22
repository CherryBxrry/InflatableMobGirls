package com.cherrybxrry.inflatablemobgirls.entity.client;

import com.cherrybxrry.inflatablemobgirls.util.SafeResourceLocation;
import net.minecraft.client.model.geom.ModelLayerLocation;

import static com.cherrybxrry.inflatablemobgirls.InflatableMobGirls.MOD_ID;


public class ModModelLayers {
    // Entities

    // Overworld
    public static final ModelLayerLocation CREEPER_GIRL_LAYER = new ModelLayerLocation(
            SafeResourceLocation.of(MOD_ID, "creeper_girl_layer"), "main");

    public static final ModelLayerLocation CREEPER_GIRL_MINION_LAYER = new ModelLayerLocation(
            SafeResourceLocation.of(MOD_ID, "creeper_girl_minion_layer"), "main");

    // Nether
    public static final ModelLayerLocation BLAZE_GIRL_LAYER = new ModelLayerLocation(
            SafeResourceLocation.of(MOD_ID, "blaze_girl_layer"), "main");

    public static final ModelLayerLocation GHAST_GIRL_LAYER = new ModelLayerLocation(
            SafeResourceLocation.of(MOD_ID, "ghast_girl_layer"), "main");

    // End
    public static final ModelLayerLocation ENDER_GIRL_LAYER = new ModelLayerLocation(
            SafeResourceLocation.of(MOD_ID, "ender_girl_layer"), "main");

    // Block Entities
    public static final ModelLayerLocation CREEP_SPORE_LAYER = new ModelLayerLocation(
            SafeResourceLocation.of(MOD_ID, "creepspore_layer"), "main");

    public static final ModelLayerLocation CREEPER_GIRL_HEAD_LAYER = new ModelLayerLocation(
            SafeResourceLocation.of(MOD_ID, "creeper_girl_head_layer"), "main");
}
