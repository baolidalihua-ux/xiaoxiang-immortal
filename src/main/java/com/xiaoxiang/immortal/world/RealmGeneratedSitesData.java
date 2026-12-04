package com.xiaoxiang.immortal.world;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashSet;
import java.util.Set;

/**
 * Persists generated Mega Sect, Xianxia Landmark, and Herb/Mob chunk keys per dimension
 * so natural worldgen NEVER duplicates or overwrites structures after world restarts!
 */
public class RealmGeneratedSitesData extends SavedData {
    private static final String DATA_NAME = "xiaoxiang_immortal_generated_sites";
    private final Set<Long> keys = new HashSet<>();

    public static RealmGeneratedSitesData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                RealmGeneratedSitesData::load,
                RealmGeneratedSitesData::new,
                DATA_NAME
        );
    }

    public synchronized boolean markGenerated(long key) {
        if (keys.add(key)) {
            setDirty();
            return true;
        }
        return false;
    }

    public static RealmGeneratedSitesData load(CompoundTag tag) {
        RealmGeneratedSitesData data = new RealmGeneratedSitesData();
        long[] arr = tag.getLongArray("Keys");
        for (long k : arr) data.keys.add(k);
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        long[] arr = new long[keys.size()];
        int i = 0;
        for (long k : keys) arr[i++] = k;
        tag.putLongArray("Keys", arr);
        return tag;
    }
}
