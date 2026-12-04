package com.xiaoxiang.immortal.item;

import com.xiaoxiang.immortal.compat.XiaoxiangCultivationBridge;
import com.xiaoxiang.immortal.event.SaintScriptureEvents;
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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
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
 * 8 Realm-Exclusive Cultivation Scriptures (4 Immortal Dao + 4 Saint Era)
 * with strict Realm learning requirements, unique particle auras, combat passives, and Spell-Power-scaled active abilities.
 */
public class SaintScriptureItem extends Item {
    // Immortal Realm Scriptures
    public static final String ART_SWORD = "jiuxiao_sword";
    public static final String ART_FROST = "qionghua_frost";
    public static final String ART_FLAME = "tianhuang_flame";
    public static final String ART_BODY = "xuanhuang_body";
    // Saint Realm Scriptures
    public static final String ART_STAR = "taichu_star";
    public static final String ART_THUNDER = "hongmeng_thunder";
    public static final String ART_LOTUS = "hunyuan_lotus";
    public static final String ART_VOID = "void_time";

    private final String artId;
    private final String title;
    private final String minRealmEnum;
    private final String minRealmLabel;
    private final String passiveDesc;
    private final String activeDesc;

    public SaintScriptureItem(
            Properties properties,
            String artId,
            String title,
            String minRealmEnum,
            String minRealmLabel,
            String passiveDesc,
            String activeDesc
    ) {
        super(properties);
        this.artId = artId;
        this.title = title;
        this.minRealmEnum = minRealmEnum;
        this.minRealmLabel = minRealmLabel;
        this.passiveDesc = passiveDesc;
        this.activeDesc = activeDesc;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            if (!serverPlayer.isCreative() && !XiaoxiangCultivationBridge.hasReachedRealm(serverPlayer, minRealmEnum)) {
                String cur = XiaoxiangCultivationBridge.getPlayerRealmDisplayName(serverPlayer);
                serverPlayer.sendSystemMessage(Component.literal(
                        "§c【境界不足】参悟/催动 " + title + " 需要达到 §e" + minRealmLabel + " §c，你当前境界为 §7" + cur + "§c！"
                ));
                player.getCooldowns().addCooldown(this, 20);
                return InteractionResultHolder.fail(stack);
            }

            ServerLevel sLevel = serverPlayer.serverLevel();
            if (player.isShiftKeyDown()) {
                SaintScriptureEvents.setActiveArt(serverPlayer, artId);
                serverPlayer.sendSystemMessage(Component.literal("§d【大道参悟】已切换并激活本界独有功法 §e" + title + "§d！专属异象与被动神通已生效。"));
                sLevel.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.2, player.getZ(), 50, 1.4, 1.4, 1.4, 0.08);
                sLevel.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 1.2F);
                player.getCooldowns().addCooldown(this, 25);
            } else {
                if (SaintScriptureEvents.getActiveArt(serverPlayer).isEmpty()) {
                    SaintScriptureEvents.setActiveArt(serverPlayer, artId);
                }
                double mult = XiaoxiangCultivationBridge.getSpellPowerMultiplier(serverPlayer);
                switch (artId) {
                    case ART_SWORD -> castSwordVolley(sLevel, serverPlayer, mult);
                    case ART_FROST -> castFrostDomain(sLevel, serverPlayer, mult);
                    case ART_FLAME -> castPhoenixFlame(sLevel, serverPlayer, mult);
                    case ART_BODY -> castXuanhuangQuake(sLevel, serverPlayer, mult);
                    case ART_STAR -> castStarfall(sLevel, serverPlayer, mult);
                    case ART_THUNDER -> castThunderDomain(sLevel, serverPlayer, mult);
                    case ART_LOTUS -> castHunyuanLotus(sLevel, serverPlayer, mult);
                    case ART_VOID -> castVoidCollapse(sLevel, serverPlayer, mult);
                }
                player.getCooldowns().addCooldown(this, artId.equals(ART_LOTUS) || artId.equals(ART_VOID) ? 180 : 120);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private void castSwordVolley(ServerLevel level, ServerPlayer player, double mult) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        float dmg = (float) (38.0 * mult);
        for (int step = 2; step <= 16; step++) {
            Vec3 p = eye.add(look.scale(step));
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, p.x, p.y, p.z, 2, 0.7, 0.4, 0.7, 0.02);
            level.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 4, 0.8, 0.5, 0.8, 0.04);
            AABB box = new AABB(p.x - 2.2, p.y - 1.8, p.z - 2.2, p.x + 2.2, p.y + 1.8, p.z + 2.2);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, m -> m != player && m.isAlive())) {
                e.hurt(level.damageSources().magic(), dmg);
            }
        }
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 1.35F);
        player.displayClientMessage(Component.literal(String.format("§b【九霄御剑 · 万剑归宗】法术倍率 ×%.1f，造成 %.0f 剑气伤！", mult, dmg)), true);
    }

    private void castFrostDomain(ServerLevel level, ServerPlayer player, double mult) {
        Vec3 c = player.position();
        for (int deg = 0; deg < 360; deg += 8) {
            double r = Math.toRadians(deg);
            level.sendParticles(ParticleTypes.SNOWFLAKE, c.x + Math.cos(r) * 10.0, c.y + 0.6, c.z + Math.sin(r) * 10.0, 4, 0.3, 0.4, 0.3, 0.02);
        }
        float dmg = (float) (44.0 * mult);
        AABB box = new AABB(c.x - 11, c.y - 3, c.z - 11, c.x + 11, c.y + 6, c.z + 11);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, m -> m != player && m.isAlive())) {
            e.hurt(level.damageSources().freeze(), dmg);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 3));
            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 1));
        }
        level.playSound(null, player.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0F, 0.7F);
        player.displayClientMessage(Component.literal(String.format("§3【琼华太阴 · 万里冰封】法术倍率 ×%.1f，冰封周围敌人造成 %.0f 伤！", mult, dmg)), true);
    }

    private void castPhoenixFlame(ServerLevel level, ServerPlayer player, double mult) {
        Vec3 c = player.position();
        for (int deg = 0; deg < 360; deg += 6) {
            double r = Math.toRadians(deg);
            level.sendParticles(ParticleTypes.FLAME, c.x + Math.cos(r) * 10.5, c.y + 0.8, c.z + Math.sin(r) * 10.5, 4, 0.25, 0.3, 0.25, 0.08);
            if (deg % 18 == 0) level.sendParticles(ParticleTypes.LAVA, c.x + Math.cos(r) * 6.0, c.y + 1.0, c.z + Math.sin(r) * 6.0, 2, 0.2, 0.2, 0.2, 0.05);
        }
        float dmg = (float) (52.0 * mult);
        AABB box = new AABB(c.x - 12, c.y - 3, c.z - 12, c.x + 12, c.y + 6, c.z + 12);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, m -> m != player && m.isAlive())) {
            e.setSecondsOnFire(8);
            e.hurt(level.damageSources().inFire(), dmg);
            e.setDeltaMovement(e.getDeltaMovement().add(0, 0.65, 0));
        }
        level.playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.0F, 0.8F);
        player.displayClientMessage(Component.literal(String.format("§6【天凰真火 · 凰炎焚天】法术倍率 ×%.1f，造成 %.0f 凰炎伤！", mult, dmg)), true);
    }

    private void castXuanhuangQuake(ServerLevel level, ServerPlayer player, double mult) {
        Vec3 c = player.position();
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 240, 4));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 240, 2));
        for (int deg = 0; deg < 360; deg += 8) {
            double r = Math.toRadians(deg);
            level.sendParticles(ParticleTypes.CRIT, c.x + Math.cos(r) * 8.5, c.y + 0.4, c.z + Math.sin(r) * 8.5, 4, 0.3, 0.3, 0.3, 0.1);
        }
        float dmg = (float) (56.0 * mult);
        AABB box = new AABB(c.x - 10, c.y - 3, c.z - 10, c.x + 10, c.y + 5, c.z + 10);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, m -> m != player && m.isAlive())) {
            e.hurt(level.damageSources().magic(), dmg);
            Vec3 push = e.position().subtract(c).normalize().scale(1.6);
            e.setDeltaMovement(push.x, 0.75, push.z);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.0F, 0.6F);
        player.displayClientMessage(Component.literal(String.format("§e【玄黄霸体 · 玄黄镇岳】获得玄黄护盾并震伤周围敌人 %.0f 点！", dmg)), true);
    }

    private void castStarfall(ServerLevel level, ServerPlayer player, double mult) {
        Vec3 center = player.getEyePosition().add(player.getLookAngle().normalize().scale(12.0));
        for (int i = 0; i < 7; i++) {
            double ang = (Math.PI * 2.0 / 7.0) * i;
            double rad = (i == 0) ? 0.0 : 4.5;
            double sx = center.x + Math.cos(ang) * rad;
            double sz = center.z + Math.sin(ang) * rad;
            for (int h = 0; h <= 16; h++) {
                level.sendParticles(ParticleTypes.END_ROD, sx, center.y - 2 + h, sz, 3, 0.25, 0.2, 0.25, 0.02);
                if (h % 2 == 0) level.sendParticles(ParticleTypes.PORTAL, sx, center.y - 2 + h, sz, 5, 0.4, 0.2, 0.4, 0.15);
            }
        }
        float dmg = (float) (68.0 * mult);
        AABB box = new AABB(center.x - 8.0, center.y - 5.0, center.z - 8.0, center.x + 8.0, center.y + 8.0, center.z + 8.0);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive())) {
            target.hurt(level.damageSources().magic(), dmg);
            target.setDeltaMovement(target.getDeltaMovement().add(0, 0.85, 0));
        }
        level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 1.0F, 1.15F);
        player.displayClientMessage(Component.literal(String.format("§b【太初星河 · 星河倾泻】法术倍率 ×%.1f，造成 %.0f 圣道星伤！", mult, dmg)), true);
    }

    private void castThunderDomain(ServerLevel level, ServerPlayer player, double mult) {
        Vec3 c = player.position();
        for (int deg = 0; deg < 360; deg += 8) {
            double r = Math.toRadians(deg);
            level.sendParticles(ParticleTypes.WITCH, c.x + Math.cos(r) * 11.0, c.y + 0.3, c.z + Math.sin(r) * 11.0, 2, 0.1, 0.1, 0.1, 0.02);
            if (deg % 16 == 0) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x + Math.cos(r) * 6.0, c.y + 0.8, c.z + Math.sin(r) * 6.0, 4, 0.3, 0.3, 0.3, 0.05);
        }
        float dmg = (float) (78.0 * mult);
        AABB box = new AABB(c.x - 12.0, c.y - 4.0, c.z - 12.0, c.x + 12.0, c.y + 8.0, c.z + 12.0);
        int struck = 0;
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive())) {
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
            if (bolt != null) { bolt.moveTo(target.getX(), target.getY(), target.getZ()); bolt.setVisualOnly(true); level.addFreshEntity(bolt); }
            target.hurt(level.damageSources().lightningBolt(), dmg);
            if (++struck >= 10) break;
        }
        level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 1.0F, 0.85F);
        player.displayClientMessage(Component.literal(String.format("§5【鸿蒙劫雷 · 九霄紫雷域】法术倍率 ×%.1f，造成 %.0f 紫雷伤！", mult, dmg)), true);
    }

    private void castHunyuanLotus(ServerLevel level, ServerPlayer player, double mult) {
        Vec3 c = player.position();
        for (int deg = 0; deg < 360; deg += 6) {
            double r = Math.toRadians(deg);
            double rad = 6.0 + 2.0 * Math.cos(r * 6.0);
            level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, c.x + Math.cos(r) * rad, c.y + 0.5, c.z + Math.sin(r) * rad, 2, 0.1, 0.2, 0.1, 0.05);
        }
        player.heal(player.getMaxHealth() * 0.5F);
        XiaoxiangCultivationBridge.addQiAndProgress(player, Math.max(100000L, Math.round(XiaoxiangCultivationBridge.getMaxQi(player) * 0.35)), 0L);
        float dmg = (float) (60.0 * mult);
        AABB box = new AABB(c.x - 9, c.y - 3, c.z - 9, c.x + 9, c.y + 6, c.z + 9);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive())) {
            target.hurt(level.damageSources().magic(), dmg);
            Vec3 push = target.position().subtract(c).normalize().scale(1.8);
            target.setDeltaMovement(push.x, 0.6, push.z);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.0F, 1.1F);
        player.displayClientMessage(Component.literal(String.format("§6【混元不灭 · 混元净世莲】回血回灵并造成 %.0f 净化震伤！", dmg)), true);
    }

    private void castVoidCollapse(ServerLevel level, ServerPlayer player, double mult) {
        Vec3 center = player.getEyePosition().add(player.getLookAngle().normalize().scale(14.0));
        for (int i = 0; i < 60; i++) {
            double ang = i * 0.45;
            double rad = 0.5 + (i % 10) * 0.7;
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, center.x + Math.cos(ang) * rad, center.y + Math.sin(ang) * 1.5, center.z + Math.sin(ang) * rad, 3, 0.2, 0.2, 0.2, 0.05);
        }
        level.sendParticles(ParticleTypes.SONIC_BOOM, center.x, center.y, center.z, 3, 0.8, 0.8, 0.8, 0.0);
        float dmg = (float) (95.0 * mult);
        AABB box = new AABB(center.x - 10, center.y - 6, center.z - 10, center.x + 10, center.y + 8, center.z + 10);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive())) {
            Vec3 pull = center.subtract(target.position()).normalize().scale(1.4);
            target.setDeltaMovement(pull.x, 0.35, pull.z);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 4));
            target.hurt(level.damageSources().sonicBoom(player), dmg);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.0F, 0.9F);
        player.displayClientMessage(Component.literal(String.format("§d【太虚时空 · 时空坍缩】法术倍率 ×%.1f，引力坍缩造成 %.0f 终极时空伤！", mult, dmg)), true);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§e学习境界要求：§b" + minRealmLabel + " 及以上"));
        tooltip.add(Component.literal("§d被动/异象：§f" + passiveDesc));
        tooltip.add(Component.literal("§6主动神通：§f" + activeDesc));
        tooltip.add(Component.literal("§7操作：潜行+右键参悟切换功法 | 直接右键施放本命神通"));
    }
}
