package com.xiaoxiang.immortal.compat;

import com.xiaoxiang.immortal.world.ModDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Method;

/**
 * v13.0.0 Full Native Sect & Formation Integration:
 * - Places complete 2-block-tall SectCoreBlock (UPPER=false + UPPER=true)
 * - Registers generated sects in SectSavedData AND ensures right-clicking SectCoreBlock opens SectCoreScreen
 * - Links all surrounding FormationFlagBlocks to FormationCorePlateBlockEntity via linkFlag(...) & charges initial Qi!
 */
public class NativeSectBridge {
    public record SectHandle(String sectId, String sectName, Object sectData, BlockPos corePos) {}

    public static BlockState withUpperProperty(BlockState base, boolean upper) {
        if (base == null) return null;
        for (Property<?> prop : base.getProperties()) {
            if (prop instanceof BooleanProperty bp && prop.getName().equalsIgnoreCase("upper")) {
                return base.setValue(bp, upper);
            }
        }
        return base;
    }

    public static boolean isUpperHalf(BlockState state) {
        if (state == null) return false;
        for (Property<?> prop : state.getProperties()) {
            if (prop instanceof BooleanProperty bp && prop.getName().equalsIgnoreCase("upper")) {
                return Boolean.TRUE.equals(state.getValue(bp));
            }
        }
        return false;
    }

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

    /**
     * Links all surrounding FormationFlagBlocks to the FormationCorePlateBlockEntity at diskPos
     * and injects initial spiritual Qi so the sect array activates immediately!
     */
    public static void linkFormationDiskAndFlags(ServerLevel level, BlockPos diskPos, BlockPos... flagPositions) {
        if (level == null || diskPos == null) return;
        try {
            BlockEntity be = level.getBlockEntity(diskPos);
            if (be == null) return;
            Class<?> flagCls = Class.forName("com.xiaoxiang.cultivation.block.formation.FormationFlagBlock");
            Method linkMethod = be.getClass().getMethod("linkFlag", BlockPos.class, flagCls);
            for (BlockPos fp : flagPositions) {
                Block b = level.getBlockState(fp).getBlock();
                if (flagCls.isInstance(b)) {
                    linkMethod.invoke(be, fp, b);
                }
            }
            try {
                Method addQi = be.getClass().getMethod("addQi", long.class);
                addQi.invoke(be, 500000L);
            } catch (Throwable ignored) {}
            be.setChanged();
        } catch (Throwable ignored) {}
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void bindNpcToSect(LivingEntity npc, SectHandle handle, String roleEnumName) {
        if (npc == null || handle == null) return;
        try {
            Class<?> roleCls = Class.forName("com.xiaoxiang.cultivation.cultivation.sect.SectRole");
            Object role = Enum.valueOf((Class<Enum>) roleCls, roleEnumName);

            Method assign = npc.getClass().getMethod("assignSectMembership",
                    String.class, String.class, roleCls,
                    BlockPos.class, BlockPos.class, BlockPos.class, BlockPos.class, boolean.class);
            assign.invoke(npc, handle.sectId(), handle.sectName(), role,
                    handle.corePos(), handle.corePos(), handle.corePos(), handle.corePos(), true);

            Method regNpc = handle.sectData().getClass().getMethod("registerNpcMember",
                    npc.getClass(), String.class, roleCls);
            regNpc.invoke(handle.sectData(), npc, handle.sectId(), role);
        } catch (Throwable ignored) {}
    }

    /**
     * Guarantees right-clicking any SectCoreBlock (upper or lower half) in Immortal/Saint Realms
     * ensures the sect is registered and opens Xiaoxiang Cultivation's native SectCoreScreen!
     */
    @SubscribeEvent
    public static void onRightClickSectCore(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide || !(event.getEntity() instanceof ServerPlayer sp)) return;
        ServerLevel level = sp.serverLevel();
        boolean isImmortal = level.dimension().equals(ModDimensions.IMMORTAL_REALM_KEY);
        boolean isSaint = level.dimension().equals(ModDimensions.SAINT_REALM_KEY);
        if (!isImmortal && !isSaint) return;

        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        ResourceLocation key = ForgeRegistries.BLOCKS.getKey(state.getBlock());
        if (key == null || !key.equals(new ResourceLocation("xiaoxiang_cultivation", "sect_core"))) return;

        BlockPos lowerPos = isUpperHalf(state) ? pos.below() : pos;
        // Repair upper half if missing on older chunks
        BlockState upperCur = level.getBlockState(lowerPos.above());
        ResourceLocation upKey = ForgeRegistries.BLOCKS.getKey(upperCur.getBlock());
        if (upKey == null || !upKey.equals(key)) {
            level.setBlock(lowerPos.above(), withUpperProperty(state.getBlock().defaultBlockState(), true), 3);
        }
        registerGeneratedSect(level, lowerPos, isSaint);
        try {
            Class<?> serviceCls = Class.forName("com.xiaoxiang.cultivation.cultivation.sect.SectCoreService");
            Method openMethod = serviceCls.getMethod("open", ServerPlayer.class, BlockPos.class);
            openMethod.invoke(null, sp, lowerPos);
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
