package com.xiaoxiang.immortal.world;

import com.xiaoxiang.immortal.compat.NativeCultivatorSpawner;
import com.xiaoxiang.immortal.compat.PrimordialLootCatalog;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import com.xiaoxiang.immortal.block.SpiritualCropBlock;
import com.xiaoxiang.immortal.registry.ModBlocks;
import com.xiaoxiang.immortal.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * v8.0.0 Sparse natural worldgen for 2x-scale 17x17-chunk (~272x272) monumental sects:
 * - Grid spacing: 72x72 chunks (1152 blocks apart!) + 35% spawn chance + >=180-block player guard
 * - Immortal Realm spawns Styles #1, #2, #3
 * - Saint Realm spawns Styles #4, #5 (55% intact joinable Saint Sects / 45% abandoned Saint Ruins)
 */
public class RealmWorldContentHandler {
    private static final Set<Long> GENERATED_GRID_CELLS = ConcurrentHashMap.newKeySet();
    private static final Set<Long> POPULATED_HERB_CHUNKS = ConcurrentHashMap.newKeySet();
    private static final String[] NATIVE_ALCHEMY_HERBS = {
            "herb", "blood_ganoderma", "clear_heart_orchid", "earth_marrow_ginseng",
            "flame_pepper", "golden_chrysanthemum", "netherworld_bloom", "snow_soul_lotus",
            "spirit_gathering_flower", "spring_return_herb", "wind_feather_grass",
            "yinyang_flower", "youth_bloom"
    };

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        boolean isImmortal = level.dimension().equals(ModDimensions.IMMORTAL_REALM_KEY);
        boolean isSaint = level.dimension().equals(ModDimensions.SAINT_REALM_KEY);
        if (!isImmortal && !isSaint) return;

        ChunkPos cp = event.getChunk().getPos();
        spawnWildHerbsAndRealmCrops(level, cp, isSaint);
        spawnWildNpcsAndBeasts(level, cp, isSaint);
        spawnXianxiaLandmark(level, cp, isSaint);
        // Sparse 72x72 chunk grid (1152 blocks apart!), skip origin arrival area
        if (Math.floorMod(cp.x, 72) != 36 || Math.floorMod(cp.z, 72) != 36) return;
        if (Math.abs(cp.x) < 24 && Math.abs(cp.z) < 24) return;

        long key = (((long) cp.x) << 32) ^ (cp.z & 0xffffffffL) ^ (isSaint ? 0x5A17L : 0x1337L);
        if (!RealmGeneratedSitesData.get(level).markGenerated(key)) return;

        RandomSource rand = RandomSource.create(level.getSeed() ^ key);
        if (rand.nextFloat() > 0.35f) return;

        int bx = cp.getMiddleBlockX();
        int bz = cp.getMiddleBlockZ();
        for (Player p : level.players()) {
            if (p.distanceToSqr(bx, p.getY(), bz) < 180.0 * 180.0) return;
        }

        int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
        if (surfaceY < 58 || surfaceY > 150) return;
        BlockPos site = new BlockPos(bx, surfaceY, bz);

