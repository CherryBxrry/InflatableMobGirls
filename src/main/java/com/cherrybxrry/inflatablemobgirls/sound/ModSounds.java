package com.cherrybxrry.inflatablemobgirls.sound;

import com.cherrybxrry.inflatablemobgirls.util.SafeResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import static com.cherrybxrry.inflatablemobgirls.InflatableMobGirls.MOD_ID;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, MOD_ID);

    public static final RegistryObject<SoundEvent> CREEPER_GIRL_INFLATE =
            registerSoundEvent("creeper_girl_inflate");
    public static final RegistryObject<SoundEvent> CREEPER_GIRL_DEFLATE =
            registerSoundEvent("creeper_girl_deflate");
    public static final RegistryObject<SoundEvent> CREEPER_GIRL_POPPING =
            registerSoundEvent("creeper_girl_popping");
    public static final RegistryObject<SoundEvent> CREEPER_GIRL_POPPING_CHARGED =
            registerSoundEvent("creeper_girl_popping_charged");
    public static final RegistryObject<SoundEvent> CREEPER_GIRL_BELLY_AMBIENCE1 =
            registerSoundEvent("creeper_girl_belly_ambience1");
    public static final RegistryObject<SoundEvent> CREEPER_GIRL_BELLY_AMBIENCE2 =
            registerSoundEvent("creeper_girl_belly_ambience2");

    public static final RegistryObject<SoundEvent> CREEPER_GIRL_MINION_INFLATE =
            registerSoundEvent("creeper_girl_minion_inflate");
    public static final RegistryObject<SoundEvent> CREEPER_GIRL_MINION_DEFLATE =
            registerSoundEvent("creeper_girl_minion_deflate");
    public static final RegistryObject<SoundEvent> CREEPER_GIRL_MINION_POPPING =
            registerSoundEvent("creeper_girl_minion_popping");
    public static final RegistryObject<SoundEvent> CREEPER_GIRL_MINION_BELLY_AMBIENCE =
            registerSoundEvent("creeper_girl_minion_belly_ambience");
    public static final RegistryObject<SoundEvent> GHAST_GIRL_INFLATE_PUMP1 =
            registerSoundEvent("ghast_girl_inflate_pump1");
    public static final RegistryObject<SoundEvent> GHAST_GIRL_INFLATE_PUMP2 =
            registerSoundEvent("ghast_girl_inflate_pump2");
    public static final RegistryObject<SoundEvent> GHAST_GIRL_INFLATE_PUMP3 =
            registerSoundEvent("ghast_girl_inflate_pump3");
    public static final RegistryObject<SoundEvent> GHAST_GIRL_INFLATE_VENT1 =
            registerSoundEvent("ghast_girl_inflate_vent1");
    public static final RegistryObject<SoundEvent> GHAST_GIRL_INFLATE_VENT2 =
            registerSoundEvent("ghast_girl_inflate_vent2");
    public static final RegistryObject<SoundEvent> GHAST_GIRL_INFLATE_VENT3 =
            registerSoundEvent("ghast_girl_inflate_vent3");
    public static final RegistryObject<SoundEvent> GHAST_GIRL_BELLY_AMBIENCE =
            registerSoundEvent("ghast_girl_belly_ambience");

    private static RegistryObject<SoundEvent> registerSoundEvent(String name) {
        ResourceLocation id = SafeResourceLocation.of(MOD_ID, name);
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(id));
    }
    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}
