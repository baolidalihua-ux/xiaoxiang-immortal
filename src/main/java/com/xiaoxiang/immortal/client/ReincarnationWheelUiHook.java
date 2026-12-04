package com.xiaoxiang.immortal.client;

import com.xiaoxiang.immortal.XiaoxiangImmortalMod;
import com.xiaoxiang.immortal.network.ModNetwork;
import com.xiaoxiang.immortal.origin.RealmOriginData;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * v10.1.0 Seamlessly embeds Immortal/Saint Physique & Spirit Root selectors DIRECTLY inside
 * the native Physique Card and Spirit Root Card of IdentityDrawScreen / ReincarnationScreen
 * — zero extra floating side panel!
 */
@Mod.EventBusSubscriber(modid = XiaoxiangImmortalMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ReincarnationWheelUiHook {
    private static int selectedPhysiqueIdx = 0;
    private static int selectedRootIdx = 0;

    private static boolean isReincarnationWheel(Screen screen) {
        if (screen == null) return false;
        String name = screen.getClass().getSimpleName();
        return name.contains("IdentityDraw") || name.contains("Reincarnation");
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        Screen screen = event.getScreen();
        if (!isReincarnationWheel(screen)) return;

        // Default inline positions along bottom of native cards, overridden by exact IdentityDrawScreen$Layout fields when available
        int pX = Math.max(12, screen.width / 2 + 8);
        int pY = Math.max(24, screen.height - 54);
        int pW = Math.min(160, Math.max(116, screen.width / 4));

        int rX = Math.max(12, screen.width / 2 - pW - 8);
        int rY = pY;
        int rW = pW;

        try {
            Object layout = findLayoutObject(screen);
            if (layout != null) {
                Integer pcx = readIntField(layout, "physiqueCardX");
                Integer pcy = readIntField(layout, "physiqueCardY");
                Integer pcw = readIntField(layout, "physiqueCardW");
                Integer pch = readIntField(layout, "physiqueCardH");
                if (pcx != null && pcy != null && pcw != null && pch != null) {
                    pX = pcx + 6;
                    pW = Math.max(96, pcw - 12);
                    pY = pcy + pch - 22;
                }
                Integer rcx = readIntField(layout, "rootCardX");
                Integer rcy = readIntField(layout, "rootCardY");
                Integer rcw = readIntField(layout, "rootCardW");
                Integer rch = readIntField(layout, "rootCardH");
                if (rcx != null && rcy != null && rcw != null && rch != null) {
                    rX = rcx + 6;
                    rW = Math.max(96, rcw - 12);
                    rY = rcy + rch - 22;
                }
            }
        } catch (Throwable ignored) {}

        Button physBtn = Button.builder(
                        Component.literal(RealmOriginData.PHYSIQUES[selectedPhysiqueIdx].name() + " ▸"),
                        btn -> {
                            selectedPhysiqueIdx = (selectedPhysiqueIdx + 1) % RealmOriginData.PHYSIQUES.length;
                            var st = RealmOriginData.PHYSIQUES[selectedPhysiqueIdx];
                            btn.setMessage(Component.literal(st.name() + " ▸"));
                            btn.setTooltip(Tooltip.create(Component.literal(st.summary())));
                            ModNetwork.sendOriginSelection(st.id(), RealmOriginData.ROOTS[selectedRootIdx].id());
                        })
                .bounds(pX, pY, pW, 18)
                .tooltip(Tooltip.create(Component.literal(RealmOriginData.PHYSIQUES[selectedPhysiqueIdx].summary())))
                .build();

        Button rootBtn = Button.builder(
                        Component.literal(RealmOriginData.ROOTS[selectedRootIdx].name() + " ▸"),
                        btn -> {
                            selectedRootIdx = (selectedRootIdx + 1) % RealmOriginData.ROOTS.length;
                            var st = RealmOriginData.ROOTS[selectedRootIdx];
                            btn.setMessage(Component.literal(st.name() + " ▸"));
                            btn.setTooltip(Tooltip.create(Component.literal(st.summary())));
                            ModNetwork.sendOriginSelection(RealmOriginData.PHYSIQUES[selectedPhysiqueIdx].id(), st.id());
                        })
                .bounds(rX, rY, rW, 18)
                .tooltip(Tooltip.create(Component.literal(RealmOriginData.ROOTS[selectedRootIdx].summary())))
                .build();

        event.addListener(physBtn);
        event.addListener(rootBtn);
    }

    private static Object findLayoutObject(Screen screen) {
        for (Method m : screen.getClass().getDeclaredMethods()) {
            if (m.getParameterCount() == 0 && m.getReturnType().getSimpleName().contains("Layout")) {
                try {
                    m.setAccessible(true);
                    Object res = m.invoke(screen);
                    if (res != null) return res;
                } catch (Throwable ignored) {}
            }
        }
        for (Field f : screen.getClass().getDeclaredFields()) {
            if (f.getType().getSimpleName().contains("Layout")) {
                try {
                    f.setAccessible(true);
                    Object res = f.get(screen);
                    if (res != null) return res;
                } catch (Throwable ignored) {}
            }
        }
        return null;
    }

    private static Integer readIntField(Object obj, String fieldName) {
        try {
            Field f = obj.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.getInt(obj);
        } catch (Throwable ignored) {
            try {
                Method m = obj.getClass().getDeclaredMethod(fieldName);
                m.setAccessible(true);
                Object v = m.invoke(obj);
                return (v instanceof Number n) ? n.intValue() : null;
            } catch (Throwable ignored2) {
                return null;
            }
        }
    }
}
