package io.github.cherrybxrry.inflatablemobgirls.datagen;

import io.github.cherrybxrry.inflatablemobgirls.Constants;
import io.github.cherrybxrry.inflatablemobgirls.init.ModSounds;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.common.data.SoundDefinition;
import net.neoforged.neoforge.common.data.SoundDefinitionsProvider;

public class ModSoundDefinitionsProvider extends SoundDefinitionsProvider {
    public ModSoundDefinitionsProvider(PackOutput output) {
        super(output, Constants.MOD_ID);
    }

    @Override
    public void registerSounds() {
        // Overworld
        addSubtitled(ModSounds.CREEPER_GIRL_BELLY_AMBIENT_MINION.id(), definition()
                .with(
                        sound(Constants.id("mob/creeper_girl_minion/belly_ambient1")),
                        sound(Constants.id("mob/creeper_girl_minion/belly_ambient2")),
                        sound(Constants.id("mob/creeper_girl_minion/belly_ambient3")),
                        sound(Constants.id("mob/creeper_girl_minion/belly_ambient4"))
                ));
        addSubtitled(ModSounds.CREEPER_GIRL_DEFLATE_MINION.id(), definition()
                .with(
                        sound(Constants.id("mob/creeper_girl_minion/deflate"))
                ));
        addSubtitled(ModSounds.CREEPER_GIRL_INFLATE_MINION.id(), definition()
                .with(
                        sound(Constants.id("mob/creeper_girl_minion/inflate"))
                ));
        addSubtitled(ModSounds.CREEPER_GIRL_POP_MINION.id(), definition()
                .with(
                        sound(Constants.id("mob/creeper_girl_minion/pop"))
                ));

        addSubtitled(ModSounds.CREEPER_GIRL_BELLY_AMBIENT1.id(), definition()
                .with(
                        sound(Constants.id("mob/creeper_girl/stage1/ambient1")),
                        sound(Constants.id("mob/creeper_girl/stage1/ambient2")),
                        sound(Constants.id("mob/creeper_girl/stage1/ambient3")),
                        sound(Constants.id("mob/creeper_girl/stage1/ambient4"))
                ));
        addSubtitled(ModSounds.CREEPER_GIRL_BELLY_AMBIENT2.id(), definition()
                .with(
                        sound(Constants.id("mob/creeper_girl/stage2/ambient1")),
                        sound(Constants.id("mob/creeper_girl/stage2/ambient2")),
                        sound(Constants.id("mob/creeper_girl/stage2/ambient3"))
                ));
        addSubtitled(ModSounds.CREEPER_GIRL_DEFLATE.id(), definition()
                .with(
                        sound(Constants.id("mob/creeper_girl/deflate"))
                ));
        addSubtitled(ModSounds.CREEPER_GIRL_INFLATE.id(), definition()
                .with(
                        sound(Constants.id("mob/creeper_girl/inflate"))
                ));
        addSubtitled(ModSounds.CREEPER_GIRL_POP.id(), definition()
                .with(
                        sound(Constants.id("mob/creeper_girl/pop"))
                ));
        addSubtitled(ModSounds.CREEPER_GIRL_CHARGED_POP.id(), definition()
                .with(
                        sound(Constants.id("mob/creeper_girl/pop_charged"))
                ));

        // Nether
        addSubtitled(ModSounds.BLAZE_GIRL_AMBIENT.id(), definition() // TODO: all sound files
                .with(
                        sound(Constants.id("mob/blaze_girl/breathe1")),
                        sound(Constants.id("mob/blaze_girl/breathe2")),
                        sound(Constants.id("mob/blaze_girl/breathe3")),
                        sound(Constants.id("mob/blaze_girl/breathe4"))
                ));
        addSubtitled(ModSounds.BLAZE_GIRL_BELLY_AMBIENT.id(), definition()
                .with(
                        sound(Constants.id("mob/blaze_girl/belly_ambient1")),
                        sound(Constants.id("mob/blaze_girl/belly_ambient2")),
                        sound(Constants.id("mob/blaze_girl/belly_ambient3")),
                        sound(Constants.id("mob/blaze_girl/belly_ambient4"))
                ));
        addSubtitled(ModSounds.BLAZE_GIRL_BURN.id(), definition()
                .with(
                        sound(Identifier.withDefaultNamespace("fire/fire"))
                ));
        addSubtitled(ModSounds.BLAZE_GIRL_DEATH.id(), definition()
                .with(
                        sound(Constants.id("mob/blaze_girl/death"))
                ));
        addSubtitled(ModSounds.BLAZE_GIRL_INFLATE.id(), definition()
                .with(
                        sound(Constants.id("mob/blaze_girl/inflate"))
                ));
        addSubtitled(ModSounds.BLAZE_GIRL_SHOOT.id(), definition()
                .with(
                        sound(Identifier.withDefaultNamespace("mob/ghast/fireball4"))
                ));

        addSubtitled(ModSounds.GHAST_GIRL_AMBIENT.id(), definition() // TODO: sound files
                .with(
                        sound(Constants.id("mob/ghast_girl/moan1")),
                        sound(Constants.id("mob/ghast_girl/moan2")),
                        sound(Constants.id("mob/ghast_girl/moan3")),
                        sound(Constants.id("mob/ghast_girl/moan4")),
                        sound(Constants.id("mob/ghast_girl/moan5")),
                        sound(Constants.id("mob/ghast_girl/moan6")),
                        sound(Constants.id("mob/ghast_girl/moan7"))
                ));
        addSubtitled(ModSounds.GHAST_GIRL_BELLY_AMBIENT.id(), definition()
                .with(
                        sound(Constants.id("mob/ghast_girl/belly_ambient1")),
                        sound(Constants.id("mob/ghast_girl/belly_ambient2")),
                        sound(Constants.id("mob/ghast_girl/belly_ambient3")),
                        sound(Constants.id("mob/ghast_girl/belly_ambient4")),
                        sound(Constants.id("mob/ghast_girl/belly_ambient5")),
                        sound(Constants.id("mob/ghast_girl/belly_ambient6"))
                ));
        addSubtitled(ModSounds.GHAST_GIRL_DEATH.id(), definition() // TODO: sound file
                .with(
                        sound(Constants.id("mob/ghast_girl/death"))
                ));
        addSubtitled(ModSounds.GHAST_GIRL_HURT.id(), definition() // TODO: sound files
                .with(
                        sound(Constants.id("mob/ghast_girl/scream1")),
                        sound(Constants.id("mob/ghast_girl/scream2")),
                        sound(Constants.id("mob/ghast_girl/scream3")),
                        sound(Constants.id("mob/ghast_girl/scream4")),
                        sound(Constants.id("mob/ghast_girl/scream5"))
                ));
        addSubtitled(ModSounds.GHAST_GIRL_INFLATE_PUMP1.id(), definition()
                .with(
                        sound(Constants.id("mob/ghast_girl/inflate_pump1"))
                ));
        addSubtitled(ModSounds.GHAST_GIRL_INFLATE_PUMP2.id(), definition()
                .with(
                        sound(Constants.id("mob/ghast_girl/inflate_pump2"))
                ));
        addSubtitled(ModSounds.GHAST_GIRL_INFLATE_PUMP3.id(), definition()
                .with(
                        sound(Constants.id("mob/ghast_girl/inflate_pump3"))
                ));
        addSubtitled(ModSounds.GHAST_GIRL_INFLATE_VENT1.id(), definition()
                .with(
                        sound(Constants.id("mob/ghast_girl/inflate_vent1"))
                ));
        addSubtitled(ModSounds.GHAST_GIRL_INFLATE_VENT2.id(), definition()
                .with(
                        sound(Constants.id("mob/ghast_girl/inflate_vent2"))
                ));
        addSubtitled(ModSounds.GHAST_GIRL_INFLATE_VENT3.id(), definition()
                .with(
                        sound(Constants.id("mob/ghast_girl/inflate_vent3"))
                ));
        add(ModSounds.GHAST_GIRL_SCREAM.id(), definition()
                .with(
                        sound(Identifier.withDefaultNamespace("mob/ghast/affectionate_scream"))
                ));
        addSubtitled(ModSounds.GHAST_GIRL_SHOOT.id(), definition()
                .with(
                        sound(Identifier.withDefaultNamespace("mob/ghast/fireball4"))
                ));
        addSubtitled(ModSounds.GHAST_GIRL_WARN.id(), definition()
                .with(
                        sound(Identifier.withDefaultNamespace("mob/ghast/charge"))
                ));

        // End

    }

    private void addSubtitled(final Identifier soundEvent, final SoundDefinition definition) {
        add(
                soundEvent,
                definition.subtitle("subtitles." + Constants.MOD_ID + "." + soundEvent.getPath())
        );
    }
}
