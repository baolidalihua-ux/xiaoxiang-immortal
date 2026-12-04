package com.xiaoxiang.immortal.item;

import com.xiaoxiang.immortal.compat.XiaoxiangCultivationBridge;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class CultivationPillItem extends Item {
    private final long minQiBonus;
    private final double progressPercent;
    private final long minProgress;
    private final int lifespanBonus;
    private final int allStatsBonus;
    private final int freeAttrs;
    private final String pillTitle;
    private final String tooltipDesc;

    public CultivationPillItem(Properties properties, long minQiBonus, double progressPercent, long minProgress,
                               int lifespanBonus, int allStatsBonus, int freeAttrs, String pillTitle, String tooltipDesc) {
        super(properties);
        this.minQiBonus = minQiBonus;
        this.progressPercent = progressPercent;
        this.minProgress = minProgress;
        this.lifespanBonus = lifespanBonus;
        this.allStatsBonus = allStatsBonus;
        this.freeAttrs = freeAttrs;
        this.pillTitle = pillTitle;
        this.tooltipDesc = tooltipDesc;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide && entity instanceof Player player && XiaoxiangCultivationBridge.isAvailable()) {
            long[] granted = XiaoxiangCultivationBridge.grantPillEffects(
                    player, minQiBonus, progressPercent, minProgress, lifespanBonus, allStatsBonus, freeAttrs);
            player.sendSystemMessage(Component.literal(String.format(
                    "§e炼化【%s】：灵气回满(+%d) | 修为暴涨 +%d | 寿元 +%d年 | 全五维真元各 +%d | 自由真元 +%d！",
                    pillTitle, granted[0], granted[1], lifespanBonus, allStatsBonus, freeAttrs)));
        }
        return result;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal(tooltipDesc));
        tooltip.add(Component.literal("§7仅限主模组多方块炼丹炉炼制或仙圣遗迹获取"));
    }
}
