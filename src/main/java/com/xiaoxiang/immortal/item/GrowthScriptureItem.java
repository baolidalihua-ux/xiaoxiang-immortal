package com.xiaoxiang.immortal.item;

import com.xiaoxiang.immortal.compat.XiaoxiangCultivationBridge;
import com.xiaoxiang.immortal.event.GrowthScriptureEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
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
 * Growth-Type Cultivation Scriptures (成长型无上功法):
 * - ZERO realm requirement to learn (凡人即可参悟入门!)
 * - Advances through 5 quality tiers (1阶·凡品 -> 2阶·灵品 -> 3阶·仙品 -> 4阶·圣品 -> 5阶·混沌无上品)
 *   via unique gameplay progression conditions (Kills / Damage Tanked / Cultivation & Alchemy Dao-Essence)
 * - Every tier advancement unlocks a brand-new exclusive spell (5 spells per scripture!)
 */
public class GrowthScriptureItem extends Item {
    public static final String PATH_SWORD = "growth_sword";
    public static final String PATH_BODY = "growth_body";
    public static final String PATH_STAR = "growth_star";

    public static final String[] TIER_NAMES = {
            "§71阶 · 凡品（初悟）",
            "§a2阶 · 灵品（小成）",
            "§b3阶 · 仙品（大成）",
            "§e4阶 · 圣品（圆满）",
            "§d5阶 · 混沌无上品（极境）"
    };
    public static final double[] TIER_MULT = {1.0, 1.4, 2.0, 2.8, 4.0};

    private final String pathId;
    private final String title;
    private final String conditionDesc;
    private final int[] thresholds;
    private final String[] spellNames;

    public GrowthScriptureItem(
            Properties properties,
            String pathId,
            String title,
            String conditionDesc,
            int[] thresholds,
            String[] spellNames
    ) {
        super(properties);
        this.pathId = pathId;
        this.title = title;
        this.conditionDesc = conditionDesc;
        this.thresholds = thresholds;
        this.spellNames = spellNames;
    }

    public String getPathId() { return pathId; }
    public String getTitle() { return title; }
    public int[] getThresholds() { return thresholds; }
    public String[] getSpellNames() { return spellNames; }

    public int computeTier(int progress) {
        int tier = 1;
        for (int th : thresholds) {
            if (progress >= th) tier++;
        }
        return Math.min(5, tier);
    }

    public static int getSelectedSpellIndex(ItemStack stack) {
        return stack.getOrCreateTag().getInt("SelectedSpell");
    }

    public static void syncItemDisplayTag(ItemStack stack, int progress, int tier) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putInt("GrowthProgress", progress);
        tag.putInt("GrowthTier", tier);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            GrowthScriptureEvents.activateGrowthPath(sp, pathId);
            int progress = GrowthScriptureEvents.getProgress(sp, pathId);
            int tier = computeTier(progress);
            syncItemDisplayTag(stack, progress, tier);

