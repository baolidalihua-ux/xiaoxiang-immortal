package com.xiaoxiang.immortal.world;

import com.xiaoxiang.immortal.block.SpiritualCropBlock;
import com.xiaoxiang.immortal.compat.NativeCultivatorSpawner;
import com.xiaoxiang.immortal.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/**
 * v11.0.0 Six Classic Xianxia Exploration Landmarks with Lootr Reward Chests & Hidden Secret Chambers (隐藏密室):
 * - Immortal Realm: 古剑冢 (Sword Tomb), 丹仙洞府 (Alchemy Cave), 云海浮空仙亭 (Floating Pavilion + Island-Belly Vault)
 * - Saint Realm: 太古道碑祭坛 (Dao Monolith + Underground Crypt), 镇魔古塔 (Sealed Pagoda + Subterranean Seal Room), 混沌古亭 (Chaos Pavilion + Void Treasury)
 */
public class XianxiaLandmarkBuilder {
    private static final ResourceLocation IMMORTAL_REWARD = new ResourceLocation("xiaoxiang_immortal", "chests/immortal_sect_reward");
    private static final ResourceLocation SAINT_REWARD = new ResourceLocation("xiaoxiang_immortal", "chests/saint_sect_reward");
    private static final ResourceLocation SAINT_SCRIPTURE = new ResourceLocation("xiaoxiang_immortal", "chests/saint_scripture_reward");

