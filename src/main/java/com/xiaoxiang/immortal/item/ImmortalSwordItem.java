package com.xiaoxiang.immortal.item;

import com.xiaoxiang.immortal.compat.XiaoxiangCultivationBridge;
import net.minecraft.core.particles.ParticleOptions;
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
 * Realm-Tier Innate Treasure Swords (仙品后天灵宝 / 极品先天灵宝):
 * - Tags itself with Xiaoxiang cultivation grade metadata
 * - Scales active Dao sword arts with player's native realm & restores Qi on strike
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
            XiaoxiangCultivationBridge.addQiAndProgress(player, saintTier ? 120.0 : 35.0, saintTier ? 10.0 : 3.0);
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            if (saintTier) {
                castHongmengPunishment(serverLevel, player);
                player.getCooldowns().addCooldown(this, 80);
            } else {
                castTaixuSwordBeam(serverLevel, player);
                player.getCooldowns().addCooldown(this, 50);
            }
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private void castTaixuSwordBeam(ServerLevel level, Player player) {
        Vec3 start = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        float dmg = XiaoxiangCultivationBridge.isImmortalDaoOrAbove(player) ? 68.0F : 36.0F;
        for (int step = 1; step <= 20; step++) {
            Vec3 pos = start.add(look.scale(step));
            level.sendParticles(ParticleTypes.END_ROD, pos.x, pos.y, pos.z, 4, 0.25, 0.25, 0.25, 0.02);
            AABB box = new AABB(pos.x - 1.5, pos.y - 1.5, pos.z - 1.5, pos.x + 1.5, pos.y + 1.5, pos.z + 1.5);
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive())) {
                target.hurt(level.damageSources().playerAttack(player), dmg);
            }
        }
        level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 1.0F, 1.35F);
    }

    private void castHongmengPunishment(ServerLevel level, Player player) {
        Vec3 start = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        Vec3 impact = start.add(look.scale(18.0));
        for (int step = 2; step <= 26; step++) {
            Vec3 pos = start.add(look.scale(step));
            level.sendParticles(ParticleTypes.WITCH, pos.x, pos.y, pos.z, 3, 0.2, 0.2, 0.2, 0.01);
            AABB probe = new AABB(pos.x - 1.5, pos.y - 1.5, pos.z - 1.5, pos.x + 1.5, pos.y + 1.5, pos.z + 1.5);
            List<LivingEntity> hits = level.getEntitiesOfClass(LivingEntity.class, probe, e -> e != player && e.isAlive());
            if (!hits.isEmpty()) { impact = hits.get(0).position(); break; }
        }
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) { bolt.moveTo(impact.x, impact.y, impact.z); bolt.setVisualOnly(true); level.addFreshEntity(bolt); }
        level.sendParticles(ParticleTypes.DRAGON_BREATH, impact.x, impact.y + 1.0, impact.z, 45, 2.5, 1.5, 2.5, 0.08);
        level.sendParticles(ParticleTypes.END_ROD, impact.x, impact.y + 1.0, impact.z, 25, 2.0, 2.0, 2.0, 0.1);
        float dmg = XiaoxiangCultivationBridge.isSaintEra(player) ? 185.0F : 95.0F;
        AABB blastBox = new AABB(impact.x - 6.0, impact.y - 3.0, impact.z - 6.0, impact.x + 6.0, impact.y + 5.0, impact.z + 6.0);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, blastBox, e -> e != player && e.isAlive())) {
            target.hurt(level.damageSources().magic(), dmg);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.9F, 0.85F);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (saintTier) {
            tooltip.add(Component.literal("§d品阶：【极品先天灵宝 · 圣世法宝】"));
            tooltip.add(Component.literal("§e近战命中回灵+120/修为+10；右键【鸿蒙天罚】圣境造成185范围天雷伤"));
        } else {
            tooltip.add(Component.literal("§b品阶：【极品后天灵宝 · 仙品法宝】"));
            tooltip.add(Component.literal("§e近战命中回灵+35/修为+3；右键【太虚剑气】仙道造成68穿透剑气伤"));
        }
    }
}
