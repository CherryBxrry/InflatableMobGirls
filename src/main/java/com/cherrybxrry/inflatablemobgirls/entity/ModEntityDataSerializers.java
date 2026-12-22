package com.cherrybxrry.inflatablemobgirls.entity;

import com.cherrybxrry.inflatablemobgirls.entity.variant.BlazeGirlVariant;
import com.cherrybxrry.inflatablemobgirls.entity.variant.CreeperGirlVariant;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = "inflatablemobgirls")
public class ModEntityDataSerializers {
    private static final List<EntityDataSerializer<?>> SERIALIZERS = new ArrayList<>();

    public static final EntityDataSerializer<CreeperGirlVariant> CREEPER_GIRL_VARIANT =
            makeSerializer(CreeperGirlVariant.class);
    public static final EntityDataSerializer<BlazeGirlVariant> BLAZE_GIRL_VARIANT =
            makeSerializer(BlazeGirlVariant.class);

    private static <T extends Enum<T>> EntityDataSerializer<T> makeSerializer(Class<T> enumClass) {
        EntityDataSerializer<T> serializer = new EntityDataSerializer<>() {
            @Override
            public void write(FriendlyByteBuf buf, @NotNull T value) {
                buf.writeEnum(value);
            }

            @Override
            public @NotNull T read(FriendlyByteBuf buf) {
                return buf.readEnum(enumClass);
            }

            @Override
            public @NotNull T copy(@NotNull T value) {
                return value;
            }
        };
        SERIALIZERS.add(serializer);
        return serializer;
    }

    public static void register() {
        for (EntityDataSerializer<?> serializer : SERIALIZERS) {
            EntityDataSerializers.registerSerializer(serializer);
        }
    }
}
