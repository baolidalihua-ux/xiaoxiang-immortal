package com.xiaoxiang.immortal.network;

import com.xiaoxiang.immortal.origin.RealmOriginData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SelectRealmOriginPacket {
    private final String physiqueId;
    private final String spiritRootId;

    public SelectRealmOriginPacket(String physiqueId, String spiritRootId) {
        this.physiqueId = physiqueId == null ? "" : physiqueId;
        this.spiritRootId = spiritRootId == null ? "" : spiritRootId;
    }

    public static void encode(SelectRealmOriginPacket msg, FriendlyByteBuf buf) {
        buf.writeUtf(msg.physiqueId, 64);
        buf.writeUtf(msg.spiritRootId, 64);
    }

    public static SelectRealmOriginPacket decode(FriendlyByteBuf buf) {
        return new SelectRealmOriginPacket(buf.readUtf(64), buf.readUtf(64));
    }

    public static void handle(SelectRealmOriginPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) return;
            RealmOriginData.setOrigin(player, msg.physiqueId, msg.spiritRootId);
            player.sendSystemMessage(Component.literal(
                    "§6【六道轮回 · 仙圣命格已绑定】§f体质：" + RealmOriginData.getPhysiqueDisplay(msg.physiqueId)
                            + " §7| §f灵根：" + RealmOriginData.getRootDisplay(msg.spiritRootId)
            ));
        });
        ctx.setPacketHandled(true);
    }
}
