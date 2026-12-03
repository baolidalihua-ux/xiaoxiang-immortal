package com.xiaoxiang.immortal.registry;

import com.xiaoxiang.immortal.XiaoxiangImmortalMod;
import com.xiaoxiang.immortal.item.CultivationPillItem;
import com.xiaoxiang.immortal.item.ImmortalSwordItem;
import com.xiaoxiang.immortal.item.RealmTokenItem;
import com.xiaoxiang.immortal.item.SaintScriptureItem;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, XiaoxiangImmortalMod.MOD_ID);

    public static final Tier IMMORTAL_TIER = new ForgeTier(
            5, 4800, 14.0F, 16.0F, 26,
            BlockTags.NEEDS_DIAMOND_TOOL,
            () -> Ingredient.of(ModBlocks.IMMORTAL_JADE_BLOCK.get())
    );

    public static final Tier SAINT_TIER = new ForgeTier(
            6, 12000, 22.0F, 36.0F, 35,
            BlockTags.NEEDS_DIAMOND_TOOL,
            () -> Ingredient.of(ModBlocks.HONGMENG_STONE.get())
    );

    public static final RegistryObject<Item> ASCENSION_TOKEN = ITEMS.register(
            "ascension_token",
            () -> new RealmTokenItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC), false)
    );

    public static final RegistryObject<Item> SAINT_TOKEN = ITEMS.register(
            "saint_token",
            () -> new RealmTokenItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC), true)
    );

    public static final RegistryObject<Item> NINE_TURN_IMMORTAL_PILL = ITEMS.register(
            "nine_turn_immortal_pill",
            () -> new CultivationPillItem(new Item.Properties()
                    .rarity(Rarity.EPIC)
                    .food(new FoodProperties.Builder()
                            .nutrition(8).saturationMod(1.2F).alwaysEat()
                            .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 800, 2), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1600, 1), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.ABSORPTION, 1600, 3), 1.0F)
                            .build()),
                    50000L, 0.15, 50000L, 100, 5,
                    "九转仙丹",
                    "§e仙品灵丹：灵气+50,000 | 当前境界修为+15%(保底5万) | 寿元+100年 | 永久自由真元+5")
    );

    public static final RegistryObject<Item> HONGMENG_SAINT_PILL = ITEMS.register(
            "hongmeng_saint_pill",
            () -> new CultivationPillItem(new Item.Properties()
                    .rarity(Rarity.EPIC)
                    .food(new FoodProperties.Builder()
                            .nutrition(12).saturationMod(1.8F).alwaysEat()
                            .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 1600, 3), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 3200, 2), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.ABSORPTION, 3200, 4), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, 3200, 2), 1.0F)
                            .build()),
                    500000L, 0.35, 300000L, 500, 15,
                    "鸿蒙圣丹",
                    "§d圣品大道丹：灵气+500,000 | 当前境界修为+35%(保底30万) | 寿元+500年 | 永久自由真元+15")
    );

    public static final RegistryObject<Item> TAIXU_IMMORTAL_SWORD = ITEMS.register(
            "taixu_immortal_sword",
            () -> new ImmortalSwordItem(IMMORTAL_TIER, 12, -1.8F, new Item.Properties().rarity(Rarity.EPIC), false)
    );

    public static final RegistryObject<Item> HONGMENG_SAINT_SWORD = ITEMS.register(
            "hongmeng_saint_sword",
            () -> new ImmortalSwordItem(SAINT_TIER, 26, -1.6F, new Item.Properties().rarity(Rarity.EPIC), true)
    );

    public static final RegistryObject<Item> TAICHU_STAR_SCRIPTURE = ITEMS.register(
            "taichu_star_scripture",
            () -> new SaintScriptureItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.EPIC),
                    SaintScriptureItem.ART_STAR,
                    "《太初星河圣典》",
                    "双轨星河粒子光环、抗性II、每2秒灵气+45/修为+6，并同步录入主模组功法与法术轮盘",
                    "【星河倾泻】召唤7道星辰光柱轰击前方区域（75伤+击飞）"
            )
    );

    public static final RegistryObject<Item> HONGMENG_THUNDER_SCRIPTURE = ITEMS.register(
            "hongmeng_thunder_scripture",
            () -> new SaintScriptureItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.EPIC),
                    SaintScriptureItem.ART_THUNDER,
                    "《鸿蒙劫雷真经》",
                    "紫白电弧护体、疾行II+力量II、每2秒灵气+45/修为+6，并同步录入主模组功法与法术轮盘",
                    "【九霄紫雷域】展开10格紫雷法阵并连降天雷（85雷劫伤）"
            )
    );

    public static final RegistryObject<Item> HUNYUAN_IMMORTAL_SCRIPTURE = ITEMS.register(
            "hunyuan_immortal_scripture",
            () -> new SaintScriptureItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.EPIC),
                    SaintScriptureItem.ART_LOTUS,
                    "《混元不灭道章》",
                    "脚踏金莲波纹、不灭金身抵挡致命伤（60秒冷却），并同步录入主模组功法与法术轮盘",
                    "【混元净世莲】绽放金莲法阵，回血+500灵气并震退八荒"
            )
    );

    public static final RegistryObject<Item> IMMORTAL_LOTUS = ITEMS.register(
            "immortal_lotus",
            () -> new Item(new Item.Properties().rarity(Rarity.RARE))
    );

    public static final RegistryObject<Item> IMMORTAL_LOTUS_SEEDS = ITEMS.register(
            "immortal_lotus_seeds",
            () -> new ItemNameBlockItem(ModBlocks.IMMORTAL_LOTUS_CROP.get(), new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final RegistryObject<Item> HONGMENG_HERB = ITEMS.register(
            "hongmeng_herb",
            () -> new Item(new Item.Properties().rarity(Rarity.EPIC))
    );

    public static final RegistryObject<Item> HONGMENG_HERB_SEEDS = ITEMS.register(
            "hongmeng_herb_seeds",
            () -> new ItemNameBlockItem(ModBlocks.HONGMENG_HERB_CROP.get(), new Item.Properties().rarity(Rarity.RARE))
    );

    public static final RegistryObject<Item> IMMORTAL_JADE_BLOCK_ITEM = ITEMS.register(
            "immortal_jade_block",
            () -> new BlockItem(ModBlocks.IMMORTAL_JADE_BLOCK.get(), new Item.Properties().rarity(Rarity.RARE))
    );

    public static final RegistryObject<Item> IMMORTAL_JADE_ORE_ITEM = ITEMS.register(
            "immortal_jade_ore",
            () -> new BlockItem(ModBlocks.IMMORTAL_JADE_ORE.get(), new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final RegistryObject<Item> HONGMENG_STONE_ITEM = ITEMS.register(
            "hongmeng_stone",
            () -> new BlockItem(ModBlocks.HONGMENG_STONE.get(), new Item.Properties().rarity(Rarity.EPIC))
    );
}
