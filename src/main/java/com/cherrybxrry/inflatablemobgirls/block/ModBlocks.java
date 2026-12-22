package com.cherrybxrry.inflatablemobgirls.block;

import com.cherrybxrry.inflatablemobgirls.block.custom.*;
import com.cherrybxrry.inflatablemobgirls.datagen.worldgen.ModConfiguredFeatures;
import com.cherrybxrry.inflatablemobgirls.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

import static com.cherrybxrry.inflatablemobgirls.InflatableMobGirls.MOD_ID;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);

    public static final RegistryObject<Block> HUGE_CREEPSHROOM_BLOCK = registerBlock("creepshroom_block",
            () -> new HugeCreepshroomBlock(BlockBehaviour.Properties.copy(Blocks.RED_MUSHROOM_BLOCK)
                    .sound(SoundType.FUNGUS)
            ));
    public static final RegistryObject<Block> HUGE_CREEPSHROOM_STEM_BLOCK = registerBlock("creepshroom_stem_block",
            () -> new HugeCreepshroomStemBlock(BlockBehaviour.Properties.copy(Blocks.MUSHROOM_STEM)
                    .sound(SoundType.FUNGUS)
            ));

    public static final RegistryObject<Block> CREEPSHROOM_BLOCK = registerBlock("creepshroom",
            () -> new CreepshroomBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GREEN)
                    .noCollission()
                    .randomTicks()
                    .instabreak()
                    .sound(SoundType.GRASS)
                    .hasPostProcess(ModBlocks::always)
                    .pushReaction(PushReaction.DESTROY),
                    ModConfiguredFeatures.HUGE_CREEPSHROOM_KEY));

    public static final RegistryObject<Block> POTTED_CREEPSHROOM = registerBlockWithoutBlockItem("potted_creepshroom",
            () -> new FlowerPotBlock(() -> ((FlowerPotBlock) Blocks.FLOWER_POT), ModBlocks.CREEPSHROOM_BLOCK,
                    BlockBehaviour.Properties.of()
                            .instabreak()
                            .pushReaction(PushReaction.DESTROY)
            ));

    public static final RegistryObject<Block> CREEPSPORE_BLOCK = BLOCKS.register("creepspore_plant",
            () -> new CreepSporeBlock(BlockBehaviour.Properties.copy(Blocks.WHEAT)
                    .noOcclusion()));

    public static final RegistryObject<Block> CREEPER_GIRL_HEAD_BLOCK = registerBlockWithoutBlockItem("creeper_girl_head",
            () -> new CreeperGirlHeadBlock(BlockBehaviour.Properties.of()
                    .instrument(NoteBlockInstrument.CREEPER)
                    .strength(1.0F)
                    .pushReaction(PushReaction.DESTROY)
            ));

    public static final RegistryObject<Block> CREEPER_GIRL_WALL_HEAD_BLOCK = registerBlockWithoutBlockItem("creeper_girl_wall_head",
            () -> new CreeperGirlWallHeadBlock(BlockBehaviour.Properties.of()
                    .strength(1.0F)
                    .dropsLike(CREEPER_GIRL_HEAD_BLOCK.get())
                    .pushReaction(PushReaction.DESTROY)
            ));

    public static final RegistryObject<Block> NETHER_VENT = registerBlock("nether_vent",
            () -> new NetherVentBlock(BlockBehaviour.Properties.copy(Blocks.NETHERRACK)
                    .noOcclusion()
                    .requiresCorrectToolForDrops(),
                    true));

    private static <T extends Block> RegistryObject<T> registerBlockWithoutBlockItem(String name, Supplier<T> block) {
        return BLOCKS.register(name, block);
    }

    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block) {
        RegistryObject<T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static <T extends Block> RegistryObject<Item> registerBlockItem(String name, RegistryObject<T> block) {
        return ModItems.ITEMS.register(name, () -> new BlockItem(block.get(),
                new Item.Properties()));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }

    private static boolean always(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }
}
