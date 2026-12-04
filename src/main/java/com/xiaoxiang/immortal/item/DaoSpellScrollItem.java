package com.xiaoxiang.immortal.item;

import com.xiaoxiang.immortal.compat.XiaoxiangCultivationBridge;
import com.xiaoxiang.immortal.origin.SupremeOneBreakthrough;
import net.minecraft.core.BlockPos;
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
 * 6 Standalone Realm-Exclusive Active Dao Spell Scrolls (3 Immortal Spells + 3 Saint Spells)
 * with strict Realm casting requirements & full Spell Power scaling.
 */
public class DaoSpellScrollItem extends Item {
    public static final String SPELL_SWORD_RAIN = "sword_rain";
    public static final String SPELL_VOID_BLINK = "void_blink";
    public static final String SPELL_JADE_HEAL = "jade_heal";
    public static final String SPELL_CHAOS_METEOR = "chaos_meteor";
    public static final String SPELL_SAINT_DOMAIN = "saint_domain";
    public static final String SPELL_DAO_ANNIHILATION = "dao_annihilation";

    private final String spellId;
    private final String title;
    private final String minRealmEnum;
    private final String minRealmLabel;
    private final int cooldownTicks;
    private final String desc;

    public DaoSpellScrollItem(
            Properties properties,
            String spellId,
            String title,
            String minRealmEnum,
            String minRealmLabel,
            int cooldownTicks,
            String desc
    ) {
        super(properties);
        this.spellId = spellId;
        this.title = title;
        this.minRealmEnum = minRealmEnum;
        this.minRealmLabel = minRealmLabel;
        this.cooldownTicks = cooldownTicks;
        this.desc = desc;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            if (SupremeOneBreakthrough.isRealmOne(sp)) {
                sp.sendSystemMessage(Component.literal("§f【至高境 · 一】万术归寂，此境唯余唯一法术「归一」，其余诸术皆已消散！"));
                player.getCooldowns().addCooldown(this, 20);
                return InteractionResultHolder.fail(stack);
            }
            if (!sp.isCreative() && !XiaoxiangCultivationBridge.hasReachedRealm(sp, minRealmEnum)) {
                String cur = XiaoxiangCultivationBridge.getPlayerRealmDisplayName(sp);
                sp.sendSystemMessage(Component.literal(
                        "§c【境界不足】施展法术 " + title + " 需要达到 §e" + minRealmLabel + " §c，你当前境界为 §7" + cur + "§c！"
                ));
                player.getCooldowns().addCooldown(this, 20);
                return InteractionResultHolder.fail(stack);
            }

            ServerLevel sLevel = sp.serverLevel();
            double mult = XiaoxiangCultivationBridge.getSpellPowerMultiplier(sp);
            switch (spellId) {
                case SPELL_SWORD_RAIN -> castSwordRain(sLevel, sp, mult);
                case SPELL_VOID_BLINK -> castVoidBlink(sLevel, sp, mult);
                case SPELL_JADE_HEAL -> castJadeHeal(sLevel, sp, mult);
                case SPELL_CHAOS_METEOR -> castChaosMeteor(sLevel, sp, mult);
                case SPELL_SAINT_DOMAIN -> castSaintDomain(sLevel, sp, mult);
                case SPELL_DAO_ANNIHILATION -> castDaoAnnihilation(sLevel, sp, mult);
            }
            player.getCooldowns().addCooldown(this, cooldownTicks);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private void castSwordRain(ServerLevel level, ServerPlayer player, double mult) {
        Vec3 target = player.getEyePosition().add(player.getLookAngle().normalize().scale(14.0));
        for (int i = 0; i < 12; i++) {
            double ox = (level.random.nextDouble() - 0.5) * 10.0;
            double oz = (level.random.nextDouble() - 0.5) * 10.0;
            for (int h = 0; h <= 14; h += 2) {
                level.sendParticles(ParticleTypes.END_ROD, target.x + ox, target.y + h, target.z + oz, 2, 0.1, 0.2, 0.1, 0.02);
            }
        }
        float dmg = (float) (48.0 * mult);
        AABB box = new AABB(target.x - 6, target.y - 4, target.z - 6, target.x + 6, target.y + 8, target.z + 6);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, m -> m != player && m.isAlive())) {
            e.hurt(level.damageSources().magic(), dmg);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_RETURN, SoundSource.PLAYERS, 1.0F, 1.3F);
        player.displayClientMessage(Component.literal(String.format("§b【仙术 · 万剑天降】法术倍率 ×%.1f，剑雨造成 %.0f 伤害！", mult, dmg)), true);
    }

    private void castVoidBlink(ServerLevel level, ServerPlayer player, double mult) {
        Vec3 start = player.position();
        Vec3 dir = player.getLookAngle().normalize();
        Vec3 dest = start;
        for (int step = 2; step <= 20; step++) {
            Vec3 cand = player.getEyePosition().add(dir.scale(step));
            BlockPos bp = BlockPos.containing(cand);
            if (!level.getBlockState(bp).isAir() || !level.getBlockState(bp.above()).isAir()) break;
            dest = cand;
        }
        level.sendParticles(ParticleTypes.PORTAL, start.x, start.y + 1.0, start.z, 35, 0.5, 0.8, 0.5, 0.2);
        player.teleportTo(dest.x, dest.y, dest.z);
        player.fallDistance = 0.0F;
        level.sendParticles(ParticleTypes.END_ROD, dest.x, dest.y + 1.0, dest.z, 35, 0.6, 0.8, 0.6, 0.1);
        float dmg = (float) (24.0 * mult);
        AABB box = new AABB(dest.x - 4.5, dest.y - 2, dest.z - 4.5, dest.x + 4.5, dest.y + 4, dest.z + 4.5);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, m -> m != player && m.isAlive())) {
            e.hurt(level.damageSources().magic(), dmg);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.2F);
        player.displayClientMessage(Component.literal("§b【仙术 · 缩地成寸】一步踏虚瞬移并震伤落点周围敌人！"), true);
    }

    private void castJadeHeal(ServerLevel level, ServerPlayer player, double mult) {
        player.heal(player.getMaxHealth() * 0.6F);
        player.removeAllEffects();
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 160, 2));
        XiaoxiangCultivationBridge.addQiAndProgress(player, Math.max(80000L, Math.round(XiaoxiangCultivationBridge.getMaxQi(player) * 0.25)), 0L);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.0, player.getZ(), 40, 1.2, 1.0, 1.2, 0.08);
        level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.15F);
        player.displayClientMessage(Component.literal("§a【仙术 · 青莲回春】回复 60% 生命与 25% 灵气，净化一切负面状态！"), true);
    }

    private void castChaosMeteor(ServerLevel level, ServerPlayer player, double mult) {
        Vec3 target = player.getEyePosition().add(player.getLookAngle().normalize().scale(18.0));
        for (int h = 0; h <= 20; h++) {
            level.sendParticles(ParticleTypes.DRAGON_BREATH, target.x - h * 0.3, target.y + h, target.z - h * 0.3, 6, 0.8, 0.8, 0.8, 0.05);
            if (h % 3 == 0) level.sendParticles(ParticleTypes.EXPLOSION, target.x, target.y + 1.0, target.z, 3, 2.5, 1.5, 2.5, 0.0);
        }
        float dmg = (float) (88.0 * mult);
        AABB box = new AABB(target.x - 9, target.y - 5, target.z - 9, target.x + 9, target.y + 8, target.z + 9);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, m -> m != player && m.isAlive())) {
            e.hurt(level.damageSources().magic(), dmg);
            e.setDeltaMovement(e.getDeltaMovement().add(0, 1.0, 0));
        }
        level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.2F, 0.75F);
        player.displayClientMessage(Component.literal(String.format("§d【圣术 · 混沌陨星】法术倍率 ×%.1f，天降陨星造成 %.0f 爆伤！", mult, dmg)), true);
    }

    private void castSaintDomain(ServerLevel level, ServerPlayer player, double mult) {
        Vec3 c = player.position();
        for (int deg = 0; deg < 360; deg += 5) {
            double r = Math.toRadians(deg);
            level.sendParticles(ParticleTypes.END_ROD, c.x + Math.cos(r) * 15.0, c.y + 0.5, c.z + Math.sin(r) * 15.0, 2, 0.1, 0.3, 0.1, 0.02);
        }
        float dmg = (float) (72.0 * mult);
        AABB box = new AABB(c.x - 16, c.y - 5, c.z - 16, c.x + 16, c.y + 10, c.z + 16);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, m -> m != player && m.isAlive())) {
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 3));
            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 2));
            e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0));
            e.hurt(level.damageSources().magic(), dmg);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 0.8F, 1.4F);
        player.displayClientMessage(Component.literal(String.format("§6【圣术 · 圣威镇压】展开 16 格圣威法域，镇压并重创敌人 %.0f 伤！", dmg)), true);
    }

    private void castDaoAnnihilation(ServerLevel level, ServerPlayer player, double mult) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        float dmg = (float) (125.0 * mult);
        for (int step = 2; step <= 28; step++) {
            Vec3 p = eye.add(look.scale(step));
            level.sendParticles(ParticleTypes.SONIC_BOOM, p.x, p.y, p.z, 1, 0, 0, 0, 0);
            level.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 5, 0.6, 0.6, 0.6, 0.05);
            AABB box = new AABB(p.x - 2.6, p.y - 2.6, p.z - 2.6, p.x + 2.6, p.y + 2.6, p.z + 2.6);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, m -> m != player && m.isAlive())) {
                e.hurt(level.damageSources().sonicBoom(player), dmg);
            }
        }
        level.playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.3F, 0.7F);
        player.displayClientMessage(Component.literal(String.format("§5【圣术 · 大道寂灭斩】法术倍率 ×%.1f，贯通 28 格造成 %.0f 寂灭圣伤！", mult, dmg)), true);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§e施展境界要求：§b" + minRealmLabel + " 及以上"));
        tooltip.add(Component.literal("§d法术效果：§f" + desc));
        tooltip.add(Component.literal("§7全额受人物法术威力与境界倍率加成，右键即可施展"));
    }
}
