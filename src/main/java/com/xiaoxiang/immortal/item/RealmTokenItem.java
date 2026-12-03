package com.xiaoxiang.immortal.item;

import com.xiaoxiang.immortal.compat.XiaoxiangCultivationBridge;
import com.xiaoxiang.immortal.world.ModDimensions;
import com.xiaoxiang.immortal.world.RealmStructureBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class RealmTokenItem extends Item {
    private final boolean saintTier;

    public RealmTokenItem(Properties properties, boolean saintTier) {
        super(properties);
        this.saintTier = saintTier;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            boolean ok = teleport(serverPlayer, saintTier, false);
            if (ok) {
                player.getCooldowns().addCooldown(this, 100);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    public static boolean teleport(ServerPlayer serverPlayer, boolean toSaintRealm, boolean bypassCheck) {
        MinecraftServer server = serverPlayer.getServer();
        if (server == null) return false;

        ResourceKey<Level> targetKey = toSaintRealm ? ModDimensions.SAINT_REALM_KEY : ModDimensions.IMMORTAL_REALM_KEY;
        boolean alreadyInTarget = serverPlayer.level().dimension().equals(targetKey);
        ServerLevel targetLevel = alreadyInTarget
                ? server.getLevel(Level.OVERWORLD)
                : server.getLevel(targetKey);

        if (targetLevel == null) {
            serverPlayer.sendSystemMessage(Component.translatable("message.xiaoxiang_immortal.dimension_missing"));
            return false;
        }

        if (!alreadyInTarget && !bypassCheck && !serverPlayer.isCreative() && XiaoxiangCultivationBridge.isAvailable()) {
            if (toSaintRealm && !XiaoxiangCultivationBridge.isSaintEra(serverPlayer)) {
                String realm = XiaoxiangCultivationBridge.getRealmDisplayName(serverPlayer);
                serverPlayer.sendSystemMessage(Component.literal("§5[圣界令] 当前境界为【" + realm + "】，需踏入【圣人境（圣世）】方可引动圣界法则！"));
                return false;
            }
            if (!toSaintRealm && !XiaoxiangCultivationBridge.isImmortalDaoOrAbove(serverPlayer)) {
                String realm = XiaoxiangCultivationBridge.getRealmDisplayName(serverPlayer);
                serverPlayer.sendSystemMessage(Component.literal("§e[飞升令] 当前境界为【" + realm + "】，需渡劫成仙（散仙/人仙及以上仙道）方可飞升仙界！"));
                return false;
            }
        }

        if (!alreadyInTarget) {
            BlockPos landingPos = new BlockPos(0, 140, 0);
            RealmStructureBuilder.buildGrandArrivalPlatform(targetLevel, landingPos, toSaintRealm);
            serverPlayer.teleportTo(targetLevel, 0.5, 141.0, 0.5, serverPlayer.getYRot(), serverPlayer.getXRot());
            serverPlayer.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0));
            String realm = XiaoxiangCultivationBridge.isAvailable()
                    ? XiaoxiangCultivationBridge.getRealmDisplayName(serverPlayer)
                    : "修士";
            if (toSaintRealm) {
                serverPlayer.sendSystemMessage(Component.literal("§d[" + realm + "] 鸿蒙紫气开道，你已降临【鸿蒙紫霄台 · 圣世】！"));
            } else {
                serverPlayer.sendSystemMessage(Component.literal("§e[" + realm + "] 仙光接引，你已飞升至【南天飞升台 · 仙界】！"));
            }
        } else {
            BlockPos spawnPos = targetLevel.getSharedSpawnPos();
            serverPlayer.teleportTo(targetLevel, spawnPos.getX() + 0.5, spawnPos.getY() + 1.0, spawnPos.getZ() + 0.5,
                    serverPlayer.getYRot(), serverPlayer.getXRot());
            serverPlayer.sendSystemMessage(Component.translatable("message.xiaoxiang_immortal.returned"));
        }

        targetLevel.playSound(null, serverPlayer.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, toSaintRealm ? 0.85F : 1.2F);
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (saintTier) {
            tooltip.add(Component.translatable("tooltip.xiaoxiang_immortal.saint_token"));
        } else {
            tooltip.add(Component.translatable("tooltip.xiaoxiang_immortal.ascension_token"));
        }
    }
}
