package com.xiaoxiang.immortal.item;

import com.xiaoxiang.immortal.compat.XiaoxiangCultivationBridge;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 6 Realm-Exclusive Dharma Treasures (3 Immortal Realm + 3 Saint Realm).
 * Tagged in xiaoxiang_cultivation:refinable so all refinement bonuses are handled purely by the main mod natively.
 */
public class RealmTreasureItem extends Item {
    public static final String TREASURE_BELL = "immortal_bell";
    public static final String TREASURE_GOURD = "jade_gourd";
    public static final String TREASURE_FAN = "flame_fan";
    public static final String TREASURE_MIRROR = "chaos_mirror";
    public static final String TREASURE_PAGODA = "hongmeng_pagoda";
    public static final String TREASURE_HALBERD = "pangu_halberd";

    private final String treasureId;
    private final String title;
    private final String minRealmEnum;
    private final String minRealmLabel;
    private final int cooldownTicks;
    private final String abilityDesc;

    public RealmTreasureItem(
            Properties properties,
            String treasureId,
            String title,
            String minRealmEnum,
            String minRealmLabel,
            int cooldownTicks,
            String abilityDesc
    ) {
        super(properties);
        this.treasureId = treasureId;
        this.title = title;
        this.minRealmEnum = minRealmEnum;
        this.minRealmLabel = minRealmLabel;
        this.cooldownTicks = cooldownTicks;
        this.abilityDesc = abilityDesc;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            if (!sp.isCreative() && !XiaoxiangCultivationBridge.hasReachedRealm(sp, minRealmEnum)) {
                String cur = XiaoxiangCultivationBridge.getPlayerRealmDisplayName(sp);
                sp.sendSystemMessage(Component.literal(
                        "§c【境界不足】催动法宝 " + title + " 需要达到 §e" + minRealmLabel + " §c，你当前境界为 §7" + cur + "§c！"
                ));
                player.getCooldowns().addCooldown(this, 20);
                return InteractionResultHolder.fail(stack);
            }

            ServerLevel sLevel = sp.serverLevel();
            double mult = XiaoxiangCultivationBridge.getSpellPowerMultiplier(sp);
            switch (treasureId) {
                case TREASURE_BELL -> castBell(sLevel, sp, mult);
                case TREASURE_GOURD -> castGourd(sLevel, sp, mult);
                case TREASURE_FAN -> castFan(sLevel, sp, mult);
                case TREASURE_MIRROR -> castMirror(sLevel, sp, mult);
                case TREASURE_PAGODA -> castPagoda(sLevel, sp, mult);
                case TREASURE_HALBERD -> castHalberd(sLevel, sp, mult);
            }
            player.getCooldowns().addCooldown(this, cooldownTicks);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private void castBell(ServerLevel level, ServerPlayer player, double mult) {
        Vec3 c = player.position();
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 160, 2));
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 160, 3));
        for (int deg = 0; deg < 360; deg += 8) {
            double r = Math.toRadians(deg);
            level.sendParticles(ParticleTypes.END_ROD, c.x + Math.cos(r) * 11.0, c.y + 1.0, c.z + Math.sin(r) * 11.0, 2, 0.15, 0.3, 0.15, 0.02);
        }
        float dmg = (float) (46.0 * mult);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(c.x - 12, c.y - 4, c.z - 12, c.x + 12, c.y + 6, c.z + 12), m -> m != player && m.isAlive())) {
            e.hurt(level.damageSources().magic(), dmg);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 3));
            Vec3 push = e.position().subtract(c).normalize().scale(1.8);
            e.setDeltaMovement(push.x, 0.55, push.z);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 1.5F, 0.65F);
        player.displayClientMessage(Component.literal(String.format("§b【九霄镇魂钟 · 镇魂钟鸣】音波震慑造成 %.0f 仙伤并获得金钟护体！", dmg)), true);
    }

    private void castGourd(ServerLevel level, ServerPlayer player, double mult) {
        if (player.isShiftKeyDown()) {
            player.heal(player.getMaxHealth() * 0.5F);
            XiaoxiangCultivationBridge.addQiAndProgress(player, Math.max(120000L, Math.round(XiaoxiangCultivationBridge.getMaxQi(player) * 0.30)), 0L);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.0, player.getZ(), 35, 1.0, 1.0, 1.0, 0.08);
            level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 1.0F, 1.1F);
            player.displayClientMessage(Component.literal("§a【青莲造化葫芦 · 饮仙露】回复 50% 生命与 30% 灵气！"), true);
        } else {
            Vec3 eye = player.getEyePosition(), look = player.getLookAngle().normalize();
            float dmg = (float) (54.0 * mult);
            for (int s = 2; s <= 15; s++) {
                Vec3 p = eye.add(look.scale(s));
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, p.x, p.y, p.z, 4, 0.6, 0.4, 0.6, 0.05);
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, p.x, p.y, p.z, 1, 0.3, 0.3, 0.3, 0.01);
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(p.x - 2.2, p.y - 1.8, p.z - 2.2, p.x + 2.2, p.y + 1.8, p.z + 2.2), m -> m != player && m.isAlive())) {
                    e.hurt(level.damageSources().magic(), dmg);
                }
            }
            level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 1.0F, 1.25F);
            player.displayClientMessage(Component.literal(String.format("§a【青莲造化葫芦 · 葫芦吐剑】碧玉剑气洪流造成 %.0f 伤！", dmg)), true);
        }
    }

    private void castFan(ServerLevel level, ServerPlayer player, double mult) {
        Vec3 eye = player.getEyePosition(), look = player.getLookAngle().normalize();
        float dmg = (float) (62.0 * mult);
        for (int s = 2; s <= 16; s++) {
            Vec3 p = eye.add(look.scale(s));
            double spread = 0.5 + s * 0.25;
            level.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 8, spread, 0.5, spread, 0.08);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(p.x - spread - 1.5, p.y - 2.0, p.z - spread - 1.5, p.x + spread + 1.5, p.y + 2.5, p.z + spread + 1.5), m -> m != player && m.isAlive())) {
                e.setSecondsOnFire(10);
                e.hurt(level.damageSources().inFire(), dmg);
                e.setDeltaMovement(look.x * 1.6, 0.75, look.z * 1.6);
            }
        }
        level.playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.2F, 0.75F);
        player.displayClientMessage(Component.literal(String.format("§6【天凰焚天扇 · 九天凰炎风】烈焰风暴造成 %.0f 凰炎伤！", dmg)), true);
    }

    private void castMirror(ServerLevel level, ServerPlayer player, double mult) {
        Vec3 eye = player.getEyePosition(), look = player.getLookAngle().normalize();
        float dmg = (float) (88.0 * mult);
        for (int s = 2; s <= 24; s++) {
            Vec3 p = eye.add(look.scale(s));
            level.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 4, 0.3, 0.3, 0.3, 0.02);
            level.sendParticles(ParticleTypes.WITCH, p.x, p.y, p.z, 4, 0.4, 0.4, 0.4, 0.03);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(p.x - 2.4, p.y - 2.4, p.z - 2.4, p.x + 2.4, p.y + 2.4, p.z + 2.4), m -> m != player && m.isAlive())) {
                e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 160, 0));
                e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 2));
                e.hurt(level.damageSources().sonicBoom(player), dmg);
            }
        }
        level.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.2F, 1.4F);
        player.displayClientMessage(Component.literal(String.format("§d【太初玄天镜 · 玄天寂灭光】24格玄光贯通造成 %.0f 圣伤！", dmg)), true);
    }

    private void castPagoda(ServerLevel level, ServerPlayer player, double mult) {
        Vec3 target = player.getEyePosition().add(player.getLookAngle().normalize().scale(14.0));
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 220, 4));
        for (int h = 0; h <= 20; h++) {
            double rad = Math.max(1.2, 6.0 - h * 0.22);
            for (int deg = 0; deg < 360; deg += 45) {
                double r = Math.toRadians(deg);
                level.sendParticles(ParticleTypes.END_ROD, target.x + Math.cos(r) * rad, target.y + h, target.z + Math.sin(r) * rad, 1, 0.05, 0.05, 0.05, 0.01);
            }
        }
        float dmg = (float) (96.0 * mult);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(target.x - 10, target.y - 5, target.z - 10, target.x + 10, target.y + 12, target.z + 10), m -> m != player && m.isAlive())) {
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 180, 5));
            e.setDeltaMovement(0, -1.5, 0);
            e.hurt(level.damageSources().magic(), dmg);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.4F, 0.5F);
        player.displayClientMessage(Component.literal(String.format("§e【鸿蒙玲珑宝塔 · 宝塔镇世】镇压强敌造成 %.0f 圣压重伤！", dmg)), true);
    }

    private void castHalberd(ServerLevel level, ServerPlayer player, double mult) {
        Vec3 eye = player.getEyePosition(), look = player.getLookAngle().normalize();
        float dmg = (float) (118.0 * mult);
        for (int s = 2; s <= 22; s++) {
            Vec3 p = eye.add(look.scale(s));
            level.sendParticles(ParticleTypes.SONIC_BOOM, p.x, p.y, p.z, 1, 0, 0, 0, 0);
            level.sendParticles(ParticleTypes.DRAGON_BREATH, p.x, p.y, p.z, 6, 0.8, 0.8, 0.8, 0.06);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(p.x - 3.0, p.y - 3.0, p.z - 3.0, p.x + 3.0, p.y + 3.0, p.z + 3.0), m -> m != player && m.isAlive())) {
                e.hurt(level.damageSources().sonicBoom(player), dmg);
                e.setDeltaMovement(look.x * 1.4, 0.85, look.z * 1.4);
            }
        }
        level.playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.4F, 0.65F);
        player.displayClientMessage(Component.literal(String.format("§5【盘古开天戟 · 开天裂地】22格混沌裂隙造成 %.0f 终极开天伤！", dmg)), true);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§e催动境界要求：§b" + minRealmLabel + " 及以上"));
        tooltip.add(Component.literal("§6法宝神通：§f" + abilityDesc));
        tooltip.add(Component.literal("§7支持主模组原生精炼系统（直接沿用原版材料与精炼加成）"));
    }
}
