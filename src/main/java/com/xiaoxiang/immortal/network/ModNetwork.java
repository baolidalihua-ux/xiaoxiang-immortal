package com.xiaoxiang.immortal.network;

import com.xiaoxiang.immortal.XiaoxiangImmortalMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public class ModNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(XiaoxiangImmortalMod.MOD_ID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );

    private static boolean registered = false;

    public static void register() {
        if (registered) return;
        registered = true;
        CHANNEL.registerMessage(
                0,
                SelectRealmOriginPacket.class,
                SelectRealmOriginPacket::encode,
                SelectRealmOriginPacket::decode,
                SelectRealmOriginPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );
        CHANNEL.registerMessage(
                1,
                SupremeBreakthroughPacket.class,
                SupremeBreakthroughPacket::encode,
                SupremeBreakthroughPacket::decode,
                SupremeBreakthroughPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );
        CHANNEL.registerMessage(
                2,
                CastGuiyiSpellPacket.class,
                CastGuiyiSpellPacket::encode,
                CastGuiyiSpellPacket::decode,
                CastGuiyiSpellPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );
    }

    public static void sendSupremeBreakthrough() { CHANNEL.sendToServer(new SupremeBreakthroughPacket()); }

    public static void sendCastGuiyiSpell() { CHANNEL.sendToServer(new CastGuiyiSpellPacket()); }

    public static void sendOriginSelection(String physiqueId, String rootId) {
        CHANNEL.sendToServer(new SelectRealmOriginPacket(physiqueId, rootId));
    }
}
