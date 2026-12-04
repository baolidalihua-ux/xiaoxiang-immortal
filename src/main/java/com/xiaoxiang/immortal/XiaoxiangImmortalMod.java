package com.xiaoxiang.immortal;

import com.xiaoxiang.immortal.command.ImmortalCommands;
import com.xiaoxiang.immortal.event.ImmortalLootEvents;
import com.xiaoxiang.immortal.event.ImmortalRealmEvents;
import com.xiaoxiang.immortal.event.SaintScriptureEvents;
import com.xiaoxiang.immortal.event.GrowthScriptureEvents;
import com.xiaoxiang.immortal.event.RealmArmorEvents;
import com.xiaoxiang.immortal.event.RealmOriginEvents;
import com.xiaoxiang.immortal.event.TianjiEncounterManager;
import com.xiaoxiang.immortal.compat.NativeSectBridge;
import com.xiaoxiang.immortal.origin.SupremeOneBreakthrough;
import com.xiaoxiang.immortal.network.ModNetwork;
import com.xiaoxiang.immortal.event.SpiritFieldEvents;
import com.xiaoxiang.immortal.registry.ModBlocks;
import com.xiaoxiang.immortal.registry.ModCreativeTabs;
import com.xiaoxiang.immortal.registry.ModItems;
import com.xiaoxiang.immortal.world.AsyncStructureQueue;
import com.xiaoxiang.immortal.world.RealmWorldContentHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(XiaoxiangImmortalMod.MOD_ID)
public class XiaoxiangImmortalMod {
    public static final String MOD_ID = "xiaoxiang_immortal";

    public XiaoxiangImmortalMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
        MinecraftForge.EVENT_BUS.register(ImmortalRealmEvents.class);
        MinecraftForge.EVENT_BUS.register(ImmortalLootEvents.class);
        MinecraftForge.EVENT_BUS.register(RealmWorldContentHandler.class);
        MinecraftForge.EVENT_BUS.register(SaintScriptureEvents.class);
        MinecraftForge.EVENT_BUS.register(SpiritFieldEvents.class);
        MinecraftForge.EVENT_BUS.register(GrowthScriptureEvents.class);
        MinecraftForge.EVENT_BUS.register(RealmArmorEvents.class);
        MinecraftForge.EVENT_BUS.register(RealmOriginEvents.class);
        MinecraftForge.EVENT_BUS.register(TianjiEncounterManager.class);
        MinecraftForge.EVENT_BUS.register(SupremeOneBreakthrough.class);
        MinecraftForge.EVENT_BUS.register(NativeSectBridge.class);
        ModNetwork.register();
        MinecraftForge.EVENT_BUS.register(AsyncStructureQueue.class);
        MinecraftForge.EVENT_BUS.addListener(this::onRegisterCommands);
    }

    private void onRegisterCommands(RegisterCommandsEvent event) {
        ImmortalCommands.register(event.getDispatcher());
    }
}