            if (player.isShiftKeyDown()) {
                int nextIdx = (getSelectedSpellIndex(stack) + 1) % tier;
                stack.getOrCreateTag().putInt("SelectedSpell", nextIdx);
                sp.displayClientMessage(Component.literal(
                        "§e【" + title + "】§f已切换法术 -> §b【" + spellNames[nextIdx] + "】 §7(当前 " + TIER_NAMES[tier - 1] + "§7)"
                ), true);
                sp.serverLevel().playSound(null, sp.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.8F, 1.3F);
                player.getCooldowns().addCooldown(this, 10);
            } else {
                int idx = Math.min(getSelectedSpellIndex(stack), tier - 1);
                double mult = XiaoxiangCultivationBridge.getSpellPowerMultiplier(sp) * TIER_MULT[tier - 1];
                castTierSpell(sp.serverLevel(), sp, idx, tier, mult);
                player.getCooldowns().addCooldown(this, 75 + idx * 20);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private void castTierSpell(ServerLevel level, ServerPlayer player, int idx, int tier, double mult) {
        switch (pathId) {
            case PATH_SWORD -> castSwordPathSpell(level, player, idx, mult);
            case PATH_BODY -> castBodyPathSpell(level, player, idx, mult);
            case PATH_STAR -> castStarPathSpell(level, player, idx, mult);
        }
    }

    private void castSwordPathSpell(ServerLevel level, ServerPlayer player, int idx, double mult) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        Vec3 c = player.position();
        switch (idx) {
            case 0 -> { // 1阶：剑气初鸣
                float dmg = (float) (18.0 * mult);
                for (int s = 2; s <= 10; s++) {
                    Vec3 p = eye.add(look.scale(s));
                    level.sendParticles(ParticleTypes.SWEEP_ATTACK, p.x, p.y, p.z, 1, 0.2, 0.2, 0.2, 0.01);
                    for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(p.x - 1.6, p.y - 1.4, p.z - 1.6, p.x + 1.6, p.y + 1.4, p.z + 1.6), m -> m != player && m.isAlive())) {
                        e.hurt(level.damageSources().magic(), dmg);
                    }
                }
                level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 1.4F);
                player.displayClientMessage(Component.literal(String.format("§7【剑气初鸣】造成 %.0f 剑气伤！", dmg)), true);
            }
            case 1 -> { // 2阶：青莲剑阵
                float dmg = (float) (28.0 * mult);
                for (int deg = 0; deg < 360; deg += 12) {
                    double r = Math.toRadians(deg);
                    level.sendParticles(ParticleTypes.END_ROD, c.x + Math.cos(r) * 7.5, c.y + 0.9, c.z + Math.sin(r) * 7.5, 2, 0.1, 0.2, 0.1, 0.02);
                }
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(c.x - 8, c.y - 2, c.z - 8, c.x + 8, c.y + 5, c.z + 8), m -> m != player && m.isAlive())) {
                    e.hurt(level.damageSources().magic(), dmg);
                    Vec3 push = e.position().subtract(c).normalize().scale(1.2);
                    e.setDeltaMovement(push.x, 0.4, push.z);
                }
                level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_RIPTIDE_2, SoundSource.PLAYERS, 1.0F, 1.2F);
                player.displayClientMessage(Component.literal(String.format("§a【青莲剑阵】回旋剑气造成 %.0f 伤并击退强敌！", dmg)), true);
            }
            case 2 -> { // 3阶：九天剑雨
                Vec3 t = eye.add(look.scale(14.0));
                float dmg = (float) (44.0 * mult);
                for (int i = 0; i < 12; i++) {
                    double ox = (level.random.nextDouble() - 0.5) * 10.0, oz = (level.random.nextDouble() - 0.5) * 10.0;
                    for (int h = 0; h <= 14; h += 2) level.sendParticles(ParticleTypes.END_ROD, t.x + ox, t.y + h, t.z + oz, 2, 0.1, 0.2, 0.1, 0.02);
                }
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(t.x - 6, t.y - 4, t.z - 6, t.x + 6, t.y + 8, t.z + 6), m -> m != player && m.isAlive())) {
                    e.hurt(level.damageSources().magic(), dmg);
                }
                level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 1.0F, 1.3F);
                player.displayClientMessage(Component.literal(String.format("§b【九天剑雨】12道仙剑天降造成 %.0f 伤！", dmg)), true);
            }
            case 3 -> { // 4阶：万剑归元斩
                float dmg = (float) (66.0 * mult);
                for (int s = 2; s <= 18; s++) {
                    Vec3 p = eye.add(look.scale(s));
                    level.sendParticles(ParticleTypes.SONIC_BOOM, p.x, p.y, p.z, 1, 0, 0, 0, 0);
                    level.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 4, 0.5, 0.5, 0.5, 0.04);
                    for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(p.x - 2.4, p.y - 2.0, p.z - 2.4, p.x + 2.4, p.y + 2.0, p.z + 2.4), m -> m != player && m.isAlive())) {
                        e.hurt(level.damageSources().sonicBoom(player), dmg);
                    }
                }
                level.playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.0F, 1.15F);
                player.displayClientMessage(Component.literal(String.format("§e【万剑归元斩】18格巨剑光束造成 %.0f 破甲伤！", dmg)), true);
            }
            default -> { // 5阶：太初诛仙剑域
                float dmg = (float) (95.0 * mult);
                for (int deg = 0; deg < 360; deg += 5) {
                    double r = Math.toRadians(deg);
                    level.sendParticles(ParticleTypes.END_ROD, c.x + Math.cos(r) * 18.0, c.y + 1.0, c.z + Math.sin(r) * 18.0, 2, 0.2, 0.5, 0.2, 0.04);
                    if (deg % 15 == 0) level.sendParticles(ParticleTypes.DRAGON_BREATH, c.x + Math.cos(r) * 10.0, c.y + 2.0, c.z + Math.sin(r) * 10.0, 4, 0.4, 0.5, 0.4, 0.05);
                }
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(c.x - 20, c.y - 6, c.z - 20, c.x + 20, c.y + 12, c.z + 20), m -> m != player && m.isAlive())) {
                    e.hurt(level.damageSources().sonicBoom(player), dmg);
                    e.setDeltaMovement(e.getDeltaMovement().add(0, 0.9, 0));
                }
                level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 1.4F, 0.75F);
                player.displayClientMessage(Component.literal(String.format("§d【太初诛仙剑域】20格终极剑域轰杀造成 %.0f 混沌剑伤！", dmg)), true);
            }
        }
    }

    private void castBodyPathSpell(ServerLevel level, ServerPlayer player, int idx, double mult) {
        Vec3 c = player.position();
        switch (idx) {
            case 0 -> { // 1阶：铁骨震劲
                float dmg = (float) (16.0 * mult);
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 0));
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(c.x - 5, c.y - 2, c.z - 5, c.x + 5, c.y + 4, c.z + 5), m -> m != player && m.isAlive())) {
                    e.hurt(level.damageSources().magic(), dmg);
                    Vec3 push = e.position().subtract(c).normalize().scale(1.3);
                    e.setDeltaMovement(push.x, 0.45, push.z);
                }
                level.sendParticles(ParticleTypes.CRIT, c.x, c.y + 1.0, c.z, 25, 2.0, 0.5, 2.0, 0.1);
                level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.9F, 0.8F);
                player.displayClientMessage(Component.literal(String.format("§7【铁骨震劲】获得抗性并震伤周围 %.0f 点！", dmg)), true);
            }
            case 1 -> { // 2阶：气血沸腾
                player.heal(player.getMaxHealth() * 0.35F);
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 1));
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 2));
                level.sendParticles(ParticleTypes.CRIMSON_SPORE, c.x, c.y + 1.0, c.z, 40, 1.2, 1.0, 1.2, 0.08);
                level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.9F, 0.8F);
                player.displayClientMessage(Component.literal("§a【气血沸腾】回血 35% 并激发力量与气血护盾！"), true);
            }
            case 2 -> { // 3阶：玄黄崩山印
                float dmg = (float) (46.0 * mult);
                for (int deg = 0; deg < 360; deg += 10) {
                    double r = Math.toRadians(deg);
                    level.sendParticles(ParticleTypes.EXPLOSION, c.x + Math.cos(r) * 8.0, c.y + 0.5, c.z + Math.sin(r) * 8.0, 1, 0.2, 0.2, 0.2, 0.0);
                }
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(c.x - 10, c.y - 3, c.z - 10, c.x + 10, c.y + 6, c.z + 10), m -> m != player && m.isAlive())) {
                    e.hurt(level.damageSources().magic(), dmg);
                    e.setDeltaMovement(e.getDeltaMovement().add(0, 0.95, 0));
                }
                level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.0F, 0.75F);
                player.displayClientMessage(Component.literal(String.format("§b【玄黄崩山印】震裂大地造成 %.0f 崩山重伤！", dmg)), true);
            }
            case 3 -> { // 4阶：不灭金身
                player.heal(player.getMaxHealth() * 0.5F);
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 240, 3));
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 240, 2));
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 240, 4));
                level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, c.x, c.y + 1.0, c.z, 55, 1.4, 1.2, 1.4, 0.2);
                level.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 1.0F);
                player.displayClientMessage(Component.literal("§e【不灭金身】12秒圣体金身降临，大幅减伤并持续回血！"), true);
            }
            default -> { // 5阶：盘古开天拳
                float dmg = (float) (105.0 * mult);
                player.heal(player.getMaxHealth() * 0.6F);
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 300, 4));
                for (int deg = 0; deg < 360; deg += 6) {
                    double r = Math.toRadians(deg);
                    level.sendParticles(ParticleTypes.EXPLOSION, c.x + Math.cos(r) * 14.0, c.y + 1.0, c.z + Math.sin(r) * 14.0, 1, 0.5, 0.5, 0.5, 0.0);
                }
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(c.x - 22, c.y - 6, c.z - 22, c.x + 22, c.y + 12, c.z + 22), m -> m != player && m.isAlive())) {
                    e.hurt(level.damageSources().sonicBoom(player), dmg);
                    Vec3 push = e.position().subtract(c).normalize().scale(2.5);
                    e.setDeltaMovement(push.x, 1.1, push.z);
                }
                level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.5F, 0.55F);
                player.displayClientMessage(Component.literal(String.format("§d【盘古开天拳】22格开天冲击造成 %.0f 混沌拳伤！", dmg)), true);
            }
        }
    }

    private void castStarPathSpell(ServerLevel level, ServerPlayer player, int idx, double mult) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        Vec3 c = player.position();
        switch (idx) {
            case 0 -> { // 1阶：聚星引气
                float dmg = (float) (18.0 * mult);
                XiaoxiangCultivationBridge.addQiAndProgress(player, Math.max(2000L, Math.round(XiaoxiangCultivationBridge.getMaxQi(player) * 0.12)), 0L);
                Vec3 t = eye.add(look.scale(10.0));
                level.sendParticles(ParticleTypes.END_ROD, t.x, t.y, t.z, 20, 1.0, 1.0, 1.0, 0.06);
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(t.x - 3, t.y - 3, t.z - 3, t.x + 3, t.y + 3, t.z + 3), m -> m != player && m.isAlive())) {
                    e.hurt(level.damageSources().magic(), dmg);
                }
                level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.4F);
                player.displayClientMessage(Component.literal(String.format("§7【聚星引气】回复 12%% 灵气并造成 %.0f 星伤！", dmg)), true);
            }
            case 1 -> { // 2阶：星辉治愈
                player.heal(player.getMaxHealth() * 0.45F);
                player.removeAllEffects();
                XiaoxiangCultivationBridge.addQiAndProgress(player, Math.max(15000L, Math.round(XiaoxiangCultivationBridge.getMaxQi(player) * 0.25)), 0L);
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, c.x, c.y + 1.0, c.z, 35, 1.2, 1.0, 1.2, 0.08);
                level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.1F);
                player.displayClientMessage(Component.literal("§a【星辉治愈】回复 45% 生命与 25% 灵气，净化负面状态！"), true);
            }
            case 2 -> { // 3阶：周天星锁
                float dmg = (float) (40.0 * mult);
                for (int deg = 0; deg < 360; deg += 10) {
                    double r = Math.toRadians(deg);
                    level.sendParticles(ParticleTypes.ENCHANT, c.x + Math.cos(r) * 11.0, c.y + 1.0, c.z + Math.sin(r) * 11.0, 3, 0.2, 0.5, 0.2, 0.05);
                }
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(c.x - 12, c.y - 4, c.z - 12, c.x + 12, c.y + 8, c.z + 12), m -> m != player && m.isAlive())) {
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 160, 4));
                    e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 160, 0));
                    e.hurt(level.damageSources().magic(), dmg);
                }
                level.playSound(null, player.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.0F, 1.3F);
                player.displayClientMessage(Component.literal(String.format("§b【周天星锁】锁困 12 格内敌人并造成 %.0f 星伤！", dmg)), true);
            }
            case 3 -> { // 4阶：大日星陨
                Vec3 t = eye.add(look.scale(16.0));
                float dmg = (float) (72.0 * mult);
                for (int h = 0; h <= 18; h += 2) {
                    level.sendParticles(ParticleTypes.FLAME, t.x, t.y + h, t.z, 8, 1.2, 0.5, 1.2, 0.08);
                    level.sendParticles(ParticleTypes.END_ROD, t.x, t.y + h, t.z, 6, 1.0, 0.5, 1.0, 0.05);
                }
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(t.x - 9, t.y - 5, t.z - 9, t.x + 9, t.y + 8, t.z + 9), m -> m != player && m.isAlive())) {
                    e.setSecondsOnFire(8);
                    e.hurt(level.damageSources().magic(), dmg);
                }
                level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.2F, 0.8F);
                player.displayClientMessage(Component.literal(String.format("§e【大日星陨】烈日陨星轰击造成 %.0f 伤！", dmg)), true);
            }
            default -> { // 5阶：万道归墟域
                Vec3 t = eye.add(look.scale(14.0));
                float dmg = (float) (100.0 * mult);
                XiaoxiangCultivationBridge.addQiAndProgress(player, Math.max(500000L, XiaoxiangCultivationBridge.getMaxQi(player)), 0L);
                for (int i = 0; i < 60; i++) {
                    double ang = i * 0.4;
                    double rad = 1.0 + (i % 12) * 0.9;
                    level.sendParticles(ParticleTypes.REVERSE_PORTAL, t.x + Math.cos(ang) * rad, t.y + 1.0, t.z + Math.sin(ang) * rad, 3, 0.3, 0.3, 0.3, 0.05);
                }
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(t.x - 14, t.y - 6, t.z - 14, t.x + 14, t.y + 10, t.z + 14), m -> m != player && m.isAlive())) {
                    Vec3 pull = t.subtract(e.position()).normalize().scale(1.6);
                    e.setDeltaMovement(pull.x, 0.4, pull.z);
                    e.hurt(level.damageSources().sonicBoom(player), dmg);
                }
                level.playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.3F, 0.75F);
                player.displayClientMessage(Component.literal(String.format("§d【万道归墟域】瞬间回满灵气并引力坍缩造成 %.0f 归墟伤！", dmg)), true);
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        int prog = stack.hasTag() ? stack.getTag().getInt("GrowthProgress") : 0;
        int tier = Math.max(1, stack.hasTag() ? stack.getTag().getInt("GrowthTier") : 1);
        int sel = Math.min(getSelectedSpellIndex(stack), tier - 1);

        tooltip.add(Component.literal("§a不限修为学习 §7| §6成长型无上功法"));
        tooltip.add(Component.literal("§f当前品质：" + TIER_NAMES[tier - 1] + " §7(威力倍率 ×" + String.format("%.1f", TIER_MULT[tier - 1]) + ")"));
        if (tier < 5) {
            tooltip.add(Component.literal("§e进阶条件：§f" + conditionDesc + " §b(" + prog + " / " + thresholds[tier - 1] + ")"));
        } else {
            tooltip.add(Component.literal("§d已臻混沌无上极境！全部 5 门法术已领悟！"));
        }
        tooltip.add(Component.literal("§b当前法术：§e【" + spellNames[sel] + "】 §7(潜行+右键切换)"));
        StringBuilder unlocked = new StringBuilder("§7已解锁：");
        for (int i = 0; i < tier; i++) {
            if (i > 0) unlocked.append("、");
            unlocked.append(spellNames[i]);
        }
        tooltip.add(Component.literal(unlocked.toString()));
    }
}
