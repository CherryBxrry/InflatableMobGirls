package com.cherrybxrry.inflatablemobgirls.entity;

import com.cherrybxrry.inflatablemobgirls.entity.custom.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import static com.cherrybxrry.inflatablemobgirls.InflatableMobGirls.MOD_ID;

public class ModEntities {
    // Overworld Girls
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MOD_ID);

    public static final RegistryObject<EntityType<CreeperGirlEntity>> CREEPER_GIRL = ENTITY_TYPES.register(
            "creeper_girl", () -> EntityType.Builder
                    .of(CreeperGirlEntity::new, MobCategory.CREATURE)
                    .sized(CreeperGirlEntity.WIDTH, CreeperGirlEntity.DEFAULT_HEIGHT)
                    .build("creeper_girl"));

    public static final RegistryObject<EntityType<CreeperGirlMinionEntity>> CREEPER_GIRL_MINION = ENTITY_TYPES.register(
            "creeper_girl_minion",
            () -> EntityType.Builder
                    .of(CreeperGirlMinionEntity::new, MobCategory.CREATURE)
                    .sized(CreeperGirlMinionEntity.WIDTH, CreeperGirlMinionEntity.DEFAULT_HEIGHT)
                    .build("creeper_girl_minion"));

    // Nether Girls

    public static final RegistryObject<EntityType<BlazeGirlEntity>> BLAZE_GIRL = ENTITY_TYPES.register(
            "blaze_girl",
            () -> EntityType.Builder.of(BlazeGirlEntity::new, MobCategory.MONSTER)
                    .sized(BlazeGirlEntity.WIDTH, BlazeGirlEntity.DEFAULT_HEIGHT)
                    .build("blaze_girl"));

    public static final RegistryObject<EntityType<GhastGirlEntity>> GHAST_GIRL = ENTITY_TYPES.register(
            "ghast_girl",
            () -> EntityType.Builder.of(GhastGirlEntity::new, MobCategory.MONSTER)
                    .sized(GhastGirlEntity.WIDTH, GhastGirlEntity.DEFAULT_HEIGHT)
                    .build("ghast_girl"));

    // End Girls

    public static final RegistryObject<EntityType<EnderGirlEntity>> ENDER_GIRL = ENTITY_TYPES.register(
            "ender_girl",
            () -> EntityType.Builder.of(EnderGirlEntity::new, MobCategory.MONSTER)
                    .sized(EnderGirlEntity.WIDTH, EnderGirlEntity.DEFAULT_HEIGHT)
                    .build("ender_girl"));

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
