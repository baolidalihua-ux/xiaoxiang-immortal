package com.xiaoxiang.immortal.world;

import com.xiaoxiang.immortal.block.SpiritualCropBlock;
import com.xiaoxiang.immortal.compat.NativeCultivatorSpawner;
import com.xiaoxiang.immortal.compat.PrimordialLootCatalog;
import com.xiaoxiang.immortal.registry.ModBlocks;
import com.xiaoxiang.immortal.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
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
 * v5.0.0 Majestic Chinese Xianxia Architecture Builder:
 * - Floating Waterfall Jade Pavilion (悬空飞瀑重檐玉亭)
 * - Terraced Three-Tier Mountain Immortal / Saint Sect Complex (依山三重天宏伟仙宗/圣宗 & 圣墟古宗废墟)
 *   with sculpted mountain peaks, curved flying-eaves palaces, ascending grand stairways,
 *   3-tier scripture pagoda, floating waterfall pavilion, alchemy gardens, hybrid native loot chests,
 *   and genuine realm-appropriate Xiaoxiang Cultivation NPCs.
 */
public class RealmStructureBuilder {
    public static final String TAG_IMMORTAL_BOSS = "xiaoxiang_immortal_boss";
    public static final String TAG_SAINT_BOSS = "xiaoxiang_saint_boss";

    private static final ResourceLocation NATIVE_IMMORTAL_LOOT = new ResourceLocation("xiaoxiang_cultivation", "chests/secret_immortal");
    private static final ResourceLocation NATIVE_LINGJIE_LOOT = new ResourceLocation("xiaoxiang_cultivation", "chests/lingjie_wayfarer");

    public static ItemStack randomSaintScripture(RandomSource rand) {
        Item[] pool = {
                ModItems.TAICHU_STAR_SCRIPTURE.get(),
                ModItems.HONGMENG_THUNDER_SCRIPTURE.get(),
                ModItems.HUNYUAN_IMMORTAL_SCRIPTURE.get()
        };
        return new ItemStack(pool[rand.nextInt(pool.length)]);
    }

