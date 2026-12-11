package com.makarkondrayenkosalym.genesis.network;

import com.makarkondrayenkosalym.genesis.power.PlayerPowers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public final class AbilityPacket {
    private final int action;

    public AbilityPacket(int action) {
        this.action = action;
    }

    public static void encode(AbilityPacket message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.action);
    }

    public static AbilityPacket decode(FriendlyByteBuf buffer) {
        return new AbilityPacket(buffer.readVarInt());
    }

    public static void handle(AbilityPacket message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) PlayerPowers.handleAction(player, message.action);
        });
        context.setPacketHandled(true);
    }
}
