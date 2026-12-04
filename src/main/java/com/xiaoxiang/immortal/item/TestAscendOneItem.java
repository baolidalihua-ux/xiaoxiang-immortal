package com.xiaoxiang.immortal.item;

import com.xiaoxiang.immortal.origin.SupremeOneBreakthrough;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Developer / QA Testing Item:
 * - Right-click: Directly ascends player to Supreme Realm「一」(修为=1, 血量=1, clears all other spells, grants 归一).
 * - Sneak + Right-click: Resets Realm「一」state back to Stage 0 and restores Max Health modifier for repeated testing.
 */
public class TestAscendOneItem extends Item {
    public TestAscendOneItem(Properties properties) {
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
            if (sp.isShiftKeyDown()) {
                SupremeOneBreakthrough.resetOneStateForTest(sp);
            } else {
                SupremeOneBreakthrough.forceAscendToOneForTest(sp);
            }
            player.getCooldowns().addCooldown(this, 10);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§d【测试专用道具】"));
        tooltip.add(Component.literal("§e右键：无视前置与存档限制，直接晋升至高境「一」"));
        tooltip.add(Component.literal("§7（自动锁定修为=1、血量=1、清空诸术并赐予法术「归一」）"));
        tooltip.add(Component.literal("§b潜行 + 右键：重置「一」境状态并恢复血量上限，方便反复测试"));
    }
}
