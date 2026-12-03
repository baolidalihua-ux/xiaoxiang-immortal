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
    private final double qiBonus;
    private final double progressBonus;
    private final double lifespanBonus;
    private final String feedback;
    private final String tooltipDesc;

    public CultivationPillItem(Properties properties, double qiBonus, double progressBonus, double lifespanBonus, String feedback, String tooltipDesc) {
        super(properties);
        this.qiBonus = qiBonus;
        this.progressBonus = progressBonus;
        this.lifespanBonus = lifespanBonus;
        this.feedback = feedback;
        this.tooltipDesc = tooltipDesc;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide && entity instanceof Player player && XiaoxiangCultivationBridge.isAvailable()) {
            XiaoxiangCultivationBridge.addQiProgressAndLifespan(player, qiBonus, progressBonus, lifespanBonus);
            player.sendSystemMessage(Component.literal(feedback));
        }
        return result;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal(tooltipDesc));
    }
}
