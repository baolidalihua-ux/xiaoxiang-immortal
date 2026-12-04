package com.xiaoxiang.immortal.compat;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;
import java.util.Set;

/**
 * Exact-signature reflection bridge to com.xiaoxiang.cultivation 0.3.377+.
 */
public class XiaoxiangCultivationBridge {
    private static final Set<String> IMMORTAL_DAO_REALMS = Set.of(
            "LOOSE_IMMORTAL", "TRUE_IMMORTAL", "EARTH_IMMORTAL", "CELESTIAL_IMMORTAL",
            "PERFECTED_IMMORTAL", "MYSTIC_IMMORTAL", "GOLDEN_IMMORTAL",
            "TAIYI_GOLDEN_IMMORTAL", "DALUO_GOLDEN_IMMORTAL", "QUASI_SAINT", "HUNYUAN_GOLDEN_IMMORTAL"
    );

    private static final Set<String> SAINT_ERA_REALMS = Set.of(
            "SAINT", "HUNYUAN_DALUO_GOLDEN_IMMORTAL", "DAO_ANCESTOR",
            "HUNYUAN_WUJI_DALUO_GOLDEN_IMMORTAL", "GREAT_DAO_SAINT"
    );

    private static boolean initialized = false;
    private static boolean available = false;

    private static Class<?> realmClass;
    private static Class<?> subStageClass;
    private static Class<?> techniqueClass;

    private static Method capGetMethod;
    private static Method getRealmMethod;
    private static Method getCurrentQiMethod;
    private static Method getMaxQiMethod;
    private static Method restoreQiLongMethod;
    private static Method setCurrentQiLongMethod;
    private static Method getProgressMethod;
    private static Method getMaxCultivationMethod;
    private static Method grantCultivationFoodMethod;
    private static Method setProgressLongMethod;
    private static Method getLifespanBonusMethod;
    private static Method setLifespanBonusIntMethod;
    private static Method grantFreeAttrsIntMethod;
    private static Method addAllZhenyuanIntMethod;
    private static Method getEffectiveSpellPowerMethod;
    private static Method getQiLayerMethod;
    private static Method setQiLayerMethod;
    private static Method isAutoSedimentationMethod;
    private static Method getMoralityMethod;
    private static Method addMoralityMethod;
    private static Method realmDisplayNameMethod;

    private static Constructor<?> syncPacketCtor;
    private static SimpleChannel modNetworkChannel;

    private static synchronized void init() {
        if (initialized) return;
        initialized = true;
        try {
            Class<?> capClass = Class.forName("com.xiaoxiang.cultivation.cultivation.CultivationCapability");
            Class<?> dataClass = Class.forName("com.xiaoxiang.cultivation.cultivation.CultivationData");
            realmClass = Class.forName("com.xiaoxiang.cultivation.cultivation.realm.Realm");
            subStageClass = Class.forName("com.xiaoxiang.cultivation.cultivation.realm.SubStage");
            techniqueClass = Class.forName("com.xiaoxiang.cultivation.cultivation.technique.Technique");

            capGetMethod = capClass.getMethod("get", Player.class);
            getRealmMethod = dataClass.getMethod("getRealm");
            getCurrentQiMethod = dataClass.getMethod("getCurrentQi");
            getMaxQiMethod = dataClass.getMethod("getMaxQi");
            restoreQiLongMethod = findMethod(dataClass, "restoreQi", long.class);
            setCurrentQiLongMethod = findMethod(dataClass, "setCurrentQi", long.class);
            getProgressMethod = dataClass.getMethod("getCultivationProgress");
            getMaxCultivationMethod = dataClass.getMethod("getMaxCultivation");
            grantCultivationFoodMethod = findMethod(dataClass, "grantCultivationFood", long.class);
            setProgressLongMethod = findMethod(dataClass, "setCultivationProgress", long.class);
            getLifespanBonusMethod = findMethod(dataClass, "getEssenceLifespanBonus");
            setLifespanBonusIntMethod = findMethod(dataClass, "setEssenceLifespanBonus", int.class);
            grantFreeAttrsIntMethod = findMethod(dataClass, "grantPermanentFreeAttributes", int.class);
            addAllZhenyuanIntMethod = findMethod(dataClass, "addAllZhenyuanAttributes", int.class);
            getEffectiveSpellPowerMethod = findMethod(dataClass, "getEffectiveAttrSpellPower");
            getQiLayerMethod = findMethod(dataClass, "getQiLayer");
            setQiLayerMethod = findMethod(dataClass, "setQiLayer", long.class);
            isAutoSedimentationMethod = findMethod(dataClass, "isAutoSedimentation");
            getMoralityMethod = findMethod(dataClass, "getMorality");
            addMoralityMethod = findMethod(dataClass, "addMorality", int.class);
            realmDisplayNameMethod = findMethod(realmClass, "getDisplayName");
            if (realmDisplayNameMethod == null) realmDisplayNameMethod = findMethod(realmClass, "displayName");

            try {
                Class<?> syncCls = Class.forName("com.xiaoxiang.cultivation.network.SyncCultivationDataPacket");
                syncPacketCtor = syncCls.getConstructor(dataClass);
                Class<?> netCls = Class.forName("com.xiaoxiang.cultivation.network.ModNetwork");
                for (Field f : netCls.getDeclaredFields()) {
                    if (SimpleChannel.class.isAssignableFrom(f.getType())) {
                        f.setAccessible(true);
                        modNetworkChannel = (SimpleChannel) f.get(null);
                        break;
                    }
                }
            } catch (Throwable ignored) {}

            available = true;
        } catch (Throwable ignored) {
            available = false;
        }
    }

