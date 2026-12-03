package com.xiaoxiang.immortal.compat;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

/**
 * Safely resolves high-tier spirit stones (天品/神品/太初品) and breakthrough materials
 * from primordial_xiaoxiang_bridge / primordial_cultivat_b403 at runtime with zero hard dependencies.
 */
public class PrimordialLootCatalog {
    public static final String CELESTIAL_STONE = "celestial_stone";     // 天品灵石 (100,000 Qi)
    public static final String DIVINE_STONE = "divine_stone";           // 神品灵石 (1,000,000 Qi)
    public static final String PRIMORDIAL_STONE = "primordial_stone";   // 太初品灵石 (10,000,000 Qi)

    // 仙道突破材料（地仙 ~ 混元金仙）
    public static final List<String> IMMORTAL_DAO_MATERIALS = List.of(
            "dimai_jiejing", "cuixian_lu", "dixian_daozhong", "xianling_yusui",
            "gangfeng_lingyu", "jiuxiao_yunsui", "tiangang_daoyin", "yinyang_lingsui",
            "wugou_xianlu", "chunyang_xianjing", "fanzhen_daotai",
            "xuanpin_lingsui", "taichu_xuanjing", "xuanmiao_daozhang", "faze_suipian",
            "buxiu_jinsha", "bumie_xiansui", "jinxing_daozhong", "leijie_yujin",
            "wuqi_yuanzhu", "wuxing_daosui", "taiyi_daotai", "wuxing_jingcui",
            "sanhua_daolu", "shikong_daojing", "daluo_daoguo", "tiandi_benyuan",
            "sannian_xinjing", "zhanshi_lingpei", "tiandao_chiyin", "gongde_jinsha",
            "hundun_jingxue", "lizhi_daohen", "hunyuan_daotai", "hundun_yuanqi"
    );

    // 圣世突破材料（圣人 ~ 大道圣人）
    public static final List<String> SAINT_ERA_MATERIALS = List.of(
            "gongde_daolian", "hongmeng_daoyin", "tiandao_shengweiyin",
            "tianxin_yudie", "hedao_zhiqi", "wandao_guiyi_yin",
            "dadao_zhenjing", "hundun_daolian", "hunyuan_daoguo",
            "zhujie_yuansui", "wuji_daopei", "wanfa_guiyi_jing",
            "hongmeng_benyuan", "dadao_zhenzhong", "chaotuo_daoyin"
    );

    public static ItemStack resolveItem(String path, int count) {
        String[] namespaces = {"primordial_xiaoxiang_bridge", "primordial_cultivat_b403", "xiaoxiang_cultivation"};
        for (String ns : namespaces) {
            Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(ns, path));
            if (item != null && item != Items.AIR) {
                return new ItemStack(item, count);
            }
        }
        return ItemStack.EMPTY;
    }

    public static ItemStack randomImmortalMaterial(RandomSource random) {
        String id = IMMORTAL_DAO_MATERIALS.get(random.nextInt(IMMORTAL_DAO_MATERIALS.size()));
        return resolveItem(id, 1);
    }

    public static ItemStack randomSaintMaterial(RandomSource random) {
        String id = SAINT_ERA_MATERIALS.get(random.nextInt(SAINT_ERA_MATERIALS.size()));
        return resolveItem(id, 1);
    }
}
