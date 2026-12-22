package com.cherrybxrry.inflatablemobgirls.datagen;

import com.cherrybxrry.inflatablemobgirls.block.ModBlocks;
import com.cherrybxrry.inflatablemobgirls.item.ModItems;
import com.cherrybxrry.inflatablemobgirls.util.SafeResourceLocation;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.crafting.conditions.IConditionBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

import static com.cherrybxrry.inflatablemobgirls.InflatableMobGirls.MOD_ID;

public class ModRecipeProvider extends RecipeProvider implements IConditionBuilder {
    public ModRecipeProvider(PackOutput output) {
        super(output);
    }

    @Override
    protected void buildRecipes(@NotNull Consumer<FinishedRecipe> consumer) {
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.BELLOWS.get())
                .define('I', Items.IRON_INGOT)
                .define('L', Items.LEATHER)
                .define('P', ItemTags.PLANKS)
                .pattern(" PP")
                .pattern("ILL")
                .pattern(" PP")
                .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                .save(consumer, SafeResourceLocation.of(MOD_ID, "bellows"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.SOUL_CHOCOLATE.get(), 3)
                .requires(Items.MILK_BUCKET)
                .requires(Items.COCOA_BEANS)
                .requires(Items.SUGAR)
                .requires(Items.SOUL_SAND)
                .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.SOUL_SAND))
                .save(consumer, SafeResourceLocation.of(MOD_ID, "soul_chocolate"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.CREEPSPORE.get(), 3)
                .requires(ModBlocks.CREEPSHROOM_BLOCK.get())
                .unlockedBy(getHasName(ModBlocks.CREEPSHROOM_BLOCK.get()), has(ModBlocks.CREEPSHROOM_BLOCK.get()))
                .save(consumer, SafeResourceLocation.of(MOD_ID, "creepspore"));
    }
}
