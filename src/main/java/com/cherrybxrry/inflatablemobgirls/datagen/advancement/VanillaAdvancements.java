package com.cherrybxrry.inflatablemobgirls.datagen.advancement;

import com.cherrybxrry.inflatablemobgirls.entity.ModEntities;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.FrameType;
import net.minecraft.advancements.critereon.DamageSourcePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.KilledTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.common.data.ForgeAdvancementProvider;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public class VanillaAdvancements implements ForgeAdvancementProvider.AdvancementGenerator {
    @Override
    public void generate(HolderLookup.@NotNull Provider registries, @NotNull Consumer<Advancement> saver, @NotNull ExistingFileHelper existingFileHelper) {
        Advancement.Builder.advancement()
                .parent(AdvancementSubProvider.createPlaceholder(ResourceLocation.withDefaultNamespace("nether/root").toString()))
                .display(
                        Items.FIRE_CHARGE,
                        Component.translatable("advancements.nether.return_to_sender.title"),
                        Component.translatable("advancements.nether.return_to_sender.description"),
                        ResourceLocation.withDefaultNamespace("textures/gui/advancements/backgrounds/nether.png"),
                        FrameType.CHALLENGE,
                        true,
                        true,
                        false
                )
                .addCriterion("killed_ghast",
                        KilledTrigger.TriggerInstance.playerKilledEntity(
                                EntityPredicate.Builder.entity().of(EntityType.GHAST),
                                DamageSourcePredicate.Builder.damageType()
                                        .direct(EntityPredicate.Builder.entity().of(EntityType.FIREBALL))
                        )
                )
                .addCriterion("killed_ghast_girl",
                        KilledTrigger.TriggerInstance.playerKilledEntity(
                                EntityPredicate.Builder.entity().of(ModEntities.GHAST_GIRL.get()),
                                DamageSourcePredicate.Builder.damageType()
                                        .direct(EntityPredicate.Builder.entity().of(EntityType.FIREBALL))
                        )
                )
                .requirements(new String[][] {
                        {"killed_ghast"},
                        {"killed_ghast_girl"}
                })
                .rewards(AdvancementRewards.Builder.experience(50))
                .save(saver, ResourceLocation.withDefaultNamespace("nether/return_to_sender").toString());
    }
}
