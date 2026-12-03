package com.xiaoxiang.immortal.world;

import com.xiaoxiang.immortal.XiaoxiangImmortalMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;

public class ModDimensions {
    public static final ResourceKey<Level> IMMORTAL_REALM_KEY = ResourceKey.create(
            Registries.DIMENSION,
            new ResourceLocation(XiaoxiangImmortalMod.MOD_ID, "immortal_realm")
    );

    public static final ResourceKey<DimensionType> IMMORTAL_REALM_TYPE = ResourceKey.create(
            Registries.DIMENSION_TYPE,
            new ResourceLocation(XiaoxiangImmortalMod.MOD_ID, "immortal_realm")
    );

    public static final ResourceKey<Level> SAINT_REALM_KEY = ResourceKey.create(
            Registries.DIMENSION,
            new ResourceLocation(XiaoxiangImmortalMod.MOD_ID, "saint_realm")
    );

    public static final ResourceKey<DimensionType> SAINT_REALM_TYPE = ResourceKey.create(
            Registries.DIMENSION_TYPE,
            new ResourceLocation(XiaoxiangImmortalMod.MOD_ID, "saint_realm")
    );
}
