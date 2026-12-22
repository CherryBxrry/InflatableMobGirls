package com.cherrybxrry.inflatablemobgirls.datagen;

import com.cherrybxrry.inflatablemobgirls.block.ModBlocks;
import com.cherrybxrry.inflatablemobgirls.block.custom.HugeCreepshroomBlock;
import com.cherrybxrry.inflatablemobgirls.util.SafeResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraftforge.client.model.generators.*;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;

import static com.cherrybxrry.inflatablemobgirls.InflatableMobGirls.MOD_ID;

public class ModBlockStateProvider extends BlockStateProvider {
    public ModBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, MOD_ID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        hugeCreepshroomBlockBuilder();

        connectedPillarBlockBuilder("creepshroom_stem", ModBlocks.HUGE_CREEPSHROOM_STEM_BLOCK);

        blockWithSimpleItem(ModBlocks.CREEPSHROOM_BLOCK, models().getExistingFile(modLoc(getSafePath(ModBlocks.CREEPSHROOM_BLOCK))));

        directionalBlock(ModBlocks.NETHER_VENT);

        simpleBlock(ModBlocks.POTTED_CREEPSHROOM.get(), models().getExistingFile(modLoc(getSafePath(ModBlocks.POTTED_CREEPSHROOM))));
        simpleBlock(ModBlocks.CREEPSPORE_BLOCK.get(), models().getExistingFile(modLoc(getSafePath(ModBlocks.CREEPSPORE_BLOCK))));

