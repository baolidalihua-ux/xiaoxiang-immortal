package com.xiaoxiang.immortal.event;

import com.xiaoxiang.immortal.compat.XiaoxiangCultivationBridge;
import com.xiaoxiang.immortal.world.ModDimensions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ImmortalRealmEvents {
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        if (!(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount % 20 != 0) return;
        if (!XiaoxiangCultivationBridge.isAvailable()) return;

        var dim = player.level().dimension();
        if (dim.equals(ModDimensions.IMMORTAL_REALM_KEY)) {
            if (XiaoxiangCultivationBridge.isImmortalDaoOrAbove(player) || player.isCreative()) {
                XiaoxiangCultivationBridge.addQiAndProgress(player, 15.0, 1.5);
            } else {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1, false, false));
                player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 0, false, false));
                if (player.tickCount % 200 == 0) {
                    player.displayClientMessage(Component.literal("§c【仙界威压】你尚未踏入仙道，在此界倍感压制！"), true);
                }
            }
        } else if (dim.equals(ModDimensions.SAINT_REALM_KEY)) {
            if (XiaoxiangCultivationBridge.isSaintEra(player) || player.isCreative()) {
                XiaoxiangCultivationBridge.addQiAndProgress(player, 60.0, 8.0);
            } else {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2, false, false));
                player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 1, false, false));
                player.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 40, 1, false, false));
                if (player.tickCount % 200 == 0) {
                    player.displayClientMessage(Component.literal("§5【圣道威压】未至圣人境，难以承受圣世鸿蒙法则！"), true);
                }
            }
        }
    }
}
