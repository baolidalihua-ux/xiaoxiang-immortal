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
    private final long qiBonus;
    private final double progressPercent;
    private final long minProgress;
    private final int lifespanBonus;
    private final int freeAttrs;
    private final String pillTitle;
    private final String tooltipDesc;

    public CultivationPillItem(Properties properties, long qiBonus, double progressPercent, long minProgress,
                               int lifespanBonus, int freeAttrs, String pillTitle, String tooltipDesc) {
        super(properties);
        this.qiBonus = qiBonus;
        this.progressPercent = progressPercent;
        this.minProgress = minProgress;
        this.lifespanBonus = lifespanBonus;
        this.freeAttrs = freeAttrs;
        this.pillTitle = pillTitle;
        this.tooltipDesc = tooltipDesc;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide && entity instanceof Player player && XiaoxiangCultivationBridge.isAvailable()) {
            long[] granted = XiaoxiangCultivationBridge.grantPillEffects(
                    player, qiBonus, progressPercent, minProgress, lifespanBonus, freeAttrs);
            player.sendSystemMessage(Component.literal(String.format(
                    "§e服下【%s】：灵气 +%d，修为进度 +%d（已同步面板），寿元 +%d 年，永久自由真元 +%d！",
                    pillTitle, granted[0], granted[1], lifespanBonus, freeAttrs)));
        }
        return result;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal(tooltipDesc));
        tooltip.add(Component.literal("§7获取途径：仅限主模组炼丹炉炼制或仙界/圣世遗迹获取"));
    }
}
