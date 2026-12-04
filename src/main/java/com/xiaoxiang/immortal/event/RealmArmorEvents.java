package com.xiaoxiang.immortal.event;

import com.xiaoxiang.immortal.compat.XiaoxiangCultivationBridge;
import com.xiaoxiang.immortal.item.RealmArmorItem;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Full 4-piece Set Bonuses for Immortal Sovereign Set (九霄仙尊战甲) & Saint Sovereign Set (鸿蒙圣尊神甲).
 * All refinement stats are handled purely by Xiaoxiang Cultivation's native Refinement system.
 */
public class RealmArmorEvents {

    private static int getFullSetTier(Player player) {
        int immortalCount = 0;
        int saintCount = 0;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack st = player.getItemBySlot(slot);
            if (st.getItem() instanceof RealmArmorItem armor) {
                if (armor.isSaintTier()) saintCount++;
                else immortalCount++;
            }
        }
        if (saintCount == 4) return 2;
        if (immortalCount == 4) return 1;
        return 0;
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        if (!(event.player instanceof ServerPlayer sp)) return;

        int tier = getFullSetTier(sp);
        if (tier == 0) return;

        int t = sp.tickCount;
        if (t % 40 == 0) {
            if (tier == 1) {
                sp.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 1, false, false));
                sp.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 0, false, false));
                sp.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, false, false));
                if (XiaoxiangCultivationBridge.isAvailable()) {
                    long qi = Math.max(400L, Math.round(XiaoxiangCultivationBridge.getMaxQi(sp) * 0.025));
                    long prog = Math.max(60L, Math.round(XiaoxiangCultivationBridge.getMaxCultivation(sp) * 0.002));
                    XiaoxiangCultivationBridge.addQiAndProgress(sp, qi, prog);
                }
            } else {
                sp.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 2, false, false));
                sp.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 1, false, false));
                sp.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 80, 1, false, false));
                sp.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 120, 0, false, false));
                sp.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 80, 2, false, false));
                if (XiaoxiangCultivationBridge.isAvailable()) {
                    long qi = Math.max(2000L, Math.round(XiaoxiangCultivationBridge.getMaxQi(sp) * 0.05));
                    long prog = Math.max(300L, Math.round(XiaoxiangCultivationBridge.getMaxCultivation(sp) * 0.004));
                    XiaoxiangCultivationBridge.addQiAndProgress(sp, qi, prog);
                }
            }
        }
        if (t % 8 == 0) {
            ServerLevel level = sp.serverLevel();
            double ang = (t * 0.14) % (Math.PI * 2.0);
            double rx = Math.cos(ang) * 0.9, rz = Math.sin(ang) * 0.9;
            if (tier == 2) {
                level.sendParticles(ParticleTypes.WITCH, sp.getX() + rx, sp.getY() + 0.3, sp.getZ() + rz, 1, 0, 0, 0, 0);
                level.sendParticles(ParticleTypes.END_ROD, sp.getX() - rx, sp.getY() + 1.4, sp.getZ() - rz, 1, 0, 0, 0, 0);
            } else {
                level.sendParticles(ParticleTypes.END_ROD, sp.getX() + rx, sp.getY() + 0.4, sp.getZ() + rz, 1, 0, 0, 0, 0);
            }
        }
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player player && getFullSetTier(player) > 0) {
            event.setCanceled(true);
        }
    }
}
