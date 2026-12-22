package com.cherrybxrry.inflatablemobgirls.datagen.advancement;

import com.cherrybxrry.inflatablemobgirls.entity.ModEntities;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.FrameType;
import net.minecraft.advancements.critereon.DamageSourcePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.KilledTrigger;
import net.minecraft.advancements.critereon.TagPredicate;
import net.minecraft.advancements.critereon.UsingItemTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.common.data.ForgeAdvancementProvider;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public class ModAdvancements implements ForgeAdvancementProvider.AdvancementGenerator {
    @Override
    public void generate(
            HolderLookup.@NotNull Provider registries,
            @NotNull Consumer<Advancement> saver,
            @NotNull ExistingFileHelper existingFileHelper
    ) {
        generateAdventureAdvancements(saver);
        generateNetherAdvancements(saver);
    }

    private static void generateAdventureAdvancements(Consumer<Advancement> saver) {

        Advancement.Builder.advancement()
                .parent(AdvancementSubProvider.createPlaceholder(
                        ResourceLocation.withDefaultNamespace("adventure/spyglass_at_parrot").toString()
                ))
                .display(
                        Items.SPYGLASS,
                        Component.translatable("advancements.inflatablemobgirls.adventure.spyglass_at_ghast_girl.title"),
                        Component.translatable("advancements.inflatablemobgirls.adventure.spyglass_at_ghast_girl.description"),
                        null,
                        FrameType.TASK,
                        true,
                        true,
                        false
                )
                .addCriterion(
                        "spyglass_at_ghast_girl",
                        lookAtThroughItem(
                                EntityPredicate.Builder.entity()
                                        .of(ModEntities.GHAST_GIRL.get()),
                                ItemPredicate.Builder.item()
                                        .of(Items.SPYGLASS)
                        )
                )
                .save(saver, ResourceLocation.withDefaultNamespace("adventure/spyglass_at_ghast_girl").toString());
    }

    private static UsingItemTrigger.TriggerInstance lookAtThroughItem(
            EntityPredicate.Builder lookingAt,
            ItemPredicate.Builder with
    ) {
        return UsingItemTrigger.TriggerInstance.lookingAt(lookingAt, with);
    }

    private static void generateNetherAdvancements(Consumer<Advancement> saver) {

        Advancement.Builder.advancement()
                .parent(AdvancementSubProvider.createPlaceholder(
                        ResourceLocation.withDefaultNamespace("nether/root").toString()
                ))
                .display(
                        Items.FIRE_CHARGE,
                        Component.translatable("advancements.inflatablemobgirls.nether.oh_the_humanity.title"),
                        Component.translatable("advancements.inflatablemobgirls.nether.oh_the_humanity.description"),
                        null,
                        FrameType.CHALLENGE,
                        true,
                        true,
                        false
                )
                .rewards(AdvancementRewards.Builder.experience(50))
                .addCriterion(
                        "killed_ghast_girl",
                        KilledTrigger.TriggerInstance.playerKilledEntity(
                                EntityPredicate.Builder.entity()
                                        .of(ModEntities.GHAST_GIRL.get()),
                                DamageSourcePredicate.Builder.damageType()
                                        .tag(TagPredicate.is(DamageTypeTags.IS_PROJECTILE))
                                        .direct(EntityPredicate.Builder.entity().of(EntityType.FIREBALL))
                        )
                )
                .save(saver, ResourceLocation.withDefaultNamespace("nether/oh_the_humanity").toString());
    }
}