    private static Method findMethod(Class<?> cls, String name, Class<?>... params) {
        try { return cls.getMethod(name, params); } catch (Throwable ignored) { return null; }
    }

    public static boolean isAvailable() { init(); return available; }
    public static Class<?> getRealmClass() { init(); return realmClass; }
    public static Class<?> getSubStageClass() { init(); return subStageClass; }
    public static Class<?> getTechniqueClass() { init(); return techniqueClass; }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Object resolveEnum(Class<?> enumCls, String name) {
        if (enumCls == null || !enumCls.isEnum()) return null;
        try { return Enum.valueOf((Class<Enum>) enumCls, name); } catch (Throwable ignored) { return null; }
    }

    public static Object resolveRealmEnum(String name) { init(); return resolveEnum(realmClass, name); }
    public static Object resolveSubStageEnum(String name) { init(); return resolveEnum(subStageClass, name); }

    public static Object getCultivationData(Player player) {
        init();
        if (!available || player == null || capGetMethod == null) return null;
        try {
            Object raw = capGetMethod.invoke(null, player);
            if (raw instanceof LazyOptional<?> lazy) return lazy.orElse(null);
            if (raw instanceof Optional<?> opt) return opt.orElse(null);
            return raw;
        } catch (Throwable ignored) { return null; }
    }

    private static Optional<Object> getData(Player player) {
        return Optional.ofNullable(getCultivationData(player));
    }

    private static void syncToClient(Player player, Object ignoredData) {
        syncToClient(player);
    }

    public static void syncToClient(Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        Object data = getCultivationData(serverPlayer);
        if (data == null || syncPacketCtor == null || modNetworkChannel == null) return;
        try {
            Object packet = syncPacketCtor.newInstance(data);
            modNetworkChannel.send(PacketDistributor.PLAYER.with(() -> serverPlayer), packet);
        } catch (Throwable ignored) {}
    }

    public static String getRealmEnumName(Player player) {
        Object data = getCultivationData(player);
        if (data == null || getRealmMethod == null) return "MORTAL";
        try {
            Object realm = getRealmMethod.invoke(data);
            if (realm instanceof Enum<?> e) return e.name();
            return realm != null ? realm.toString() : "MORTAL";
        } catch (Throwable ignored) { return "MORTAL"; }
    }

    public static int getRealmOrdinal(Player player) {
        Object data = getCultivationData(player);
        if (data == null || getRealmMethod == null) return 0;
        try {
            Object realm = getRealmMethod.invoke(data);
            if (realm instanceof Enum<?> e) return e.ordinal();
        } catch (Throwable ignored) {}
        return 0;
    }

