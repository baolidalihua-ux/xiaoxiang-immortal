package com.xiaoxiang.immortal.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class RealmArmorItem extends ArmorItem {
    private final boolean saintTier;

    public RealmArmorItem(ArmorMaterial material, Type type, Properties properties, boolean saintTier) {
        super(material, type, properties);
        this.saintTier = saintTier;
    }

    public boolean isSaintTier() {
        return saintTier;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (saintTier) {
            tooltip.add(Component.literal("§d圣世至高神甲 · 鸿蒙圣尊套装"));
            tooltip.add(Component.literal("§64件套效果：§f抗性III + 恢复II + 力量II + 防火 + 免摔落 + 海量自动回灵与修为涌动"));
        } else {
            tooltip.add(Component.literal("§b仙界仙品战甲 · 九霄仙尊套装"));
            tooltip.add(Component.literal("§e4件套效果：§f抗性II + 迅捷I + 夜视 + 免摔落 + 自动回复灵气与修为"));
        }
    }
}
