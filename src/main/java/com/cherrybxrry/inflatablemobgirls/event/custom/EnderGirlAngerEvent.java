package com.cherrybxrry.inflatablemobgirls.event.custom;

import com.cherrybxrry.inflatablemobgirls.entity.custom.EnderGirlEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingEvent;

public class EnderGirlAngerEvent extends LivingEvent {
    private final Player player;

    public EnderGirlAngerEvent(EnderGirlEntity enderWoman, Player player) {
        super(enderWoman);
        this.player = player;
    }

    /**
     * The player that is being checked.
     */
    public Player getPlayer() {
        return player;
    }

    @Override
    public EnderGirlEntity getEntity() {
        return (EnderGirlEntity) super.getEntity();
    }
}
