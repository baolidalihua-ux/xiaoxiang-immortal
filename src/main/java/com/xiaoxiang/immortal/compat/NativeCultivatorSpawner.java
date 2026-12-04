package com.xiaoxiang.immortal.compat;

import com.xiaoxiang.immortal.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Method;

/**
 * v9.4.0 Spawns genuine Xiaoxiang Cultivation NPCs (WanderingCultivatorEntity) & Spirit/Divine Beasts:
 * - Full Immortal/Saint Realm cultivation snapshot, native technique, combat Qi & HP
 * - Populates real internal inventory & merchant offers (acceptInventoryGift + retainQingqiuStock + regenerateOffers)
 *   so NPCs can be traded with normally AND drop a fully lootable CorpseEntity on death!
 * - Spawns native main-mod spirit beasts & divine beasts scaled to Immortal / Saint realm.
 */
public class NativeCultivatorSpawner {
    private static final String[] IMMORTAL_REALMS = {
            "TRUE_IMMORTAL", "EARTH_IMMORTAL", "CELESTIAL_IMMORTAL",
            "PERFECTED_IMMORTAL", "MYSTIC_IMMORTAL", "GOLDEN_IMMORTAL",
            "TAIYI_GOLDEN_IMMORTAL", "DALUO_GOLDEN_IMMORTAL", "QUASI_SAINT"
    };

    private static final String[] SAINT_REALMS = {
            "SAINT", "HUNYUAN_DALUO_GOLDEN_IMMORTAL", "DAO_ANCESTOR",
            "HUNYUAN_WUJI_DALUO_GOLDEN_IMMORTAL", "GREAT_DAO_SAINT"
    };

    private static final String[] IMMORTAL_BEASTS = {
            "taibei_linghe", "qingxiao_yulin", "jinyu_xuanhuang",
            "qingqiu_fox", "shuangya_xuelang", "jiaoren", "xuan_gui"
    };

    private static final String[] SAINT_BEASTS = {
            "qinglong", "xuanyuan_longgui", "xuanting_suanni",
            "jinyu_xuanhuang", "qingxiao_yulin", "xianjin_bingyong", "xianjin_bingyong_winged"
    };

    public static LivingEntity spawnCultivator(ServerLevel level, BlockPos pos, boolean saintTier, boolean isBoss, String customTitle, String extraTag) {
        return spawnCultivator(level, pos, saintTier, isBoss, customTitle, extraTag, true);
    }

    public static LivingEntity spawnWildCultivator(ServerLevel level, BlockPos pos, boolean saintTier) {
        String title = saintTier ? "§d圣世游历大能" : "§b仙界云游散仙";
        return spawnCultivator(level, pos, saintTier, false, title, null, false);
    }

    public static LivingEntity spawnCultivator(
            ServerLevel level, BlockPos pos, boolean saintTier, boolean isBoss,
            String customTitle, String extraTag, boolean persistent
    ) {
        EntityType<?> nativeType = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("xiaoxiang_cultivation", "wandering_cultivator"));
        Entity entity = (nativeType != null) ? nativeType.create(level) : EntityType.WITHER_SKELETON.create(level);
        if (!(entity instanceof LivingEntity living)) return null;

