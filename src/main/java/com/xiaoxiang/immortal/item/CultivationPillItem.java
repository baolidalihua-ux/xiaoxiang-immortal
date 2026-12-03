package com.xiaoxiang.immortal.item;

import com.xiaoxiang.immortal.compat.XiaoxiangCultivationBridge;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class CultivationPillItem extends Item {
    private final double qiBonus;
    private final double progressBonus;
    private final String feedback;

    public CultivationPillItem(Properties properties, double qiBonus, double progressBonus, String feedback) {
        super(properties);
        this.qiBonus = qiBonus;
        this.progressBonus = progressBonus;
        this.feedback = feedback;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide && entity instanceof Player player && XiaoxiangCultivationBridge.isAvailable()) {
            XiaoxiangCultivationBridge.addQiAndProgress(player, qiBonus, progressBonus);
            player.sendSystemMessage(Component.literal(feedback));
        }
        return result;
    }
}