    private static BlockState resolveNativeBlockOr(String id, BlockState fallback) {
        Block b = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("xiaoxiang_cultivation", id));
        return (b != null && b != Blocks.AIR) ? b.defaultBlockState() : fallback;
    }

    private static void fillHybridChest(ServerLevel level, BlockPos chestPos, boolean saintTier, boolean guaranteedScripture) {
        level.setBlockAndUpdate(chestPos, Blocks.CHEST.defaultBlockState());
        if (!(level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest)) return;

        RandomSource rand = level.random;
        int slot = 0;

        ResourceLocation tableId = (saintTier || rand.nextBoolean()) ? NATIVE_IMMORTAL_LOOT : NATIVE_LINGJIE_LOOT;
        LootTable table = level.getServer().getLootData().getLootTable(tableId);
        if (table != LootTable.EMPTY) {
            LootParams params = new LootParams.Builder(level)
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(chestPos))
                    .create(LootContextParamSets.CHEST);
            for (ItemStack stack : table.getRandomItems(params)) {
                if (slot < 16 && !stack.isEmpty()) chest.setItem(slot++, stack);
            }
        }

        if (saintTier) {
            if ((guaranteedScripture || rand.nextFloat() < 0.35f) && slot < 27) chest.setItem(slot++, randomSaintScripture(rand));
            addIfSpace(chest, slot++, PrimordialLootCatalog.resolveItem(PrimordialLootCatalog.DIVINE_STONE, 2 + rand.nextInt(3)));
            addIfSpace(chest, slot++, PrimordialLootCatalog.resolveItem(PrimordialLootCatalog.PRIMORDIAL_STONE, 1 + rand.nextInt(2)));
            addIfSpace(chest, slot++, PrimordialLootCatalog.randomSaintMaterial(rand));
            addIfSpace(chest, slot++, new ItemStack(ModItems.HONGMENG_SAINT_PILL.get(), 1 + rand.nextInt(2)));
            addIfSpace(chest, slot++, new ItemStack(ModItems.HONGMENG_HERB_SEEDS.get(), 2 + rand.nextInt(3)));
        } else {
            addIfSpace(chest, slot++, PrimordialLootCatalog.resolveItem(PrimordialLootCatalog.CELESTIAL_STONE, 1 + rand.nextInt(3)));
            if (rand.nextFloat() < 0.65f) addIfSpace(chest, slot++, PrimordialLootCatalog.resolveItem(PrimordialLootCatalog.DIVINE_STONE, 1 + rand.nextInt(2)));
            addIfSpace(chest, slot++, PrimordialLootCatalog.randomImmortalMaterial(rand));
            addIfSpace(chest, slot++, new ItemStack(ModItems.NINE_TURN_IMMORTAL_PILL.get(), 1 + rand.nextInt(2)));
            addIfSpace(chest, slot++, new ItemStack(ModItems.IMMORTAL_LOTUS_SEEDS.get(), 2 + rand.nextInt(3)));
        }
    }

    private static void addIfSpace(ChestBlockEntity chest, int slot, ItemStack stack) {
        if (slot < 27 && !stack.isEmpty()) chest.setItem(slot, stack);
    }

    public static void buildGrandArrivalPlatform(ServerLevel level, BlockPos center, boolean saintTier) {
        ChineseArchitectureKit.Palette pal = saintTier ? ChineseArchitectureKit.Palette.saint() : ChineseArchitectureKit.Palette.immortal();
        List<AsyncStructureQueue.BlockOp> ops = new ArrayList<>();
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                double d = Math.hypot(dx, dz);
                if (d <= 6.2) {
                    BlockState st = (d > 5.0) ? pal.trim() : (d < 2.2 ? pal.gold() : pal.jade());
                    ops.add(new AsyncStructureQueue.BlockOp(center.offset(dx, 0, dz), st));
                    for (int dy = 1; dy <= 7; dy++) ops.add(new AsyncStructureQueue.BlockOp(center.offset(dx, dy, dz), Blocks.AIR.defaultBlockState()));
                }
            }
        }
        for (int[] c : new int[][]{{-4, -4}, {4, -4}, {-4, 4}, {4, 4}}) {
            for (int dy = 1; dy <= 6; dy++) ops.add(new AsyncStructureQueue.BlockOp(center.offset(c[0], dy, c[1]), pal.pillar()));
            ops.add(new AsyncStructureQueue.BlockOp(center.offset(c[0], 7, c[1]), pal.light()));
        }
        AsyncStructureQueue.enqueue(level, ops, null);
    }

    /**
     * Standalone Floating Waterfall Jade Pavilion (悬空飞瀑重檐玉亭) perched 16 blocks above ground!
     */
    public static void buildGrandImmortalPavilion(ServerLevel level, BlockPos base, boolean intact) {
        List<AsyncStructureQueue.BlockOp> ops = new ArrayList<>(6000);
        ChineseArchitectureKit.Palette pal = ChineseArchitectureKit.Palette.immortal();
        ChineseArchitectureKit.addFloatingWaterfallPavilion(ops, base, 0, 16, 0, pal, !intact, level.random);
        AsyncStructureQueue.enqueue(level, ops, () -> {
            fillHybridChest(level, base.offset(0, 18, 0), false, false);
            if (intact) {
                NativeCultivatorSpawner.spawnCultivator(level, base.offset(2, 18, 0), false, false, "§b仙亭散修", null);
                NativeCultivatorSpawner.spawnCultivator(level, base.offset(-2, 18, 0), false, false, "§e护亭金仙", null);
            }
        });
    }

    /**
     * Majestic Three-Tier Terraced Mountain Sect Complex (依山三重天宏伟宗门 / 圣墟巨型废弃古宗):
     * Spans ~80x80 core + flanking mountain peaks (~100x100 total footprint, 52+ blocks tall!).
     */
    public static void buildMegaSectComplex(ServerLevel level, BlockPos origin, boolean saintTier, boolean ruined) {
        List<AsyncStructureQueue.BlockOp> ops = new ArrayList<>(65000);
        RandomSource rand = level.random;
        ChineseArchitectureKit.Palette pal = saintTier ? ChineseArchitectureKit.Palette.saint() : ChineseArchitectureKit.Palette.immortal();
        BlockState herbState = (saintTier ? ModBlocks.HONGMENG_HERB_CROP.get() : ModBlocks.IMMORTAL_LOTUS_CROP.get())
                .defaultBlockState().setValue(SpiritualCropBlock.AGE, 3);

        // 1. Sculpt Majestic Mountain Peaks behind & flanking the sect (Main Peak +40 tall!)
        int[][] peaks = {
                {0, -34, 30, 42},    // Summit Main Peak
                {-34, -22, 22, 32},  // Left Guardian Peak
                {34, -20, 21, 30},   // Right Guardian Peak
                {-36, 12, 16, 20},   // Foreground Left Crag
                {36, 14, 15, 19}     // Foreground Right Crag
        };
        for (int x = -44; x <= 44; x++) {
            for (int z = -44; z <= 40; z++) {
                double h = 0.0;
                for (int[] pk : peaks) {
                    double d = Math.hypot(x - pk[0], z - pk[1]);
                    if (d < pk[2]) {
                        h = Math.max(h, pk[3] * Math.pow(1.0 - d / pk[2], 1.35));
                    }
                }
                int ih = (int) Math.round(h);
                if (ih > 0) {
                    for (int y = Math.max(0, ih - 5); y <= ih; y++) {
                        BlockState st = (y == ih && ih < 28) ? pal.grass() : (((x + z + y) % 3 == 0) ? pal.rockDark() : pal.rock());
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(x, y, z), st));
                    }
                }
            }
        }

        // 2. Tier 1 (Y+2): Grand Lower Martial Plaza with Bagua Jade Inlay (x:-20..20, z:6..32)
        for (int x = -20; x <= 20; x++) {
            for (int z = 6; z <= 32; z++) {
                for (int y = 0; y <= 2; y++) {
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(x, y, z), y == 2 ? pal.base() : pal.rockDark()));
                }
                for (int y = 3; y <= 14; y++) {
                    BlockPos p = origin.offset(x, y, z);
                    if (!level.isEmptyBlock(p)) ops.add(new AsyncStructureQueue.BlockOp(p, Blocks.AIR.defaultBlockState()));
                }
                double d = Math.hypot(x, z - 19);
                if (d <= 2.4) ops.add(new AsyncStructureQueue.BlockOp(origin.offset(x, 2, z), pal.gold()));
                else if (d >= 5.5 && d <= 7.2) ops.add(new AsyncStructureQueue.BlockOp(origin.offset(x, 2, z), pal.jade()));
            }
        }
        // Grand 4-Pillar Curved-Roof Mountain Gate (z=+31)
        for (int gx : new int[]{-6, -2, 2, 6}) {
            for (int y = 3; y <= 11; y++) ops.add(new AsyncStructureQueue.BlockOp(origin.offset(gx, y, 31), pal.pillar()));
        }
        ChineseArchitectureKit.addCurvedXieshanRoof(ops, origin, 0, 12, 31, 8, 3, 4, pal, ruined, rand);
        // Flanking Wing Halls on Tier 1
        ChineseArchitectureKit.addChineseHall(ops, origin, -18, 2, 18, 6, 4, 5, 2, pal, ruined, rand);
        ChineseArchitectureKit.addChineseHall(ops, origin, 18, 2, 18, 6, 4, 5, 2, pal, ruined, rand);

        // 3. Grand Ascending Jade Stairway from Tier 1 (Y+2, z=6) to Tier 2 (Y+12, z=-4)
        for (int step = 0; step <= 10; step++) {
            int sy = 2 + step;
            int sz = 6 - step;
            for (int x = -5; x <= 5; x++) {
                for (int fy = 1; fy <= sy; fy++) {
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(x, fy, sz), fy == sy ? pal.base() : pal.rockDark()));
                }
                if (Math.abs(x) == 5) ops.add(new AsyncStructureQueue.BlockOp(origin.offset(x, sy + 1, sz), pal.trim()));
            }
        }

        // 4. Tier 2 (Y+12): Mid-Mountain Terrace + Central Pavilion + East 3-Tier Scripture Pagoda + West Floating Waterfall Pavilion!
        for (int x = -16; x <= 16; x++) {
            for (int z = -14; z <= -3; z++) {
                for (int y = 7; y <= 12; y++) {
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(x, y, z), y == 12 ? pal.base() : pal.rockDark()));
                }
            }
        }
        ChineseArchitectureKit.addChineseHall(ops, origin, 0, 12, -8, 7, 4, 5, 2, pal, ruined, rand);

        // East 3-Tier Scripture Pagoda perched on cliff (x=+22, y=+13, z=-7)
        ChineseArchitectureKit.addChineseHall(ops, origin, 22, 13, -7, 5, 5, 5, 3, pal, ruined, rand);
        for (int dz = -9; dz <= -5; dz++) {
            for (int dy = 14; dy <= 17; dy++) ops.add(new AsyncStructureQueue.BlockOp(origin.offset(25, dy, dz), Blocks.BOOKSHELF.defaultBlockState()));
        }

        // West Floating Waterfall Jade Pavilion Island (x=-26, topY=+14, z=-5) connected by jade bridge!
        ChineseArchitectureKit.addFloatingWaterfallPavilion(ops, origin, -26, 14, -5, pal, ruined, rand);
        for (int bx = -18; bx <= -15; bx++) {
            for (int bz = -7; bz <= -3; bz++) {
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(bx, 13, bz), pal.base()));
                if (bz == -7 || bz == -3) ops.add(new AsyncStructureQueue.BlockOp(origin.offset(bx, 14, bz), pal.pillar()));
            }
        }

        // Native Xiaoxiang Sect Facilities (宗门核心、任务板、仙品阵盘、聚灵阵旗、护宗大阵旗、炼丹炉核心、炼器炉核心、法术台、符箓台、仙品灵田、蒲团!)
        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(0, 25, -27), resolveNativeBlockOr("sect_core", pal.gold())));
        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(0, 3, 24), resolveNativeBlockOr("sect_task_board", Blocks.LECTERN.defaultBlockState())));
        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(0, 3, 19), resolveNativeBlockOr("immortal_formation_core_plate", pal.jade())));
        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(-5, 3, 19), resolveNativeBlockOr("immortal_qi_gathering_flag", pal.light())));
        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(5, 3, 19), resolveNativeBlockOr("immortal_sect_protection_flag", pal.light())));
        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(0, 3, 14), resolveNativeBlockOr("immortal_spirit_vein_core", pal.jade())));
        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(0, 13, -6), resolveNativeBlockOr("spirit_vein_spring", pal.jade())));
        // East Wing: Refining Core & Spell/Talisman Tables + Cushions
        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(18, 3, 18), resolveNativeBlockOr("refining_core", Blocks.ANVIL.defaultBlockState())));
        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(21, 14, -7), resolveNativeBlockOr("spell_table", Blocks.ENCHANTING_TABLE.defaultBlockState())));
        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(23, 14, -7), resolveNativeBlockOr("talisman_table", Blocks.CARTOGRAPHY_TABLE.defaultBlockState())));
        for (int cx = -3; cx <= 3; cx += 2) {
            ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx, 13, -10), resolveNativeBlockOr("cushion", Blocks.RED_CARPET.defaultBlockState())));
        }
        // West Wing: Native Alchemy Core & Immortal Spirit Field Herb Garden!
        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(-18, 3, 18), resolveNativeBlockOr("alchemy_core", Blocks.CAULDRON.defaultBlockState())));
        BlockState spiritField = resolveNativeBlockOr("immortal_spirit_field", Blocks.FARMLAND.defaultBlockState());
        for (int dx = -19; dx <= -13; dx++) {
            for (int dz = 24; dz <= 29; dz++) {
                if (dx == -16 && dz == 26) ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, 2, dz), Blocks.WATER.defaultBlockState()));
                else if (!ruined || rand.nextFloat() < 0.6f) {
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, 2, dz), spiritField));
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, 3, dz), herbState));
                }
            }
        }

        // 5. Upper Sky-Stairway from Tier 2 (Y+12, z=-14) to Tier 3 Summit (Y+24, z=-25)
        for (int step = 0; step <= 11; step++) {
            int sy = 13 + step;
            int sz = -14 - step;
            for (int x = -4; x <= 4; x++) {
                for (int fy = 9; fy <= sy; fy++) {
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(x, fy, sz), fy == sy ? pal.base() : pal.rockDark()));
                }
                if (Math.abs(x) == 4) ops.add(new AsyncStructureQueue.BlockOp(origin.offset(x, sy + 1, sz), pal.gold()));
            }
        }

        // 6. Tier 3 Summit (Y+24): Towering 3-Tier Curved Flying-Eaves Lingxiao Main Palace on the Mountain Peak!
        for (int x = -14; x <= 14; x++) {
            for (int z = -34; z <= -23; z++) {
                for (int y = 18; y <= 24; y++) {
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(x, y, z), y == 24 ? pal.base() : pal.rockDark()));
                }
            }
        }
        ChineseArchitectureKit.addChineseHall(ops, origin, 0, 24, -28, 10, 5, 6, 3, pal, ruined, rand);

        // 7. Spirit Cherry Trees framing the terraced plazas
        int[][] trees = {{-12, 3, 27}, {12, 3, 27}, {-13, 3, 9}, {13, 3, 9}, {-12, 13, -5}, {12, 13, -5}};
        for (int[] t : trees) {
            ChineseArchitectureKit.addSpiritTree(ops, origin, t[0], t[1], t[2], pal);
        }

        // Enqueue asynchronous build + post-build hybrid chests & native NPCs
        AsyncStructureQueue.enqueue(level, ops, () -> {
            fillHybridChest(level, origin.offset(-3, 25, -30), saintTier, saintTier);
            fillHybridChest(level, origin.offset(3, 25, -30), saintTier, saintTier);
            fillHybridChest(level, origin.offset(22, 14, -7), saintTier, saintTier);
            fillHybridChest(level, origin.offset(-26, 16, -5), saintTier, false);
            fillHybridChest(level, origin.offset(0, 13, -8), saintTier, false);
            fillHybridChest(level, origin.offset(18, 3, 18), saintTier, false);

            if (ruined) {
                NativeCultivatorSpawner.spawnCultivator(level, origin.offset(0, 25, -26), saintTier, true,
                        saintTier ? "§d【圣墟古宗主】混沌道尊残魂" : "§6【古仙宗残魂】九霄仙尊",
                        saintTier ? TAG_SAINT_BOSS : TAG_IMMORTAL_BOSS);
            } else {
                String pre = saintTier ? "§d圣宗" : "§b仙宗";
                NativeCultivatorSpawner.spawnCultivator(level, origin.offset(0, 25, -26), saintTier, false, pre + "宗主", null);
                NativeCultivatorSpawner.spawnCultivator(level, origin.offset(-5, 25, -26), saintTier, false, pre + "大长老", null);
                NativeCultivatorSpawner.spawnCultivator(level, origin.offset(5, 25, -26), saintTier, false, pre + "护法长老", null);
                NativeCultivatorSpawner.spawnCultivator(level, origin.offset(20, 14, -6), saintTier, false, pre + "藏经阁主", null);
                NativeCultivatorSpawner.spawnCultivator(level, origin.offset(-25, 16, -5), saintTier, false, pre + "玉亭剑仙", null);
                NativeCultivatorSpawner.spawnCultivator(level, origin.offset(0, 13, -6), saintTier, false, pre + "执法长老", null);
                NativeCultivatorSpawner.spawnCultivator(level, origin.offset(-16, 3, 18), saintTier, false, pre + "丹堂堂主", null);
                NativeCultivatorSpawner.spawnCultivator(level, origin.offset(16, 3, 18), saintTier, false, pre + "外门长老", null);
                NativeCultivatorSpawner.spawnCultivator(level, origin.offset(-5, 3, 18), saintTier, false, pre + "核心真传", null);
                NativeCultivatorSpawner.spawnCultivator(level, origin.offset(5, 3, 18), saintTier, false, pre + "核心真传", null);
                NativeCultivatorSpawner.spawnCultivator(level, origin.offset(-4, 3, 29), saintTier, false, pre + "山门护卫", null);
                NativeCultivatorSpawner.spawnCultivator(level, origin.offset(4, 3, 29), saintTier, false, pre + "山门护卫", null);
            }
        });
    }

    public static void buildIntactRealmSect(ServerLevel level, BlockPos center, boolean saintTier) {
        buildMegaSectComplex(level, center, saintTier, false);
    }

    public static void buildSaintRuinsMegaSect(ServerLevel level, BlockPos center) {
        buildMegaSectComplex(level, center, true, true);
    }

    public static void spawnRealmBoss(ServerLevel level, BlockPos pos, boolean saintTier) {
        String name = saintTier ? "§d【圣墟古宗主】混沌道尊残魂" : "§6【仙界之主】九霄仙尊残魂";
        String tag = saintTier ? TAG_SAINT_BOSS : TAG_IMMORTAL_BOSS;
        NativeCultivatorSpawner.spawnCultivator(level, pos, saintTier, true, name, tag);
    }
}
