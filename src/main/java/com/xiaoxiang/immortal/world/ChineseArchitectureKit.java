package com.xiaoxiang.immortal.world;

import com.xiaoxiang.immortal.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * Procedural Chinese Xianxia architectural primitives:
 * - Curved flying-eaves Xieshan roofs (曲面反宇飞檐歇山顶 + 鎏金螭吻翘角)
 * - Multi-tier crimson-pillar halls on white-jade podiums
 * - Floating rocky cone islands with cascading waterfalls & octagonal jade pavilions
 * - Cherry blossom & spirit trees
 */
public class ChineseArchitectureKit {

    public record Palette(
            BlockState rock, BlockState rockDark, BlockState grass,
            BlockState base, BlockState trim, BlockState wall,
            BlockState pillar, BlockState window, BlockState roof,
            BlockState gold, BlockState jade, BlockState water,
            BlockState blossom, BlockState light
    ) {
        public static Palette immortal() {
            return new Palette(
                    Blocks.STONE.defaultBlockState(),
                    Blocks.ANDESITE.defaultBlockState(),
                    Blocks.GRASS_BLOCK.defaultBlockState(),
                    Blocks.SMOOTH_QUARTZ.defaultBlockState(),
                    Blocks.QUARTZ_BRICKS.defaultBlockState(),
                    Blocks.WHITE_CONCRETE.defaultBlockState(),
                    Blocks.CRIMSON_STEM.defaultBlockState(),
                    Blocks.OCHRE_FROGLIGHT.defaultBlockState(),
                    Blocks.DARK_PRISMARINE.defaultBlockState(),
                    Blocks.GOLD_BLOCK.defaultBlockState(),
                    ModBlocks.IMMORTAL_JADE_BLOCK.get().defaultBlockState(),
                    Blocks.WATER.defaultBlockState(),
                    Blocks.CHERRY_LEAVES.defaultBlockState(),
                    Blocks.SEA_LANTERN.defaultBlockState()
            );
        }

        public static Palette saint() {
            return new Palette(
                    Blocks.DEEPSLATE.defaultBlockState(),
                    Blocks.BLACKSTONE.defaultBlockState(),
                    Blocks.CRYING_OBSIDIAN.defaultBlockState(),
                    Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(),
                    Blocks.GILDED_BLACKSTONE.defaultBlockState(),
                    Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState(),
                    Blocks.PURPUR_PILLAR.defaultBlockState(),
                    Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState(),
                    Blocks.PURPUR_BLOCK.defaultBlockState(),
                    Blocks.GOLD_BLOCK.defaultBlockState(),
                    ModBlocks.HONGMENG_STONE.get().defaultBlockState(),
                    Blocks.WATER.defaultBlockState(),
                    Blocks.AMETHYST_BLOCK.defaultBlockState(),
                    Blocks.END_ROD.defaultBlockState()
            );
        }
    }

