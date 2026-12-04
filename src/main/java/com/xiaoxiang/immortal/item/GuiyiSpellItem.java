package com.xiaoxiang.immortal.item;

import com.xiaoxiang.immortal.origin.SupremeOneBreakthrough;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Sole spell of Supreme Realm「一」: 归一 (Guiyi).
 * - 0 mana / qi / health / item cost.
 * - Unlocks Creative Mode on first cast and allows seamless Creative <-> Survival toggling thereafter.
 */
public class GuiyiSpellItem extends Item {
    public GuiyiSpellItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            if (!SupremeOneBreakthrough.isRealmOne(sp)) {
                sp.sendSystemMessage(Component.literal("§c【法术 · 归一】唯有证道至高境「一」者方可执掌此唯一法术！"));
                player.getCooldowns().addCooldown(this, 20);
                return InteractionResultHolder.fail(stack);
            }

            ServerLevel sLevel = sp.serverLevel();
            boolean alreadyUnlocked = sp.getPersistentData().getBoolean(SupremeOneBreakthrough.NBT_ONE_CREATIVE_UNLOCKED);
            sLevel.sendParticles(ParticleTypes.END_ROD, sp.getX(), sp.getY() + 1.2, sp.getZ(), 90, 1.5, 1.5, 1.5, 0.12);
            sLevel.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, sp.getX(), sp.getY() + 1.0, sp.getZ(), 40, 1.0, 1.0, 1.0, 0.15);

            if (!alreadyUnlocked) {
                sp.getPersistentData().putBoolean(SupremeOneBreakthrough.NBT_ONE_CREATIVE_UNLOCKED, true);
                sp.setGameMode(GameType.CREATIVE);
                sLevel.playSound(null, sp.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.4F, 1.0F);
                sp.sendSystemMessage(Component.literal("§f§l【至高法术 · 归一】万象归虚，执掌造化——已为你解锁【创造模式】！（再次施展可在创造与生存间自由切换）"));
            } else {
                if (sp.gameMode.getGameModeForPlayer() == GameType.CREATIVE) {
                    sp.setGameMode(GameType.SURVIVAL);
                    sLevel.playSound(null, sp.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.0F, 1.2F);
                    sp.displayClientMessage(Component.literal("§f【法术 · 归一】已归返【生存模式】（0 消耗，随时可再次施展重入创造）"), true);
                } else {
                    sp.setGameMode(GameType.CREATIVE);
                    sLevel.playSound(null, sp.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 1.2F);
                    sp.displayClientMessage(Component.literal("§f§l【法术 · 归一】已切入【创造模式】（0 消耗）"), true);
                }
            }
            player.getCooldowns().addCooldown(this, 10);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§f§l至高境「一」唯一法术"));
        tooltip.add(Component.literal("§a消耗：0（无灵气、无血量、无耐久消耗）"));
        tooltip.add(Component.literal("§e右键施展：解锁并自由切换【创造模式】"));
    }
}
