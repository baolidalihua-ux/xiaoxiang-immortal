package com.xiaoxiang.immortal.world;

import com.xiaoxiang.immortal.block.SpiritualCropBlock;
import com.xiaoxiang.immortal.compat.NativeCultivatorSpawner;
import com.xiaoxiang.immortal.compat.NativeSectBridge;
import com.xiaoxiang.immortal.compat.PrimordialLootCatalog;
import com.xiaoxiang.immortal.registry.ModBlocks;
import com.xiaoxiang.immortal.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/**
 * v8.0.0 Five 2x-Scale 17x17-Chunk (~272x272) Ultra-Detailed Monumental Sect Architectures:
 * - Immortal Realm Styles:
 *   #1 Cloud Waterfall Palace (云海巨瀑天宫): Y+44 plateau + 32-wide waterfall + 5-tier 97x49 main palace + cloisters + twin floating pavilions
 *   #2 Black-Gold Gate City (黑金巨门仙城): 240x240 walled city + 64-tall 4-pillar gate w/ double golden halos + 5-tier crimson palace + 4 giant sky lanterns
 *   #3 Jade Dragon Palace (青瓦盘龙玉殿): 232x232 jade Bagua plaza + 5-tier jade palace + bell/drum towers + twin 48-block detailed coiling dragons
 * - Saint Realm Styles (Intact Joinable Sect & Abandoned Saint Ruins):
 *   #4 Cliff Dragon Mega Sect (峭壁盘龙巨宗): Y+40 sheer cliff + zig-zag gilded cliff stairway + 5-tier summit palace + 110-block swooping divine dragon
 *   #5 Twin-Tower Grand Sanctum (双塔御道圣门): 148-block vaulted bridge causeway + four 68-block 6-tier octagonal pagodas + 5-tier summit sanctum
 */
public class RealmStructureBuilder {
    public static final String TAG_IMMORTAL_BOSS = "xiaoxiang_immortal_boss";
    public static final String TAG_SAINT_BOSS = "xiaoxiang_saint_boss";

    private static final ResourceLocation IMMORTAL_REWARD_TABLE = new ResourceLocation("xiaoxiang_immortal", "chests/immortal_sect_reward");
    private static final ResourceLocation SAINT_REWARD_TABLE = new ResourceLocation("xiaoxiang_immortal", "chests/saint_sect_reward");
    private static final ResourceLocation SAINT_SCRIPTURE_TABLE = new ResourceLocation("xiaoxiang_immortal", "chests/saint_scripture_reward");

    public static ItemStack randomSaintScripture(RandomSource rand) {
        Item[] pool = {
                ModItems.TAICHU_STAR_SCRIPTURE.get(),
                ModItems.HONGMENG_THUNDER_SCRIPTURE.get(),
                ModItems.HUNYUAN_IMMORTAL_SCRIPTURE.get(),
                ModItems.VOID_TIME_SCRIPTURE.get()
        };
        return new ItemStack(pool[rand.nextInt(pool.length)]);
    }

