package com.xiaoxiang.immortal.origin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Records whether cheats (allowCommands) were enabled when this world save was created,
 * or ever enabled later via LAN/commands, to gate the hidden Supreme Realm「一」unlock.
 */
public class SupremeOneWorldPurityData extends SavedData {
    private static final String DATA_NAME = "xiaoxiang_immortal_world_purity";
    private boolean initialized;
    private boolean cheatsEnabledAtCreation;
    private boolean taintedLater;

    public static SupremeOneWorldPurityData get(MinecraftServer server) {
        ServerLevel overworld = server.overworld();
        SupremeOneWorldPurityData data = overworld.getDataStorage().computeIfAbsent(
                SupremeOneWorldPurityData::load,
                SupremeOneWorldPurityData::new,
                DATA_NAME
        );
        if (!data.initialized) {
            data.initialized = true;
            data.cheatsEnabledAtCreation = server.getWorldData().getAllowCommands();
            data.taintedLater = data.cheatsEnabledAtCreation;
            data.setDirty();
        }
        return data;
    }

    public boolean isPure() {
        return !cheatsEnabledAtCreation && !taintedLater;
    }

    public void markTainted() {
        if (!taintedLater) {
            taintedLater = true;
            setDirty();
        }
    }

    public static SupremeOneWorldPurityData load(CompoundTag tag) {
        SupremeOneWorldPurityData data = new SupremeOneWorldPurityData();
        data.initialized = tag.getBoolean("Initialized");
        data.cheatsEnabledAtCreation = tag.getBoolean("CheatsAtCreation");
        data.taintedLater = tag.getBoolean("TaintedLater");
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("Initialized", initialized);
        tag.putBoolean("CheatsAtCreation", cheatsEnabledAtCreation);
        tag.putBoolean("TaintedLater", taintedLater);
        return tag;
    }
}