    public static String getRealmDisplayName(Player player) {
        Object data = getCultivationData(player);
        if (data == null || getRealmMethod == null) return "未知";
        try {
            Object realm = getRealmMethod.invoke(data);
            if (realm == null) return "凡人";
            if (realmDisplayNameMethod != null) {
                Object dn = realmDisplayNameMethod.invoke(realm);
                if (dn != null) return dn.toString();
            }
            return realm.toString();
        } catch (Throwable ignored) { return "未知"; }
    }

    public static int getEffectiveSpellPower(Player player) {
        Object data = getCultivationData(player);
        if (data == null || getEffectiveSpellPowerMethod == null) return 0;
        try { return ((Number) getEffectiveSpellPowerMethod.invoke(data)).intValue(); } catch (Throwable ignored) { return 0; }
    }

    /**
     * Computes dynamic weapon/art power multiplier driven directly by Realm + SpellPower!
     */
    public static double getSpellPowerMultiplier(Player player) {
        if (!isAvailable() || player == null) return 1.0;
        int ord = Math.max(0, getRealmOrdinal(player));
        int sp = Math.max(0, getEffectiveSpellPower(player));
        return (1.0 + ord * 0.22) * (1.0 + sp * 0.015) * com.xiaoxiang.immortal.origin.RealmOriginData.getOriginSpellMultiplier(player);
    }

    public static boolean isSaintEra(Player player) { return SAINT_ERA_REALMS.contains(getRealmEnumName(player)); }
    public static boolean isImmortalDaoOrAbove(Player player) {
        String n = getRealmEnumName(player);
        return IMMORTAL_DAO_REALMS.contains(n) || SAINT_ERA_REALMS.contains(n);
    }
    public static String getDaoTierLabel(Player player) {
        if (isSaintEra(player)) return "圣世";
        if (isImmortalDaoOrAbove(player)) return "仙道";
        return "凡尘";
    }

    public static long getCurrentQi(Player player) {
        Object data = getCultivationData(player);
        if (data == null || getCurrentQiMethod == null) return 0L;
        try { return ((Number) getCurrentQiMethod.invoke(data)).longValue(); } catch (Throwable ignored) { return 0L; }
    }

    public static long getMaxQi(Player player) {
        Object data = getCultivationData(player);
        if (data == null || getMaxQiMethod == null) return 0L;
        try { return ((Number) getMaxQiMethod.invoke(data)).longValue(); } catch (Throwable ignored) { return 0L; }
    }

    public static long getCultivationProgress(Player player) {
        Object data = getCultivationData(player);
        if (data == null || getProgressMethod == null) return 0L;
        try { return ((Number) getProgressMethod.invoke(data)).longValue(); } catch (Throwable ignored) { return 0L; }
    }

    public static long getMaxCultivation(Player player) {
        Object data = getCultivationData(player);
        if (data == null || getMaxCultivationMethod == null) return 0L;
        try { return ((Number) getMaxCultivationMethod.invoke(data)).longValue(); } catch (Throwable ignored) { return 0L; }
    }

