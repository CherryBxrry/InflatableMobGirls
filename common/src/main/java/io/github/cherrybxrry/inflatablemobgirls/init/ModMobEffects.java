package io.github.cherrybxrry.inflatablemobgirls.init;

import io.github.cherrybxrry.inflatablemobgirls.Constants;
import io.github.cherrybxrry.inflatablemobgirls.effect.InflationEffect;
import io.github.cherrybxrry.inflatablemobgirls.platform.Services;
import io.github.cherrybxrry.inflatablemobgirls.platform.util.RegistryHandle;
import net.minecraft.world.effect.MobEffect;

public final class ModMobEffects {
    private ModMobEffects() {
        throw new UnsupportedOperationException("This class is a registry class");
    }

    public static void load() {
        Constants.LOG.info(Constants.REGISTRY_MARKER, "Registering Mod Mob Effects");
    }

    public static final RegistryHandle<MobEffect> INFLATION = Services.REGISTRY.registerMobEffect(
            "inflation",
            new InflationEffect()
    );
}
