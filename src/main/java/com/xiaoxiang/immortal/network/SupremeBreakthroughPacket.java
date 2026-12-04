package com.xiaoxiang.immortal.network;

import com.xiaoxiang.immortal.origin.SupremeOneBreakthrough;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SupremeBreakthroughPacket {
    public SupremeBreakthroughPacket() {}
    public static void encode(SupremeBreakthroughPacket msg, FriendlyByteBuf buf) {}
    public static SupremeBreakthroughPacket decode(FriendlyByteBuf buf) { return new SupremeBreakthroughPacket(); }

    public static void handle(SupremeBreakthroughPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer sp = ctx.getSender();
            if (sp != null) SupremeOneBreakthrough.attemptAdvance(sp);
        });
        ctx.setPacketHandled(true);
    }
}
