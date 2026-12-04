package com.xiaoxiang.immortal.client;

import com.xiaoxiang.immortal.XiaoxiangImmortalMod;
import com.xiaoxiang.immortal.network.ModNetwork;
import com.xiaoxiang.immortal.origin.SupremeOneBreakthrough;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Seamlessly embeds the 3-stage Supreme「一」Breakthrough button (万物归三 -> 三归二 -> 二归一)
 * directly along the bottom bar of Xiaoxiang Cultivation's native CultivationScreen (突破页面)!
 */
@Mod.EventBusSubscriber(modid = XiaoxiangImmortalMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CultivationScreenBreakthroughHook {

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        Screen screen = event.getScreen();
        if (screen == null) return;
        String name = screen.getClass().getSimpleName();
        if (!name.equals("CultivationScreen")) return;

        var player = Minecraft.getInstance().player;
        int stage = SupremeOneBreakthrough.getStage(player);
        String btnLabel = switch (stage) {
            case 0 -> "§6✦ 至高归元：万物归三 ✦";
            case 1 -> "§d✦ 至高归元：三归二 ✦";
            case 2 -> "§f§l✦ 至高归元：二归一 ✦";
            default -> "§f§l✦ 已证至高境「一」 ✦";
        };
        int w = 152;
        int x = (screen.width - w) / 2;
        int y = Math.max(8, screen.height - 26);

        Button btn = Button.builder(
                        Component.literal(btnLabel),
                        b -> ModNetwork.sendSupremeBreakthrough())
                .bounds(x, y, w, 20)
                .tooltip(Tooltip.create(Component.literal(
                        "达到最高境界【大道圣人】后开启归元突破：\n"
                                + "1. 万物归三：龙蛋 + 下界之星 + 归一丹\n"
                                + "2. 三归二：万法归一典(功法合一) + 万术归一卷(法术合一)\n"
                                + "3. 二归一：？？？（隐藏条件，满足时自动解锁）→ 证道至高境「一」（修为=1，血量=1）"
                )))
                .build();
        event.addListener(btn);
    }
}
