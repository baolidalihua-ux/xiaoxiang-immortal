package com.xiaoxiang.immortal.registry;

import com.xiaoxiang.immortal.XiaoxiangImmortalMod;
import com.xiaoxiang.immortal.item.CultivationPillItem;
import com.xiaoxiang.immortal.item.ImmortalSwordItem;
import com.xiaoxiang.immortal.item.RealmTokenItem;
import com.xiaoxiang.immortal.item.DaoSpellScrollItem;
import com.xiaoxiang.immortal.item.GuiyiSpellItem;
import com.xiaoxiang.immortal.item.TestAscendOneItem;
import com.xiaoxiang.immortal.item.GrowthScriptureItem;
import com.xiaoxiang.immortal.item.ModArmorMaterials;
import com.xiaoxiang.immortal.item.RealmArmorItem;
import com.xiaoxiang.immortal.item.RealmTreasureItem;
import net.minecraft.world.item.ArmorItem;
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
            5, 4800, 14.0F, 18.0F, 26,
            BlockTags.NEEDS_DIAMOND_TOOL,
            () -> Ingredient.of(ModBlocks.IMMORTAL_JADE_BLOCK.get())
    );

    public static final Tier SAINT_TIER = new ForgeTier(
            6, 12000, 22.0F, 40.0F, 35,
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
                            .nutrition(10).saturationMod(1.5F).alwaysEat()
                            .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 3600, 2), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 3600, 2), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, 3600, 2), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.ABSORPTION, 3600, 4), 1.0F)
                            .build()),
                    500000L, 0.35, 500000L, 500, 15, 20,
                    "九转仙丹",
                    "§e仙品至宝丹：回满灵气(保底50万) | 当前境界修为+35%(保底50万) | 寿元+500年 | 全五维真元+15 & 自由真元+20")
    );

    public static final RegistryObject<Item> HONGMENG_SAINT_PILL = ITEMS.register(
            "hongmeng_saint_pill",
            () -> new CultivationPillItem(new Item.Properties()
                    .rarity(Rarity.EPIC)
                    .food(new FoodProperties.Builder()
                            .nutrition(16).saturationMod(2.0F).alwaysEat()
                            .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 6000, 3), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 6000, 3), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, 6000, 3), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.ABSORPTION, 6000, 4), 1.0F)
                            .build()),
                    5000000L, 0.65, 5000000L, 2000, 50, 60,
                    "鸿蒙圣丹",
                    "§d圣品无上丹：回满灵气(保底500万) | 当前境界修为+65%(保底500万) | 寿元+2000年 | 全五维真元+50 & 自由真元+60")
    );

    public static final RegistryObject<Item> TAIXU_IMMORTAL_SWORD = ITEMS.register(
            "taixu_immortal_sword",
            () -> new ImmortalSwordItem(IMMORTAL_TIER, 14, -1.8F, new Item.Properties().rarity(Rarity.EPIC), false)
    );

    public static final RegistryObject<Item> HONGMENG_SAINT_SWORD = ITEMS.register(
            "hongmeng_saint_sword",
            () -> new ImmortalSwordItem(SAINT_TIER, 30, -1.6F, new Item.Properties().rarity(Rarity.EPIC), true)
    );

    public static final RegistryObject<Item> TAICHU_STAR_SCRIPTURE = ITEMS.register(
            "taichu_star_scripture",
            () -> new SaintScriptureItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.EPIC),
                    SaintScriptureItem.ART_STAR,
                    "《太初星河圣典》",
                    "DALUO_GOLDEN_IMMORTAL", "大罗金仙",
                    "本模组独有：双轨星环 + 攻击35%召唤太初星陨砸击（吃法术威力与境界加成）",
                    "【星河倾泻】召唤7道星辰光柱轰击前方区域（伤害随法术威力暴涨）"
            )
    );

    public static final RegistryObject<Item> HONGMENG_THUNDER_SCRIPTURE = ITEMS.register(
            "hongmeng_thunder_scripture",
            () -> new SaintScriptureItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.EPIC),
                    SaintScriptureItem.ART_THUNDER,
                    "《鸿蒙劫雷真经》",
                    "QUASI_SAINT", "准圣",
                    "本模组独有：紫电护体 + 攻击/受击自动劈落紫霄反击天雷（吃法术威力加成）",
                    "【九霄紫雷域】展开12格紫雷法阵连降神雷（伤害随法术威力暴涨）"
            )
    );

    public static final RegistryObject<Item> HUNYUAN_IMMORTAL_SCRIPTURE = ITEMS.register(
            "hunyuan_immortal_scripture",
            () -> new SaintScriptureItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.EPIC),
                    SaintScriptureItem.ART_LOTUS,
                    "《混元不灭道章》",
                    "SAINT", "圣人",
                    "本模组独有：脚踏金莲 + 免疫致命伤回满血并震退八荒（60秒冷却）",
                    "【混元净世莲】绽放金莲法阵，回血回灵并造成法术威力加成净化震荡"
            )
    );

    public static final RegistryObject<Item> IMMORTAL_LOTUS = ITEMS.register("immortal_lotus", () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> IMMORTAL_LOTUS_SEEDS = ITEMS.register("immortal_lotus_seeds", () -> new ItemNameBlockItem(ModBlocks.IMMORTAL_LOTUS_CROP.get(), new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> HONGMENG_HERB = ITEMS.register("hongmeng_herb", () -> new Item(new Item.Properties().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> HONGMENG_HERB_SEEDS = ITEMS.register("hongmeng_herb_seeds", () -> new ItemNameBlockItem(ModBlocks.HONGMENG_HERB_CROP.get(), new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> IMMORTAL_JADE_BLOCK_ITEM = ITEMS.register("immortal_jade_block", () -> new BlockItem(ModBlocks.IMMORTAL_JADE_BLOCK.get(), new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> IMMORTAL_JADE_ORE_ITEM = ITEMS.register("immortal_jade_ore", () -> new BlockItem(ModBlocks.IMMORTAL_JADE_ORE.get(), new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> HONGMENG_STONE_ITEM = ITEMS.register("hongmeng_stone", () -> new BlockItem(ModBlocks.HONGMENG_STONE.get(), new Item.Properties().rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> CELESTIAL_SPIRIT_FIELD_ITEM = ITEMS.register(
            "celestial_spirit_field",
            () -> new BlockItem(ModBlocks.CELESTIAL_SPIRIT_FIELD.get(), new Item.Properties().rarity(Rarity.RARE))
    );

    public static final RegistryObject<Item> DIVINE_SPIRIT_FIELD_ITEM = ITEMS.register(
            "divine_spirit_field",
            () -> new BlockItem(ModBlocks.DIVINE_SPIRIT_FIELD.get(), new Item.Properties().rarity(Rarity.EPIC))
    );

    public static final RegistryObject<Item> PRIMORDIAL_SPIRIT_FIELD_ITEM = ITEMS.register(
            "primordial_spirit_field",
            () -> new BlockItem(ModBlocks.PRIMORDIAL_SPIRIT_FIELD.get(), new Item.Properties().rarity(Rarity.EPIC))
    );

    public static final RegistryObject<Item> JIUXIAO_SWORD_SCRIPTURE = ITEMS.register(
            "jiuxiao_sword_scripture",
            () -> new SaintScriptureItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.RARE),
                    SaintScriptureItem.ART_SWORD,
                    "《九霄御剑仙诀》", "TRUE_IMMORTAL", "人仙",
                    "青金剑气护身，攻击35%触发九霄飞剑追击（吃法术威力加成）",
                    "【万剑归宗】向前方16格释放穿透青金剑光群攻"
            )
    );

    public static final RegistryObject<Item> QIONGHUA_FROST_SCRIPTURE = ITEMS.register(
            "qionghua_frost_scripture",
            () -> new SaintScriptureItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.RARE),
                    SaintScriptureItem.ART_FROST,
                    "《琼华太阴冰典》", "CELESTIAL_IMMORTAL", "天仙",
                    "太阴霜轮环绕，攻防触发玄冰霜爆迟缓敌人并附加冰伤",
                    "【万里冰封】冻结周围11格敌人并造成高额太阴冰伤"
            )
    );

    public static final RegistryObject<Item> TIANHUANG_FLAME_SCRIPTURE = ITEMS.register(
            "tianhuang_flame_scripture",
            () -> new SaintScriptureItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.EPIC),
                    SaintScriptureItem.ART_FLAME,
                    "《天凰真火仙经》", "MYSTIC_IMMORTAL", "玄仙",
                    "凰炎护体免疫火焰，攻击35%引爆真火灼烧（吃法术威力加成）",
                    "【凰炎焚天】释放12格真火浪潮点燃并击飞周围强敌"
            )
    );

    public static final RegistryObject<Item> XUANHUANG_BODY_SCRIPTURE = ITEMS.register(
            "xuanhuang_body_scripture",
            () -> new SaintScriptureItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.EPIC),
                    SaintScriptureItem.ART_BODY,
                    "《玄黄霸体真诀》", "GOLDEN_IMMORTAL", "金仙",
                    "玄黄母气护身（高额抗性），受击震退并反弹玄黄震伤",
                    "【玄黄镇岳】震裂10格大地并获得强力伤害吸收金身护盾"
            )
    );

    public static final RegistryObject<Item> VOID_TIME_SCRIPTURE = ITEMS.register(
            "void_time_scripture",
            () -> new SaintScriptureItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.EPIC),
                    SaintScriptureItem.ART_VOID,
                    "《太虚时空圣录》", "HUNYUAN_DALUO_GOLDEN_IMMORTAL", "混元大罗金仙",
                    "银紫时空漩涡环绕，攻击35%触发时空停滞与高额裂空伤",
                    "【时空坍缩】将前方14格所有敌人向中心引力坍缩并引爆终极时空伤"
            )
    );

    public static final RegistryObject<Item> SPELL_SWORD_RAIN = ITEMS.register(
            "spell_sword_rain",
            () -> new DaoSpellScrollItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.RARE),
                    DaoSpellScrollItem.SPELL_SWORD_RAIN, "【仙术 · 万剑天降】", "TRUE_IMMORTAL", "人仙", 100,
                    "召唤12道青金仙剑从天穹倾泻轰炸前方14格区域"
            )
    );

    public static final RegistryObject<Item> SPELL_VOID_BLINK = ITEMS.register(
            "spell_void_blink",
            () -> new DaoSpellScrollItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.RARE),
                    DaoSpellScrollItem.SPELL_VOID_BLINK, "【仙术 · 缩地成寸】", "EARTH_IMMORTAL", "地仙", 70,
                    "踏虚瞬移至前方20格落点并震伤周围敌对目标"
            )
    );

    public static final RegistryObject<Item> SPELL_JADE_HEAL = ITEMS.register(
            "spell_jade_heal",
            () -> new DaoSpellScrollItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.RARE),
                    DaoSpellScrollItem.SPELL_JADE_HEAL, "【仙术 · 青莲回春】", "PERFECTED_IMMORTAL", "真仙", 160,
                    "瞬间回复60%生命与25%灵气，净化一切负面状态"
            )
    );

    public static final RegistryObject<Item> SPELL_CHAOS_METEOR = ITEMS.register(
            "spell_chaos_meteor",
            () -> new DaoSpellScrollItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.EPIC),
                    DaoSpellScrollItem.SPELL_CHAOS_METEOR, "【圣术 · 混沌陨星】", "DALUO_GOLDEN_IMMORTAL", "大罗金仙", 140,
                    "召唤紫金混沌陨星轰击前方18格，造成超大范围圣道爆伤"
            )
    );

    public static final RegistryObject<Item> SPELL_SAINT_DOMAIN = ITEMS.register(
            "spell_saint_domain",
            () -> new DaoSpellScrollItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.EPIC),
                    DaoSpellScrollItem.SPELL_SAINT_DOMAIN, "【圣术 · 圣威镇压】", "SAINT", "圣人", 180,
                    "展开16格金色圣威法域，虚弱迟缓并重创范围内所有强敌"
            )
    );

    public static final RegistryObject<Item> SPELL_DAO_ANNIHILATION = ITEMS.register(
            "spell_dao_annihilation",
            () -> new DaoSpellScrollItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.EPIC),
                    DaoSpellScrollItem.SPELL_DAO_ANNIHILATION, "【圣术 · 大道寂灭斩】", "DAO_ANCESTOR", "道祖", 200,
                    "沿视线贯通28格释放终极紫金寂灭光束，穿透一切目标"
            )
    );

    public static final RegistryObject<Item> GROWTH_SWORD_HEART_SCRIPTURE = ITEMS.register(
            "growth_sword_heart_scripture",
            () -> new GrowthScriptureItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.EPIC),
                    GrowthScriptureItem.PATH_SWORD,
                    "《万剑通天成长诀》",
                    "累计斩杀敌对生灵（Boss +25）",
                    new int[]{20, 80, 220, 500},
                    new String[]{"剑气初鸣", "青莲剑阵", "九天剑雨", "万剑归元斩", "太初诛仙剑域"}
            )
    );

    public static final RegistryObject<Item> GROWTH_BODY_TEMPERING_SCRIPTURE = ITEMS.register(
            "growth_body_tempering_scripture",
            () -> new GrowthScriptureItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.EPIC),
                    GrowthScriptureItem.PATH_BODY,
                    "《混沌不灭炼体诀》",
                    "累计承受战斗伤害淬炼肉身",
                    new int[]{200, 1000, 3500, 10000},
                    new String[]{"铁骨震劲", "气血沸腾", "玄黄崩山印", "不灭金身", "盘古开天拳"}
            )
    );

    public static final RegistryObject<Item> GROWTH_STAR_DEVOUR_SCRIPTURE = ITEMS.register(
            "growth_star_devour_scripture",
            () -> new GrowthScriptureItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.EPIC),
                    GrowthScriptureItem.PATH_STAR,
                    "《吞星衍道成长经》",
                    "运转吐纳/服丹(+60)/采药(+15)/斩杀(+8)积累道韵",
                    new int[]{100, 400, 1200, 3000},
                    new String[]{"聚星引气", "星辉治愈", "周天星锁", "大日星陨", "万道归墟域"}
            )
    );

    // 6 Realm-Exclusive Dharma Treasures (法宝)
    public static final RegistryObject<Item> JIUXIAO_IMMORTAL_BELL = ITEMS.register(
            "jiuxiao_immortal_bell",
            () -> new RealmTreasureItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.RARE),
                    RealmTreasureItem.TREASURE_BELL, "【仙宝 · 九霄镇魂钟】", "TRUE_IMMORTAL", "人仙", 120,
                    "12格金色音波震退迟缓强敌并造成仙伤，同时自身获得抗性与吸收金钟护体"
            )
    );

    public static final RegistryObject<Item> QINGLIAN_JADE_GOURD = ITEMS.register(
            "qinglian_jade_gourd",
            () -> new RealmTreasureItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.RARE),
                    RealmTreasureItem.TREASURE_GOURD, "【仙宝 · 青莲造化葫芦】", "CELESTIAL_IMMORTAL", "天仙", 110,
                    "右键喷吐15格碧玉剑气洪流；潜行+右键饮用造化仙露回血50%与30%灵气"
            )
    );

    public static final RegistryObject<Item> TIANHUANG_FLAME_FAN = ITEMS.register(
            "tianhuang_flame_fan",
            () -> new RealmTreasureItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.EPIC),
                    RealmTreasureItem.TREASURE_FAN, "【仙宝 · 天凰焚天扇】", "GOLDEN_IMMORTAL", "金仙", 120,
                    "扇出16格扇形九天凰炎风暴，点燃、击飞并造成高额真火伤害"
            )
    );

    public static final RegistryObject<Item> TAICHU_CHAOS_MIRROR = ITEMS.register(
            "taichu_chaos_mirror",
            () -> new RealmTreasureItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.EPIC),
                    RealmTreasureItem.TREASURE_MIRROR, "【圣宝 · 太初玄天镜】", "DALUO_GOLDEN_IMMORTAL", "大罗金仙", 140,
                    "射出24格贯通紫金玄光，照破虚妄（发光+虚弱）并造成超高法术倍率圣伤"
            )
    );

    public static final RegistryObject<Item> HONGMENG_PAGODA = ITEMS.register(
            "hongmeng_pagoda",
            () -> new RealmTreasureItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.EPIC),
                    RealmTreasureItem.TREASURE_PAGODA, "【圣宝 · 鸿蒙玲珑宝塔】", "SAINT", "圣人", 160,
                    "召唤金色宝塔光柱镇压10格内所有敌人（极度迟缓+下压重伤），自身获强力金身护盾"
            )
    );

    public static final RegistryObject<Item> PANGU_CHAOS_HALBERD = ITEMS.register(
            "pangu_chaos_halberd",
            () -> new RealmTreasureItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.EPIC),
                    RealmTreasureItem.TREASURE_HALBERD, "【圣宝 · 盘古开天戟】", "HUNYUAN_DALUO_GOLDEN_IMMORTAL", "混元大罗金仙", 170,
                    "劈出22格紫金开天裂隙，造成毁天灭地级混沌裂伤并击飞强敌"
            )
    );

    // Immortal Sovereign Armor Set (九霄仙尊战甲 4件套)
    public static final RegistryObject<Item> IMMORTAL_CROWN = ITEMS.register("immortal_crown",
            () -> new RealmArmorItem(ModArmorMaterials.IMMORTAL_SOVEREIGN, ArmorItem.Type.HELMET, new Item.Properties().rarity(Rarity.RARE), false));
    public static final RegistryObject<Item> IMMORTAL_ROBE = ITEMS.register("immortal_robe",
            () -> new RealmArmorItem(ModArmorMaterials.IMMORTAL_SOVEREIGN, ArmorItem.Type.CHESTPLATE, new Item.Properties().rarity(Rarity.RARE), false));
    public static final RegistryObject<Item> IMMORTAL_LEGGINGS = ITEMS.register("immortal_leggings",
            () -> new RealmArmorItem(ModArmorMaterials.IMMORTAL_SOVEREIGN, ArmorItem.Type.LEGGINGS, new Item.Properties().rarity(Rarity.RARE), false));
    public static final RegistryObject<Item> IMMORTAL_BOOTS = ITEMS.register("immortal_boots",
            () -> new RealmArmorItem(ModArmorMaterials.IMMORTAL_SOVEREIGN, ArmorItem.Type.BOOTS, new Item.Properties().rarity(Rarity.RARE), false));

    // Saint Sovereign Armor Set (鸿蒙圣尊神甲 4件套)
    public static final RegistryObject<Item> SAINT_CROWN = ITEMS.register("saint_crown",
            () -> new RealmArmorItem(ModArmorMaterials.SAINT_SOVEREIGN, ArmorItem.Type.HELMET, new Item.Properties().rarity(Rarity.EPIC), true));
    public static final RegistryObject<Item> SAINT_ROBE = ITEMS.register("saint_robe",
            () -> new RealmArmorItem(ModArmorMaterials.SAINT_SOVEREIGN, ArmorItem.Type.CHESTPLATE, new Item.Properties().rarity(Rarity.EPIC), true));
    public static final RegistryObject<Item> SAINT_LEGGINGS = ITEMS.register("saint_leggings",
            () -> new RealmArmorItem(ModArmorMaterials.SAINT_SOVEREIGN, ArmorItem.Type.LEGGINGS, new Item.Properties().rarity(Rarity.EPIC), true));
    public static final RegistryObject<Item> SAINT_BOOTS = ITEMS.register("saint_boots",
            () -> new RealmArmorItem(ModArmorMaterials.SAINT_SOVEREIGN, ArmorItem.Type.BOOTS, new Item.Properties().rarity(Rarity.EPIC), true));

    // v12.0.0 Supreme Realm「一」Synthesis & Endgame Items
    public static final RegistryObject<Item> GUIYI_EMBRYO_MORTAL = ITEMS.register("guiyi_embryo_mortal", () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> GUIYI_EMBRYO_ASCEND = ITEMS.register("guiyi_embryo_ascend", () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> GUIYI_EMBRYO_ORIGIN = ITEMS.register("guiyi_embryo_origin", () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> GUIYI_EMBRYO_SAINT = ITEMS.register("guiyi_embryo_saint", () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> GUIYI_PILL = ITEMS.register("guiyi_pill", () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> SCRIPTURE_CODEX_LOWER_IMMORTAL = ITEMS.register("scripture_codex_lower_immortal", () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> SCRIPTURE_CODEX_LOWER_SUPREME = ITEMS.register("scripture_codex_lower_supreme", () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> SCRIPTURE_CODEX_LOWER_BODY = ITEMS.register("scripture_codex_lower_body", () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> SCRIPTURE_CODEX_LOWER = ITEMS.register("scripture_codex_lower", () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> SCRIPTURE_CODEX_IMMORTAL = ITEMS.register("scripture_codex_immortal", () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> SCRIPTURE_CODEX_SAINT = ITEMS.register("scripture_codex_saint", () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> SCRIPTURE_CODEX_GROWTH = ITEMS.register("scripture_codex_growth", () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> ALL_SCRIPTURES_UNITY = ITEMS.register("all_scriptures_unity", () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> SPELL_CODEX_LOWER = ITEMS.register("spell_codex_lower", () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> SPELL_CODEX_IMMORTAL = ITEMS.register("spell_codex_immortal", () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> SPELL_CODEX_SAINT = ITEMS.register("spell_codex_saint", () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> ALL_SPELLS_UNITY = ITEMS.register("all_spells_unity", () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> DAO_ONE_ITEM = ITEMS.register("dao_one_item", () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> SPELL_GUIYI = ITEMS.register("spell_guiyi", () -> new GuiyiSpellItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
    public static final RegistryObject<Item> TEST_ASCEND_ONE_TOKEN = ITEMS.register("test_ascend_one_token", () -> new TestAscendOneItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
}
