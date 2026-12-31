package io.github.cherrybxrry.inflatablemobgirls.client.renderer.entity.state;

import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;

public abstract class HoldingInflatableMobGirlRenderState extends InflatableMobGirlRenderState {
    public final ItemStackRenderState heldItem = new ItemStackRenderState();

    public static void extractHoldingInflatableMobGirlRenderState(LivingEntity entity, HoldingInflatableMobGirlRenderState state, ItemModelResolver itemModelResolver) {
        itemModelResolver.updateForLiving(
                state.heldItem,
                entity.getMainHandItem(),
                ItemDisplayContext.GROUND,
                entity
        );
    }
}
