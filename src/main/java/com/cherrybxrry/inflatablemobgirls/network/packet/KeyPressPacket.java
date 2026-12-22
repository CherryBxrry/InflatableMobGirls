package com.cherrybxrry.inflatablemobgirls.network.packet;

import com.cherrybxrry.inflatablemobgirls.entity.custom.IMGRideableFlyingEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record KeyPressPacket(Action action, boolean pressed) {
    public enum Action {
        ASCEND, DESCEND, ATTACK, USE
    }

    public static void encode(KeyPressPacket pkt, FriendlyByteBuf buf) {
        buf.writeInt(pkt.action.ordinal());
        buf.writeBoolean(pkt.pressed);
    }

    public static KeyPressPacket decode(FriendlyByteBuf buf) {
        int ord = buf.readInt();
        Action action = Action.values()[Math.max(0, Math.min(ord, Action.values().length - 1))];
        boolean pressed = buf.readBoolean();
        return new KeyPressPacket(action, pressed);
    }

    public static void handle(KeyPressPacket pkt, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        // run on server thread
        ctx.enqueueWork(() -> {
            ServerPlayer sender = ctx.getSender();
            if (sender == null) return;

            Entity ridden = sender.getVehicle();
            if (ridden == null || ridden.getControllingPassenger() != sender) return;

            if (ridden instanceof IMGRideableFlyingEntity rideableFlyingEntity) {
                rideableFlyingEntity.setShouldAscend(pkt.action == Action.ASCEND && pkt.pressed);
                rideableFlyingEntity.setShouldDescend(pkt.action == Action.DESCEND && pkt.pressed);
                rideableFlyingEntity.setLeftClicking(pkt.action == Action.ATTACK && pkt.pressed);
                rideableFlyingEntity.setRightClicking(pkt.action == Action.USE && pkt.pressed);
            }
        });

        ctx.setPacketHandled(true);
    }
}
