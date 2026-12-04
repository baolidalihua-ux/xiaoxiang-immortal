package com.xiaoxiang.immortal.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

import java.lang.reflect.Method;

/**
 * Registers generated Immortal/Saint Sects into Xiaoxiang Cultivation's official SectSavedData
 * and binds WanderingCultivatorEntity NPCs to the sect with real SectRoles so players can
 * join the sect, accept task-board missions, and interact with sect elders!
 */
public class NativeSectBridge {
    public record SectHandle(String sectId, String sectName, Object sectData, BlockPos corePos) {}

    public static SectHandle registerGeneratedSect(ServerLevel level, BlockPos corePos, boolean saintTier) {
        try {
            Class<?> ssdCls = Class.forName("com.xiaoxiang.cultivation.cultivation.sect.SectSavedData");
            Method getMethod = ssdCls.getMethod("get", ServerLevel.class);
            Object sectData = getMethod.invoke(null, level);
            if (sectData == null) return null;

            long seed = corePos.asLong() ^ (saintTier ? 0x5A175E67L : 0x13375E67L);
            Method createMethod = ssdCls.getMethod("getOrCreateGeneratedSect",
                    ServerLevel.class, long.class, BlockPos.class, boolean.class, int.class);
            Object record = createMethod.invoke(sectData, level, seed, corePos, false, 64);
            if (record == null) return null;

            String sectId = invokeString(record, "id", "sectId", "getId");
            String sectName = invokeString(record, "name", "sectName", "getName");
            if (sectId == null || sectId.isEmpty()) return null;
            if (sectName == null || sectName.isEmpty()) sectName = saintTier ? "鸿蒙圣宗" : "九霄仙宗";

            try {
                Method regCore = ssdCls.getMethod("registerCore", String.class, BlockPos.class, int.class);
                regCore.invoke(sectData, sectId, corePos, 64);
            } catch (Throwable ignored) {}

            return new SectHandle(sectId, sectName, sectData, corePos);
        } catch (Throwable ignored) {
            return null;
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void bindNpcToSect(LivingEntity npc, SectHandle handle, String roleEnumName) {
        if (npc == null || handle == null) return;
        try {
            Class<?> roleCls = Class.forName("com.xiaoxiang.cultivation.cultivation.sect.SectRole");
            Object role = Enum.valueOf((Class<Enum>) roleCls, roleEnumName);

            // 1. Call npc.assignSectMembership(sectId, sectName, role, corePos, corePos, corePos, corePos, true)
            Method assign = npc.getClass().getMethod("assignSectMembership",
                    String.class, String.class, roleCls,
                    BlockPos.class, BlockPos.class, BlockPos.class, BlockPos.class, boolean.class);
            assign.invoke(npc, handle.sectId(), handle.sectName(), role,
                    handle.corePos(), handle.corePos(), handle.corePos(), handle.corePos(), true);

            // 2. Call sectData.registerNpcMember(npc, sectId, role)
            Method regNpc = handle.sectData().getClass().getMethod("registerNpcMember",
                    npc.getClass(), String.class, roleCls);
            regNpc.invoke(handle.sectData(), npc, handle.sectId(), role);
        } catch (Throwable ignored) {}
    }

    private static String invokeString(Object obj, String... names) {
        for (String n : names) {
            try {
                Method m = obj.getClass().getMethod(n);
                Object v = m.invoke(obj);
                if (v != null) return v.toString();
            } catch (Throwable ignored) {}
        }
        return null;
    }
}