        if (isImmortal) {
            int style = rand.nextInt(3);
            switch (style) {
                case 0 -> RealmStructureBuilder.buildImmortalStyle1CloudWaterfallPalace(level, site);
                case 1 -> RealmStructureBuilder.buildImmortalStyle2BlackGoldCity(level, site);
                default -> RealmStructureBuilder.buildImmortalStyle3JadeDragonPalace(level, site);
            }
        } else {
            boolean ruined = rand.nextFloat() < 0.45f;
            if (rand.nextBoolean()) {
                RealmStructureBuilder.buildSaintStyle4CliffDragonSect(level, site, ruined);
            } else {
                RealmStructureBuilder.buildSaintStyle5TwinTowerSanctum(level, site, ruined);
            }
        }
    }

    @SubscribeEvent
    public static void onBossDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel level)) return;
        RandomSource rand = level.random;
        if (entity.getTags().contains(RealmStructureBuilder.TAG_IMMORTAL_BOSS)) {
            addDrop(event, PrimordialLootCatalog.resolveItem(PrimordialLootCatalog.CELESTIAL_STONE, 6));
            addDrop(event, PrimordialLootCatalog.resolveItem(PrimordialLootCatalog.DIVINE_STONE, 3));
            for (int i = 0; i < 3; i++) addDrop(event, PrimordialLootCatalog.randomImmortalMaterial(rand));
            addDrop(event, new ItemStack(ModItems.NINE_TURN_IMMORTAL_PILL.get(), 2));
        } else if (entity.getTags().contains(RealmStructureBuilder.TAG_SAINT_BOSS)) {
            addDrop(event, RealmStructureBuilder.randomSaintScripture(rand));
            addDrop(event, PrimordialLootCatalog.resolveItem(PrimordialLootCatalog.DIVINE_STONE, 6));
            addDrop(event, PrimordialLootCatalog.resolveItem(PrimordialLootCatalog.PRIMORDIAL_STONE, 4));
            for (int i = 0; i < 3; i++) addDrop(event, PrimordialLootCatalog.randomSaintMaterial(rand));
            addDrop(event, new ItemStack(ModItems.HONGMENG_SAINT_PILL.get(), 2));
        }
    }

    private static void addDrop(LivingDropsEvent event, ItemStack stack) {
        if (!stack.isEmpty()) {
            LivingEntity e = event.getEntity();
            event.getDrops().add(new ItemEntity(e.level(), e.getX(), e.getY() + 0.5, e.getZ(), stack));
        }
    }

    private static void spawnWildHerbsAndRealmCrops(ServerLevel level, ChunkPos cp, boolean isSaint) {
        long herbKey = (((long) cp.x) << 32) ^ (cp.z & 0xffffffffL) ^ (isSaint ? 0xBEEF5A17L : 0xBEEF1337L);
        if (!RealmGeneratedSitesData.get(level).markGenerated(herbKey)) return;

        RandomSource rand = RandomSource.create(level.getSeed() ^ herbKey);
        int baseX = cp.getMinBlockX();
        int baseZ = cp.getMinBlockZ();

        // 1. Natural clusters of main-mod alchemy herbs (~28% of chunks)
        if (rand.nextFloat() < 0.28f) {
            String herbId = NATIVE_ALCHEMY_HERBS[rand.nextInt(NATIVE_ALCHEMY_HERBS.length)];
            Block herbBlock = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("xiaoxiang_cultivation", herbId));
            if (herbBlock != null && herbBlock != Blocks.AIR) {
                int count = 2 + rand.nextInt(3);
                for (int i = 0; i < count; i++) {
                    int x = baseX + 2 + rand.nextInt(12);
                    int z = baseZ + 2 + rand.nextInt(12);
                    int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                    if (y < 58 || y > 220) continue;
                    BlockPos pos = new BlockPos(x, y, z);
                    BlockState below = level.getBlockState(pos.below());
                    if (level.getBlockState(pos).isAir()
                            && (below.is(Blocks.GRASS_BLOCK) || below.is(Blocks.DIRT) || below.is(Blocks.MOSS_BLOCK) || below.is(Blocks.PODZOL))) {
                        level.setBlock(pos, herbBlock.defaultBlockState(), 2);
                    }
                }
            }
        }

        // 2. Rare natural wild Spirit Field veins topped with realm-exclusive crops (~12% of chunks)
        if (rand.nextFloat() < 0.12f) {
            int cx = baseX + 4 + rand.nextInt(8);
            int cz = baseZ + 4 + rand.nextInt(8);
            int cy = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, cx, cz);
            if (cy >= 60 && cy <= 210) {
                BlockPos center = new BlockPos(cx, cy, cz);
                BlockState below = level.getBlockState(center.below());
                if (level.getBlockState(center).isAir()
                        && (below.is(Blocks.GRASS_BLOCK) || below.is(Blocks.DIRT) || below.is(Blocks.MOSS_BLOCK)
                        || below.is(Blocks.DEEPSLATE) || below.is(Blocks.BLACKSTONE) || below.is(Blocks.STONE))) {
                    BlockState wildField = isSaint
                            ? (rand.nextFloat() < 0.35f ? ModBlocks.PRIMORDIAL_SPIRIT_FIELD.get() : ModBlocks.DIVINE_SPIRIT_FIELD.get()).defaultBlockState()
                            : ModBlocks.CELESTIAL_SPIRIT_FIELD.get().defaultBlockState();
                    BlockState wildCrop = (isSaint ? ModBlocks.HONGMENG_HERB_CROP.get() : ModBlocks.IMMORTAL_LOTUS_CROP.get())
                            .defaultBlockState().setValue(SpiritualCropBlock.AGE, 2 + rand.nextInt(2));
                    int patch = 2 + rand.nextInt(2);
                    for (int i = 0; i < patch; i++) {
                        BlockPos p = center.offset(rand.nextInt(3) - 1, 0, rand.nextInt(3) - 1);
                        if (level.getBlockState(p).isAir() && !level.getBlockState(p.below()).isAir()) {
                            level.setBlock(p.below(), wildField, 2);
                            level.setBlock(p, wildCrop, 2);
                        }
                    }
                }
            }
        }
    }

    private static void spawnWildNpcsAndBeasts(ServerLevel level, ChunkPos cp, boolean isSaint) {
        long mobKey = (((long) cp.x) << 32) ^ (cp.z & 0xffffffffL) ^ (isSaint ? 0xCAFE5A17L : 0xCAFE1337L);
        if (!RealmGeneratedSitesData.get(level).markGenerated(mobKey)) return;
        RandomSource rand = RandomSource.create(level.getSeed() ^ mobKey);
        int baseX = cp.getMinBlockX();
        int baseZ = cp.getMinBlockZ();

        // Respect global local entity cap so the realm stays silky smooth without laggy NPC brawls
        for (Player p : level.players()) {
            if (level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(96.0), e -> !(e instanceof Player)).size() >= 4) {
                return;
            }
        }

        // 1. Sparse Wild Immortal/Saint Wandering Cultivators (~1.5% of newly generated chunks)
        if (rand.nextFloat() < 0.015f) {
            int x = baseX + 4 + rand.nextInt(8);
            int z = baseZ + 4 + rand.nextInt(8);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (y >= 58 && y <= 215 && isFarFromPlayers(level, x, z, 28.0)) {
                BlockPos pos = new BlockPos(x, y, z);
                if (level.getBlockState(pos).isAir() && !level.getBlockState(pos.below()).isAir() && !level.getBlockState(pos.below()).liquid()) {
                    NativeCultivatorSpawner.spawnWildCultivator(level, pos, isSaint);
                }
            }
        }

        // 2. Native Main-Mod Spirit/Divine Beasts (~22% of newly loaded chunks)
        if (rand.nextFloat() < 0.020f) {
            int x = baseX + 3 + rand.nextInt(10);
            int z = baseZ + 3 + rand.nextInt(10);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (y >= 58 && y <= 215 && isFarFromPlayers(level, x, z, 28.0)) {
                BlockPos pos = new BlockPos(x, y, z);
                if (level.getBlockState(pos).isAir() && !level.getBlockState(pos.below()).isAir() && !level.getBlockState(pos.below()).liquid()) {
                    NativeCultivatorSpawner.spawnNativeSpiritBeast(level, pos, isSaint);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        boolean isImmortal = level.dimension().equals(ModDimensions.IMMORTAL_REALM_KEY);
        boolean isSaint = level.dimension().equals(ModDimensions.SAINT_REALM_KEY);
        if (!isImmortal && !isSaint) return;
        if (level.getGameTime() % 1200L != 0L) return;

        RandomSource rand = level.random;
        for (Player p : level.players()) {
            if (p.isSpectator()) continue;
            AABB checkBox = p.getBoundingBox().inflate(96.0);
            int nearby = level.getEntitiesOfClass(LivingEntity.class, checkBox, e -> !(e instanceof Player)).size();
            if (nearby >= 4) continue;

            double ang = rand.nextDouble() * Math.PI * 2.0;
            double dist = 36.0 + rand.nextDouble() * 28.0;
            int sx = (int) Math.round(p.getX() + Math.cos(ang) * dist);
            int sz = (int) Math.round(p.getZ() + Math.sin(ang) * dist);
            if (!level.isLoaded(new BlockPos(sx, 64, sz))) continue;
            int sy = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, sx, sz);
            if (sy < 58 || sy > 215) continue;
            BlockPos pos = new BlockPos(sx, sy, sz);
            if (!level.getBlockState(pos).isAir() || level.getBlockState(pos.below()).isAir() || level.getBlockState(pos.below()).liquid()) continue;

            if (rand.nextFloat() < 0.45f) {
                NativeCultivatorSpawner.spawnWildCultivator(level, pos, isSaint);
            } else {
                NativeCultivatorSpawner.spawnNativeSpiritBeast(level, pos, isSaint);
            }
        }
    }

    private static boolean isFarFromPlayers(ServerLevel level, int x, int z, double minDist) {
        double minSq = minDist * minDist;
        for (Player p : level.players()) {
            double dx = p.getX() - x;
            double dz = p.getZ() - z;
            if (dx * dx + dz * dz < minSq) return false;
        }
        return true;
    }

    private static void spawnXianxiaLandmark(ServerLevel level, ChunkPos cp, boolean isSaint) {
        // Balanced 24x24 chunk grid (384 blocks apart), offset from 72x72 mega-sect centers
        if (Math.floorMod(cp.x, 24) != 12 || Math.floorMod(cp.z, 24) != 12) return;
        if (Math.abs(cp.x) < 8 && Math.abs(cp.z) < 8) return;
        if (Math.floorMod(cp.x, 72) == 36 && Math.floorMod(cp.z, 72) == 36) return;

        long lKey = (((long) cp.x) << 32) ^ (cp.z & 0xffffffffL) ^ (isSaint ? 0x77775A17L : 0x77771337L);
        if (!RealmGeneratedSitesData.get(level).markGenerated(lKey)) return;

        RandomSource rand = RandomSource.create(level.getSeed() ^ lKey);
        if (rand.nextFloat() > 0.30f) return;

        int bx = cp.getMiddleBlockX();
        int bz = cp.getMiddleBlockZ();
        if (!isFarFromPlayers(level, bx, bz, 64.0)) return;

        int sy = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
        if (sy < 60 || sy > 180) return;
        BlockPos site = new BlockPos(bx, sy, bz);

        int pick = rand.nextInt(3);
        if (!isSaint) {
            switch (pick) {
                case 0 -> XianxiaLandmarkBuilder.buildImmortalSwordTomb(level, site);
                case 1 -> XianxiaLandmarkBuilder.buildImmortalAlchemyCave(level, site);
                default -> XianxiaLandmarkBuilder.buildImmortalFloatingPavilionWithVault(level, site);
            }
        } else {
            switch (pick) {
                case 0 -> XianxiaLandmarkBuilder.buildSaintDaoMonolith(level, site);
                case 1 -> XianxiaLandmarkBuilder.buildSaintSealedTower(level, site);
                default -> XianxiaLandmarkBuilder.buildSaintChaosPavilion(level, site);
            }
        }
    }
}