        living.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.random.nextFloat() * 360F, 0F);
        if (extraTag != null && !extraTag.isEmpty()) living.addTag(extraTag);

        RandomSource rand = level.random;
        if (living instanceof Mob mob) {
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), persistent ? MobSpawnType.STRUCTURE : MobSpawnType.NATURAL, null, null);
            if (persistent) mob.setPersistenceRequired();
        }

        String chosenRealm = saintTier
                ? (isBoss ? "GREAT_DAO_SAINT" : SAINT_REALMS[rand.nextInt(SAINT_REALMS.length)])
                : (isBoss ? "DALUO_GOLDEN_IMMORTAL" : IMMORTAL_REALMS[rand.nextInt(IMMORTAL_REALMS.length)]);

        applyFullNativeProfile(living, chosenRealm, saintTier, isBoss, rand);

        if (customTitle != null && !customTitle.isEmpty()) {
            living.setCustomName(Component.literal(customTitle));
            living.setCustomNameVisible(persistent || isBoss);
        }

        // Equip realm-tier weapon & partial/full realm armor (transferred to CorpseEntity on death!)
        living.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(saintTier ? ModItems.HONGMENG_SAINT_SWORD.get() : ModItems.TAIXU_IMMORTAL_SWORD.get()));
        if (isBoss || rand.nextFloat() < 0.45f) {
            living.setItemSlot(EquipmentSlot.CHEST, new ItemStack(saintTier ? ModItems.SAINT_ROBE.get() : ModItems.IMMORTAL_ROBE.get()));
        }
        if (isBoss || rand.nextFloat() < 0.35f) {
            living.setItemSlot(EquipmentSlot.HEAD, new ItemStack(saintTier ? ModItems.SAINT_CROWN.get() : ModItems.IMMORTAL_CROWN.get()));
        }

        ItemStack highStone = PrimordialLootCatalog.resolveItem(
                saintTier ? PrimordialLootCatalog.PRIMORDIAL_STONE : PrimordialLootCatalog.CELESTIAL_STONE, 2);
        if (!highStone.isEmpty()) {
            living.setItemSlot(EquipmentSlot.OFFHAND, highStone);
        }

        level.addFreshEntity(living);
        return living;
    }

    public static LivingEntity spawnNativeSpiritBeast(ServerLevel level, BlockPos pos, boolean saintTier) {
        RandomSource rand = level.random;
        String[] pool = saintTier ? SAINT_BEASTS : IMMORTAL_BEASTS;
        String chosenId = pool[rand.nextInt(pool.length)];
        EntityType<?> beastType = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("xiaoxiang_cultivation", chosenId));
        if (beastType == null) return null;

        Entity entity = beastType.create(level);
        if (!(entity instanceof LivingEntity living)) return null;

        living.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, rand.nextFloat() * 360F, 0F);
        if (living instanceof Mob mob) {
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.NATURAL, null, null);
        }

        // Apply Immortal/Saint realm to beast if it exposes a Realm setter, plus scale HP & Attack
        Class<?> realmCls = XiaoxiangCultivationBridge.getRealmClass();
        String chosenRealm = saintTier ? SAINT_REALMS[rand.nextInt(SAINT_REALMS.length)] : IMMORTAL_REALMS[rand.nextInt(IMMORTAL_REALMS.length)];
        Object realmEnum = XiaoxiangCultivationBridge.resolveRealmEnum(chosenRealm);
        if (realmCls != null && realmEnum != null) {
            for (String mName : new String[]{"setRealm", "setBeastRealm", "setCultivationRealm", "setRealmForGameTest"}) {
                try {
                    Method m = living.getClass().getMethod(mName, realmCls);
                    m.invoke(living, realmEnum);
                    break;
                } catch (Throwable ignored) {}
            }
        }

        var hpAttr = living.getAttribute(Attributes.MAX_HEALTH);
        double minHp = saintTier ? 2400.0 : 800.0;
        if (hpAttr != null && hpAttr.getBaseValue() < minHp) {
            hpAttr.setBaseValue(minHp);
        }
        living.setHealth(living.getMaxHealth());

        var atkAttr = living.getAttribute(Attributes.ATTACK_DAMAGE);
        double minAtk = saintTier ? 44.0 : 22.0;
        if (atkAttr != null && atkAttr.getBaseValue() < minAtk) {
            atkAttr.setBaseValue(minAtk);
        }

        level.addFreshEntity(living);
        return living;
    }

    private static void applyFullNativeProfile(LivingEntity entity, String realmEnumName, boolean saintTier, boolean isBoss, RandomSource rand) {
        Class<?> realmCls = XiaoxiangCultivationBridge.getRealmClass();
        Class<?> stageCls = XiaoxiangCultivationBridge.getSubStageClass();
        Class<?> techCls = XiaoxiangCultivationBridge.getTechniqueClass();
        Object realmEnum = XiaoxiangCultivationBridge.resolveRealmEnum(realmEnumName);
        Object peakStage = XiaoxiangCultivationBridge.resolveSubStageEnum("PEAK");
        if (peakStage == null) peakStage = XiaoxiangCultivationBridge.resolveSubStageEnum("LATE");

        Class<?> cls = entity.getClass();
        boolean snapshotApplied = false;

        if (realmCls != null && stageCls != null && realmEnum != null && peakStage != null) {
            try {
                Method snap = cls.getMethod("applySectCultivationSnapshot", realmCls, stageCls, int.class);
                snap.invoke(entity, realmEnum, peakStage, 0);
                snapshotApplied = true;
            } catch (Throwable ignored) {}
        }

        if (!snapshotApplied && realmCls != null && realmEnum != null) {
            try {
                Method setRealm = cls.getMethod("setRealmForGameTest", realmCls);
                setRealm.invoke(entity, realmEnum);
            } catch (Throwable ignored) {}
        }

        if (techCls != null) {
            try {
                Object[] techs = techCls.getEnumConstants();
                if (techs != null && techs.length > 0) {
                    Object highTech = techs[Math.max(0, techs.length - 1 - rand.nextInt(Math.min(5, techs.length)))];
                    Method applyTech = cls.getMethod("applySectMainTechnique", techCls);
                    applyTech.invoke(entity, highTech);
                }
            } catch (Throwable ignored) {}
        }

        try {
            long targetQi = saintTier ? (isBoss ? 800000L : 350000L) : (isBoss ? 180000L : 65000L);
            Method setCombatQi = cls.getMethod("setCombatQiForGameTest", long.class, long.class);
            setCombatQi.invoke(entity, targetQi, targetQi);
        } catch (Throwable ignored) {
            try {
                cls.getMethod("syncCombatQiNow").invoke(entity);
            } catch (Throwable ignored2) {}
        }

        try {
            cls.getMethod("refreshSedimentationAttributes").invoke(entity);
        } catch (Throwable ignored) {}

        var hpAttr = entity.getAttribute(Attributes.MAX_HEALTH);
        double minHp = saintTier ? (isBoss ? 8000.0 : 2800.0) : (isBoss ? 3200.0 : 950.0);
        if (hpAttr != null && hpAttr.getBaseValue() < minHp) {
            hpAttr.setBaseValue(minHp);
        }
        entity.setHealth(entity.getMaxHealth());

        var atkAttr = entity.getAttribute(Attributes.ATTACK_DAMAGE);
        double minAtk = saintTier ? (isBoss ? 95.0 : 48.0) : (isBoss ? 45.0 : 24.0);
        if (atkAttr != null && atkAttr.getBaseValue() < minAtk) {
            atkAttr.setBaseValue(minAtk);
        }

        if (isBoss) {
            entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 600, saintTier ? 1 : 0, false, false));
        }

        // Populate REAL internal inventory (for CorpseEntity looting) AND merchant trade stock (for trading!)
        stockNpcInventoryAndTrades(entity, cls, saintTier, rand);
    }

    private static void addStockItem(LivingEntity entity, Method retain, Method acceptGift, ItemStack stack) {
        if (stack == null || stack.isEmpty()) return;
        if (retain != null) {
            try { retain.invoke(entity, stack.copy()); } catch (Throwable ignored) {}
        }
        if (acceptGift != null) {
            try { acceptGift.invoke(entity, stack.copy()); } catch (Throwable ignored) {}
        }
    }

    private static void stockNpcInventoryAndTrades(LivingEntity entity, Class<?> cls, boolean saintTier, RandomSource rand) {
        Method retain = null;
        Method acceptGift = null;
        try { retain = cls.getMethod("retainQingqiuStock", ItemStack.class); } catch (Throwable ignored) {}
        try { acceptGift = cls.getMethod("acceptInventoryGift", ItemStack.class); } catch (Throwable ignored) {}

        // 1. World-tier spirit stones & breakthrough materials
        ItemStack stone = PrimordialLootCatalog.resolveItem(
                saintTier ? PrimordialLootCatalog.PRIMORDIAL_STONE : PrimordialLootCatalog.CELESTIAL_STONE, 2 + rand.nextInt(4));
        addStockItem(entity, retain, acceptGift, stone);

        ItemStack mat = saintTier ? PrimordialLootCatalog.randomSaintMaterial(rand) : PrimordialLootCatalog.randomImmortalMaterial(rand);
        addStockItem(entity, retain, acceptGift, mat);

        // 2. Realm pills & spiritual herb seeds
        addStockItem(entity, retain, acceptGift, new ItemStack(saintTier ? ModItems.HONGMENG_SAINT_PILL.get() : ModItems.NINE_TURN_IMMORTAL_PILL.get(), 1 + rand.nextInt(2)));
        addStockItem(entity, retain, acceptGift, new ItemStack(saintTier ? ModItems.HONGMENG_HERB_SEEDS.get() : ModItems.IMMORTAL_LOTUS_SEEDS.get(), 1 + rand.nextInt(3)));

        // 3. Rare chance for realm Dharma Treasures, Armor pieces, or Scriptures/Spell Scrolls
        if (rand.nextFloat() < 0.35f) {
            Item[] tPool = saintTier
                    ? new Item[]{ModItems.TAICHU_CHAOS_MIRROR.get(), ModItems.HONGMENG_PAGODA.get(), ModItems.PANGU_CHAOS_HALBERD.get()}
                    : new Item[]{ModItems.JIUXIAO_IMMORTAL_BELL.get(), ModItems.QINGLIAN_JADE_GOURD.get(), ModItems.TIANHUANG_FLAME_FAN.get()};
            addStockItem(entity, retain, acceptGift, new ItemStack(tPool[rand.nextInt(tPool.length)], 1));
        }
        if (rand.nextFloat() < 0.40f) {
            Item[] aPool = saintTier
                    ? new Item[]{ModItems.SAINT_CROWN.get(), ModItems.SAINT_ROBE.get(), ModItems.SAINT_LEGGINGS.get(), ModItems.SAINT_BOOTS.get()}
                    : new Item[]{ModItems.IMMORTAL_CROWN.get(), ModItems.IMMORTAL_ROBE.get(), ModItems.IMMORTAL_LEGGINGS.get(), ModItems.IMMORTAL_BOOTS.get()};
            addStockItem(entity, retain, acceptGift, new ItemStack(aPool[rand.nextInt(aPool.length)], 1));
        }
        if (rand.nextFloat() < 0.30f) {
            Item[] sPool = saintTier
                    ? new Item[]{ModItems.TAICHU_STAR_SCRIPTURE.get(), ModItems.HONGMENG_THUNDER_SCRIPTURE.get(), ModItems.HUNYUAN_IMMORTAL_SCRIPTURE.get(), ModItems.VOID_TIME_SCRIPTURE.get(), ModItems.SPELL_CHAOS_METEOR.get(), ModItems.SPELL_SAINT_DOMAIN.get()}
                    : new Item[]{ModItems.JIUXIAO_SWORD_SCRIPTURE.get(), ModItems.QIONGHUA_FROST_SCRIPTURE.get(), ModItems.TIANHUANG_FLAME_SCRIPTURE.get(), ModItems.XUANHUANG_BODY_SCRIPTURE.get(), ModItems.SPELL_SWORD_RAIN.get(), ModItems.SPELL_VOID_BLINK.get(), ModItems.SPELL_JADE_HEAL.get()};
            addStockItem(entity, retain, acceptGift, new ItemStack(sPool[rand.nextInt(sPool.length)], 1));
        }

        // 4. Refresh native trade offers so all stocked items & realm tier show up in NPC trading!
        try {
            cls.getMethod("regenerateOffers").invoke(entity);
        } catch (Throwable ignored) {}
    }
}