        skullBlock(ModBlocks.CREEPER_GIRL_HEAD_BLOCK);
        skullBlock(ModBlocks.CREEPER_GIRL_WALL_HEAD_BLOCK);
    }

    private void blockWithItem(RegistryObject<Block> blockRegistryObject) {
        simpleBlockWithItem(blockRegistryObject.get(), cubeAll(blockRegistryObject.get()));
    }

    private void directionalBlock(RegistryObject<Block> block) {
        getVariantBuilder(block.get()).forAllStates(state -> {
            int yRot = 0;
           switch (state.getValue(BlockStateProperties.HORIZONTAL_FACING)) {
               case SOUTH -> yRot = 180;
               case EAST -> yRot = 90;
               case WEST -> yRot = -90;
           }

           return ConfiguredModel.builder()
                   .modelFile(models().getExistingFile(modLoc(getSafePath(block))))
                   .rotationY(yRot)
                   .build();
        });
        itemModels().getBuilder(getSafePath(block))
                .parent(models().getExistingFile(modLoc("block/" + getSafePath(block))));
    }

    public void blockWithSimpleItem(RegistryObject<Block> block, ModelFile blockModel) {
        simpleBlock(block.get(), blockModel);

        @Nullable
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(block.get());
        if (id != null) {
            String path = id.getPath();

            itemModels().withExistingParent(
                    path,
                    ResourceLocation.withDefaultNamespace("item/generated")
            ).texture(
                    "layer0",
                    SafeResourceLocation.of(MOD_ID, "item/" + path)
            );
        } else {
            pathError(block);
        }
    }

    private void hugeCreepshroomBlockBuilder() {
        MultiPartBlockStateBuilder builder = getMultipartBuilder(ModBlocks.HUGE_CREEPSHROOM_BLOCK.get());

        ResourceLocation modelBlock = modLoc("block/creepshroom_block");
        ResourceLocation modelBlockInside = modLoc("block/creepshroom_block_inside");

        builder.part()
                .modelFile(models().getExistingFile(modelBlock))
                .addModel()
                .condition(HugeCreepshroomBlock.NORTH, true)
                .end();
        builder.part()
                .modelFile(models().getExistingFile(modelBlock))
                .rotationY(90)
                .uvLock(true)
                .addModel()
                .condition(HugeCreepshroomBlock.EAST, true)
                .end();
        builder.part()
                .modelFile(models().getExistingFile(modelBlock))
                .rotationY(180)
                .uvLock(true)
                .addModel()
                .condition(HugeCreepshroomBlock.SOUTH, true)
                .end();
        builder.part()
                .modelFile(models().getExistingFile(modelBlock))
                .rotationY(270)
                .uvLock(true)
                .addModel()
                .condition(HugeCreepshroomBlock.WEST, true)
                .end();
        builder.part()
                .modelFile(models().getExistingFile(modelBlock))
                .rotationX(270)
                .uvLock(true)
                .addModel()
                .condition(HugeCreepshroomBlock.UP, true)
                .end();
        builder.part()
                .modelFile(models().getExistingFile(modelBlock))
                .rotationX(90)
                .uvLock(true)
                .addModel()
                .condition(HugeCreepshroomBlock.DOWN, true)
                .end();
        builder.part()
                .modelFile(models().getExistingFile(modelBlockInside))
                .addModel()
                .condition(HugeCreepshroomBlock.NORTH, false)
                .end();
        builder.part()
                .modelFile(models().getExistingFile(modelBlockInside))
                .rotationY(90)
                .uvLock(false)
                .addModel()
                .condition(HugeCreepshroomBlock.EAST, false)
                .end();
        builder.part()
                .modelFile(models().getExistingFile(modelBlockInside))
                .rotationY(180)
                .uvLock(false)
                .addModel()
                .condition(HugeCreepshroomBlock.SOUTH, false)
                .end();
        builder.part()
                .modelFile(models().getExistingFile(modelBlockInside))
                .rotationY(270)
                .uvLock(false)
                .addModel()
                .condition(HugeCreepshroomBlock.WEST, false)
                .end();
        builder.part()
                .modelFile(models().getExistingFile(modelBlockInside))
                .rotationX(270)
                .uvLock(false)
                .addModel()
                .condition(HugeCreepshroomBlock.UP, false)
                .end();
        builder.part()
                .modelFile(models().getExistingFile(modelBlockInside))
                .rotationX(90)
                .uvLock(false)
                .addModel()
                .condition(HugeCreepshroomBlock.DOWN, false)
                .end();

        itemModels().withExistingParent("creepshroom_block", modLoc("block/creepshroom_block" + "_inventory"));
    }

    private void connectedPillarBlockBuilder(String blockModel, RegistryObject<Block> block) {
        String blockName = getSafePath(block);
        BooleanProperty UP = BooleanProperty.create("up");
        BooleanProperty DOWN = BooleanProperty.create("down");
        BooleanProperty LEFT = BooleanProperty.create("left");
        BooleanProperty RIGHT = BooleanProperty.create("right");
        EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;

        for (Direction.Axis axis : Direction.Axis.values()) {
            for (boolean up : new boolean[]{true, false}) {
                for (boolean down : new boolean[]{true, false}) {
                    for (boolean left : new boolean[]{true, false}) {
                        for (boolean right : new boolean[]{true, false}) {
                            String modelName = generatedModelName(blockModel, axis, up, down, left, right);
                            ModelFile model = models()
                                    .getExistingFile(modLoc("block/" + modelName));
                            VariantBlockStateBuilder builder = getVariantBuilder(block.get());
                            VariantBlockStateBuilder.PartialBlockstate partial = builder.partialState()
                                    .with(AXIS, axis)
                                    .with(UP, up)
                                    .with(DOWN, down)
                                    .with(LEFT, left)
                                    .with(RIGHT, right);

                            int xRot = 0;
                            int yRot = 0;
                            if (axis == Direction.Axis.X) {
                                xRot = 90;
                                yRot = 90;
                            } else if (axis == Direction.Axis.Z) {
                                xRot = 90;
                            }

                            partial.modelForState().modelFile(model).rotationX(xRot).rotationY(yRot).addModel();

                            itemModels().getBuilder(blockName)
                                    .parent(models().getExistingFile(modLoc("block/" + modelName)));
                        }
                    }
                }
            }
        }
    }

    private void skullBlock(RegistryObject<Block> block) {
        getVariantBuilder(block.get()).partialState().addModels(
                ConfiguredModel.builder()
                        .modelFile(models().getExistingFile(mcLoc("block/skull")))
                        .build()
        );
    }

    private String generatedModelName(String blockName, Direction.Axis axis, boolean up, boolean down, boolean left, boolean right) {
        StringBuilder modelName = new StringBuilder(blockName);

        if (axis == Direction.Axis.X || axis == Direction.Axis.Z) {
            modelName.append("_horizontal");
        }

        if (up) {
            modelName.append("_u");
        }

        if (down) {
            modelName.append("_d");
        }

        if (left) {
            modelName.append("_l");
        }

        if (right) {
            modelName.append("_r");
        }

        return modelName.toString();
    }

    @Nullable
    private static String getSafePath(RegistryObject<Block> block) {
        if (block != null && block.isPresent()) {
            ResourceLocation id = ForgeRegistries.BLOCKS.getKey(block.get());
            if (id != null) return id.getPath();
        }
        pathError(block);
        return null;
    }

    private static void pathError(RegistryObject<Block> block) {
        DataProvider.LOGGER.warn("Failed to get registry path for block: {}", block);
    }
}
