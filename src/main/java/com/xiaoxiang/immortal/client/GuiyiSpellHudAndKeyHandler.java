package com.xiaoxiang.immortal.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.xiaoxiang.immortal.XiaoxiangImmortalMod;
import com.xiaoxiang.immortal.network.ModNetwork;
import com.xiaoxiang.immortal.origin.SupremeOneBreakthrough;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/**
 * Provides a dedicated Spell Slot HUD + Keybind [V] for Supreme Realm「一」's sole 0-cost spell「归一」,
 * so players immediately see and cast「归一」from their spell slot without needing to swing an item!
 */
public class GuiyiSpellHudAndKeyHandler {
    public static final KeyMapping KEY_CAST_GUIYI = new KeyMapping(
            "key.xiaoxiang_immortal.cast_guiyi",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            "key.categories.xiaoxiang_immortal"
    );

    @Mod.EventBusSubscriber(modid = XiaoxiangImmortalMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ModBus {
        @SubscribeEvent
        public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
            event.register(KEY_CAST_GUIYI);
        }
    }

    @Mod.EventBusSubscriber(modid = XiaoxiangImmortalMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class ForgeBus {
        @SubscribeEvent
        public static void onKeyInput(InputEvent.Key event) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.screen != null) return;
            if (KEY_CAST_GUIYI.consumeClick()) {
                if (SupremeOneBreakthrough.isRealmOne(mc.player)) {
                    ModNetwork.sendCastGuiyiSpell();
                }
            }
        }

        @SubscribeEvent
        public static void onRenderHud(RenderGuiOverlayEvent.Post event) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui) return;
            if (!SupremeOneBreakthrough.isRealmOne(mc.player)) return;

            GuiGraphics gg = event.getGuiGraphics();
            int sw = mc.getWindow().getGuiScaledWidth();
            int sh = mc.getWindow().getGuiScaledHeight();
            int boxW = 94;
            int boxH = 26;
            int x = sw / 2 + 98;
            int y = sh - 28;
            if (x + boxW > sw - 4) x = sw - boxW - 4;

            gg.fill(x - 1, y - 1, x + boxW + 1, y + boxH + 1, 0xCCFFD700);
            gg.fill(x, y, x + boxW, y + boxH, 0xD0120820);
            String keyName = KEY_CAST_GUIYI.getTranslatedKeyMessage().getString().toUpperCase();
            gg.drawString(mc.font, "§f§l✦ 归一 §e[" + keyName + "]", x + 5, y + 4, 0xFFFFFF, true);
            gg.drawString(mc.font, "§a0消耗 · 造化创造", x + 5, y + 15, 0x55FF55, false);
        }
    }
}
