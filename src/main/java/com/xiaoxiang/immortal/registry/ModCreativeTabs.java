package com.xiaoxiang.immortal.registry;

import com.xiaoxiang.immortal.XiaoxiangImmortalMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, XiaoxiangImmortalMod.MOD_ID);

    public static final RegistryObject<CreativeModeTab> IMMORTAL_TAB = CREATIVE_MODE_TABS.register(
            "immortal_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.xiaoxiang_immortal"))
                    .icon(() -> new ItemStack(ModItems.ASCENSION_TOKEN.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.ASCENSION_TOKEN.get());
                        output.accept(ModItems.SAINT_TOKEN.get());
                        output.accept(ModItems.TAICHU_STAR_SCRIPTURE.get());
                        output.accept(ModItems.HONGMENG_THUNDER_SCRIPTURE.get());
                        output.accept(ModItems.HUNYUAN_IMMORTAL_SCRIPTURE.get());
                        output.accept(ModItems.TAIXU_IMMORTAL_SWORD.get());
                        output.accept(ModItems.HONGMENG_SAINT_SWORD.get());
                        output.accept(ModItems.NINE_TURN_IMMORTAL_PILL.get());
                        output.accept(ModItems.HONGMENG_SAINT_PILL.get());
                        output.accept(ModItems.IMMORTAL_LOTUS.get());
                        output.accept(ModItems.IMMORTAL_LOTUS_SEEDS.get());
                        output.accept(ModItems.HONGMENG_HERB.get());
                        output.accept(ModItems.HONGMENG_HERB_SEEDS.get());
                        output.accept(ModItems.IMMORTAL_JADE_BLOCK_ITEM.get());
                        output.accept(ModItems.IMMORTAL_JADE_ORE_ITEM.get());
                        output.accept(ModItems.HONGMENG_STONE_ITEM.get());
                    })
                    .build()
    );
}
