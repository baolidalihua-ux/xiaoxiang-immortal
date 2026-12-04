package com.xiaoxiang.immortal.item;

import com.xiaoxiang.immortal.compat.XiaoxiangCultivationBridge;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Realm-Tier Innate Treasure Swords whose special effects dynamically scale with
 * the player's Xiaoxiang Realm & Effective Spell Power attribute!
 */
public class ImmortalSwordItem extends SwordItem {
    private final boolean saintTier;

    public ImmortalSwordItem(Tier tier, int attackDamageModifier, float attackSpeedModifier, Properties properties, boolean saintTier) {
        super(tier, attackDamageModifier, attackSpeedModifier, properties);
        this.saintTier = saintTier;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide) {
            var tag = stack.getOrCreateTag();
            if (!tag.contains("CultivationGrade")) {
                tag.putString("CultivationGrade", saintTier ? "innate_supreme_treasure" : "acquired_supreme_treasure");
                tag.putString("ItemTier", "immortal");
            }
        }
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!attacker.level().isClientSide && attacker instanceof Player player && XiaoxiangCultivationBridge.isAvailable()) {
            double mult = XiaoxiangCultivationBridge.getSpellPowerMultiplier(player);
            XiaoxiangCultivationBridge.addQiAndProgress(player, (saintTier ? 300.0 : 80.0) * mult, (saintTier ? 40.0 : 10.0) * mult);
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            if (saintTier) {
                castHongmengPunishment(serverLevel, player);
                player.getCooldowns().addCooldown(this, 70);
            } else {
                castTaixuSwordBeam(serverLevel, player);
                player.getCooldowns().addCooldown(this, 45);
            }
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private void castTaixuSwordBeam(ServerLevel level, Player player) {
        double mult = XiaoxiangCultivationBridge.getSpellPowerMultiplier(player);
        int range = XiaoxiangCultivationBridge.isSaintEra(player) ? 34 : (XiaoxiangCultivationBridge.isImmortalDaoOrAbove(player) ? 26 : 16);
        float dmg = (float) (32.0 * mult);
        Vec3 start = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();

        for (int step = 1; step <= range; step++) {
            Vec3 pos = start.add(look.scale(step));
            level.sendParticles(ParticleTypes.END_ROD, pos.x, pos.y, pos.z, 5, 0.3, 0.3, 0.3, 0.02);
            if (XiaoxiangCultivationBridge.isImmortalDaoOrAbove(player) && step % 3 == 0) {
                level.sendParticles(ParticleTypes.GLOW, pos.x, pos.y, pos.z, 4, 0.6, 0.6, 0.6, 0.03);
            }
            AABB box = new AABB(pos.x - 1.8, pos.y - 1.8, pos.z - 1.8, pos.x + 1.8, pos.y + 1.8, pos.z + 1.8);
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive())) {
                target.hurt(level.damageSources().magic(), dmg);
            }
        }
        level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 1.0F, 1.35F);
    }

    private void castHongmengPunishment(ServerLevel level, Player player) {
        double mult = XiaoxiangCultivationBridge.getSpellPowerMultiplier(player);
        int bolts = XiaoxiangCultivationBridge.isSaintEra(player) ? 5 : (XiaoxiangCultivationBridge.isImmortalDaoOrAbove(player) ? 3 : 1);
        double radius = XiaoxiangCultivationBridge.isSaintEra(player) ? 9.5 : (XiaoxiangCultivationBridge.isImmortalDaoOrAbove(player) ? 6.5 : 4.0);
        float dmg = (float) (65.0 * mult);

        Vec3 start = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        Vec3 impact = start.add(look.scale(18.0));
        for (int step = 2; step <= 28; step++) {
            Vec3 pos = start.add(look.scale(step));
            level.sendParticles(ParticleTypes.WITCH, pos.x, pos.y, pos.z, 3, 0.2, 0.2, 0.2, 0.01);
            AABB probe = new AABB(pos.x - 1.6, pos.y - 1.6, pos.z - 1.6, pos.x + 1.6, pos.y + 1.6, pos.z + 1.6);
            List<LivingEntity> hits = level.getEntitiesOfClass(LivingEntity.class, probe, e -> e != player && e.isAlive());
            if (!hits.isEmpty()) { impact = hits.get(0).position(); break; }
        }

        for (int i = 0; i < bolts; i++) {
            double ang = (Math.PI * 2.0 / bolts) * i;
            double off = (i == 0) ? 0.0 : 3.2;
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
            if (bolt != null) {
                bolt.moveTo(impact.x + Math.cos(ang) * off, impact.y, impact.z + Math.sin(ang) * off);
                bolt.setVisualOnly(true);
                level.addFreshEntity(bolt);
            }
        }
        level.sendParticles(ParticleTypes.DRAGON_BREATH, impact.x, impact.y + 1.0, impact.z, 60, radius * 0.4, 1.5, radius * 0.4, 0.08);
        level.sendParticles(ParticleTypes.END_ROD, impact.x, impact.y + 1.0, impact.z, 35, radius * 0.35, 2.0, radius * 0.35, 0.1);

        AABB blastBox = new AABB(impact.x - radius, impact.y - 4.0, impact.z - radius, impact.x + radius, impact.y + 6.0, impact.z + radius);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, blastBox, e -> e != player && e.isAlive())) {
            target.hurt(level.damageSources().magic(), dmg);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.9F, 0.85F);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (saintTier) {
            tooltip.add(Component.literal("§d品阶：【极品先天灵宝 · 圣世法宝】"));
            tooltip.add(Component.literal("§e伤害与天雷道数(1/3/5道)随【角色境界 + 法术威力】动态暴涨！"));
        } else {
            tooltip.add(Component.literal("§b品阶：【极品后天灵宝 · 仙品法宝】"));
            tooltip.add(Component.literal("§e剑气射程(16/26/34格)与伤害随【角色境界 + 法术威力】动态暴涨！"));
        }
    }
}
