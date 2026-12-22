package com.cherrybxrry.inflatablemobgirls.datagen;

import com.cherrybxrry.inflatablemobgirls.item.ModItems;
import com.cherrybxrry.inflatablemobgirls.util.SafeResourceLocation;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.model.generators.ItemModelBuilder;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;

import static com.cherrybxrry.inflatablemobgirls.InflatableMobGirls.MOD_ID;

public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        simpleItem(ModItems.SOUL_CHOCOLATE);
        simpleItem(ModItems.BELLOWS);
        simpleItem(ModItems.CREEPSPORE);

        spawnEgg(ModItems.CREEPER_GIRL_SPAWN_EGG);
        spawnEgg(ModItems.CREEPER_GIRL_MINION_SPAWN_EGG);
        spawnEgg(ModItems.BLAZE_GIRL_SPAWN_EGG);
        spawnEgg(ModItems.GHAST_GIRL_SPAWN_EGG);
        spawnEgg(ModItems.ENDER_GIRL_SPAWN_EGG);

        skullItem(ModItems.CREEPER_GIRL_HEAD);
    }

    private ItemModelBuilder simpleItem(RegistryObject<? extends Item> item) {
        return generateItemModel(item, "item/generated");
    }

    private ItemModelBuilder handheldItem(RegistryObject<? extends Item> item) {
        return generateItemModel(item, "item/handheld");
    }

    private ItemModelBuilder spawnEgg(RegistryObject<ForgeSpawnEggItem> spawnEgg) {
        @Nullable
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(spawnEgg.get());
        if (id != null) {
            String path = id.getPath();

            return withExistingParent(
                    path,
                    ResourceLocation.withDefaultNamespace("item/template_spawn_egg")
            );
        } else {
            pathError(spawnEgg);
        }

        return null;
    }

    private ItemModelBuilder skullItem(RegistryObject<? extends Item> item) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(item.get());
        if (id != null) {
            String path = id.getPath();
            return withExistingParent(
                    path,
                    ResourceLocation.withDefaultNamespace("item/template_skull")
            );
        } else {
            pathError(item);
            return null;
        }
    }

    private ItemModelBuilder generateItemModel(RegistryObject<? extends Item> item, String parent) {
        @Nullable
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(item.get());
        if (id != null) {
            String path = id.getPath();

            return withExistingParent(
                    path,
                    ResourceLocation.withDefaultNamespace(parent)
            ).texture(
                    "layer0",
                    SafeResourceLocation.of(MOD_ID, "item/" + path)
            );
        } else {
            pathError(item);
            return null;
        }
    }

    private static <T extends Item> void pathError(RegistryObject<T> item) {
        LOGGER.warn("Failed to get registry path for block: {}", item);
    }
}
