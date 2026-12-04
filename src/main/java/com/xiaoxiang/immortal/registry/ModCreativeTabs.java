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
                        output.accept(ModItems.GUIYI_EMBRYO_MORTAL.get());
                        output.accept(ModItems.GUIYI_EMBRYO_ASCEND.get());
                        output.accept(ModItems.GUIYI_EMBRYO_ORIGIN.get());
                        output.accept(ModItems.GUIYI_EMBRYO_SAINT.get());
                        output.accept(ModItems.GUIYI_PILL.get());
                        output.accept(ModItems.SCRIPTURE_CODEX_LOWER_IMMORTAL.get());
                        output.accept(ModItems.SCRIPTURE_CODEX_LOWER_SUPREME.get());
                        output.accept(ModItems.SCRIPTURE_CODEX_LOWER_BODY.get());
                        output.accept(ModItems.SCRIPTURE_CODEX_LOWER.get());
                        output.accept(ModItems.SCRIPTURE_CODEX_IMMORTAL.get());
                        output.accept(ModItems.SCRIPTURE_CODEX_SAINT.get());
                        output.accept(ModItems.SCRIPTURE_CODEX_GROWTH.get());
                        output.accept(ModItems.ALL_SCRIPTURES_UNITY.get());
                        output.accept(ModItems.SPELL_CODEX_LOWER.get());
                        output.accept(ModItems.SPELL_CODEX_IMMORTAL.get());
                        output.accept(ModItems.SPELL_CODEX_SAINT.get());
                        output.accept(ModItems.ALL_SPELLS_UNITY.get());
                        output.accept(ModItems.TEST_ASCEND_ONE_TOKEN.get());
                        output.accept(ModItems.GROWTH_SWORD_HEART_SCRIPTURE.get());
                        output.accept(ModItems.GROWTH_BODY_TEMPERING_SCRIPTURE.get());
                        output.accept(ModItems.GROWTH_STAR_DEVOUR_SCRIPTURE.get());
                        output.accept(ModItems.TAICHU_STAR_SCRIPTURE.get());
                        output.accept(ModItems.HONGMENG_THUNDER_SCRIPTURE.get());
                        output.accept(ModItems.HUNYUAN_IMMORTAL_SCRIPTURE.get());
                        output.accept(ModItems.JIUXIAO_SWORD_SCRIPTURE.get());
                        output.accept(ModItems.QIONGHUA_FROST_SCRIPTURE.get());
                        output.accept(ModItems.TIANHUANG_FLAME_SCRIPTURE.get());
                        output.accept(ModItems.XUANHUANG_BODY_SCRIPTURE.get());
                        output.accept(ModItems.VOID_TIME_SCRIPTURE.get());
                        output.accept(ModItems.SPELL_SWORD_RAIN.get());
                        output.accept(ModItems.SPELL_VOID_BLINK.get());
                        output.accept(ModItems.SPELL_JADE_HEAL.get());
                        output.accept(ModItems.SPELL_CHAOS_METEOR.get());
                        output.accept(ModItems.SPELL_SAINT_DOMAIN.get());
                        output.accept(ModItems.SPELL_DAO_ANNIHILATION.get());
                        output.accept(ModItems.TAIXU_IMMORTAL_SWORD.get());
                        output.accept(ModItems.HONGMENG_SAINT_SWORD.get());
                        output.accept(ModItems.JIUXIAO_IMMORTAL_BELL.get());
                        output.accept(ModItems.QINGLIAN_JADE_GOURD.get());
                        output.accept(ModItems.TIANHUANG_FLAME_FAN.get());
                        output.accept(ModItems.TAICHU_CHAOS_MIRROR.get());
                        output.accept(ModItems.HONGMENG_PAGODA.get());
                        output.accept(ModItems.PANGU_CHAOS_HALBERD.get());
                        output.accept(ModItems.IMMORTAL_CROWN.get());
                        output.accept(ModItems.IMMORTAL_ROBE.get());
                        output.accept(ModItems.IMMORTAL_LEGGINGS.get());
                        output.accept(ModItems.IMMORTAL_BOOTS.get());
                        output.accept(ModItems.SAINT_CROWN.get());
                        output.accept(ModItems.SAINT_ROBE.get());
                        output.accept(ModItems.SAINT_LEGGINGS.get());
                        output.accept(ModItems.SAINT_BOOTS.get());
                        output.accept(ModItems.NINE_TURN_IMMORTAL_PILL.get());
                        output.accept(ModItems.HONGMENG_SAINT_PILL.get());
                        output.accept(ModItems.IMMORTAL_LOTUS.get());
                        output.accept(ModItems.IMMORTAL_LOTUS_SEEDS.get());
                        output.accept(ModItems.HONGMENG_HERB.get());
                        output.accept(ModItems.HONGMENG_HERB_SEEDS.get());
                        output.accept(ModItems.IMMORTAL_JADE_BLOCK_ITEM.get());
                        output.accept(ModItems.IMMORTAL_JADE_ORE_ITEM.get());
                        output.accept(ModItems.HONGMENG_STONE_ITEM.get());
                        output.accept(ModItems.CELESTIAL_SPIRIT_FIELD_ITEM.get());
                        output.accept(ModItems.DIVINE_SPIRIT_FIELD_ITEM.get());
                        output.accept(ModItems.PRIMORDIAL_SPIRIT_FIELD_ITEM.get());
                    })
                    .build()
    );
}
