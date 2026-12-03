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
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Method;

/**
 * Spawns genuine WanderingCultivatorEntity NPCs using Xiaoxiang Cultivation's real lifecycle:
 * 1. mob.finalizeSpawn(...) -> initializes native name, spirit root, physique, trades
 * 2. applySectCultivationSnapshot(Realm, SubStage.PEAK, 0) -> sets REAL Immortal/Saint Realm HP, MaxQi, Zhenyuan & Spells!
 * 3. applySectMainTechnique(...) & syncCombatQiNow() -> equips native high-tier technique & fills Qi!
 * 4. Adds realm-matching high-tier spirit stones & pills to loadout/stock.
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

    public static LivingEntity spawnCultivator(ServerLevel level, BlockPos pos, boolean saintTier, boolean isBoss, String customTitle, String extraTag) {
        EntityType<?> nativeType = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("xiaoxiang_cultivation", "wandering_cultivator"));
        Entity entity = (nativeType != null) ? nativeType.create(level) : EntityType.WITHER_SKELETON.create(level);
        if (!(entity instanceof LivingEntity living)) return null;

        living.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.random.nextFloat() * 360F, 0F);
        if (extraTag != null && !extraTag.isEmpty()) living.addTag(extraTag);

        RandomSource rand = level.random;
        if (living instanceof Mob mob) {
            // Run native spawn initialization FIRST (generates spirit root, physique, trade stock)
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.STRUCTURE, null, null);
            mob.setPersistenceRequired();
        }

        String chosenRealm = saintTier
                ? (isBoss ? "GREAT_DAO_SAINT" : SAINT_REALMS[rand.nextInt(SAINT_REALMS.length)])
                : (isBoss ? "DALUO_GOLDEN_IMMORTAL" : IMMORTAL_REALMS[rand.nextInt(IMMORTAL_REALMS.length)]);

        applyFullNativeProfile(living, chosenRealm, saintTier, isBoss, rand);

        if (customTitle != null && !customTitle.isEmpty()) {
            living.setCustomName(Component.literal(customTitle));
            living.setCustomNameVisible(true);
        }

        // Equip realm-tier weapon & high-tier offhand trade stock
        living.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(saintTier ? ModItems.HONGMENG_SAINT_SWORD.get() : ModItems.TAIXU_IMMORTAL_SWORD.get()));
        ItemStack highStone = PrimordialLootCatalog.resolveItem(
                saintTier ? PrimordialLootCatalog.PRIMORDIAL_STONE : PrimordialLootCatalog.CELESTIAL_STONE, 2);
        if (!highStone.isEmpty()) {
            living.setItemSlot(EquipmentSlot.OFFHAND, highStone);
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

        // 1. Official native method: applySectCultivationSnapshot(Realm, SubStage, int)
        if (realmCls != null && stageCls != null && realmEnum != null && peakStage != null) {
            try {
                Method snap = cls.getMethod("applySectCultivationSnapshot", realmCls, stageCls, int.class);
                snap.invoke(entity, realmEnum, peakStage, 0);
                snapshotApplied = true;
            } catch (Throwable ignored) {}
        }

        // Fallback: setRealmForGameTest(Realm)
        if (!snapshotApplied && realmCls != null && realmEnum != null) {
            try {
                Method setRealm = cls.getMethod("setRealmForGameTest", realmCls);
                setRealm.invoke(entity, realmEnum);
            } catch (Throwable ignored) {}
        }

        // 2. Equip a real native high-tier Technique via applySectMainTechnique(Technique)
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

        // 3. Ensure Qi pool & combat Qi are scaled to Immortal / Saint realm (never 20!)
        try {
            long targetQi = saintTier ? (isBoss ? 800000L : 350000L) : (isBoss ? 180000L : 65000L);
            Method setCombatQi = cls.getMethod("setCombatQiForGameTest", long.class, long.class);
            setCombatQi.invoke(entity, targetQi, targetQi);
        } catch (Throwable ignored) {
            try {
                Method syncQi = cls.getMethod("syncCombatQiNow");
                syncQi.invoke(entity);
            } catch (Throwable ignored2) {}
        }

        // 4. Refresh sedimentation & guarantee realm-appropriate HP (never stuck at 20!)
        try {
            Method refresh = cls.getMethod("refreshSedimentationAttributes");
            refresh.invoke(entity);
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

        // 5. Stock realm-appropriate trade goods via retainQingqiuStock / syncCityTradeEquipment if present
        try {
            Method retain = cls.getMethod("retainQingqiuStock", ItemStack.class);
            ItemStack stone = PrimordialLootCatalog.resolveItem(saintTier ? PrimordialLootCatalog.PRIMORDIAL_STONE : PrimordialLootCatalog.CELESTIAL_STONE, 4);
            if (!stone.isEmpty()) retain.invoke(entity, stone);
            ItemStack mat = saintTier ? PrimordialLootCatalog.randomSaintMaterial(rand) : PrimordialLootCatalog.randomImmortalMaterial(rand);
            if (!mat.isEmpty()) retain.invoke(entity, mat);
            retain.invoke(entity, new ItemStack(saintTier ? ModItems.HONGMENG_SAINT_PILL.get() : ModItems.NINE_TURN_IMMORTAL_PILL.get(), 2));
        } catch (Throwable ignored) {}
    }
}
