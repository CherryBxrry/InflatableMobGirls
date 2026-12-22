package com.cherrybxrry.inflatablemobgirls.network;

import com.cherrybxrry.inflatablemobgirls.network.packet.KeyPressPacket;
import com.cherrybxrry.inflatablemobgirls.util.SafeResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import static com.cherrybxrry.inflatablemobgirls.InflatableMobGirls.MOD_ID;

public class ModNetwork {
    private static final String PROTOCOL_VERSION = "1";
    private static SimpleChannel CHANNEL;

    private static int id = 0;

    public static void register() {
        CHANNEL = NetworkRegistry.newSimpleChannel(
                SafeResourceLocation.of(MOD_ID, "main"),
                () -> PROTOCOL_VERSION,
                PROTOCOL_VERSION::equals,
                PROTOCOL_VERSION::equals
        );

        // Register KeyPressPacket
        CHANNEL.registerMessage(id++, KeyPressPacket.class,
                KeyPressPacket::encode,
                KeyPressPacket::decode,
                KeyPressPacket::handle
        );
    }

    public static SimpleChannel getChannel() {
        return CHANNEL;
    }
}
