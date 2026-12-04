package com.xiaoxiang.immortal.origin;

import com.xiaoxiang.immortal.compat.XiaoxiangCultivationBridge;
import net.minecraft.world.entity.player.Player;

/**
 * v10.5.0 Pinnacle Physiques & Spirit Roots with Deep Native Sedimentation (沉淀) Traits:
 * - Multi-layer leap sedimentation (每次沉淀连跳 +2/+5/+8 层!)
 * - Bonus All-5 Zhenyuan & Free Zhenyuan on every sedimentation
 * - Infinite Spell/Combat scaling per 10 QiLayers (沉淀层数越高威力越无上限暴涨!)
 * - Combat-kill sedimentation (太虚剑骨体), Auto-condense sedimentation (鸿蒙混沌圣体), Herb-harvest sedimentation (青莲造化灵根)!
 */
public class RealmOriginData {
    public static final String NBT_PHYSIQUE = "xiaoxiang_immortal_physique";
    public static final String NBT_SPIRIT_ROOT = "xiaoxiang_immortal_spirit_root";

    public record PhysiqueStats(
            String id, String name, String summary,
            double healthBonus, double meleeBonus, double spellBonus, double takenMult,
            double cultivationBonus, double absorptionBonus,
            double alchemyBonus, double refiningBonus, double breakthroughBonus, double luckBonus,
            int extraLayersPerSediment, int allZhenyuanPerSediment, int freeZhenyuanPerSediment, double spellPer10Layers
    ) {}

    public record SpiritRootStats(
            String id, String name, String summary,
            double cultivationAssistBonus, double spellDmgBonus,
            double qiCostMult, double qiPoolSurgeRate, int extraZhenyuanPerBreakthrough,
            int freeZhenyuanPerSediment, int allZhenyuanPerSediment
    ) {}

    public static final PhysiqueStats[] PHYSIQUES = {
            new PhysiqueStats("", "§7体质：原版默认", "保持主模组原本抽取的体质",
                    0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0, 0, 0, 0.0),
            new PhysiqueStats("immortal_jiuxiao_body", "§b仙界 · 九霄仙灵体",
                    "根基：生命+1200% | 近战+600% | 术法+800% | 承伤-55% | 修炼×15\n沉淀特性【九霄叠韵】：每次沉淀连跳+2层(共+3层)并全五维+2；每10层沉淀额外+15%全法伤(无上限)",
                    12.00, 6.00, 8.00, 0.45, 14.00, 10.00, 0.50, 0.45, 0.50, 15.0,
                    2, 2, 0, 0.15),
            new PhysiqueStats("immortal_sword_bone", "§b仙界 · 太虚剑骨体",
                    "根基：生命+1000% | 近战+1200% | 术法+1000% | 承伤-55% | 修炼×12\n沉淀特性【剑骨淬层】：击杀直接+1层沉淀(Boss+10层)，每次沉淀全五维+3；每10层沉淀额外+20%剑芒法伤",
                    10.00, 12.00, 10.00, 0.45, 11.00, 9.00, 0.35, 0.65, 0.50, 15.0,
                    1, 3, 0, 0.20),
            new PhysiqueStats("saint_hongmeng_body", "§d圣世 · 鸿蒙混沌圣体",
                    "根基：生命+3000% | 近战+2000% | 术法+2400% | 承伤-75% | 修炼×30\n沉淀特性【混沌万层】：每次沉淀连跳+5层(共+6层)、全五维+6、自由真元+4；每30s自动凝练1-2层沉淀；每10层+25%全伤",
                    30.00, 20.00, 24.00, 0.25, 29.00, 25.00, 0.80, 0.80, 0.80, 30.0,
                    5, 6, 4, 0.25),
            new PhysiqueStats("saint_taichu_dao_body", "§d圣世 · 大道太初道体",
                    "根基：生命+2500% | 近战+1800% | 术法+3000% | 承伤-70% | 修炼×40\n沉淀特性【太初无极】：每次沉淀连跳+8层(共+9层)、全五维+10、自由真元+6；每10层沉淀额外+35%无上限法伤",
                    25.00, 18.00, 30.00, 0.30, 39.00, 30.00, 1.00, 1.00, 1.00, 35.0,
                    8, 10, 6, 0.35)
    };