    private static BlockState resolveBlock(String ns, String id, BlockState fallback) {
        Block b = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(ns, id));
        return (b != null && b != Blocks.AIR) ? b.defaultBlockState() : fallback;
    }

    private static void placeRewardChest(ServerLevel level, BlockPos pos, ResourceLocation tableId) {
        long seed = level.getSeed() ^ pos.asLong();
        level.setBlockAndUpdate(pos, Blocks.CHEST.defaultBlockState());
        if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
            chest.setLootTable(tableId, seed);
            chest.setChanged();
        }
        try {
            Class<?> lootr = Class.forName("com.xiaoxiang.cultivation.compat.LootrCompat");
            lootr.getMethod("convertTable", WorldGenLevel.class, BlockPos.class, ResourceLocation.class, long.class)
                    .invoke(null, level, pos, tableId, seed);
        } catch (Throwable ignored) {}
    }

    private static void addUndergroundSecretVault(
            List<AsyncStructureQueue.BlockOp> ops, BlockPos center, int depthY, int rad, int height,
            ChineseArchitectureKit.Palette pal, BlockState capBlock
    ) {
        // Vertical concealed shaft (filled with easy-to-dig cap at top & air below)
        for (int dy = -1; dy >= -depthY + height; dy--) {
            ops.add(new AsyncStructureQueue.BlockOp(center.offset(0, dy, 0), Blocks.AIR.defaultBlockState()));
        }
        ops.add(new AsyncStructureQueue.BlockOp(center, capBlock));

        // Secret chamber room
        int floorY = -depthY;
        for (int dx = -rad; dx <= rad; dx++) {
            for (int dz = -rad; dz <= rad; dz++) {
                for (int dy = 0; dy <= height; dy++) {
                    boolean wall = (Math.abs(dx) == rad || Math.abs(dz) == rad || dy == 0 || dy == height);
                    BlockState st;
                    if (!wall) {
                        st = Blocks.AIR.defaultBlockState();
                    } else if (dy == 0) {
                        st = (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) ? pal.jade() : pal.base();
                    } else if (Math.abs(dx) == rad && Math.abs(dz) == rad) {
                        st = (dy == height / 2) ? pal.light() : pal.pillar();
                    } else {
                        st = (dy == height) ? pal.trim() : pal.rockDark();
                    }
                    ops.add(new AsyncStructureQueue.BlockOp(center.offset(dx, floorY + dy, dz), st));
                }
            }
        }
    }

    // =========================================================================
    // 1. IMMORTAL REALM: 古剑冢 (Sword Tomb + Y-8 Hidden Sword-Scripture Vault)
    // =========================================================================
    public static void buildImmortalSwordTomb(ServerLevel level, BlockPos origin) {
        List<AsyncStructureQueue.BlockOp> ops = new ArrayList<>(8000);
        var pal = ChineseArchitectureKit.Palette.immortal();

        // Circular stone sword-tomb plaza (r=12)
        for (int dx = -12; dx <= 12; dx++) {
            for (int dz = -12; dz <= 12; dz++) {
                double d = Math.hypot(dx, dz);
                if (d <= 12.2) {
                    BlockState st = (d > 10.6) ? pal.trim() : ((d < 3.2) ? pal.jade() : pal.base());
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, 0, dz), st));
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, -1, dz), pal.rockDark()));
                    for (int dy = 1; dy <= 10; dy++) ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, dy, dz), Blocks.AIR.defaultBlockState()));
                }
            }
        }
        // Central Ancient Sword Stele + 4 Towering 14-Block Stone-Inlaid Giant Swords
        for (int dy = 1; dy <= 8; dy++) ops.add(new AsyncStructureQueue.BlockOp(origin.offset(0, dy, 0), dy == 8 ? pal.gold() : pal.chiseled()));
        for (int[] sp : new int[][]{{-7, -7}, {7, -7}, {-7, 7}, {7, 7}}) {
            for (int dy = 1; dy <= 11; dy++) {
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(sp[0], dy, sp[1]), dy >= 9 ? pal.gold() : pal.jade()));
            }
            // Crossguard
            for (int g = -2; g <= 2; g++) {
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(sp[0] + g, 9, sp[1]), pal.gold()));
            }
            ops.add(new AsyncStructureQueue.BlockOp(origin.offset(sp[0], 12, sp[1]), pal.light()));
        }

        // Hidden Secret Chamber at Y-8 directly beneath the central Sword Stele!
        addUndergroundSecretVault(ops, origin, 8, 5, 4, pal, Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState());
        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(0, -7, -4), resolveBlock("primordial_xiaoxiang_bridge", "celestial_ore", pal.jade())));

        AsyncStructureQueue.enqueue(level, ops, () -> {
            placeRewardChest(level, origin.offset(0, 1, 3), IMMORTAL_REWARD);
            placeRewardChest(level, origin.offset(-2, -7, 0), IMMORTAL_REWARD);
            placeRewardChest(level, origin.offset(2, -7, 0), IMMORTAL_REWARD);
            NativeCultivatorSpawner.spawnCultivator(level, origin.offset(4, 1, 2), false, false, "§b古剑冢护剑散仙", null, false);
        });
    }

    // =========================================================================
    // 2. IMMORTAL REALM: 丹仙洞府 (Alchemy Cave + Hidden False-Wall Herb Vault)
    // =========================================================================
    public static void buildImmortalAlchemyCave(ServerLevel level, BlockPos origin) {
        List<AsyncStructureQueue.BlockOp> ops = new ArrayList<>(12000);
        RandomSource rand = level.random;
        var pal = ChineseArchitectureKit.Palette.immortal();

        // Main Cave Pavilion (17x13) + Hidden Rear Secret Chamber behind false wall (z=-7..-12)
        ChineseArchitectureKit.addChineseHall(ops, origin, 0, 0, 0, 8, 6, 6, 2, pal, false, rand);
        // Secret back chamber behind the rear wall of the pavilion
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -12; dz <= -7; dz++) {
                for (int dy = 0; dy <= 5; dy++) {
                    boolean shell = (Math.abs(dx) == 5 || dz == -12 || dy == 0 || dy == 5);
                    BlockState st = shell ? ((dy == 0) ? pal.jade() : pal.rockDark()) : Blocks.AIR.defaultBlockState();
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, dy + 2, dz), st));
                }
            }
        }
        // Subtle clue lantern on the false wall
        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(0, 4, -6), pal.standingLantern()));

        // Courtyard Celestial Spirit Field with Immortal Lotus
        BlockState sf = ModBlocks.CELESTIAL_SPIRIT_FIELD.get().defaultBlockState();
        BlockState lotus = ModBlocks.IMMORTAL_LOTUS_CROP.get().defaultBlockState().setValue(SpiritualCropBlock.AGE, 3);
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = 10; dz <= 14; dz++) {
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, 0, dz), sf));
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, 1, dz), lotus));
            }
        }
        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(0, 3, 0), resolveBlock("xiaoxiang_cultivation", "alchemy_core", Blocks.CAULDRON.defaultBlockState())));

        AsyncStructureQueue.enqueue(level, ops, () -> {
            placeRewardChest(level, origin.offset(4, 3, 0), IMMORTAL_REWARD);
            placeRewardChest(level, origin.offset(-2, 3, -10), IMMORTAL_REWARD);
            placeRewardChest(level, origin.offset(2, 3, -10), IMMORTAL_REWARD);
            NativeCultivatorSpawner.spawnCultivator(level, origin.offset(-3, 3, 2), false, false, "§b丹仙洞府主人", null, false);
        });
    }

    // =========================================================================
    // 3. IMMORTAL REALM: 云海浮空仙亭 (Floating Pavilion + Hollow Island-Belly Secret Vault)
    // =========================================================================
    public static void buildImmortalFloatingPavilionWithVault(ServerLevel level, BlockPos origin) {
        List<AsyncStructureQueue.BlockOp> ops = new ArrayList<>(14000);
        var pal = ChineseArchitectureKit.Palette.immortal();
        ChineseArchitectureKit.addFloatingWaterfallPavilion(ops, origin, 0, 22, 0, pal, false, level.random);
        // Carve hollow secret room inside the floating island belly (Y+10..Y+15)
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                for (int dy = 11; dy <= 15; dy++) {
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, dy, dz), dy == 11 ? pal.jade() : Blocks.AIR.defaultBlockState()));
                }
            }
        }
        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(0, 15, 0), pal.light()));

        AsyncStructureQueue.enqueue(level, ops, () -> {
            placeRewardChest(level, origin.offset(0, 24, 0), IMMORTAL_REWARD);
            placeRewardChest(level, origin.offset(0, 12, 0), IMMORTAL_REWARD);
            NativeCultivatorSpawner.spawnCultivator(level, origin.offset(2, 24, 0), false, false, "§b云海仙亭隐士", null, false);
        });
    }

    // =========================================================================
    // 4. SAINT REALM: 太古道碑祭坛 (22-Block Dao Monolith + Y-10 Underground Saint Dao Crypt)
    // =========================================================================
    public static void buildSaintDaoMonolith(ServerLevel level, BlockPos origin) {
        List<AsyncStructureQueue.BlockOp> ops = new ArrayList<>(10000);
        var pal = ChineseArchitectureKit.Palette.saint();

        for (int dx = -13; dx <= 13; dx++) {
            for (int dz = -13; dz <= 13; dz++) {
                double d = Math.hypot(dx, dz);
                if (d <= 13.2) {
                    BlockState st = (d > 11.4) ? pal.gold() : ((Math.abs(d - 6.0) < 1.0) ? pal.jade() : pal.base());
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, 0, dz), st));
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, -1, dz), pal.rockDark()));
                    for (int dy = 1; dy <= 12; dy++) ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, dy, dz), Blocks.AIR.defaultBlockState()));
                }
            }
        }
        // Towering 22-block Hongmeng Dao Monolith at center
        for (int dy = 1; dy <= 22; dy++) {
            for (int ox = -2; ox <= 2; ox++) {
                for (int oz = -1; oz <= 1; oz++) {
                    boolean edge = Math.abs(ox) == 2 || dy == 22;
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(ox, dy, oz), edge ? pal.gold() : (dy % 4 == 0 ? pal.jade() : pal.rockDark())));
                }
            }
        }
        // Four soul-lantern pillars
        for (int[] c : new int[][]{{-8, -8}, {8, -8}, {-8, 8}, {8, 8}}) {
            for (int dy = 1; dy <= 7; dy++) ops.add(new AsyncStructureQueue.BlockOp(origin.offset(c[0], dy, c[1]), pal.pillar()));
            ops.add(new AsyncStructureQueue.BlockOp(origin.offset(c[0], 8, c[1]), pal.standingLantern()));
        }

        // Deep Hidden Saint Dao Crypt at Y-10 directly beneath the Monolith!
        addUndergroundSecretVault(ops, origin.offset(0, 0, 3), 10, 6, 5, pal, Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState());
        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(0, -9, -2), resolveBlock("primordial_xiaoxiang_bridge", "primordial_lode", pal.jade())));

        AsyncStructureQueue.enqueue(level, ops, () -> {
            placeRewardChest(level, origin.offset(0, 1, 5), SAINT_REWARD);
            placeRewardChest(level, origin.offset(-3, -9, 3), SAINT_SCRIPTURE);
            placeRewardChest(level, origin.offset(3, -9, 3), SAINT_SCRIPTURE);
            NativeCultivatorSpawner.spawnCultivator(level, origin.offset(5, 1, 2), true, false, "§d太古道碑守碑残魂", null, false);
        });
    }

    // =========================================================================
    // 5. SAINT REALM: 镇魔古塔 (3-Tier Octagonal Pagoda + Y-7 Sealed Subterranean Chamber)
    // =========================================================================
    public static void buildSaintSealedTower(ServerLevel level, BlockPos origin) {
        List<AsyncStructureQueue.BlockOp> ops = new ArrayList<>(18000);
        var pal = ChineseArchitectureKit.Palette.saint();

        ChineseArchitectureKit.addTallOctagonalTower(ops, origin, 0, 0, 0, 7, 3, pal, false, level.random);
        // Hidden Demon-Sealing Chamber beneath tower floor at Y-7
        addUndergroundSecretVault(ops, origin, 7, 6, 4, pal, Blocks.GILDED_BLACKSTONE.defaultBlockState());
        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(0, -6, -4), resolveBlock("primordial_xiaoxiang_bridge", "primordial_lode", pal.jade())));

        AsyncStructureQueue.enqueue(level, ops, () -> {
            placeRewardChest(level, origin.offset(0, 17, 0), SAINT_REWARD);
            placeRewardChest(level, origin.offset(0, -6, 0), SAINT_SCRIPTURE);
            NativeCultivatorSpawner.spawnCultivator(level, origin.offset(0, -6, 3), true, false, "§5镇魔塔底封印魔尊", null, false);
        });
    }

    // =========================================================================
    // 6. SAINT REALM: 混沌古亭 (Ruined Chaos Pavilion + Y-6 Hidden Void Treasury)
    // =========================================================================
    public static void buildSaintChaosPavilion(ServerLevel level, BlockPos origin) {
        List<AsyncStructureQueue.BlockOp> ops = new ArrayList<>(9000);
        var pal = ChineseArchitectureKit.Palette.saint();

        ChineseArchitectureKit.addChineseHall(ops, origin, 0, 0, 0, 7, 7, 6, 2, pal, true, level.random);
        // Surrounding Primordial Chaos Spirit Field patch
        BlockState pf = ModBlocks.PRIMORDIAL_SPIRIT_FIELD.get().defaultBlockState();
        BlockState herb = ModBlocks.HONGMENG_HERB_CROP.get().defaultBlockState().setValue(SpiritualCropBlock.AGE, 3);
        for (int dx = -3; dx <= 3; dx++) {
            ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, 0, 11), pf));
            ops.add(new AsyncStructureQueue.BlockOp(origin.offset(dx, 1, 11), herb));
        }
        // Hidden Void Treasury at Y-6
        addUndergroundSecretVault(ops, origin, 6, 5, 4, pal, Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());

        AsyncStructureQueue.enqueue(level, ops, () -> {
            placeRewardChest(level, origin.offset(0, 3, 0), SAINT_REWARD);
            placeRewardChest(level, origin.offset(-2, -5, 0), SAINT_REWARD);
            placeRewardChest(level, origin.offset(2, -5, 0), SAINT_SCRIPTURE);
        });
    }
}
