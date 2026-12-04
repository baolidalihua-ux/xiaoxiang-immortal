package com.xiaoxiang.immortal.network;

import com.xiaoxiang.immortal.origin.SupremeOneBreakthrough;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class CastGuiyiSpellPacket {
    public CastGuiyiSpellPacket() {}
    public static void encode(CastGuiyiSpellPacket msg, FriendlyByteBuf buf) {}
    public static CastGuiyiSpellPacket decode(FriendlyByteBuf buf) { return new CastGuiyiSpellPacket(); }

    public static void handle(CastGuiyiSpellPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer sp = ctx.getSender();
            if (sp != null) SupremeOneBreakthrough.castGuiyiSpell(sp);
        });
        ctx.setPacketHandled(true);
    }
}
