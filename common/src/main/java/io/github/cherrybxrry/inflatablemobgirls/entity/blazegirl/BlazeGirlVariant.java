package io.github.cherrybxrry.inflatablemobgirls.entity.blazegirl;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.cherrybxrry.inflatablemobgirls.init.ModRegistries;
import net.minecraft.core.ClientAsset;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.world.entity.variant.PriorityProvider;
import net.minecraft.world.entity.variant.SpawnCondition;
import net.minecraft.world.entity.variant.SpawnContext;
import net.minecraft.world.entity.variant.SpawnPrioritySelectors;
import org.jspecify.annotations.NonNull;

import java.util.List;

public record BlazeGirlVariant(ClientAsset.ResourceTexture texture, SpawnPrioritySelectors spawnConditions) implements PriorityProvider<SpawnContext, SpawnCondition> {
    public static final Codec<BlazeGirlVariant> DIRECT_CODEC = RecordCodecBuilder.create((i) -> i.group(
                    ClientAsset.ResourceTexture.CODEC.fieldOf("texture").forGetter(BlazeGirlVariant::texture),
                    SpawnPrioritySelectors.CODEC.fieldOf("spawn_conditions").forGetter(BlazeGirlVariant::spawnConditions))
            .apply(i, BlazeGirlVariant::new)
    );
    public static final Codec<BlazeGirlVariant> NETWORK_CODEC = RecordCodecBuilder.create((i) -> i.group(
                    ClientAsset.ResourceTexture.CODEC.fieldOf("texture").forGetter(BlazeGirlVariant::texture))
            .apply(i, BlazeGirlVariant::new)
    );
    public static final Codec<Holder<BlazeGirlVariant>> CODEC = RegistryFixedCodec.create(ModRegistries.BLAZE_GIRL_VARIANT);
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<BlazeGirlVariant>> STREAM_CODEC = ByteBufCodecs.holderRegistry(ModRegistries.BLAZE_GIRL_VARIANT);

    private BlazeGirlVariant(ClientAsset.ResourceTexture texture) {
        this(texture, SpawnPrioritySelectors.EMPTY);
    }

    @Override
    public @NonNull List<Selector<SpawnContext, SpawnCondition>> selectors() {
        return this.spawnConditions.selectors();
    }
}
