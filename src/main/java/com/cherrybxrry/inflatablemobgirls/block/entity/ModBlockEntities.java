package com.cherrybxrry.inflatablemobgirls.block.entity;

import com.cherrybxrry.inflatablemobgirls.block.ModBlocks;
import com.cherrybxrry.inflatablemobgirls.block.entity.custom.CreepSporeBlockEntity;
import com.cherrybxrry.inflatablemobgirls.block.entity.custom.CreeperGirlHeadBlockEntity;
import com.cherrybxrry.inflatablemobgirls.block.entity.custom.NetherVentBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import static com.cherrybxrry.inflatablemobgirls.InflatableMobGirls.MOD_ID;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MOD_ID);

    public static final RegistryObject<BlockEntityType<NetherVentBlockEntity>> NETHER_VENT_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("nether_vent_block_entity", () ->
                    BlockEntityType.Builder.of(NetherVentBlockEntity::new,
                                    ModBlocks.NETHER_VENT.get())
                            .build(null));

    public static final RegistryObject<BlockEntityType<CreepSporeBlockEntity>> CREEPSPORE_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("creepspore_plant_entity", () ->
                    BlockEntityType.Builder.of(CreepSporeBlockEntity::new,
                                    ModBlocks.CREEPSPORE_BLOCK.get())
                            .build(null));

    public static final RegistryObject<BlockEntityType<CreeperGirlHeadBlockEntity>> CREEPER_GIRL_HEAD_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("creeper_girl_head_block_entity", () ->
                    BlockEntityType.Builder.of(CreeperGirlHeadBlockEntity::new,
                                    ModBlocks.CREEPER_GIRL_HEAD_BLOCK.get(),
                                    ModBlocks.CREEPER_GIRL_WALL_HEAD_BLOCK.get())
                            .build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
