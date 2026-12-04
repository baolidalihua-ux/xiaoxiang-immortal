package com.xiaoxiang.immortal.client;

import com.xiaoxiang.immortal.XiaoxiangImmortalMod;
import com.xiaoxiang.immortal.network.ModNetwork;
import com.xiaoxiang.immortal.origin.RealmOriginData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * v13.0.0 Guaranteed-Visible Immortal/Saint Physique & Spirit Root Selectors on IdentityDrawScreen /
 * ReincarnationScreen / SpiritRootWashScreen (pinned cleanly along the top header bar so custom cards
 * never cover them, with live gold status overlay).
 */
@Mod.EventBusSubscriber(modid = XiaoxiangImmortalMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ReincarnationWheelUiHook {
    private static int selectedPhysiqueIdx = 0;
    private static int selectedRootIdx = 0;

    private static boolean isOriginSelectionScreen(Screen screen) {
        if (screen == null) return false;
        String name = screen.getClass().getSimpleName();
        return name.contains("Identity") || name.contains("Reincarnation") || name.contains("SpiritRoot");
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        Screen screen = event.getScreen();
        if (!isOriginSelectionScreen(screen)) return;

        int btnW = Math.min(185, Math.max(136, screen.width / 2 - 20));
        int y = 6;
        int leftX = Math.max(8, screen.width / 2 - btnW - 6);
        int rightX = Math.min(screen.width - btnW - 8, screen.width / 2 + 6);

        Button rootBtn = Button.builder(
                        Component.literal("§b仙圣灵根：" + RealmOriginData.ROOTS[selectedRootIdx].name() + " ▸"),
                        btn -> {
                            selectedRootIdx = (selectedRootIdx + 1) % RealmOriginData.ROOTS.length;
                            var st = RealmOriginData.ROOTS[selectedRootIdx];
                            btn.setMessage(Component.literal("§b仙圣灵根：" + st.name() + " ▸"));
                            btn.setTooltip(Tooltip.create(Component.literal(st.summary())));
                            ModNetwork.sendOriginSelection(RealmOriginData.PHYSIQUES[selectedPhysiqueIdx].id(), st.id());
                        })
                .bounds(leftX, y, btnW, 20)
                .tooltip(Tooltip.create(Component.literal(RealmOriginData.ROOTS[selectedRootIdx].summary())))
                .build();

        Button physBtn = Button.builder(
                        Component.literal("§d仙圣体质：" + RealmOriginData.PHYSIQUES[selectedPhysiqueIdx].name() + " ▸"),
                        btn -> {
                            selectedPhysiqueIdx = (selectedPhysiqueIdx + 1) % RealmOriginData.PHYSIQUES.length;
                            var st = RealmOriginData.PHYSIQUES[selectedPhysiqueIdx];
                            btn.setMessage(Component.literal("§d仙圣体质：" + st.name() + " ▸"));
                            btn.setTooltip(Tooltip.create(Component.literal(st.summary())));
                            ModNetwork.sendOriginSelection(st.id(), RealmOriginData.ROOTS[selectedRootIdx].id());
                        })
                .bounds(rightX, y, btnW, 20)
                .tooltip(Tooltip.create(Component.literal(RealmOriginData.PHYSIQUES[selectedPhysiqueIdx].summary())))
                .build();

        event.addListener(rootBtn);
        event.addListener(physBtn);
    }

    @SubscribeEvent
    public static void onScreenRender(ScreenEvent.Render.Post event) {
        Screen screen = event.getScreen();
        if (!isOriginSelectionScreen(screen)) return;
        GuiGraphics gg = event.getGuiGraphics();
        var font = Minecraft.getInstance().font;
        String tip = "§6✦ 点击上方按钮切换【仙圣极道体质 / 灵根】（也可输入 /immortal origin 切换） ✦";
        int tw = font.width(tip);
        gg.drawString(font, tip, (screen.width - tw) / 2, 28, 0xFFD700, true);
    }
}
