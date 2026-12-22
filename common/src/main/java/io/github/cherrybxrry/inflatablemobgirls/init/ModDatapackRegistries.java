package io.github.cherrybxrry.inflatablemobgirls.init;

import io.github.cherrybxrry.inflatablemobgirls.entity.blazegirl.BlazeGirlVariant;
import io.github.cherrybxrry.inflatablemobgirls.entity.creepergirl.CreeperGirlVariant;
import io.github.cherrybxrry.inflatablemobgirls.platform.Services;

public final class ModDatapackRegistries {
    private ModDatapackRegistries() {
        throw new UnsupportedOperationException("This class is a registry class");
    }

    public static void load() {
        Services.DATAPACKS.registerDataPack(
                ModRegistries.BLAZE_GIRL_VARIANT,
                BlazeGirlVariant.DIRECT_CODEC,
                BlazeGirlVariant.NETWORK_CODEC
        );
        Services.DATAPACKS.registerDataPack(
                ModRegistries.CREEPER_GIRL_VARIANT,
                CreeperGirlVariant.DIRECT_CODEC,
                CreeperGirlVariant.NETWORK_CODEC
        );
    }
}
