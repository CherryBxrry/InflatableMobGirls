package com.cherrybxrry.inflatablemobgirls.event;

import com.cherrybxrry.inflatablemobgirls.network.ModNetwork;
import com.cherrybxrry.inflatablemobgirls.network.packet.KeyPressPacket;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import static com.cherrybxrry.inflatablemobgirls.InflatableMobGirls.MOD_ID;
import static com.cherrybxrry.inflatablemobgirls.event.ModEventBusClientEvents.KEY_ASCEND;
import static com.cherrybxrry.inflatablemobgirls.event.ModEventBusClientEvents.KEY_DESCEND;

@Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ModForgeClientEvents {
    private static boolean lastAscendDown = false;
    private static boolean lastDescendDown = false;
    private static boolean lastAttackDown = false;
    private static boolean lastUseDown = false;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        // if keys haven't been registered for some reason, skip
        if (KEY_ASCEND == null || KEY_DESCEND == null) return;

        boolean ascend = KEY_ASCEND.isDown();
        boolean descend = KEY_DESCEND.isDown();
        boolean attack = mc.options.keyAttack.isDown();
        boolean use = mc.options.keyUse.isDown();

        if (ascend != lastAscendDown) {
            // send start or stop packet for ASCEND
            ModNetwork.getChannel().sendToServer(new KeyPressPacket(KeyPressPacket.Action.ASCEND, ascend));
            lastAscendDown = ascend;
        }

        if (descend != lastDescendDown) {
            // send start or stop packet for DESCEND
            ModNetwork.getChannel().sendToServer(new KeyPressPacket(KeyPressPacket.Action.DESCEND, descend));
            lastDescendDown = descend;
        }

        if (attack != lastAttackDown) {
            // send start or stop packet for ATTACK
            ModNetwork.getChannel().sendToServer(new KeyPressPacket(KeyPressPacket.Action.ATTACK, attack));
            lastAttackDown = attack;
        }

        if (use != lastUseDown) {
            // send start or stop packet for USE
            ModNetwork.getChannel().sendToServer(new KeyPressPacket(KeyPressPacket.Action.USE, use));
            lastUseDown = use;
        }
    }
}
