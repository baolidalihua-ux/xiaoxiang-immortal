package com.xiaoxiang.immortal.compat;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.util.LazyOptional;

import java.lang.reflect.Method;
import java.util.Optional;
import java.util.Set;

/**
 * Reflection bridge to com.xiaoxiang.cultivation (0.3.377+ & Primordial Honghuang).
 * Supports Realm/Qi/Progress/Lifespan and native Realm enum resolution.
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
    private static Method capGetMethod;
    private static Method getRealmMethod;
    private static Method getCurrentQiMethod;
    private static Method setCurrentQiMethod;
    private static Method getMaxQiMethod;
    private static Method getProgressMethod;
    private static Method setProgressMethod;
    private static Method realmDisplayNameMethod;
    private static Method getLifespanBonusMethod;
    private static Method setLifespanBonusMethod;

    private static synchronized void init() {
        if (initialized) return;
        initialized = true;
        try {
            Class<?> capClass = Class.forName("com.xiaoxiang.cultivation.cultivation.CultivationCapability");
            Class<?> dataClass = Class.forName("com.xiaoxiang.cultivation.cultivation.CultivationData");
            realmClass = Class.forName("com.xiaoxiang.cultivation.cultivation.realm.Realm");

            capGetMethod = capClass.getMethod("get", Player.class);
            getRealmMethod = dataClass.getMethod("getRealm");
            getCurrentQiMethod = findMethod(dataClass, "getCurrentQi", "getQi");
            setCurrentQiMethod = findDoubleSetter(dataClass, "setCurrentQi", "setQi");
            getMaxQiMethod = findMethod(dataClass, "getMaxQi");
            getProgressMethod = findMethod(dataClass, "getCultivationProgress", "getProgress");
            setProgressMethod = findDoubleSetter(dataClass, "setCultivationProgress", "setProgress");
            realmDisplayNameMethod = findMethod(realmClass, "getDisplayName", "displayName");
            getLifespanBonusMethod = findMethod(dataClass, "getEssenceLifespanBonus");
            setLifespanBonusMethod = findDoubleSetter(dataClass, "setEssenceLifespanBonus");

            available = true;
        } catch (Throwable ignored) {
            available = false;
        }
    }

    private static Method findMethod(Class<?> cls, String... names) {
        for (String name : names) {
            try { return cls.getMethod(name); } catch (NoSuchMethodException ignored) {}
        }
        return null;
    }

    private static Method findDoubleSetter(Class<?> cls, String... names) {
        for (String name : names) {
            try { return cls.getMethod(name, double.class); } catch (NoSuchMethodException ignored) {}
        }
        return null;
    }

    public static boolean isAvailable() {
        init();
        return available;
    }

    public static Class<?> getRealmClass() {
        init();
        return realmClass;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Object resolveRealmEnum(String enumName) {
        init();
        if (realmClass == null || !realmClass.isEnum()) return null;
        try {
            return Enum.valueOf((Class<Enum>) realmClass, enumName);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static Object getCultivationData(Player player) {
        init();
        if (!available || player == null || capGetMethod == null) return null;
        try {
            Object raw = capGetMethod.invoke(null, player);
            if (raw instanceof LazyOptional<?> lazy) return lazy.orElse(null);
            if (raw instanceof Optional<?> opt) return opt.orElse(null);
            return raw;
        } catch (Throwable ignored) {
            return null;
        }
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

    public static boolean isSaintEra(Player player) {
        return SAINT_ERA_REALMS.contains(getRealmEnumName(player));
    }

    public static boolean isImmortalDaoOrAbove(Player player) {
        String name = getRealmEnumName(player);
        return IMMORTAL_DAO_REALMS.contains(name) || SAINT_ERA_REALMS.contains(name);
    }

    public static String getDaoTierLabel(Player player) {
        if (isSaintEra(player)) return "圣世";
        if (isImmortalDaoOrAbove(player)) return "仙道";
        return "凡尘";
    }

    public static double getCurrentQi(Player player) {
        Object data = getCultivationData(player);
        if (data == null || getCurrentQiMethod == null) return 0.0;
        try {
            Object v = getCurrentQiMethod.invoke(data);
            return v instanceof Number n ? n.doubleValue() : 0.0;
        } catch (Throwable ignored) { return 0.0; }
    }

    public static double getMaxQi(Player player) {
        Object data = getCultivationData(player);
        if (data == null || getMaxQiMethod == null) return 0.0;
        try {
            Object v = getMaxQiMethod.invoke(data);
            return v instanceof Number n ? n.doubleValue() : 0.0;
        } catch (Throwable ignored) { return 0.0; }
    }

    public static double getCultivationProgress(Player player) {
        Object data = getCultivationData(player);
        if (data == null || getProgressMethod == null) return 0.0;
        try {
            Object v = getProgressMethod.invoke(data);
            return v instanceof Number n ? n.doubleValue() : 0.0;
        } catch (Throwable ignored) { return 0.0; }
    }

    public static void addQiProgressAndLifespan(Player player, double qiBonus, double progressBonus, double lifespanYears) {
        Object data = getCultivationData(player);
        if (data == null) return;
        try {
            if (qiBonus > 0 && getCurrentQiMethod != null && setCurrentQiMethod != null) {
                double cur = ((Number) getCurrentQiMethod.invoke(data)).doubleValue();
                double max = getMaxQiMethod != null
                        ? ((Number) getMaxQiMethod.invoke(data)).doubleValue()
                        : Double.MAX_VALUE;
                double next = Math.min(max > 0 ? max : Double.MAX_VALUE, cur + qiBonus);
                setCurrentQiMethod.invoke(data, next);
            }
            if (progressBonus > 0 && getProgressMethod != null && setProgressMethod != null) {
                double curP = ((Number) getProgressMethod.invoke(data)).doubleValue();
                setProgressMethod.invoke(data, curP + progressBonus);
            }
            if (lifespanYears > 0 && getLifespanBonusMethod != null && setLifespanBonusMethod != null) {
                double curL = ((Number) getLifespanBonusMethod.invoke(data)).doubleValue();
                setLifespanBonusMethod.invoke(data, curL + lifespanYears);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void addQiAndProgress(Player player, double qiBonus, double progressBonus) {
        addQiProgressAndLifespan(player, qiBonus, progressBonus, 0.0);
    }
}
