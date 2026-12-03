package com.xiaoxiang.immortal.item;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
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
 * Active Dao sword arts:
 * - Taixu Immortal Sword: 18-block piercing cyan sword aura beam.
 * - Hongmeng Saint Sword: 24-block Hongmeng heavenly lightning + AoE shockwave.
 */
public class ImmortalSwordItem extends SwordItem {
    private final boolean saintTier;

    public ImmortalSwordItem(Tier tier, int attackDamageModifier, float attackSpeedModifier, Properties properties, boolean saintTier) {
        super(tier, attackDamageModifier, attackSpeedModifier, properties);
        this.saintTier = saintTier;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            if (saintTier) {
                castHongmengPunishment(serverLevel, player);
                player.getCooldowns().addCooldown(this, 100); // 5s
            } else {
                castTaixuSwordBeam(serverLevel, player);
                player.getCooldowns().addCooldown(this, 60);  // 3s
            }
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private void castTaixuSwordBeam(ServerLevel level, Player player) {
        Vec3 start = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        ParticleOptions particle = ParticleTypes.END_ROD;

        for (int step = 1; step <= 18; step++) {
            Vec3 pos = start.add(look.scale(step));
            level.sendParticles(particle, pos.x, pos.y, pos.z, 4, 0.25, 0.25, 0.25, 0.02);
            AABB box = new AABB(pos.x - 1.4, pos.y - 1.4, pos.z - 1.4, pos.x + 1.4, pos.y + 1.4, pos.z + 1.4);
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive())) {
                target.hurt(level.damageSources().playerAttack(player), 28.0F);
            }
        }
        level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 1.0F, 1.35F);
    }

    private void castHongmengPunishment(ServerLevel level, Player player) {
        Vec3 start = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        Vec3 impact = start.add(look.scale(16.0));

        // Ray-step to find first living target up to 24 blocks
        for (int step = 2; step <= 24; step++) {
            Vec3 pos = start.add(look.scale(step));
            level.sendParticles(ParticleTypes.WITCH, pos.x, pos.y, pos.z, 3, 0.2, 0.2, 0.2, 0.01);
            AABB probe = new AABB(pos.x - 1.5, pos.y - 1.5, pos.z - 1.5, pos.x + 1.5, pos.y + 1.5, pos.z + 1.5);
            List<LivingEntity> hits = level.getEntitiesOfClass(LivingEntity.class, probe, e -> e != player && e.isAlive());
            if (!hits.isEmpty()) {
                impact = hits.get(0).position();
                break;
            }
        }

        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(impact.x, impact.y, impact.z);
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
        level.sendParticles(ParticleTypes.DRAGON_BREATH, impact.x, impact.y + 1.0, impact.z, 45, 2.5, 1.5, 2.5, 0.08);
        level.sendParticles(ParticleTypes.END_ROD, impact.x, impact.y + 1.0, impact.z, 25, 2.0, 2.0, 2.0, 0.1);

        AABB blastBox = new AABB(impact.x - 5.0, impact.y - 3.0, impact.z - 5.0, impact.x + 5.0, impact.y + 4.0, impact.z + 5.0);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, blastBox, e -> e != player && e.isAlive())) {
            target.hurt(level.damageSources().magic(), 68.0F);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.9F, 0.85F);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (saintTier) {
            tooltip.add(Component.literal("§d右键神通【鸿蒙天罚】：引动紫金天雷，造成大范围圣道震荡伤害（冷却5秒）"));
        } else {
            tooltip.add(Component.literal("§b右键神通【太虚剑气】：斩出 18 格穿透剑气，重创沿途强敌（冷却3秒）"));
        }
    }
}
