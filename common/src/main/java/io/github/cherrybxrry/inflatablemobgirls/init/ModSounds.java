package io.github.cherrybxrry.inflatablemobgirls.init;

import io.github.cherrybxrry.inflatablemobgirls.Constants;
import io.github.cherrybxrry.inflatablemobgirls.platform.Services;
import io.github.cherrybxrry.inflatablemobgirls.platform.util.RegistryHandle;
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {
    private ModSounds() {
        throw new UnsupportedOperationException("This class is a registry class");
    }

    public static void load() {
        Constants.LOG.info(Constants.REGISTRY_MARKER, "Registering Mod Sounds");
    }

    // TODO: Add blaze girl sounds

    // Blaze Girl
    public static final RegistryHandle<SoundEvent> BLAZE_GIRL_AMBIENT =
            Services.REGISTRY.registerSoundEvent("entity.blaze_girl.ambient");
    public static final RegistryHandle<SoundEvent> BLAZE_GIRL_BELLY_AMBIENT =
            Services.REGISTRY.registerSoundEvent("entity.blaze_girl.belly.ambient");
    public static final RegistryHandle<SoundEvent> BLAZE_GIRL_BURN =
            Services.REGISTRY.registerSoundEvent("entity.blaze_girl.burn");
    public static final RegistryHandle<SoundEvent> BLAZE_GIRL_DEATH =
            Services.REGISTRY.registerSoundEvent("entity.blaze_girl.death");
    public static final RegistryHandle<SoundEvent> BLAZE_GIRL_INFLATE =
            Services.REGISTRY.registerSoundEvent("entity.blaze_girl.inflate");
    public static final RegistryHandle<SoundEvent> BLAZE_GIRL_SHOOT =
            Services.REGISTRY.registerSoundEvent("entity.blaze_girl.shoot");

    // Creeper Girl
    public static final RegistryHandle<SoundEvent> CREEPER_GIRL_BELLY_AMBIENT_MINION =
            Services.REGISTRY.registerSoundEvent("entity.creeper_girl_minion.belly.ambient");
    public static final RegistryHandle<SoundEvent> CREEPER_GIRL_INFLATE_MINION =
            Services.REGISTRY.registerSoundEvent("entity.creeper_girl_minion.inflate");
    public static final RegistryHandle<SoundEvent> CREEPER_GIRL_DEFLATE_MINION =
            Services.REGISTRY.registerSoundEvent("entity.creeper_girl_minion.deflate");
    public static final RegistryHandle<SoundEvent> CREEPER_GIRL_POP_MINION =
            Services.REGISTRY.registerSoundEvent("entity.creeper_girl_minion.pop");

    public static final RegistryHandle<SoundEvent> CREEPER_GIRL_BELLY_AMBIENT1 =
            Services.REGISTRY.registerSoundEvent("entity.creeper_girl.belly.ambient1");
    public static final RegistryHandle<SoundEvent> CREEPER_GIRL_BELLY_AMBIENT2 =
            Services.REGISTRY.registerSoundEvent("entity.creeper_girl.belly.ambient2");
    public static final RegistryHandle<SoundEvent> CREEPER_GIRL_CHARGED_POP =
            Services.REGISTRY.registerSoundEvent("entity.creeper_girl.charged.pop");
    public static final RegistryHandle<SoundEvent> CREEPER_GIRL_INFLATE =
            Services.REGISTRY.registerSoundEvent("entity.creeper_girl.inflate");
    public static final RegistryHandle<SoundEvent> CREEPER_GIRL_DEFLATE =
            Services.REGISTRY.registerSoundEvent("entity.creeper_girl.deflate");
    public static final RegistryHandle<SoundEvent> CREEPER_GIRL_POP =
            Services.REGISTRY.registerSoundEvent("entity.creeper_girl.pop");

    // Ghast Girl
    public static final RegistryHandle<SoundEvent> GHAST_GIRL_AMBIENT =
            Services.REGISTRY.registerSoundEvent("entity.ghast_girl.ambient");
    public static final RegistryHandle<SoundEvent> GHAST_GIRL_BELLY_AMBIENT =
            Services.REGISTRY.registerSoundEvent("entity.ghast_girl.belly.ambient");
    public static final RegistryHandle<SoundEvent> GHAST_GIRL_DEATH =
            Services.REGISTRY.registerSoundEvent("entity.ghast_girl.death");
    public static final RegistryHandle<SoundEvent> GHAST_GIRL_HURT =
            Services.REGISTRY.registerSoundEvent("entity.ghast_girl.hurt");
    public static final RegistryHandle<SoundEvent> GHAST_GIRL_INFLATE_PUMP1 =
            Services.REGISTRY.registerSoundEvent("entity.ghast_girl.inflate.pump1");
    public static final RegistryHandle<SoundEvent> GHAST_GIRL_INFLATE_PUMP2 =
            Services.REGISTRY.registerSoundEvent("entity.ghast_girl.inflate.pump2");
    public static final RegistryHandle<SoundEvent> GHAST_GIRL_INFLATE_PUMP3 =
            Services.REGISTRY.registerSoundEvent("entity.ghast_girl.inflate.pump3");
    public static final RegistryHandle<SoundEvent> GHAST_GIRL_INFLATE_VENT1 =
            Services.REGISTRY.registerSoundEvent("entity.ghast_girl.inflate.vent1");
    public static final RegistryHandle<SoundEvent> GHAST_GIRL_INFLATE_VENT2 =
            Services.REGISTRY.registerSoundEvent("entity.ghast_girl.inflate.vent2");
    public static final RegistryHandle<SoundEvent> GHAST_GIRL_INFLATE_VENT3 =
            Services.REGISTRY.registerSoundEvent("entity.ghast_girl.inflate.vent3");
    public static final RegistryHandle<SoundEvent> GHAST_GIRL_SCREAM =
            Services.REGISTRY.registerSoundEvent("entity.ghast_girl.scream");
    public static final RegistryHandle<SoundEvent> GHAST_GIRL_SHOOT =
            Services.REGISTRY.registerSoundEvent("entity.ghast_girl.shoot");
    public static final RegistryHandle<SoundEvent> GHAST_GIRL_WARN =
            Services.REGISTRY.registerSoundEvent("entity.ghast_girl.warn");
}