    private static BlockState resolveNativeBlockOr(String id, BlockState fallback) {
        Block b = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("xiaoxiang_cultivation", id));
        return (b != null && b != Blocks.AIR) ? b.defaultBlockState() : fallback;
    }

    private static BlockState resolvePrimordialBlockOr(String id, BlockState fallback) {
        Block b = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("primordial_xiaoxiang_bridge", id));
        return (b != null && b != Blocks.AIR) ? b.defaultBlockState() : fallback;
    }

    private static void addOfficialMultiblockFurnace(List<AsyncStructureQueue.BlockOp> ops, BlockPos corePos, boolean isAlchemy) {
        BlockState coreState = resolveNativeBlockOr(isAlchemy ? "alchemy_core" : "refining_core",
                isAlchemy ? Blocks.CAULDRON.defaultBlockState() : Blocks.BLAST_FURNACE.defaultBlockState());
        boolean built = false;
        try {
            String clsName = isAlchemy
                    ? "com.xiaoxiang.cultivation.block.alchemy.AlchemyFurnaceStructure"
                    : "com.xiaoxiang.cultivation.block.refining.RefiningFurnaceStructure";
            Class<?> cls = Class.forName(clsName);
            Object listObj = cls.getMethod("requiredBlocks", BlockState.class).invoke(null, coreState);
            if (listObj instanceof List<?> reqList && !reqList.isEmpty()) {
                for (Object item : reqList) {
                    BlockPos off = (BlockPos) item.getClass().getMethod("offset").invoke(item);
                    Block blk = (Block) item.getClass().getMethod("block").invoke(item);
                    if (off != null && blk != null) {
                        ops.add(new AsyncStructureQueue.BlockOp(corePos.offset(off), blk.defaultBlockState()));
                    }
                }
                built = true;
            }
        } catch (Throwable ignored) {}
        if (!built) {
            for (int dx = -1; dx <= 1; dx++)
                for (int dz = -1; dz <= 1; dz++)
                    ops.add(new AsyncStructureQueue.BlockOp(corePos.offset(dx, -1, dz), Blocks.GOLD_BLOCK.defaultBlockState()));
        }
        ops.add(new AsyncStructureQueue.BlockOp(corePos, coreState));
    }

    private static void addNativeSectFacilities(
            List<AsyncStructureQueue.BlockOp> ops, BlockPos origin,
            BlockPos corePos, BlockPos plazaPos, BlockPos alchemyPos, BlockPos refiningPos,
            ChineseArchitectureKit.Palette pal, boolean saintTier
    ) {
        BlockState sectCoreLower = NativeSectBridge.withUpperProperty(resolveNativeBlockOr("sect_core", pal.gold()), false);
        BlockState sectCoreUpper = NativeSectBridge.withUpperProperty(resolveNativeBlockOr("sect_core", pal.gold()), true);
        ops.add(new AsyncStructureQueue.BlockOp(corePos, sectCoreLower));
        ops.add(new AsyncStructureQueue.BlockOp(corePos.above(), sectCoreUpper));
        ops.add(new AsyncStructureQueue.BlockOp(plazaPos.offset(0, 0, 8), resolveNativeBlockOr("sect_task_board", Blocks.LECTERN.defaultBlockState())));
        ops.add(new AsyncStructureQueue.BlockOp(plazaPos, resolveNativeBlockOr("immortal_formation_core_plate", pal.jade())));
        ops.add(new AsyncStructureQueue.BlockOp(plazaPos.offset(-10, 0, 0), resolveNativeBlockOr("immortal_qi_gathering_flag", pal.light())));
        ops.add(new AsyncStructureQueue.BlockOp(plazaPos.offset(10, 0, 0), resolveNativeBlockOr("immortal_sect_protection_flag", pal.light())));
        ops.add(new AsyncStructureQueue.BlockOp(plazaPos.offset(0, 0, -10), resolveNativeBlockOr("immortal_spirit_vein_core", pal.jade())));
        ops.add(new AsyncStructureQueue.BlockOp(plazaPos.offset(-10, 0, -10), resolvePrimordialBlockOr(saintTier ? "primordial_array" : "celestial_array", pal.light())));
        ops.add(new AsyncStructureQueue.BlockOp(plazaPos.offset(10, 0, -10), resolvePrimordialBlockOr(saintTier ? "primordial_lode" : "celestial_lode", pal.jade())));
        ops.add(new AsyncStructureQueue.BlockOp(plazaPos.offset(-16, 0, 4), resolveNativeBlockOr("spell_table", Blocks.ENCHANTING_TABLE.defaultBlockState())));
        ops.add(new AsyncStructureQueue.BlockOp(plazaPos.offset(16, 0, 4), resolveNativeBlockOr("talisman_table", Blocks.CARTOGRAPHY_TABLE.defaultBlockState())));

        addOfficialMultiblockFurnace(ops, alchemyPos, true);
        addOfficialMultiblockFurnace(ops, refiningPos, false);

        BlockState spiritField = (saintTier ? ModBlocks.PRIMORDIAL_SPIRIT_FIELD.get() : ModBlocks.CELESTIAL_SPIRIT_FIELD.get()).defaultBlockState();
        BlockState herb = (saintTier ? ModBlocks.HONGMENG_HERB_CROP.get() : ModBlocks.IMMORTAL_LOTUS_CROP.get())
                .defaultBlockState().setValue(SpiritualCropBlock.AGE, 3);
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = 6; dz <= 16; dz++) {
                if (dx == 0 && dz == 11) ops.add(new AsyncStructureQueue.BlockOp(alchemyPos.offset(dx, -2, dz), Blocks.WATER.defaultBlockState()));
                else {
                    ops.add(new AsyncStructureQueue.BlockOp(alchemyPos.offset(dx, -2, dz), spiritField));
                    ops.add(new AsyncStructureQueue.BlockOp(alchemyPos.offset(dx, -1, dz), herb));
                }
            }
        }
    }

    private static void finalizeSectEntitiesAndChests(
            ServerLevel level, BlockPos corePos, BlockPos[] chestPositions, BlockPos[] npcPositions,
            boolean saintTier, boolean ruined
    ) {
        for (int i = 0; i < chestPositions.length; i++) {
            fillHybridChest(level, chestPositions[i], saintTier, saintTier && i < 2);
        }
        if (ruined) {
            NativeCultivatorSpawner.spawnCultivator(level, npcPositions[0], saintTier, true,
                    saintTier ? "§d【圣墟古宗主】混沌道尊残魂" : "§6【古仙宗残魂】九霄仙尊",
                    saintTier ? TAG_SAINT_BOSS : TAG_IMMORTAL_BOSS);
            return;
        }
        // Auto-link any placed FormationCorePlateBlockEntity & surrounding FormationFlagBlocks within the sect plaza
        try {
            BlockPos foundDisk = null;
            java.util.List<BlockPos> foundFlags = new java.util.ArrayList<>();
            for (int dx = -48; dx <= 48; dx++) {
                for (int dz = -48; dz <= 64; dz++) {
                    for (int dy = -12; dy <= 10; dy++) {
                        BlockPos scan = corePos.offset(dx, dy, dz);
                        ResourceLocation rk = ForgeRegistries.BLOCKS.getKey(level.getBlockState(scan).getBlock());
                        if (rk == null || !rk.getNamespace().equals("xiaoxiang_cultivation")) continue;
                        if (rk.getPath().contains("formation_core_plate")) foundDisk = scan;
                        else if (rk.getPath().endsWith("_flag")) foundFlags.add(scan);
                    }
                }
            }
            if (foundDisk != null && !foundFlags.isEmpty()) {
                NativeSectBridge.linkFormationDiskAndFlags(level, foundDisk, foundFlags.toArray(new BlockPos[0]));
            }
        } catch (Throwable ignored) {}

        NativeSectBridge.SectHandle sect = NativeSectBridge.registerGeneratedSect(level, corePos, saintTier);
        String pre = (sect != null) ? ((saintTier ? "§d" : "§b") + sect.sectName() + "·") : (saintTier ? "§d圣宗·" : "§b仙宗·");
        String[] titles = {"宗主", "大长老", "丹堂堂主", "器堂堂主"};
        String[] roles = {"MASTER", "GRAND_ELDER", "ELDER", "ELDER"};
        for (int i = 0; i < Math.min(npcPositions.length, titles.length); i++) {
            var npc = NativeCultivatorSpawner.spawnCultivator(level, npcPositions[i], saintTier, false, pre + titles[i], null);
            NativeSectBridge.bindNpcToSect(npc, sect, roles[i]);
        }
    }

    private static void fillHybridChest(ServerLevel level, BlockPos chestPos, boolean saintTier, boolean guaranteedScripture) {
        ResourceLocation tableId = saintTier
                ? (guaranteedScripture ? SAINT_SCRIPTURE_TABLE : SAINT_REWARD_TABLE)
                : IMMORTAL_REWARD_TABLE;
        long seed = level.getSeed() ^ chestPos.asLong();

        level.setBlockAndUpdate(chestPos, Blocks.CHEST.defaultBlockState());
        if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            chest.setLootTable(tableId, seed);
            chest.setChanged();
        }
        // Immediately convert into a glowing Lootr Reward Chest (奖励箱) via main mod's LootrCompat when Lootr is present
        try {
            Class<?> lootrCompat = Class.forName("com.xiaoxiang.cultivation.compat.LootrCompat");
            lootrCompat.getMethod("convertTable", WorldGenLevel.class, BlockPos.class, ResourceLocation.class, long.class)
                    .invoke(null, level, chestPos, tableId, seed);
        } catch (Throwable ignored) {}
    }

    public static void buildGrandArrivalPlatform(ServerLevel level, BlockPos center, boolean saintTier) {
        var pal = saintTier ? ChineseArchitectureKit.Palette.saint() : ChineseArchitectureKit.Palette.immortal();
        List<AsyncStructureQueue.BlockOp> ops = new ArrayList<>();
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                double d = Math.hypot(dx, dz);
                if (d <= 8.2) {
                    ops.add(new AsyncStructureQueue.BlockOp(center.offset(dx, 0, dz), d > 6.8 ? pal.trim() : (d < 2.8 ? pal.gold() : pal.jade())));
                    for (int dy = 1; dy <= 9; dy++) ops.add(new AsyncStructureQueue.BlockOp(center.offset(dx, dy, dz), Blocks.AIR.defaultBlockState()));
                }
            }
        }
        for (int[] c : new int[][]{{-5, -5}, {5, -5}, {-5, 5}, {5, 5}}) {
            for (int dy = 1; dy <= 8; dy++) ops.add(new AsyncStructureQueue.BlockOp(center.offset(c[0], dy, c[1]), pal.pillar()));
            ops.add(new AsyncStructureQueue.BlockOp(center.offset(c[0], 9, c[1]), pal.light()));
        }
        AsyncStructureQueue.enqueue(level, ops, null);
    }

    public static void buildGrandImmortalPavilion(ServerLevel level, BlockPos base, boolean intact) {
        List<AsyncStructureQueue.BlockOp> ops = new ArrayList<>(12000);
        ChineseArchitectureKit.addFloatingWaterfallPavilion(ops, base, 0, 22, 0, ChineseArchitectureKit.Palette.immortal(), !intact, level.random);
        AsyncStructureQueue.enqueue(level, ops, () -> {
            fillHybridChest(level, base.offset(0, 24, 0), false, false);
            if (intact) {
                NativeCultivatorSpawner.spawnCultivator(level, base.offset(2, 24, 0), false, false, "§b仙亭散修", null);
            }
        });
    }

    // =========================================================================
    // STYLE #1 (IMMORTAL REALM): 云海巨瀑天宫 (2x SCALE: ~240x240, 17x17 Chunks!)
    // Elevated Y+44 mountain plateau + 32-wide central waterfall + 5-tier 97x49 palace + cloisters + twin floating pavilions
    // =========================================================================
    public static void buildImmortalStyle1CloudWaterfallPalace(ServerLevel level, BlockPos origin) {
        List<AsyncStructureQueue.BlockOp> ops = new ArrayList<>(260000);
        RandomSource rand = level.random;
        var pal = ChineseArchitectureKit.Palette.immortal();

        // Massive elevated palace cliff plateau (dx:-104..104, dz:-94..28, top at Y+44; smart hollow rock shell)
        for (int dx = -104; dx <= 104; dx++) {
            for (int dz = -94; dz <= 28; dz++) {
                double edgeDist = Math.max(Math.abs(dx) / 104.0, Math.abs(dz + 33) / 62.0);
                if (edgeDist > 1.04) continue;
                int topY = 44;
                int botY = (int) Math.round(edgeDist * 22.0);
                boolean nearEdge = edgeDist > 0.88;
                int startY = nearEdge ? botY : topY - 2;
                for (int dy = startY; dy <= topY; dy++) {
                    BlockState st;
                    if (dy == topY) {
                        st = (Math.abs(dx) <= 16 && dz >= 0) ? pal.water() : ((Math.abs(dx) % 16 == 0 || Math.abs(dz) % 16 == 0) ? pal.jade() : pal.base());
                    } else if (dy == topY - 1) {
                        st = pal.trim();
                    } else {
                        st = (((dx + dz + dy) % 3 == 0) ? pal.rockDark() : pal.rock());
                    }
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, dy, dz), st));
                }
                if (nearEdge && edgeDist > 0.98 && !(Math.abs(dx) <= 17 && dz > 16)) {
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, topY + 1, dz), pal.balustrade()));
                }
            }
        }
        // Monumental 32-block-wide Heavenly Waterfall plunging 46 blocks down from Y+44 to Y-2 (dz=+29)
        for (int dx = -16; dx <= 16; dx++) {
            for (int dy = 44; dy >= -2; dy--) {
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, dy, 29), pal.water()));
            }
        }
        // Twin dramatic cliffside stairways descending from Y+44 down to lower viewing bridge at Y+14
        for (int step = 0; step <= 30; step++) {
            int sy = 44 - step;
            int sz = 29 + step;
            for (int side : new int[]{-1, 1}) {
                int sxBase = side * (22 + step / 2);
                for (int w = -3; w <= 3; w++) {
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(sxBase + w, sy, sz), (Math.abs(w) == 3) ? pal.gold() : pal.base()));
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(sxBase + w, sy - 1, sz), pal.rockDark()));
                }
            }
        }
        // Lower vaulted viewing bridge & terrace in front of the waterfall (dz:+52..+78, Y+14)
        for (int dx = -56; dx <= 56; dx++) {
            for (int dz = 52; dz <= 78; dz++) {
                boolean rim = (dz == 52 || dz == 78 || Math.abs(dx) == 56);
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, 14, dz), (Math.abs(dx) % 8 == 0) ? pal.jade() : pal.base()));
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, 13, dz), pal.trim()));
                if (rim) {
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, 15, dz), pal.balustrade()));
                    if (Math.abs(dx) % 10 == 0) ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, 16, dz), pal.standingLantern()));
                }
            }
        }

        // Colossal 5-Tier Central Lingxiao Heavenly Palace (halfW=48, halfD=24 -> 97x49 footprint on Y+44!)
        ChineseArchitectureKit.addChineseHall(ops, origin, 0, 44, -44, 48, 24, 11, 5, pal, false, rand);
        // Grand 3-Tier Flanking Alchemy & Refining Wing Palaces
        ChineseArchitectureKit.addChineseHall(ops, origin, -74, 44, -14, 20, 14, 9, 3, pal, false, rand);
        ChineseArchitectureKit.addChineseHall(ops, origin, 74, 44, -14, 20, 14, 9, 3, pal, false, rand);
        // Covered Cloister Corridors linking Main Palace to Wing Palaces
        ChineseArchitectureKit.addCoveredCloister(ops, origin, -48, 45, -24, -68, -24, pal, false, rand);
        ChineseArchitectureKit.addCoveredCloister(ops, origin, 48, 45, -24, 68, -24, pal, false, rand);
        // Two 5-Tier Detailed Octagonal Watchtowers
        ChineseArchitectureKit.addTallOctagonalTower(ops, origin, -86, 44, 14, 9, 5, pal, false, rand);
        ChineseArchitectureKit.addTallOctagonalTower(ops, origin, 86, 44, 14, 9, 5, pal, false, rand);
        // Twin Floating Cloud Pavilions hovering off the front cliff flanks
        ChineseArchitectureKit.addFloatingWaterfallPavilion(ops, origin, -96, 56, 52, pal, false, rand);
        ChineseArchitectureKit.addFloatingWaterfallPavilion(ops, origin, 96, 56, 52, pal, false, rand);

        BlockPos corePos = origin.offset(0, 48, -48);
        addNativeSectFacilities(ops, origin, corePos, origin.offset(0, 45, -4), origin.offset(-74, 47, -14), origin.offset(74, 47, -14), pal, false);

        AsyncStructureQueue.enqueue(level, ops, () -> finalizeSectEntitiesAndChests(
                level, corePos,
                new BlockPos[]{origin.offset(-12, 48, -54), origin.offset(12, 48, -54), origin.offset(-74, 47, -20), origin.offset(74, 47, -20)},
                new BlockPos[]{origin.offset(0, 48, -40), origin.offset(-16, 48, -40), origin.offset(16, 48, -40), origin.offset(-70, 47, -10), origin.offset(70, 47, -10),
                        origin.offset(-80, 45, 10), origin.offset(80, 45, 10), origin.offset(-18, 45, 4), origin.offset(18, 45, 4), origin.offset(0, 45, 6), origin.offset(-14, 15, 64), origin.offset(14, 15, 64)},
                false, false
        ));
    }

    // =========================================================================
    // STYLE #2 (IMMORTAL REALM): 黑金巨门仙城 (2x SCALE: ~240x240, 17x17 Chunks!)
    // Walled Imperial City + 64-block 4-pillar Black-Gold Gate w/ double golden halo rings + 5-tier crimson palace + 4 giant sky lanterns
    // =========================================================================
    public static void buildImmortalStyle2BlackGoldCity(ServerLevel level, BlockPos origin) {
        List<AsyncStructureQueue.BlockOp> ops = new ArrayList<>(260000);
        RandomSource rand = level.random;
        var pal = ChineseArchitectureKit.Palette.blackGold();

        // Grand Imperial City Platform (dx:-116..116, dz:-116..116) + Crenellated Black-Gold City Walls
        for (int dx = -116; dx <= 116; dx++) {
            for (int dz = -116; dz <= 116; dz++) {
                boolean border = (Math.abs(dx) >= 113 || Math.abs(dz) >= 113);
                BlockState st = (Math.abs(dx) <= 10) ? pal.trim()
                        : ((Math.abs(dx) % 16 == 0 || Math.abs(dz) % 16 == 0) ? pal.jade() : pal.base());
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, 0, dz), st));
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, -1, dz), pal.rockDark()));
                if (border && !(dz >= 113 && Math.abs(dx) <= 36)) {
                    int wh = ((Math.abs(dx) + Math.abs(dz)) % 4 == 0) ? 11 : 10;
                    for (int dy = 1; dy <= wh; dy++) {
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, dy, dz), (dy == wh) ? pal.gold() : pal.roof()));
                    }
                }
            }
        }

        // Towering 64-block 4-Pillar Black-Gold Grand Mountain Gate (z=+92) with DOUBLE GLOWING GOLDEN HALO RINGS!
        for (int gx : new int[]{-36, -16, 16, 36}) {
            int pH = (Math.abs(gx) == 16) ? 44 : 34;
            for (int dy = 1; dy <= pH; dy++) {
                for (int ox = -4; ox <= 4; ox++) {
                    for (int oz = -4; oz <= 4; oz++) {
                        if (Math.abs(ox) < 3 && Math.abs(oz) < 3) continue;
                        boolean cornerRib = (Math.abs(ox) == 4 && Math.abs(oz) == 4);
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(gx + ox, dy, 92 + oz), cornerRib ? pal.gold() : pal.roof()));
                    }
                }
            }
            // Double concentric glowing floating golden halo rings around each giant pillar!
            for (int hy : new int[]{16, 28}) {
                for (int deg = 0; deg < 360; deg += 10) {
                    double r = Math.toRadians(deg);
                    int hx = gx + (int) Math.round(Math.cos(r) * 11.0);
                    int hz = 92 + (int) Math.round(Math.sin(r) * 11.0);
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(hx, hy, hz), (deg % 20 == 0) ? pal.light() : pal.gold()));
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(hx, hy + 1, hz), pal.gold()));
                }
            }
        }
        // Triple-tiered sweeping Black-Gold Gate Roofs
        ChineseArchitectureKit.addCurvedXieshanRoof(ops, origin, 0, 44, 92, 34, 10, 11, pal, false, rand);
        ChineseArchitectureKit.addCurvedXieshanRoof(ops, origin, -36, 34, 92, 13, 8, 7, pal, false, rand);
        ChineseArchitectureKit.addCurvedXieshanRoof(ops, origin, 36, 34, 92, 13, 8, 7, pal, false, rand);

        // Grand 5-Tier Crimson Imperial Palace + 3-Tier Wing Palaces + Cloisters + 4 Five-Tier Corner Towers
        ChineseArchitectureKit.addChineseHall(ops, origin, 0, 2, -62, 46, 22, 11, 5, pal, false, rand);
        ChineseArchitectureKit.addChineseHall(ops, origin, -74, 1, -6, 22, 15, 9, 3, pal, false, rand);
        ChineseArchitectureKit.addChineseHall(ops, origin, 74, 1, -6, 22, 15, 9, 3, pal, false, rand);
        ChineseArchitectureKit.addCoveredCloister(ops, origin, -46, 2, -38, -70, -24, pal, false, rand);
        ChineseArchitectureKit.addCoveredCloister(ops, origin, 46, 2, -38, 70, -24, pal, false, rand);
        ChineseArchitectureKit.addTallOctagonalTower(ops, origin, -86, 1, 56, 9, 5, pal, false, rand);
        ChineseArchitectureKit.addTallOctagonalTower(ops, origin, 86, 1, 56, 9, 5, pal, false, rand);
        ChineseArchitectureKit.addTallOctagonalTower(ops, origin, -86, 1, -86, 8, 5, pal, false, rand);
        ChineseArchitectureKit.addTallOctagonalTower(ops, origin, 86, 1, -86, 8, 5, pal, false, rand);

        // Four Giant 20-Block Detailed Floating Sky Lanterns hovering overhead!
        ChineseArchitectureKit.addGiantSkyLantern(ops, origin, -64, 78, 28);
        ChineseArchitectureKit.addGiantSkyLantern(ops, origin, 64, 82, -16);
        ChineseArchitectureKit.addGiantSkyLantern(ops, origin, -54, 88, -68);
        ChineseArchitectureKit.addGiantSkyLantern(ops, origin, 58, 76, 56);

        BlockPos corePos = origin.offset(0, 6, -66);
        addNativeSectFacilities(ops, origin, corePos, origin.offset(0, 1, 16), origin.offset(-74, 4, -6), origin.offset(74, 4, -6), pal, false);

        AsyncStructureQueue.enqueue(level, ops, () -> finalizeSectEntitiesAndChests(
                level, corePos,
                new BlockPos[]{origin.offset(-12, 6, -72), origin.offset(12, 6, -72), origin.offset(-74, 4, -12), origin.offset(74, 4, -12)},
                new BlockPos[]{origin.offset(0, 6, -58), origin.offset(-14, 6, -58), origin.offset(14, 6, -58), origin.offset(-70, 4, -2), origin.offset(70, 4, -2),
                        origin.offset(-80, 2, 48), origin.offset(80, 2, 48), origin.offset(-14, 1, 20), origin.offset(14, 1, 20), origin.offset(0, 1, 40), origin.offset(-18, 1, 84), origin.offset(18, 1, 84)},
                false, false
        ));
    }

    // =========================================================================
    // STYLE #3 (IMMORTAL REALM): 青瓦盘龙玉殿 (2x SCALE: ~232x232, 17x17 Chunks!)
    // Jade Bagua Sacred Plaza + 5-Tier Jade Palace + Bell/Drum Towers + Twin 48-Block Sculpted Coiling Jade Dragons
    // =========================================================================
    public static void buildImmortalStyle3JadeDragonPalace(ServerLevel level, BlockPos origin) {
        List<AsyncStructureQueue.BlockOp> ops = new ArrayList<>(260000);
        RandomSource rand = level.random;
        var pal = ChineseArchitectureKit.Palette.immortal();

        // Vast 232x232 Jade-Inlaid Sacred Plaza with Concentric Bagua Ring & Ornamental Lotus Ponds
        for (int dx = -114; dx <= 114; dx++) {
            for (int dz = -114; dz <= 114; dz++) {
                double r = Math.hypot(dx, dz - 12);
                boolean ring = (Math.abs(r - 28.0) < 1.6 || Math.abs(r - 48.0) < 1.6);
                boolean lotusPond = (Math.abs(dx) >= 34 && Math.abs(dx) <= 68 && dz >= 48 && dz <= 78);
                BlockState st = lotusPond ? pal.water()
                        : ((Math.abs(dx) <= 12 || ring) ? pal.jade() : ((Math.abs(dx) % 16 == 0 || Math.abs(dz) % 16 == 0) ? pal.trim() : pal.base()));
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, 0, dz), st));
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, -1, dz), pal.rockDark()));
                if (Math.abs(dx) == 114 || Math.abs(dz) == 114) {
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, 1, dz), pal.balustrade()));
                }
            }
        }

        // Grand 5-Tier Jade-Glazed Main Palace + 3-Tier Wing Halls + Cloisters + Flanking Bell & Drum Towers
        ChineseArchitectureKit.addChineseHall(ops, origin, 0, 3, -56, 48, 24, 11, 5, pal, false, rand);
        ChineseArchitectureKit.addChineseHall(ops, origin, -72, 1, 6, 22, 15, 9, 3, pal, false, rand);
        ChineseArchitectureKit.addChineseHall(ops, origin, 72, 1, 6, 22, 15, 9, 3, pal, false, rand);
        ChineseArchitectureKit.addCoveredCloister(ops, origin, -48, 2, -32, -68, -12, pal, false, rand);
        ChineseArchitectureKit.addCoveredCloister(ops, origin, 48, 2, -32, 68, -12, pal, false, rand);
        ChineseArchitectureKit.addTallOctagonalTower(ops, origin, -88, 1, -64, 8, 4, pal, false, rand);
        ChineseArchitectureKit.addTallOctagonalTower(ops, origin, 88, 1, -64, 8, 4, pal, false, rand);

        // Twin Colossal 48-Block-Tall Sculpted Coiling Jade Dragon Statues guarding the main entrance!
        ChineseArchitectureKit.addCoilingDragonSculpture(ops, origin, -34, 2, 56, 78, false,
                Blocks.PRISMARINE_BRICKS.defaultBlockState(), ModBlocks.IMMORTAL_JADE_BLOCK.get().defaultBlockState(), Blocks.GOLD_BLOCK.defaultBlockState());
        ChineseArchitectureKit.addCoilingDragonSculpture(ops, origin, 34, 2, 56, 78, false,
                Blocks.PRISMARINE_BRICKS.defaultBlockState(), ModBlocks.IMMORTAL_JADE_BLOCK.get().defaultBlockState(), Blocks.GOLD_BLOCK.defaultBlockState());

        BlockPos corePos = origin.offset(0, 7, -60);
        addNativeSectFacilities(ops, origin, corePos, origin.offset(0, 1, 12), origin.offset(-72, 4, 6), origin.offset(72, 4, 6), pal, false);

        AsyncStructureQueue.enqueue(level, ops, () -> finalizeSectEntitiesAndChests(
                level, corePos,
                new BlockPos[]{origin.offset(-12, 7, -66), origin.offset(12, 7, -66), origin.offset(-72, 4, 0), origin.offset(72, 4, 0)},
                new BlockPos[]{origin.offset(0, 7, -52), origin.offset(-16, 7, -52), origin.offset(16, 7, -52), origin.offset(-68, 4, 10), origin.offset(68, 4, 10),
                        origin.offset(-18, 1, 18), origin.offset(18, 1, 18), origin.offset(-22, 1, 46), origin.offset(22, 1, 46), origin.offset(0, 1, 30), origin.offset(-14, 1, 74), origin.offset(14, 1, 74)},
                false, false
        ));
    }

    // =========================================================================
    // STYLE #4 (SAINT REALM): 峭壁盘龙巨宗 (2x SCALE: ~256x256, 17x17 Chunks! Intact or Saint Ruins!)
    // Sheer Y+40 mountain cliff + grand zig-zag gilded cliff stairway + 5-tier palace + 110-block swooping divine dragon!
    // =========================================================================
    public static void buildSaintStyle4CliffDragonSect(ServerLevel level, BlockPos origin, boolean ruined) {
        List<AsyncStructureQueue.BlockOp> ops = new ArrayList<>(270000);
        RandomSource rand = level.random;
        var pal = ChineseArchitectureKit.Palette.saint();

        // Towering sheer cliff foundation (dx:-122..122, dz:-104..84, summit at Y+40; smart hollow rock shell)
        for (int dx = -122; dx <= 122; dx++) {
            for (int dz = -104; dz <= 84; dz++) {
                double d = Math.hypot(dx / 122.0, (dz + 10) / 96.0);
                if (d > 1.0) continue;
                int topY = (dz < 28) ? 40 : (int) Math.round(40.0 * (1.0 - (dz - 28) / 60.0));
                boolean nearOuter = d > 0.88 || dz >= 26;
                int startY = nearOuter ? Math.max(0, topY - 14) : topY - 2;
                for (int dy = startY; dy <= topY; dy++) {
                    BlockState st = (dy == topY && dz < 28) ? ((Math.abs(dx) % 16 == 0) ? pal.jade() : pal.base())
                            : (((dx + dz + dy) % 3 == 0) ? pal.rockDark() : pal.rock());
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, dy, dz), st));
                }
            }
        }
        // Grand Zig-Zag Gilded Stairway climbing the sheer cliff face (Y0 -> Y40) with lantern landings
        for (int step = 0; step <= 40; step++) {
            int sz = 72 - step;
            int sxCenter = (step < 20) ? (-12 + step) : (8 - (step - 20));
            for (int w = -8; w <= 8; w++) {
                for (int fy = Math.max(0, step - 4); fy <= step; fy++) {
                    BlockState st = (fy == step) ? ((Math.abs(w) == 8) ? pal.gold() : pal.trim()) : pal.rockDark();
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(sxCenter + w, fy, sz), st));
                }
                if (Math.abs(w) == 8 && step % 5 == 0 && !ruined) {
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(sxCenter + w, step + 1, sz), pal.standingLantern()));
                }
            }
        }

        // Colossal 5-Tier Cliffside Main Palace + 3-Tier Flanking Wing Palaces + Cloisters + Twin Cliff Pagodas
        ChineseArchitectureKit.addChineseHall(ops, origin, 0, 40, -40, 48, 24, 11, 5, pal, ruined, rand);
        ChineseArchitectureKit.addChineseHall(ops, origin, -76, 40, -4, 22, 15, 9, 3, pal, ruined, rand);
        ChineseArchitectureKit.addChineseHall(ops, origin, 76, 40, -4, 22, 15, 9, 3, pal, ruined, rand);
        ChineseArchitectureKit.addCoveredCloister(ops, origin, -48, 41, -20, -70, -16, pal, ruined, rand);
        ChineseArchitectureKit.addCoveredCloister(ops, origin, 48, 41, -20, 70, -16, pal, ruined, rand);
        ChineseArchitectureKit.addTallOctagonalTower(ops, origin, -94, 40, -56, 8, 5, pal, ruined, rand);
        ChineseArchitectureKit.addTallOctagonalTower(ops, origin, 94, 40, -56, 8, 5, pal, ruined, rand);

        // Colossal 110-Block Swooping Divine Dragon Sculpture coiling across the summit palace roof!
        ChineseArchitectureKit.addCoilingDragonSculpture(ops, origin, 0, 96, -40, 120, true,
                Blocks.PRISMARINE_BRICKS.defaultBlockState(), ModBlocks.HONGMENG_STONE.get().defaultBlockState(), Blocks.GOLD_BLOCK.defaultBlockState());

        BlockPos corePos = origin.offset(0, 44, -44);
        addNativeSectFacilities(ops, origin, corePos, origin.offset(0, 41, 6), origin.offset(-76, 43, -4), origin.offset(76, 43, -4), pal, true);

        AsyncStructureQueue.enqueue(level, ops, () -> finalizeSectEntitiesAndChests(
                level, corePos,
                new BlockPos[]{origin.offset(-12, 44, -50), origin.offset(12, 44, -50), origin.offset(-76, 43, -10), origin.offset(76, 43, -10)},
                new BlockPos[]{origin.offset(0, 44, -36), origin.offset(-16, 44, -36), origin.offset(16, 44, -36), origin.offset(-72, 43, 0), origin.offset(72, 43, 0),
                        origin.offset(-20, 41, 8), origin.offset(20, 41, 8), origin.offset(-14, 41, 18), origin.offset(14, 41, 18), origin.offset(0, 41, 20), origin.offset(-10, 41, 26), origin.offset(10, 41, 26)},
                true, ruined
        ));
    }

    // =========================================================================
    // STYLE #5 (SAINT REALM): 双塔御道圣门 (2x SCALE: ~260x260, 17x17 Chunks! Intact or Saint Ruins!)
    // 148-block vaulted axial stone causeway + four 68-block 6-tier octagonal twin pagodas + 5-tier summit sanctum!
    // =========================================================================
    public static void buildSaintStyle5TwinTowerSanctum(ServerLevel level, BlockPos origin, boolean ruined) {
        List<AsyncStructureQueue.BlockOp> ops = new ArrayList<>(270000);
        RandomSource rand = level.random;
        var pal = ChineseArchitectureKit.Palette.saint();

        // Monumental 148-block Axial Stone Bridge Causeway (dx:-18..18, dz:-40..+108, Y+4) with vaulted bridge piers & lantern balustrades
        for (int dx = -18; dx <= 18; dx++) {
            for (int dz = -40; dz <= 108; dz++) {
                boolean rim = (Math.abs(dx) == 18);
                boolean goldBorder = (Math.abs(dx) == 6);
                BlockState st = rim ? pal.trim() : (goldBorder ? pal.gold() : ((Math.abs(dx) <= 5) ? pal.jade() : pal.base()));
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, 4, dz), st));
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, 3, dz), pal.rockDark()));
                // Vaulted stone piers every 20 blocks underneath causeway
                if ((Math.abs(dz) % 20 <= 2) && (Math.abs(dx) >= 14 || Math.abs(dx) <= 2)) {
                    for (int dy = -6; dy <= 2; dy++) {
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, dy, dz), pal.rockDark()));
                    }
                }
                if (rim) {
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, 5, dz), pal.balustrade()));
                    if (Math.abs(dz) % 12 == 0 && !ruined) {
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, 6, dz), pal.chiseled()));
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, 7, dz), pal.standingLantern()));
                    }
                }
            }
        }
        // Grand North Sanctum Plaza (dx:-110..110, dz:-118..-28, Y+4)
        for (int dx = -110; dx <= 110; dx++) {
            for (int dz = -118; dz <= -28; dz++) {
                boolean rim = (Math.abs(dx) == 110 || dz == -118 || (dz == -28 && Math.abs(dx) > 18));
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, 4, dz), (Math.abs(dx) <= 10) ? pal.jade() : pal.base()));
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, 3, dz), pal.rockDark()));
                if (rim) ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, 5, dz), pal.balustrade()));
            }
        }

        // Four Towering 68-Block 6-Tier Octagonal Twin Pagodas flanking the Grand Causeway!
        ChineseArchitectureKit.addTallOctagonalTower(ops, origin, -40, 4, 72, 10, 6, pal, ruined, rand);
        ChineseArchitectureKit.addTallOctagonalTower(ops, origin, 40, 4, 72, 10, 6, pal, ruined, rand);
        ChineseArchitectureKit.addTallOctagonalTower(ops, origin, -44, 4, 12, 10, 6, pal, ruined, rand);
        ChineseArchitectureKit.addTallOctagonalTower(ops, origin, 44, 4, 12, 10, 6, pal, ruined, rand);

        // Colossal 5-Tier Saint Sanctum Main Hall + 3-Tier East/West Wing Palaces + Cloisters
        ChineseArchitectureKit.addChineseHall(ops, origin, 0, 6, -78, 52, 25, 11, 5, pal, ruined, rand);
        ChineseArchitectureKit.addChineseHall(ops, origin, -78, 4, -52, 22, 15, 9, 3, pal, ruined, rand);
        ChineseArchitectureKit.addChineseHall(ops, origin, 78, 4, -52, 22, 15, 9, 3, pal, ruined, rand);
        ChineseArchitectureKit.addCoveredCloister(ops, origin, -52, 5, -62, -72, -62, pal, ruined, rand);
        ChineseArchitectureKit.addCoveredCloister(ops, origin, 52, 5, -62, 72, -62, pal, ruined, rand);

        BlockPos corePos = origin.offset(0, 10, -82);
        addNativeSectFacilities(ops, origin, corePos, origin.offset(0, 5, -38), origin.offset(-78, 7, -52), origin.offset(78, 7, -52), pal, true);

        AsyncStructureQueue.enqueue(level, ops, () -> finalizeSectEntitiesAndChests(
                level, corePos,
                new BlockPos[]{origin.offset(-12, 10, -88), origin.offset(12, 10, -88), origin.offset(-78, 7, -58), origin.offset(78, 7, -58)},
                new BlockPos[]{origin.offset(0, 10, -74), origin.offset(-16, 10, -74), origin.offset(16, 10, -74), origin.offset(-74, 7, -48), origin.offset(74, 7, -48),
                        origin.offset(-18, 5, -34), origin.offset(18, 5, -34), origin.offset(-10, 5, 12), origin.offset(10, 5, 12), origin.offset(0, 5, 42), origin.offset(-10, 5, 86), origin.offset(10, 5, 86)},
                true, ruined
        ));
    }

    public static void buildIntactRealmSect(ServerLevel level, BlockPos center, boolean saintTier) {
        if (saintTier) buildSaintStyle4CliffDragonSect(level, center, false);
        else buildImmortalStyle1CloudWaterfallPalace(level, center);
    }

    public static void buildSaintRuinsMegaSect(ServerLevel level, BlockPos center) {
        buildSaintStyle4CliffDragonSect(level, center, true);
    }

    public static void spawnRealmBoss(ServerLevel level, BlockPos pos, boolean saintTier) {
        String name = saintTier ? "§d【圣墟古宗主】混沌道尊残魂" : "§6【仙界之主】九霄仙尊残魂";
        String tag = saintTier ? TAG_SAINT_BOSS : TAG_IMMORTAL_BOSS;
        NativeCultivatorSpawner.spawnCultivator(level, pos, saintTier, true, name, tag);
    }
}