    public static void addCurvedXieshanRoof(
            List<AsyncStructureQueue.BlockOp> ops, BlockPos origin,
            int cx, int baseY, int cz, int halfW, int halfD, int height,
            Palette pal, boolean ruined, RandomSource rand
    ) {
        for (int layer = 0; layer <= height; layer++) {
            double t = layer / (double) Math.max(1, height);
            int curW = Math.max(1, (int) Math.round(halfW * (1.0 - 0.72 * Math.pow(t, 0.78))));
            int curD = Math.max(0, (int) Math.round(halfD * (1.0 - 0.82 * Math.pow(t, 0.78))));

            for (int dx = -curW; dx <= curW; dx++) {
                for (int dz = -curD; dz <= curD; dz++) {
                    boolean isShell = (Math.abs(dx) >= curW - 1 || Math.abs(dz) >= curD - 1 || layer == height);
                    if (!isShell) continue;
                    if (ruined && layer >= 1 && rand.nextFloat() < 0.28f) continue;

                    int cornerLift = 0;
                    if (layer <= 2 && Math.abs(dx) >= curW - 1 && Math.abs(dz) >= curD - 1) {
                        cornerLift = (Math.abs(dx) == curW && Math.abs(dz) == curD) ? 2 : 1;
                    }
                    boolean isRidge = (layer == height) || (cornerLift == 2) || (Math.abs(dx) == curW && Math.abs(dz) == curD);
                    ops.add(new AsyncStructureQueue.BlockOp(
                            origin.offset(cx + dx, baseY + layer + cornerLift, cz + dz),
                            isRidge ? pal.gold() : pal.roof()
                    ));
                }
            }
        }
        int topW = Math.max(1, (int) Math.round(halfW * 0.28));
        if (!ruined) {
            ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx - topW, baseY + height + 1, cz), pal.gold()));
            ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + topW, baseY + height + 1, cz), pal.gold()));
        }
    }

    public static void addChineseHall(
            List<AsyncStructureQueue.BlockOp> ops, BlockPos origin,
            int cx, int baseY, int cz, int halfW, int halfD, int wallH, int tiers,
            Palette pal, boolean ruined, RandomSource rand
    ) {
        // White-jade / stone podium & balustrade
        for (int dx = -halfW - 1; dx <= halfW + 1; dx++) {
            for (int dz = -halfD - 1; dz <= halfD + 1; dz++) {
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, baseY, cz + dz), pal.base()));
                if (Math.abs(dx) == halfW + 1 || Math.abs(dz) == halfD + 1) {
                    if (Math.abs(dx) > 2 || dz < 0) {
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, baseY + 1, cz + dz), pal.trim()));
                    }
                }
            }
        }

        int curY = baseY + 1;
        int w = halfW;
        int d = halfD;
        for (int tier = 0; tier < tiers; tier++) {
            int th = Math.max(4, wallH - tier);
            int pxStep = Math.max(2, w / 2);
            int pzStep = Math.max(2, d / 2);

            // Clear interior
            for (int dx = -w + 1; dx <= w - 1; dx++) {
                for (int dz = -d + 1; dz <= d - 1; dz++) {
                    for (int dy = 0; dy < th; dy++) {
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, curY + dy, cz + dz), Blocks.AIR.defaultBlockState()));
                    }
                }
            }

            // Crimson pillars & palace walls
            for (int dx = -w; dx <= w; dx++) {
                for (int dz = -d; dz <= d; dz++) {
                    if (Math.abs(dx) != w && Math.abs(dz) != d) continue;
                    boolean isPillar = (dx % pxStep == 0 || Math.abs(dx) == w) && (dz % pzStep == 0 || Math.abs(dz) == d);
                    boolean isDoor = (tier == 0 && dz == d && Math.abs(dx) <= 1);
                    if (isDoor) {
                        for (int dy = 0; dy < Math.min(3, th); dy++) {
                            ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, curY + dy, cz + dz), Blocks.AIR.defaultBlockState()));
                        }
                        continue;
                    }
                    for (int dy = 0; dy < th; dy++) {
                        if (ruined && dy > 1 && rand.nextFloat() < 0.22f) continue;
                        BlockState state = isPillar ? pal.pillar()
                                : (dy == th / 2 && ((dx + dz) & 1) == 0 ? pal.window() : pal.wall());
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, curY + dy, cz + dz), state));
                    }
                }
            }

            int roofH = Math.max(3, Math.min(6, d + 1));
            addCurvedXieshanRoof(ops, origin, cx, curY + th, cz, w + 2, d + 2, roofH, pal, ruined, rand);
            curY += th + Math.max(2, roofH - 1);
            w = Math.max(2, w - 2);
            d = Math.max(2, d - 2);
        }
    }

    /**
     * Floating rocky cone island topped with a glowing jade pool, 5 cascading waterfalls,
     * and an octagonal double-tier curved flying-eaves pavilion!
     */
    public static void addFloatingWaterfallPavilion(
            List<AsyncStructureQueue.BlockOp> ops, BlockPos origin,
            int cx, int topY, int cz, Palette pal, boolean ruined, RandomSource rand
    ) {
        for (int dy = 0; dy < 15; dy++) {
            double rad = Math.max(1.0, 8.0 * (1.0 - Math.pow(dy / 15.0, 1.25)));
            int ir = (int) Math.ceil(rad);
            for (int dx = -ir; dx <= ir; dx++) {
                for (int dz = -ir; dz <= ir; dz++) {
                    double d = Math.hypot(dx, dz);
                    if (d <= rad) {
                        BlockState st;
                        if (dy == 0) st = (d < 6.8) ? pal.water() : pal.jade();
                        else if (dy == 1) st = (d > 5.2) ? pal.jade() : pal.rock();
                        else st = ((dx + dz + dy) % 3 == 0) ? pal.rockDark() : pal.rock();
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, topY - dy, cz + dz), st));
                    }
                }
            }
        }
        // 5 Cascading waterfalls from the floating pool rim
        int[] angles = {20, 95, 165, 240, 310};
        for (int deg : angles) {
            double radA = Math.toRadians(deg);
            int wx = (int) Math.round(cx + Math.cos(radA) * 7.0);
            int wz = (int) Math.round(cz + Math.sin(radA) * 7.0);
            ops.add(new AsyncStructureQueue.BlockOp(origin.offset(wx, topY, wz), pal.water()));
            for (int fy = topY - 1; fy >= topY - 16; fy--) {
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(wx, fy, wz), pal.water()));
            }
        }
        // Center octagonal jade dais & pavilion
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (Math.abs(dx) + Math.abs(dz) <= 5) {
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, topY + 1, cz + dz), pal.base()));
                }
            }
        }
        int[][] posts = {{-3, -1}, {-3, 1}, {3, -1}, {3, 1}, {-1, -3}, {1, -3}, {-1, 3}, {1, 3}};
        for (int[] p : posts) {
            for (int dy = 2; dy <= 7; dy++) {
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + p[0], topY + dy, cz + p[1]), pal.pillar()));
            }
        }
        addCurvedXieshanRoof(ops, origin, cx, topY + 8, cz, 5, 5, 4, pal, ruined, rand);
        addCurvedXieshanRoof(ops, origin, cx, topY + 12, cz, 3, 3, 3, pal, ruined, rand);
        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx, topY + 16, cz), pal.gold()));
    }

    public static void addSpiritTree(List<AsyncStructureQueue.BlockOp> ops, BlockPos origin, int tx, int ty, int tz, Palette pal) {
        for (int dy = 0; dy < 5; dy++) {
            ops.add(new AsyncStructureQueue.BlockOp(origin.offset(tx, ty + dy, tz), Blocks.CHERRY_LOG.defaultBlockState()));
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (int dy = 3; dy <= 6; dy++) {
                    if (Math.abs(dx) + Math.abs(dz) + Math.abs(dy - 4) <= 3) {
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(tx + dx, ty + dy, tz + dz), pal.blossom()));
                    }
                }
            }
        }
    }
}
