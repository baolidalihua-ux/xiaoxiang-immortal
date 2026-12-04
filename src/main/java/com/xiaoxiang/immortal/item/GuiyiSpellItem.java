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
            SupremeOneBreakthrough.castGuiyiSpell(sp);
            player.getCooldowns().addCooldown(this, 10);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§f§l至高境「一」唯一法术（已同步装配至法术槽位）"));
        tooltip.add(Component.literal("§a消耗：0（无灵气、无血量、无耐久消耗）"));
        tooltip.add(Component.literal("§e按 [V] 键或右键施展：解锁并自由切换【创造模式】"));
    }
}