    /**
     * Grants truly Immortal/Saint-worthy Pill effects:
     * Full MaxQi refill (with huge floor), massive % realm cultivation jump,
     * lifespan extension, permanent all-5-stat Zhenyuan boost, and free Zhenyuan points!
     */
    public static long[] grantPillEffects(Player player, long minQiGain, double progressPercent, long minProgress,
                                          int lifespanYears, int allStatsBonus, int freeAttrs) {
        Object data = getCultivationData(player);
        if (data == null) return new long[]{0, 0};
        long actualQi = minQiGain;
        long actualProgress = minProgress;
        try {
            long maxQi = getMaxQi(player);
            actualQi = Math.max(minQiGain, maxQi);
            long maxCult = getMaxCultivation(player);
            if (maxCult > 0 && progressPercent > 0) {
                actualProgress = Math.max(minProgress, Math.round(maxCult * progressPercent));
            }

            if (actualQi > 0) {
                if (restoreQiLongMethod != null) {
                    restoreQiLongMethod.invoke(data, actualQi);
                } else if (setCurrentQiLongMethod != null) {
                    setCurrentQiLongMethod.invoke(data, Math.max(maxQi, getCurrentQi(player) + actualQi));
                }
            }
            if (actualProgress > 0) {
                if (grantCultivationFoodMethod != null) {
                    grantCultivationFoodMethod.invoke(data, actualProgress);
                } else if (setProgressLongMethod != null) {
                    setProgressLongMethod.invoke(data, getCultivationProgress(player) + actualProgress);
                }
            }
            if (lifespanYears > 0 && getLifespanBonusMethod != null && setLifespanBonusIntMethod != null) {
                int curL = ((Number) getLifespanBonusMethod.invoke(data)).intValue();
                setLifespanBonusIntMethod.invoke(data, curL + lifespanYears);
            }
            if (allStatsBonus > 0 && addAllZhenyuanIntMethod != null) {
                addAllZhenyuanIntMethod.invoke(data, allStatsBonus);
            }
            if (freeAttrs > 0 && grantFreeAttrsIntMethod != null) {
                grantFreeAttrsIntMethod.invoke(data, freeAttrs);
            }
            syncToClient(player);
        } catch (Throwable ignored) {}
        return new long[]{actualQi, actualProgress};
    }

    public static void grantPillBonuses(Player player, long qiGain, long progressGain,
                                        int lifespanYears, int allStatsBonus, int freeAttrs) {
        Object data = getCultivationData(player);
        if (data == null) return;
        try {
            if (qiGain > 0 && restoreQiLongMethod != null) {
                restoreQiLongMethod.invoke(data, qiGain);
            }
            if (progressGain > 0) {
                if (grantCultivationFoodMethod != null) {
                    grantCultivationFoodMethod.invoke(data, progressGain);
                } else if (setProgressLongMethod != null) {
                    setProgressLongMethod.invoke(data, getCultivationProgress(player) + progressGain);
                }
            }
            if (lifespanYears > 0 && getLifespanBonusMethod != null && setLifespanBonusIntMethod != null) {
                int curL = ((Number) getLifespanBonusMethod.invoke(data)).intValue();
                setLifespanBonusIntMethod.invoke(data, curL + lifespanYears);
            }
            if (allStatsBonus > 0 && addAllZhenyuanIntMethod != null) {
                addAllZhenyuanIntMethod.invoke(data, allStatsBonus);
            }
            if (freeAttrs > 0 && grantFreeAttrsIntMethod != null) {
                grantFreeAttrsIntMethod.invoke(data, freeAttrs);
            }
            syncToClient(player);
        } catch (Throwable ignored) {}
    }

    public static void addQiAndProgress(Player player, double qiBonus, double progressBonus) {
        Object data = getCultivationData(player);
        if (data == null) return;
        try {
            long q = Math.round(qiBonus);
            long p = Math.round(progressBonus);
            if (q > 0 && restoreQiLongMethod != null) restoreQiLongMethod.invoke(data, q);
            if (p > 0 && grantCultivationFoodMethod != null) grantCultivationFoodMethod.invoke(data, p);
            syncToClient(player);
        } catch (Throwable ignored) {}
    }

