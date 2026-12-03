package com.xiaoxiang.immortal.compat;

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
 * Exact-signature reflection bridge to com.xiaoxiang.cultivation 0.3.377+:
 * - Uses exact long/int signatures (restoreQi(long), grantCultivationFood(long),
 *   setCultivationProgress(long), setEssenceLifespanBonus(int), grantPermanentFreeAttributes(int))
 * - Sends SyncCultivationDataPacket via ModNetwork so client HUD & panel update immediately!
 * - Integrates learnTechnique(String) / equipTechnique(String) / learnSpell(Spell) / autoPlaceOnSpellWheel(Spell).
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
    private static Class<?> spellClass;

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
    private static Method learnTechniqueMethod;
    private static Method equipTechniqueMethod;
    private static Method learnSpellMethod;
    private static Method autoPlaceWheelMethod;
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
            spellClass = Class.forName("com.xiaoxiang.cultivation.cultivation.spell.Spell");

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
            learnTechniqueMethod = findMethod(dataClass, "learnTechnique", String.class);
            equipTechniqueMethod = findMethod(dataClass, "equipTechnique", String.class);
            learnSpellMethod = findMethod(dataClass, "learnSpell", spellClass);
            autoPlaceWheelMethod = findMethod(dataClass, "autoPlaceOnSpellWheel", spellClass);
            realmDisplayNameMethod = findMethod(realmClass, "getDisplayName");
            if (realmDisplayNameMethod == null) realmDisplayNameMethod = findMethod(realmClass, "displayName");

            // Locate SyncCultivationDataPacket & ModNetwork SimpleChannel for instant client HUD refresh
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
     * Grants real Qi, Cultivation Progress (percentage of current realm cap + flat floor),
     * Lifespan years, and permanent free Zhenyuan attributes, then syncs to client HUD!
     */
    public static long[] grantPillEffects(Player player, long qiGain, double progressPercent, long minProgress, int lifespanYears, int freeAttrs) {
        Object data = getCultivationData(player);
        if (data == null) return new long[]{0, 0};
        long actualProgress = minProgress;
        try {
            long maxCult = getMaxCultivation(player);
            if (maxCult > 0 && progressPercent > 0) {
                actualProgress = Math.max(minProgress, Math.round(maxCult * progressPercent));
            }
            if (qiGain > 0) {
                if (restoreQiLongMethod != null) {
                    restoreQiLongMethod.invoke(data, qiGain);
                } else if (setCurrentQiLongMethod != null) {
                    long next = Math.min(Math.max(getMaxQi(player), getCurrentQi(player) + qiGain), getCurrentQi(player) + qiGain);
                    setCurrentQiLongMethod.invoke(data, next);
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
            if (freeAttrs > 0 && grantFreeAttrsIntMethod != null) {
                grantFreeAttrsIntMethod.invoke(data, freeAttrs);
            }
            syncToClient(player);
        } catch (Throwable ignored) {}
        return new long[]{qiGain, actualProgress};
    }

    public static void addQiAndProgress(Player player, double qiBonus, double progressBonus) {
        grantPillEffects(player, Math.round(qiBonus), 0.0, Math.round(progressBonus), 0, 0);
    }

    /**
     * Loads genuine Xiaoxiang high-tier Technique & Spells into the player's Cultivation Panel & Spell Wheel!
     */
    public static String grantNativeTechniqueAndSpells(Player player, String artId) {
        Object data = getCultivationData(player);
        if (data == null || techniqueClass == null || spellClass == null) return "";
        String grantedNames = "";
        try {
            // 1. Pick matching high-tier native Technique from Technique enum constants
            Object[] techs = techniqueClass.getEnumConstants();
            String[] preferredTechs = switch (artId) {
                case "taichu_star" -> new String[]{"sky_devouring", "taixuan_extinction", "qingyuan_sword_art"};
                case "hongmeng_thunder" -> new String[]{"five_thunder_edict", "sky_devouring", "taixuan_extinction"};
                default -> new String[]{"five_element_chaos_art", "sky_devouring", "taixuan_extinction"};
            };
            Object chosenTech = null;
            Method techIdMethod = findMethod(techniqueClass, "id");
            if (techIdMethod == null) techIdMethod = findMethod(techniqueClass, "getId");
            if (techs != null) {
                outer:
                for (String key : preferredTechs) {
                    for (Object t : techs) {
                        String idStr = techIdMethod != null ? String.valueOf(techIdMethod.invoke(t)) : t.toString();
                        if (idStr.equalsIgnoreCase(key) || t.toString().equalsIgnoreCase(key)) {
                            chosenTech = t;
                            break outer;
                        }
                    }
                }
                if (chosenTech == null && techs.length > 0) chosenTech = techs[techs.length - 1];
            }
            if (chosenTech != null && learnTechniqueMethod != null) {
                String tid = techIdMethod != null ? String.valueOf(techIdMethod.invoke(chosenTech)) : chosenTech.toString().toLowerCase();
                learnTechniqueMethod.invoke(data, tid);
                if (equipTechniqueMethod != null) equipTechniqueMethod.invoke(data, tid);
                grantedNames += "功法[" + tid + "]";
            }

            // 2. Teach matching native high-tier Spells & auto-place on Spell Wheel
            Object[] spells = spellClass.getEnumConstants();
            String[] preferredSpells = switch (artId) {
                case "taichu_star" -> new String[]{"sword_aura", "natal_sword_myriad", "realm_pressure"};
                case "hongmeng_thunder" -> new String[]{"palm_thunder", "realm_pressure", "clear_mind_incantation"};
                default -> new String[]{"clear_mind_incantation", "qi_mending", "realm_pressure"};
            };
            if (spells != null && learnSpellMethod != null) {
                int added = 0;
                for (String spKey : preferredSpells) {
                    for (Object sp : spells) {
                        if (sp.toString().equalsIgnoreCase(spKey) || sp.toString().toLowerCase().contains(spKey)) {
                            learnSpellMethod.invoke(data, sp);
                            if (autoPlaceWheelMethod != null) autoPlaceWheelMethod.invoke(data, sp);
                            added++;
                            break;
                        }
                    }
                }
                if (added > 0) grantedNames += " + " + added + "门仙品法术(已入轮盘)";
            }

            syncToClient(player);
        } catch (Throwable ignored) {}
        return grantedNames;
    }
}
