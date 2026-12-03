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
 * Chaos-Dao Supreme Saint Scriptures found in the Mega Abandoned Saint Ruins Sect.
 * - Shift + Right-click: Comprehend / switch active supreme cultivation technique (persists in NBT, grants passive aura VFX & buffs).
 * - Right-click: Cast the scripture's signature ultimate Dao art with full particle VFX!
 */
public class SaintScriptureItem extends Item {
    public static final String ART_STAR = "taichu_star";
    public static final String ART_THUNDER = "hongmeng_thunder";
    public static final String ART_LOTUS = "hunyuan_lotus";

    private final String artId;
    private final String title;
    private final String passiveDesc;
    private final String activeDesc;

    public SaintScriptureItem(Properties properties, String artId, String title, String passiveDesc, String activeDesc) {
        super(properties);
        this.artId = artId;
        this.title = title;
        this.passiveDesc = passiveDesc;
        this.activeDesc = activeDesc;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            ServerLevel sLevel = serverPlayer.serverLevel();
            if (player.isShiftKeyDown()) {
                SaintScriptureEvents.setActiveArt(serverPlayer, artId);
                String nativeGranted = XiaoxiangCultivationBridge.grantNativeTechniqueAndSpells(serverPlayer, artId);
                String extra = nativeGranted.isEmpty() ? "" : (" §a已同步录入修真面板：" + nativeGranted);
                serverPlayer.sendSystemMessage(Component.literal("§d【无上圣法参悟】已参悟 §e" + title + "§d！" + extra));
                sLevel.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.2, player.getZ(), 40, 1.2, 1.2, 1.2, 0.08);
                sLevel.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 1.2F);
                player.getCooldowns().addCooldown(this, 30);
            } else {
                // Ensure comprehended automatically on first cast
                if (SaintScriptureEvents.getActiveArt(serverPlayer).isEmpty()) {
                    SaintScriptureEvents.setActiveArt(serverPlayer, artId);
                }
                switch (artId) {
                    case ART_STAR -> castStarfall(sLevel, serverPlayer);
                    case ART_THUNDER -> castThunderDomain(sLevel, serverPlayer);
                    case ART_LOTUS -> castHunyuanLotus(sLevel, serverPlayer);
                }
                player.getCooldowns().addCooldown(this, artId.equals(ART_LOTUS) ? 200 : 160);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private void castStarfall(ServerLevel level, ServerPlayer player) {
        Vec3 center = player.getEyePosition().add(player.getLookAngle().normalize().scale(10.0));
        // Summon 7 falling star pillars around target area
        for (int i = 0; i < 7; i++) {
            double ang = (Math.PI * 2.0 / 7.0) * i;
            double rad = (i == 0) ? 0.0 : 4.2;
            double sx = center.x + Math.cos(ang) * rad;
            double sz = center.z + Math.sin(ang) * rad;
            for (int h = 0; h <= 14; h++) {
                level.sendParticles(ParticleTypes.END_ROD, sx, center.y - 2 + h, sz, 3, 0.25, 0.2, 0.25, 0.02);
                if (h % 2 == 0) {
                    level.sendParticles(ParticleTypes.PORTAL, sx, center.y - 2 + h, sz, 5, 0.4, 0.2, 0.4, 0.15);
                }
            }
        }
        // Star ring shockwave
        for (int deg = 0; deg < 360; deg += 12) {
            double r = Math.toRadians(deg);
            level.sendParticles(ParticleTypes.GLOW, center.x + Math.cos(r) * 6.5, center.y, center.z + Math.sin(r) * 6.5, 2, 0.1, 0.2, 0.1, 0.01);
        }
        AABB box = new AABB(center.x - 7.5, center.y - 5.0, center.z - 7.5, center.x + 7.5, center.y + 8.0, center.z + 7.5);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive())) {
            target.hurt(level.damageSources().magic(), 75.0F);
            target.setDeltaMovement(target.getDeltaMovement().add(0, 0.75, 0));
        }
        level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 1.0F, 1.15F);
        player.displayClientMessage(Component.literal("§b【太初星河圣典 · 星河倾泻】漫天星辉坠落镇世！"), true);
    }

    private void castThunderDomain(ServerLevel level, ServerPlayer player) {
        Vec3 c = player.position();
        // Draw purple-gold lightning formation ring on ground
        for (int deg = 0; deg < 360; deg += 8) {
            double r = Math.toRadians(deg);
            double x1 = c.x + Math.cos(r) * 9.5;
            double z1 = c.z + Math.sin(r) * 9.5;
            level.sendParticles(ParticleTypes.WITCH, x1, c.y + 0.3, z1, 2, 0.1, 0.1, 0.1, 0.02);
            if (deg % 16 == 0) {
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x + Math.cos(r) * 5.0, c.y + 0.8, c.z + Math.sin(r) * 5.0, 4, 0.3, 0.3, 0.3, 0.05);
            }
        }
        AABB box = new AABB(c.x - 10.0, c.y - 4.0, c.z - 10.0, c.x + 10.0, c.y + 8.0, c.z + 10.0);
        int struck = 0;
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive())) {
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
            if (bolt != null) {
                bolt.moveTo(target.getX(), target.getY(), target.getZ());
                bolt.setVisualOnly(true);
                level.addFreshEntity(bolt);
            }
            target.hurt(level.damageSources().lightningBolt(), 85.0F);
            struck++;
            if (struck >= 8) break;
        }
        level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 1.0F, 0.85F);
        player.displayClientMessage(Component.literal("§5【鸿蒙劫雷真经 · 九霄紫雷域】紫霄神雷降世，诛灭域内强敌！"), true);
    }

    private void castHunyuanLotus(ServerLevel level, ServerPlayer player) {
        Vec3 c = player.position();
        // Multi-petal golden lotus particle mandala
        for (int deg = 0; deg < 360; deg += 6) {
            double r = Math.toRadians(deg);
            double petalRadius = 5.5 + 2.2 * Math.cos(r * 6.0);
            double lx = c.x + Math.cos(r) * petalRadius;
            double lz = c.z + Math.sin(r) * petalRadius;
            level.sendParticles(ParticleTypes.FLAME, lx, c.y + 0.4, lz, 1, 0.05, 0.15, 0.05, 0.01);
            if (deg % 12 == 0) {
                level.sendParticles(ParticleTypes.END_ROD, c.x + Math.cos(r) * 3.0, c.y + 1.0, c.z + Math.sin(r) * 3.0, 2, 0.1, 0.3, 0.1, 0.02);
            }
        }
        player.heal(20.0F);
        if (XiaoxiangCultivationBridge.isAvailable()) {
            XiaoxiangCultivationBridge.addQiAndProgress(player, 500.0, 40.0);
        }
        AABB box = new AABB(c.x - 8.0, c.y - 3.0, c.z - 8.0, c.x + 8.0, c.y + 6.0, c.z + 8.0);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive())) {
            target.hurt(level.damageSources().magic(), 65.0F);
            Vec3 push = target.position().subtract(c).normalize().scale(1.6);
            target.setDeltaMovement(push.x, 0.65, push.z);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.9F, 1.1F);
        player.displayClientMessage(Component.literal("§6【混元不灭道章 · 混元净世莲】金莲绽放，灵气+500，净化八荒！"), true);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§5品阶：混沌大道级（圣墟古宗传承）"));
        tooltip.add(Component.literal("§e被动异象：" + passiveDesc));
        tooltip.add(Component.literal("§b右键神通：" + activeDesc));
        tooltip.add(Component.literal("§7潜行+右键：参悟并切换为主修无上圣法"));
    }
}