    public static boolean hasReachedRealm(Player player, String minRealmEnumName) {
        init();
        if (!available || player == null || minRealmEnumName == null || minRealmEnumName.isEmpty()) return true;
        try {
            Object req = resolveRealmEnum(minRealmEnumName);
            if (!(req instanceof Enum<?> reqEnum)) return true;
            Optional<Object> dataOpt = getData(player);
            if (dataOpt.isEmpty()) return false;
            Object cur = getRealmMethod.invoke(dataOpt.get());
            if (!(cur instanceof Enum<?> curEnum)) return false;
            return curEnum.ordinal() >= reqEnum.ordinal();
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static String getPlayerRealmDisplayName(Player player) {
        init();
        if (!available || player == null) return "未知境界";
        try {
            Optional<Object> dataOpt = getData(player);
            if (dataOpt.isEmpty()) return "凡人";
            Object cur = getRealmMethod.invoke(dataOpt.get());
            if (cur == null) return "凡人";
            if (realmDisplayNameMethod != null) {
                Object dn = realmDisplayNameMethod.invoke(cur);
                if (dn instanceof Component comp) return comp.getString();
                if (dn != null && !dn.toString().isBlank()) return dn.toString();
            }
            return cur.toString();
        } catch (Throwable ignored) {
            return "未知境界";
        }
    }

    public static long getQiLayer(Player player) {
        init();
        if (!available || player == null || getQiLayerMethod == null) return 0L;
        try {
            Optional<Object> d = getData(player);
            if (d.isEmpty()) return 0L;
            Object v = getQiLayerMethod.invoke(d.get());
            return (v instanceof Number n) ? Math.max(0L, n.longValue()) : 0L;
        } catch (Throwable ignored) { return 0L; }
    }

    public static boolean isAutoSedimentation(Player player) {
        init();
        if (!available || player == null || isAutoSedimentationMethod == null) return false;
        try {
            Optional<Object> d = getData(player);
            if (d.isEmpty()) return false;
            Object v = isAutoSedimentationMethod.invoke(d.get());
            return v instanceof Boolean b && b;
        } catch (Throwable ignored) { return false; }
    }

    public static long addSedimentationBonus(Player player, long extraLayers, int bonusAllZhenyuan, int bonusFreeZhenyuan) {
        init();
        if (!available || player == null) return 0L;
        try {
            Optional<Object> d = getData(player);
            if (d.isEmpty()) return 0L;
            Object data = d.get();
            long cur = getQiLayer(player);
            long next = cur + Math.max(0L, extraLayers);
            if (extraLayers > 0L && setQiLayerMethod != null) {
                setQiLayerMethod.invoke(data, next);
            }
            if (bonusAllZhenyuan > 0 && addAllZhenyuanIntMethod != null) {
                addAllZhenyuanIntMethod.invoke(data, bonusAllZhenyuan);
            }
            if (bonusFreeZhenyuan > 0 && grantFreeAttrsIntMethod != null) {
                grantFreeAttrsIntMethod.invoke(data, bonusFreeZhenyuan);
            }
            syncToClient(player, data);
            return next;
        } catch (Throwable ignored) { return getQiLayer(player); }
    }

    public static int getMorality(Player player) {
        init();
        if (!available || player == null || getMoralityMethod == null) return 0;
        try {
            Optional<Object> d = getData(player);
            if (d.isEmpty()) return 0;
            Object v = getMoralityMethod.invoke(d.get());
            return (v instanceof Number n) ? n.intValue() : 0;
        } catch (Throwable ignored) { return 0; }
    }

    public static void addMorality(Player player, int delta) {
        init();
        if (!available || player == null || addMoralityMethod == null || delta == 0) return;
        try {
            Optional<Object> d = getData(player);
            if (d.isEmpty()) return;
            addMoralityMethod.invoke(d.get(), delta);
            syncToClient(player, d.get());
        } catch (Throwable ignored) {}
    }

    public static void setCultivationProgressExact(Player player, long val) {
        init();
        if (!available || player == null || setProgressLongMethod == null) return;
        try {
            Optional<Object> d = getData(player);
            if (d.isEmpty()) return;
            setProgressLongMethod.invoke(d.get(), val);
            syncToClient(player, d.get());
        } catch (Throwable ignored) {}
    }

    public static void setQiLayerExact(Player player, long val) {
        init();
        if (!available || player == null || setQiLayerMethod == null) return;
        try {
            Optional<Object> d = getData(player);
            if (d.isEmpty()) return;
            setQiLayerMethod.invoke(d.get(), Math.max(0L, val));
            syncToClient(player, d.get());
        } catch (Throwable ignored) {}
    }

    /**
     * Seals/clears all native Xiaoxiang Cultivation spells & spell wheel slots
     * so a player in Supreme Realm「一」possesses ONLY the sole spell「归一」.
     */
    public static void clearAllNativeSpells(Player player) {
        init();
        if (!available || player == null) return;
        try {
            Optional<Object> d = getData(player);
            if (d.isEmpty()) return;
            Object data = d.get();
            boolean changed = false;

            // Check learned spells first so periodic enforcement does not spam sync packets
            try {
                Method getLearned = data.getClass().getMethod("getLearnedSpells");
                Object learnedObj = getLearned.invoke(data);
                if (learnedObj instanceof java.util.Collection<?> col && !col.isEmpty()) {
                    Class<?> spellClass = Class.forName("com.xiaoxiang.cultivation.cultivation.spell.Spell");
                    Object[] allSpells = (Object[]) spellClass.getMethod("values").invoke(null);
                    Method removeLearned = data.getClass().getMethod("removeLearnedSpell", spellClass);
                    for (Object spObj : allSpells) {
                        removeLearned.invoke(data, spObj);
                    }
                    changed = true;
                }
            } catch (Throwable ignored) {}

            // Clear custom spells if any
            try {
                Method getCustom = data.getClass().getMethod("getCustomSpells");
                Object customObj = getCustom.invoke(data);
                if (customObj instanceof java.util.Collection<?> col && !col.isEmpty()) {
                    Method forgetCustom = data.getClass().getMethod("forgetCustomSpell", String.class);
                    for (Object def : new java.util.ArrayList<>(col)) {
                        try {
                            Object id = null;
                            try { id = def.getClass().getMethod("id").invoke(def); }
                            catch (NoSuchMethodException e) { id = def.getClass().getMethod("getId").invoke(def); }
                            if (id != null) {
                                forgetCustom.invoke(data, id.toString());
                                changed = true;
                            }
                        } catch (Throwable ignored) {}
                    }
                }
            } catch (Throwable ignored) {}

            // Clear spell wheel pages
            if (changed) {
                try {
                    Method clearWheel = data.getClass().getDeclaredMethod("clearSpellWheelPages");
                    clearWheel.setAccessible(true);
                    clearWheel.invoke(data);
                } catch (Throwable ignored) {}
                syncToClient(player, data);
            }
        } catch (Throwable ignored) {}
    }

    /**
     * Directly learns a native Xiaoxiang Cultivation Spell by enum/id name and places it onto
     * the player's native Spell Wheel (optionally forcing Slot 0 for Supreme Realm「一」).
     */
    public static boolean learnAndEquipNativeSpell(Player player, String spellIdOrName, boolean forceSlotZero) {
        init();
        if (!available || player == null || spellIdOrName == null || spellIdOrName.isBlank()) return false;
        try {
            Optional<Object> d = getData(player);
            if (d.isEmpty()) return false;
            Object data = d.get();
            Class<?> spellClass = Class.forName("com.xiaoxiang.cultivation.cultivation.spell.Spell");
            Object[] allSpells = (Object[]) spellClass.getMethod("values").invoke(null);
            Object matched = null;
            for (Object spObj : allSpells) {
                if (spObj.toString().equalsIgnoreCase(spellIdOrName)) {
                    matched = spObj;
                    break;
                }
                try {
                    Object idVal = spObj.getClass().getMethod("getId").invoke(spObj);
                    if (idVal != null && idVal.toString().equalsIgnoreCase(spellIdOrName)) {
                        matched = spObj;
                        break;
                    }
                } catch (Throwable ignored) {}
            }
            if (matched == null) return false;

            try {
                data.getClass().getMethod("learnSpell", spellClass).invoke(data, matched);
            } catch (Throwable ignored) {}
            try {
                data.getClass().getMethod("setSpellEnabled", spellClass, boolean.class).invoke(data, matched, true);
            } catch (Throwable ignored) {}

            if (forceSlotZero) {
                boolean placed = false;
                try {
                    data.getClass().getMethod("setEquippedSpellAt", int.class, spellClass).invoke(data, 0, matched);
                    placed = true;
                } catch (Throwable ignored) {}
                if (!placed) {
                    try {
                        data.getClass().getMethod("autoPlaceOnSpellWheel", spellClass).invoke(data, matched);
                    } catch (Throwable ignored) {}
                }
            } else {
                try {
                    data.getClass().getMethod("autoPlaceOnSpellWheel", spellClass).invoke(data, matched);
                } catch (Throwable ignored) {}
            }
            syncToClient(player);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
