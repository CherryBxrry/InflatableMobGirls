package com.cherrybxrry.inflatablemobgirls.datagen;

import com.cherrybxrry.inflatablemobgirls.datagen.advancement.ModAdvancements;
import com.cherrybxrry.inflatablemobgirls.datagen.advancement.VanillaAdvancements;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.common.data.ForgeAdvancementProvider;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ModAdvancementProvider extends ForgeAdvancementProvider {

    public ModAdvancementProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries, ExistingFileHelper existingFileHelper, List<AdvancementGenerator> subProviders) {
        super(output, registries, existingFileHelper, subProviders);
    }

    public static ModAdvancementProvider create(PackOutput output,
                                                CompletableFuture<HolderLookup.Provider> registries,
                                                ExistingFileHelper fileHelper) {
        return new ModAdvancementProvider(
                output,
                registries,
                fileHelper,
                List.of(
                        new VanillaAdvancements(),
                        new ModAdvancements()
                        )
        );
    }
}