    public static final SpiritRootStats[] ROOTS = {
            new SpiritRootStats("", "§7灵根：原版默认", "保持主模组原本抽取的灵根",
                    0.0, 0.0, 1.0, 0.0, 0, 0, 0),
            new SpiritRootStats("immortal_celestial_root", "§b仙界 · 九霄天仙灵根",
                    "全系法伤+600%(×7) | 灵耗×0.40 | 突破+12自由真元\n沉淀特性：每次沉淀额外赐予+2点永久自由真元",
                    2.00, 6.00, 0.40, 0.050, 12, 2, 0),
            new SpiritRootStats("immortal_lotus_root", "§a仙界 · 青莲造化灵根",
                    "全系法伤+500%(×6) | 采药100%双倍 | 突破+12自由真元\n沉淀特性：采药50%直接凝练+1层沉淀，每次沉淀+2自由真元",
                    1.80, 5.00, 0.45, 0.045, 12, 2, 0),
            new SpiritRootStats("saint_chaos_root", "§d圣世 · 鸿蒙混沌圣灵根",
                    "全大道法伤+1500%(×16) | 灵耗×0.25 | 突破+25自由真元\n沉淀特性：每次沉淀额外赐予+5自由真元与全五维+3",
                    4.00, 15.00, 0.25, 0.100, 25, 5, 3),
            new SpiritRootStats("saint_star_root", "§5圣世 · 太初星辰道灵根",
                    "全系法伤+1800%(×19) | 50%星辰天罚 | 突破+25自由真元\n沉淀特性：每次沉淀额外赐予+5自由真元，星辰天罚随沉淀层数暴涨",
                    3.50, 18.00, 0.30, 0.090, 25, 5, 2)
    };

    public static String getPhysique(Player player) { return player == null ? "" : player.getPersistentData().getString(NBT_PHYSIQUE); }
    public static String getSpiritRoot(Player player) { return player == null ? "" : player.getPersistentData().getString(NBT_SPIRIT_ROOT); }

    public static void setOrigin(Player player, String physiqueId, String rootId) {
        if (player == null) return;
        player.getPersistentData().putString(NBT_PHYSIQUE, physiqueId == null ? "" : physiqueId);
        player.getPersistentData().putString(NBT_SPIRIT_ROOT, rootId == null ? "" : rootId);
    }

    public static PhysiqueStats getPhysiqueStats(String id) {
        for (PhysiqueStats s : PHYSIQUES) if (s.id().equals(id)) return s;
        return PHYSIQUES[0];
    }

    public static SpiritRootStats getRootStats(String id) {
        for (SpiritRootStats s : ROOTS) if (s.id().equals(id)) return s;
        return ROOTS[0];
    }

    public static String getPhysiqueDisplay(String id) { return getPhysiqueStats(id).name(); }
    public static String getRootDisplay(String id) { return getRootStats(id).name(); }

    public static double getOriginSpellMultiplier(Player player) {
        if (player == null) return 1.0;
        var p = getPhysiqueStats(getPhysique(player));
        var r = getRootStats(getSpiritRoot(player));
        long qiLayer = XiaoxiangCultivationBridge.getQiLayer(player);
        double sedimentMult = 1.0 + (qiLayer / 10.0) * p.spellPer10Layers();
        return (1.0 + p.spellBonus()) * (1.0 + r.spellDmgBonus()) * sedimentMult;
    }

    public static int getPhysiqueIndex(Player player) {
        String id = getPhysique(player);
        for (int i = 0; i < PHYSIQUES.length; i++) {
            if (PHYSIQUES[i].id().equals(id)) return i;
        }
        return -1;
    }

    public static int getRootIndex(Player player) {
        String id = getSpiritRoot(player);
        for (int i = 0; i < ROOTS.length; i++) {
            if (ROOTS[i].id().equals(id)) return i;
        }
        return -1;
    }
}
