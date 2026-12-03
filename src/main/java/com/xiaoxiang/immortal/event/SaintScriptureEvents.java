package com.xiaoxiang.immortal.event;

import com.xiaoxiang.immortal.compat.XiaoxiangCultivationBridge;
import com.xiaoxiang.immortal.item.SaintScriptureItem;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Drives continuous Dao aura particle VFX, passive cultivation boosts,
 * and Hunyuan Undying death-defiance trigger for comprehended Saint Scriptures.
 */
public class SaintScriptureEvents {
    private static final String NBT_ACTIVE_ART = "xiaoxiang_immortal_active_art";
    private static final String NBT_REVIVE_CD = "xiaoxiang_immortal_revive_cd";

    public static String getActiveArt(Player player) {
        return player.getPersistentData().getString(NBT_ACTIVE_ART);
    }

    public static void setActiveArt(Player player, String artId) {
        player.getPersistentData().putString(NBT_ACTIVE_ART, artId);
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        CompoundTag oldData = event.getOriginal().getPersistentData();
        if (oldData.contains(NBT_ACTIVE_ART)) {
            event.getEntity().getPersistentData().putString(NBT_ACTIVE_ART, oldData.getString(NBT_ACTIVE_ART));
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        if (!(event.player instanceof ServerPlayer player)) return;

        String art = getActiveArt(player);
        if (art.isEmpty()) return;

        ServerLevel level = player.serverLevel();
        int t = player.tickCount;

        // Every 4 ticks: render distinct orbiting Dao aura particle VFX around the cultivator
        if (t % 4 == 0) {
            double angle = (t * 0.18) % (Math.PI * 2.0);
            double px = player.getX();
            double py = player.getY() + 1.0;
            double pz = player.getZ();

            switch (art) {
                case SaintScriptureItem.ART_STAR -> {
                    // Dual orbiting starlight halo
                    double rx = Math.cos(angle) * 1.35;
                    double rz = Math.sin(angle) * 1.35;
                    level.sendParticles(ParticleTypes.END_ROD, px + rx, py + Math.sin(angle * 2) * 0.35, pz + rz, 1, 0, 0, 0, 0);
                    level.sendParticles(ParticleTypes.PORTAL, px - rx, py - Math.sin(angle * 2) * 0.35, pz - rz, 2, 0.05, 0.05, 0.05, 0.05);
                }
                case SaintScriptureItem.ART_THUNDER -> {
                    // Crackling purple-white tribulation arcs
                    double rx = Math.cos(angle * 1.7) * 1.2;
                    double rz = Math.sin(angle * 1.7) * 1.2;
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, px + rx, py + 0.2, pz + rz, 2, 0.15, 0.3, 0.15, 0.02);
                    level.sendParticles(ParticleTypes.WITCH, px - rx, py + 0.1, pz - rz, 1, 0.1, 0.2, 0.1, 0.01);
                }
                case SaintScriptureItem.ART_LOTUS -> {
                    // Golden lotus ring beneath feet
                    double r = 1.25 + 0.25 * Math.cos(angle * 4.0);
                    double rx = Math.cos(angle) * r;
                    double rz = Math.sin(angle) * r;
                    level.sendParticles(ParticleTypes.FLAME, px + rx, player.getY() + 0.15, pz + rz, 1, 0, 0, 0, 0);
                    level.sendParticles(ParticleTypes.ENCHANT, px - rx, player.getY() + 0.5, pz - rz, 2, 0.1, 0.2, 0.1, 0.05);
                }
            }
        }

        // Every 40 ticks (2 seconds): passive cultivation & combat buffs
        if (t % 40 == 0) {
            if (XiaoxiangCultivationBridge.isAvailable()) {
                XiaoxiangCultivationBridge.addQiAndProgress(player, 45.0, 6.0);
            }
            switch (art) {
                case SaintScriptureItem.ART_STAR -> {
                    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 1, false, false));
                    player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, false, false));
                }
                case SaintScriptureItem.ART_THUNDER -> {
                    player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 1, false, false));
                    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 80, 1, false, false));
                }
                case SaintScriptureItem.ART_LOTUS -> {
                    player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 1, false, false));
                    player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 80, 2, false, false));
                }
            }
        }
    }

    @SubscribeEvent
    public static void onFatalDamage(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!SaintScriptureItem.ART_LOTUS.equals(getActiveArt(player))) return;

        long now = player.serverLevel().getGameTime();
        long cdUntil = player.getPersistentData().getLong(NBT_REVIVE_CD);
        if (now < cdUntil) return;

        // Cancel death via Hunyuan Undying Dao!
        event.setCanceled(true);
        player.setHealth(player.getMaxHealth());
        player.getPersistentData().putLong(NBT_REVIVE_CD, now + 1200L); // 60s cooldown

        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY() + 1.0, player.getZ(), 60, 1.5, 1.5, 1.5, 0.3);
        level.playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 0.9F);
        player.sendSystemMessage(Component.literal("§6【混元不灭道章】万劫不灭金身发动，逆转生死并震退强敌！"));

        Vec3 c = player.position();
        AABB box = new AABB(c.x - 6, c.y - 3, c.z - 6, c.x + 6, c.y + 4, c.z + 6);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, m -> m != player && m.isAlive())) {
            Vec3 push = e.position().subtract(c).normalize().scale(1.8);
            e.setDeltaMovement(push.x, 0.6, push.z);
        }
    }
}
