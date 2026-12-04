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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Passive aura VFX + unique combat triggers for all 8 Realm-Exclusive Scriptures
 * (4 Immortal Realm + 4 Saint Realm), scaled dynamically by Spell Power!
 */
public class SaintScriptureEvents {
    private static final String NBT_ACTIVE_ART = "xiaoxiang_immortal_active_art";
    private static final String NBT_REVIVE_CD = "xiaoxiang_immortal_revive_cd";
    private static final String NBT_PROC_CD = "xiaoxiang_immortal_proc_cd";

    public static String getActiveArt(Player player) { return player.getPersistentData().getString(NBT_ACTIVE_ART); }
    public static void setActiveArt(Player player, String artId) { player.getPersistentData().putString(NBT_ACTIVE_ART, artId); }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        CompoundTag oldData = event.getOriginal().getPersistentData();
        if (oldData.contains(NBT_ACTIVE_ART)) {
            event.getEntity().getPersistentData().putString(NBT_ACTIVE_ART, oldData.getString(NBT_ACTIVE_ART));
        }
    }

    @SubscribeEvent
    public static void onCombatProc(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide) return;
        ServerLevel level = (ServerLevel) event.getEntity().level();
        long now = level.getGameTime();

        // Offensive passive procs
        if (event.getSource().getEntity() instanceof ServerPlayer attacker && event.getEntity() != attacker) {
            String art = getActiveArt(attacker);
            if (!art.isEmpty() && now >= attacker.getPersistentData().getLong(NBT_PROC_CD)) {
                double mult = XiaoxiangCultivationBridge.getSpellPowerMultiplier(attacker);
                LivingEntity victim = event.getEntity();
                if (level.random.nextFloat() < 0.35f) {
                    switch (art) {
                        case SaintScriptureItem.ART_SWORD -> {
                            attacker.getPersistentData().putLong(NBT_PROC_CD, now + 25L);
                            level.sendParticles(ParticleTypes.SWEEP_ATTACK, victim.getX(), victim.getY() + 1.0, victim.getZ(), 2, 0.3, 0.3, 0.3, 0.02);
                            event.setAmount(event.getAmount() + (float) (18.0 * mult));
                        }
                        case SaintScriptureItem.ART_FROST -> {
                            attacker.getPersistentData().putLong(NBT_PROC_CD, now + 25L);
                            level.sendParticles(ParticleTypes.SNOWFLAKE, victim.getX(), victim.getY() + 1.0, victim.getZ(), 12, 0.4, 0.4, 0.4, 0.04);
                            victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2));
                            event.setAmount(event.getAmount() + (float) (20.0 * mult));
                        }
                        case SaintScriptureItem.ART_FLAME -> {
                            attacker.getPersistentData().putLong(NBT_PROC_CD, now + 25L);
                            victim.setSecondsOnFire(6);
                            level.sendParticles(ParticleTypes.FLAME, victim.getX(), victim.getY() + 1.0, victim.getZ(), 14, 0.4, 0.4, 0.4, 0.06);
                            event.setAmount(event.getAmount() + (float) (24.0 * mult));
                        }
                        case SaintScriptureItem.ART_STAR -> {
                            attacker.getPersistentData().putLong(NBT_PROC_CD, now + 30L);
                            for (int h = 0; h <= 10; h++) {
                                level.sendParticles(ParticleTypes.END_ROD, victim.getX(), victim.getY() + h, victim.getZ(), 2, 0.2, 0.2, 0.2, 0.02);
                            }
                            event.setAmount(event.getAmount() + (float) (28.0 * mult));
                        }
                        case SaintScriptureItem.ART_THUNDER -> {
                            attacker.getPersistentData().putLong(NBT_PROC_CD, now + 30L);
                            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
                            if (bolt != null) { bolt.moveTo(victim.getX(), victim.getY(), victim.getZ()); bolt.setVisualOnly(true); level.addFreshEntity(bolt); }
                            event.setAmount(event.getAmount() + (float) (32.0 * mult));
                        }
                        case SaintScriptureItem.ART_VOID -> {
                            attacker.getPersistentData().putLong(NBT_PROC_CD, now + 30L);
                            level.sendParticles(ParticleTypes.REVERSE_PORTAL, victim.getX(), victim.getY() + 1.0, victim.getZ(), 16, 0.5, 0.5, 0.5, 0.08);
                            victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 4));
                            event.setAmount(event.getAmount() + (float) (36.0 * mult));
                        }
                    }
                }
            }
        }

        // Defensive counterattack procs (Thunder, Frost, Xuanhuang Body)
        if (event.getEntity() instanceof ServerPlayer defender && event.getSource().getEntity() instanceof LivingEntity aggressor && aggressor != defender) {
            String art = getActiveArt(defender);
            if (now >= defender.getPersistentData().getLong(NBT_PROC_CD)) {
                double mult = XiaoxiangCultivationBridge.getSpellPowerMultiplier(defender);
                if (SaintScriptureItem.ART_THUNDER.equals(art)) {
                    defender.getPersistentData().putLong(NBT_PROC_CD, now + 40L);
                    LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
                    if (bolt != null) { bolt.moveTo(aggressor.getX(), aggressor.getY(), aggressor.getZ()); bolt.setVisualOnly(true); level.addFreshEntity(bolt); }
                    aggressor.hurt(level.damageSources().lightningBolt(), (float) (28.0 * mult));
                } else if (SaintScriptureItem.ART_BODY.equals(art)) {
                    defender.getPersistentData().putLong(NBT_PROC_CD, now + 35L);
                    Vec3 push = aggressor.position().subtract(defender.position()).normalize().scale(1.2);
                    aggressor.setDeltaMovement(push.x, 0.45, push.z);
                    aggressor.hurt(level.damageSources().magic(), (float) (22.0 * mult));
                } else if (SaintScriptureItem.ART_FROST.equals(art)) {
                    defender.getPersistentData().putLong(NBT_PROC_CD, now + 40L);
                    aggressor.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2));
                    aggressor.hurt(level.damageSources().freeze(), (float) (18.0 * mult));
                }
            }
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

        if (t % 4 == 0) {
            double angle = (t * 0.18) % (Math.PI * 2.0);
            double px = player.getX(), py = player.getY() + 1.0, pz = player.getZ();
            double rx = Math.cos(angle) * 1.35, rz = Math.sin(angle) * 1.35;
            switch (art) {
                case SaintScriptureItem.ART_SWORD -> level.sendParticles(ParticleTypes.END_ROD, px + rx, py + 0.3, pz + rz, 1, 0, 0, 0, 0);
                case SaintScriptureItem.ART_FROST -> level.sendParticles(ParticleTypes.SNOWFLAKE, px + rx, py + 0.2, pz + rz, 2, 0.1, 0.1, 0.1, 0.01);
                case SaintScriptureItem.ART_FLAME -> level.sendParticles(ParticleTypes.FLAME, px + rx, py + 0.2, pz + rz, 2, 0.05, 0.1, 0.05, 0.01);
                case SaintScriptureItem.ART_BODY -> level.sendParticles(ParticleTypes.CRIT, px + rx, py, pz + rz, 2, 0.05, 0.1, 0.05, 0.01);
                case SaintScriptureItem.ART_STAR -> {
                    level.sendParticles(ParticleTypes.END_ROD, px + rx, py + Math.sin(angle * 2) * 0.35, pz + rz, 1, 0, 0, 0, 0);
                    level.sendParticles(ParticleTypes.PORTAL, px - rx, py - Math.sin(angle * 2) * 0.35, pz - rz, 2, 0.05, 0.05, 0.05, 0.05);
                }
                case SaintScriptureItem.ART_THUNDER -> {
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, px + rx, py + 0.2, pz + rz, 2, 0.15, 0.3, 0.15, 0.02);
                    level.sendParticles(ParticleTypes.WITCH, px - rx, py + 0.1, pz - rz, 1, 0.1, 0.2, 0.1, 0.01);
                }
                case SaintScriptureItem.ART_LOTUS -> {
                    double r = 1.3 + 0.25 * Math.cos(angle * 4.0);
                    level.sendParticles(ParticleTypes.FLAME, px + Math.cos(angle) * r, player.getY() + 0.15, pz + Math.sin(angle) * r, 1, 0, 0, 0, 0);
                    level.sendParticles(ParticleTypes.ENCHANT, px - Math.cos(angle) * r, player.getY() + 0.5, pz - Math.sin(angle) * r, 2, 0.1, 0.2, 0.1, 0.05);
                }
                case SaintScriptureItem.ART_VOID -> {
                    level.sendParticles(ParticleTypes.REVERSE_PORTAL, px + rx, py + 0.3, pz + rz, 2, 0.1, 0.2, 0.1, 0.04);
                    level.sendParticles(ParticleTypes.END_ROD, px - rx, py - 0.1, pz - rz, 1, 0.05, 0.1, 0.05, 0.01);
                }
            }
        }

        if (t % 40 == 0) {
            if (XiaoxiangCultivationBridge.isAvailable()) {
                long qiTick = Math.max(120L, Math.round(XiaoxiangCultivationBridge.getMaxQi(player) * 0.02));
                long progTick = Math.max(25L, Math.round(XiaoxiangCultivationBridge.getMaxCultivation(player) * 0.0015));
                XiaoxiangCultivationBridge.addQiAndProgress(player, qiTick, progTick);
            }
            switch (art) {
                case SaintScriptureItem.ART_SWORD -> {
                    player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 1, false, false));
                    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 80, 0, false, false));
                }
                case SaintScriptureItem.ART_FROST -> player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 0, false, false));
                case SaintScriptureItem.ART_FLAME -> {
                    player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 120, 0, false, false));
                    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 80, 1, false, false));
                }
                case SaintScriptureItem.ART_BODY -> {
                    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 2, false, false));
                    player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 80, 1, false, false));
                }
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
                case SaintScriptureItem.ART_VOID -> {
                    player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 2, false, false));
                    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 1, false, false));
                }
            }
        }
    }

    @SubscribeEvent
    public static void onFatalDamage(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!SaintScriptureItem.ART_LOTUS.equals(getActiveArt(player))) return;

        long now = player.serverLevel().getGameTime();
        if (now < player.getPersistentData().getLong(NBT_REVIVE_CD)) return;

        event.setCanceled(true);
        player.setHealth(player.getMaxHealth());
        player.getPersistentData().putLong(NBT_REVIVE_CD, now + 1200L);

        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY() + 1.0, player.getZ(), 60, 1.5, 1.5, 1.5, 0.3);
        level.playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 0.9F);
        player.sendSystemMessage(Component.literal("§6【混元不灭道章】万劫不灭金身发动，逆转生死并震退强敌！"));

        Vec3 c = player.position();
        AABB box = new AABB(c.x - 7, c.y - 3, c.z - 7, c.x + 7, c.y + 4, c.z + 7);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, m -> m != player && m.isAlive())) {
            Vec3 push = e.position().subtract(c).normalize().scale(2.2);
            e.setDeltaMovement(push.x, 0.8, push.z);
        }
    }
}
