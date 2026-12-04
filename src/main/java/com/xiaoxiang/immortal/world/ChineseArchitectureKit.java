package com.xiaoxiang.immortal.world;

import com.xiaoxiang.immortal.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * v8.0.0 High-Detail 2x-Scale Chinese Xianxia Architectural Kit for 17x17-chunk (~272x272) Mega Sects:
 * - Sweeping curved Xieshan roofs with Dougong (斗拱) brackets, double-upturned flying corners, ridge beasts & hanging lanterns
 * - 3-step Xumizuo stone plinths, balustrade railings, imperial dragon-ramp stairways, colonnades & interior chandeliers
 * - Covered cloister corridors (飞檐回廊) with rhythmic pillars & lanterns
 * - 5-to-6-tier ~68-block detailed octagonal pagodas with wrap-around balconies & lotus spires
 * - Sculpted 48-block vertical & 110-block swooping 3D voxel dragons (jaws, fangs, glowing eyes, antlers, dorsal fins, claws)
 * - Giant 20-block detailed floating sky lanterns with golden frames & hanging chain tassels
 */
public class ChineseArchitectureKit {

    public record Palette(
            BlockState rock, BlockState rockDark, BlockState grass,
            BlockState base, BlockState trim, BlockState wall,
            BlockState pillar, BlockState window, BlockState roof,
            BlockState gold, BlockState jade, BlockState water,
            BlockState blossom, BlockState light,
            BlockState balustrade, BlockState slab, BlockState lattice,
            BlockState hangingLantern, BlockState standingLantern, BlockState chiseled
    ) {
        private static BlockState hang(BlockState baseLantern) {
            return baseLantern.hasProperty(LanternBlock.HANGING)
                    ? baseLantern.setValue(LanternBlock.HANGING, true)
                    : baseLantern;
        }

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
                    Blocks.SEA_LANTERN.defaultBlockState(),
                    Blocks.PRISMARINE_WALL.defaultBlockState(),
                    Blocks.SMOOTH_QUARTZ_SLAB.defaultBlockState(),
                    Blocks.CRIMSON_FENCE.defaultBlockState(),
                    hang(Blocks.LANTERN.defaultBlockState()),
                    Blocks.LANTERN.defaultBlockState(),
                    Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState()
            );
        }

        public static Palette blackGold() {
            return new Palette(
                    Blocks.DEEPSLATE.defaultBlockState(),
                    Blocks.POLISHED_BLACKSTONE.defaultBlockState(),
                    Blocks.GRASS_BLOCK.defaultBlockState(),
                    Blocks.SMOOTH_QUARTZ.defaultBlockState(),
                    Blocks.GILDED_BLACKSTONE.defaultBlockState(),
                    Blocks.RED_NETHER_BRICKS.defaultBlockState(),
                    Blocks.CRIMSON_STEM.defaultBlockState(),
                    Blocks.OCHRE_FROGLIGHT.defaultBlockState(),
                    Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(),
                    Blocks.GOLD_BLOCK.defaultBlockState(),
                    ModBlocks.IMMORTAL_JADE_BLOCK.get().defaultBlockState(),
                    Blocks.WATER.defaultBlockState(),
                    Blocks.CHERRY_LEAVES.defaultBlockState(),
                    Blocks.SHROOMLIGHT.defaultBlockState(),
                    Blocks.POLISHED_BLACKSTONE_WALL.defaultBlockState(),
                    Blocks.POLISHED_BLACKSTONE_BRICK_SLAB.defaultBlockState(),
                    Blocks.DARK_OAK_FENCE.defaultBlockState(),
                    hang(Blocks.LANTERN.defaultBlockState()),
                    Blocks.LANTERN.defaultBlockState(),
                    Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState()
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
                    Blocks.END_ROD.defaultBlockState(),
                    Blocks.DEEPSLATE_BRICK_WALL.defaultBlockState(),
                    Blocks.PURPUR_SLAB.defaultBlockState(),
                    Blocks.WARPED_FENCE.defaultBlockState(),
                    hang(Blocks.SOUL_LANTERN.defaultBlockState()),
                    Blocks.SOUL_LANTERN.defaultBlockState(),
                    Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState()
            );
        }
    }

    /**
     * Sweeping curved Xieshan roof with Dougong (斗拱) bracket frieze, double-upturned flying corners,
     * gilded ridge beasts (吻兽), central lotus finial, and hanging corner lanterns.
     */
    public static void addCurvedXieshanRoof(
            List<AsyncStructureQueue.BlockOp> ops, BlockPos origin,
            int cx, int baseY, int cz, int halfW, int halfD, int height,
            Palette pal, boolean ruined, RandomSource rand
    ) {
        // Dougong (斗拱) protruding bracket frieze directly below the lowest eave
        for (int dx = -halfW + 1; dx <= halfW - 1; dx++) {
            for (int dz : new int[]{-halfD + 1, halfD - 1}) {
                if (ruined && rand.nextFloat() < 0.25f) continue;
                if (Math.abs(dx) % 2 == 0) {
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, baseY - 1, cz + dz), pal.gold()));
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, baseY - 1, cz + dz + (dz > 0 ? 1 : -1)), pal.trim()));
                }
            }
        }
        for (int dz = -halfD + 1; dz <= halfD - 1; dz++) {
            for (int dx : new int[]{-halfW + 1, halfW - 1}) {
                if (ruined && rand.nextFloat() < 0.25f) continue;
                if (Math.abs(dz) % 2 == 0) {
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, baseY - 1, cz + dz), pal.gold()));
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx + (dx > 0 ? 1 : -1), baseY - 1, cz + dz), pal.trim()));
                }
            }
        }

        // Curved sweeping roof slopes
        for (int layer = 0; layer <= height; layer++) {
            double t = layer / (double) Math.max(1, height);
            int curW = Math.max(1, (int) Math.round(halfW * (1.0 - 0.68 * Math.pow(t, 0.72))));
            int curD = Math.max(0, (int) Math.round(halfD * (1.0 - 0.84 * Math.pow(t, 0.72))));
            for (int dx = -curW; dx <= curW; dx++) {
                for (int dz = -curD; dz <= curD; dz++) {
                    if (Math.abs(dx) < curW - 1 && Math.abs(dz) < curD - 1 && layer < height) continue;
                    if (ruined && layer >= 1 && rand.nextFloat() < 0.24f) continue;

                    int lift = 0;
                    int distCornerX = curW - Math.abs(dx);
                    int distCornerZ = curD - Math.abs(dz);
                    if (layer <= 3 && distCornerX <= 2 && distCornerZ <= 2) {
                        if (distCornerX == 0 && distCornerZ == 0) lift = 3;
                        else if (distCornerX + distCornerZ <= 1) lift = 2;
                        else lift = 1;
                    }
                    boolean isMainRidge = (layer == height);
                    boolean isHipRidge = (distCornerX == distCornerZ && distCornerX <= 3) || (lift >= 2);
                    boolean isRib = (layer < height && (Math.abs(dx) % 4 == 0 && Math.abs(dz) == curD));
                    BlockState st = (isMainRidge || isHipRidge) ? pal.gold() : (isRib ? pal.trim() : pal.roof());
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, baseY + layer + lift, cz + dz), st));
                }
            }
        }

        if (!ruined) {
            // Gilded ridge beasts (吻兽) & central lotus ridge finial (宝顶)
            int topW = Math.max(2, (int) Math.round(halfW * 0.32));
            for (int sx : new int[]{-topW, topW}) {
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + sx, baseY + height + 1, cz), pal.gold()));
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + sx, baseY + height + 2, cz), pal.gold()));
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + sx + (sx > 0 ? 1 : -1), baseY + height + 2, cz), pal.light()));
            }
            ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx, baseY + height + 1, cz), pal.gold()));
            ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx, baseY + height + 2, cz), pal.jade()));
            ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx, baseY + height + 3, cz), Blocks.END_ROD.defaultBlockState()));

            // Hanging lanterns suspended from the 4 upturned flying corners
            for (int sx : new int[]{-halfW, halfW}) {
                for (int sz : new int[]{-halfD, halfD}) {
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + sx, baseY + 2, cz + sz), Blocks.CHAIN.defaultBlockState()));
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + sx, baseY + 1, cz + sz), pal.hangingLantern()));
                }
            }
        }
    }

    /**
     * High-detail multi-tier Chinese Palace Hall with 3-step Xumizuo plinth, balustrade railings,
     * imperial dragon-ramp stairway, outer colonnade, lattice windows, wrap-around upper balconies,
     * interior floor mandala, and hanging chandeliers.
     */
    public static void addChineseHall(
            List<AsyncStructureQueue.BlockOp> ops, BlockPos origin,
            int cx, int baseY, int cz, int halfW, int halfD, int wallH, int tiers,
            Palette pal, boolean ruined, RandomSource rand
    ) {
        // 3-step Xumizuo (须弥座) raised stone plinth + balustrade railings
        int plinthH = (halfW >= 30) ? 3 : 2;
        for (int step = 0; step < plinthH; step++) {
            int pw = halfW + 5 - step;
            int pd = halfD + 5 - step;
            int py = baseY + step;
            for (int dx = -pw; dx <= pw; dx++) {
                for (int dz = -pd; dz <= pd; dz++) {
                    boolean edge = (Math.abs(dx) == pw || Math.abs(dz) == pd);
                    if (step < plinthH - 1 && !edge && Math.abs(dx) < pw - 1 && Math.abs(dz) < pd - 1) continue;
                    boolean mandala = (step == plinthH - 1) && ((Math.abs(dx) % 8 == 0 && Math.abs(dz) % 8 == 0) || Math.hypot(dx, dz) < 5.0);
                    BlockState floorSt = edge ? pal.trim() : (mandala ? pal.jade() : pal.base());
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, py, cz + dz), floorSt));
                    // Carved balustrade wall + slab cap along top plinth edge (leaving wide front doorway open)
                    if (step == plinthH - 1 && edge && !(dz == pd && Math.abs(dx) <= 6)) {
                        if (!ruined || rand.nextFloat() > 0.25f) {
                            boolean post = (Math.abs(dx) % 4 == 0 || Math.abs(dz) % 4 == 0);
                            ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, py + 1, cz + dz),
                                    post ? pal.chiseled() : pal.balustrade()));
                            if (post && (Math.abs(dx) % 8 == 0 || Math.abs(dz) % 8 == 0)) {
                                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, py + 2, cz + dz), pal.standingLantern()));
                            }
                        }
                    }
                }
            }
        }
        // Grand front imperial stairway with central jade dragon ramp (御路丹陛)
        for (int step = 0; step < plinthH; step++) {
            int sz = halfD + 5 + (plinthH - step);
            for (int dx = -6; dx <= 6; dx++) {
                BlockState st = (Math.abs(dx) <= 1) ? pal.jade() : ((Math.abs(dx) == 6) ? pal.gold() : pal.base());
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, baseY + step, cz + sz), st));
            }
        }

        int curY = baseY + plinthH;
        int w = halfW;
        int d = halfD;
        for (int tier = 0; tier < tiers; tier++) {
            int th = Math.max(6, wallH - tier);
            int pxStep = Math.max(4, w / 4);
            int pzStep = Math.max(4, d / 2);

            // Clear interior volume on EVERY tier so all floors are walkable, furnished interiors (never empty shells!)
            for (int dx = -w + 1; dx <= w - 1; dx++) {
                for (int dz = -d + 1; dz <= d - 1; dz++) {
                    for (int dy = 0; dy < th; dy++) {
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, curY + dy, cz + dz), Blocks.AIR.defaultBlockState()));
                    }
                    // Upper tier solid interior flooring
                    if (tier > 0) {
                        boolean carpet = (Math.abs(dx) <= 2 && Math.abs(dz) < d - 2);
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, curY - 1, cz + dz), carpet ? pal.jade() : pal.base()));
                    }
                }
            }

            // Rich Interior Architecture: red/gold axial carpet, colonnade pillars, ceiling beams, bookshelves, throne dais & staircases!
            BlockState carpetSt = pal.pillar().is(Blocks.PURPUR_PILLAR)
                    ? Blocks.PURPLE_CARPET.defaultBlockState()
                    : Blocks.RED_CARPET.defaultBlockState();
            for (int dz = -d + 2; dz <= d - 2; dz++) {
                for (int dx = -2; dx <= 2; dx++) {
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, curY, cz + dz), carpetSt));
                }
            }
            // Interior load-bearing colonnade pillars + overhead crossbeams + hanging chandeliers
            int colX = Math.max(4, w / 2);
            int colZ = Math.max(4, d / 2);
            for (int sx : new int[]{-colX, colX}) {
                for (int sz = -colZ; sz <= colZ; sz += Math.max(4, colZ)) {
                    for (int dy = 0; dy < th; dy++) {
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + sx, curY + dy, cz + sz), pal.pillar()));
                    }
                    // Hanging chandelier beside each interior pillar
                    if (!ruined && th >= 5) {
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + (sx > 0 ? sx - 1 : sx + 1), curY + th - 1, cz + sz), Blocks.CHAIN.defaultBlockState()));
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + (sx > 0 ? sx - 1 : sx + 1), curY + th - 2, cz + sz), pal.hangingLantern()));
                    }
                }
            }
            // Flanking scripture bookshelves & lecterns along interior side walls
            if (w >= 10 && d >= 8) {
                for (int dz = -d + 4; dz <= d - 4; dz += 2) {
                    for (int sx : new int[]{-w + 2, w - 2}) {
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + sx, curY, cz + dz), Blocks.BOOKSHELF.defaultBlockState()));
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + sx, curY + 1, cz + dz), Blocks.BOOKSHELF.defaultBlockState()));
                        if (dz % 4 == 0) {
                            ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + sx, curY + 2, cz + dz), pal.standingLantern()));
                        }
                    }
                }
            }
            // Ground-floor Master's Dais & Golden Screen Backdrop at rear
            if (tier == 0 && d >= 10) {
                int daisZ = -d + 4;
                for (int dx = -4; dx <= 4; dx++) {
                    for (int dz = daisZ - 1; dz <= daisZ + 2; dz++) {
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, curY, cz + dz), pal.trim()));
                    }
                }
                for (int dx = -3; dx <= 3; dx++) {
                    for (int dy = 1; dy <= 4; dy++) {
                        BlockState screenSt = (dy == 4 || Math.abs(dx) == 3) ? pal.gold() : pal.chiseled();
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, curY + dy, cz + daisZ - 1), screenSt));
                    }
                }
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx, curY + 1, cz + daisZ + 1), pal.gold()));
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx - 2, curY + 1, cz + daisZ + 1), Blocks.LECTERN.defaultBlockState()));
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + 2, curY + 1, cz + daisZ + 1), Blocks.LECTERN.defaultBlockState()));
            }
            // Connecting interior stairway up to next floor along side wall
            if (tier < tiers - 1 && w >= 12) {
                int stairX = w - 4;
                for (int step = 0; step < th; step++) {
                    int sz = Math.min(d - 3, -d + 4 + step);
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + stairX, curY + step, cz + sz), pal.slab()));
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + stairX - 1, curY + step, cz + sz), pal.slab()));
                }
            }

            // Exterior wrap-around balcony walkway on upper tiers
            if (tier > 0) {
                for (int dx = -w - 2; dx <= w + 2; dx++) {
                    for (int dz = -d - 2; dz <= d + 2; dz++) {
                        boolean rim = (Math.abs(dx) == w + 2 || Math.abs(dz) == d + 2);
                        boolean deck = (Math.abs(dx) >= w || Math.abs(dz) >= d);
                        if (!deck) continue;
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, curY - 1, cz + dz), pal.base()));
                        if (rim && (!ruined || rand.nextFloat() > 0.25f)) {
                            ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, curY, cz + dz), pal.balustrade()));
                        }
                    }
                }
            }

            // Outer colonnade pillars (outer ring) + recessed detailed lattice walls
            for (int dx = -w; dx <= w; dx++) {
                for (int dz = -d; dz <= d; dz++) {
                    boolean onOuter = (Math.abs(dx) == w || Math.abs(dz) == d);
                    if (!onOuter) continue;

                    boolean isCorner = (Math.abs(dx) == w && Math.abs(dz) == d);
                    boolean isPillar = isCorner || (Math.abs(dx) == w && dz % pzStep == 0) || (Math.abs(dz) == d && dx % pxStep == 0);
                    boolean isMainDoor = (tier == 0 && dz == d && Math.abs(dx) <= 4);
                    boolean isSideDoor = (tier == 0 && Math.abs(dx) == w && Math.abs(dz) <= 2);

                    if (isMainDoor || isSideDoor) {
                        int doorH = Math.min(th - 2, isMainDoor ? 6 : 5);
                        for (int dy = 0; dy < doorH; dy++) {
                            ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, curY + dy, cz + dz), Blocks.AIR.defaultBlockState()));
                        }
                        // Golden arch lintel above doorway
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, curY + doorH, cz + dz), pal.gold()));
                        if (doorH + 1 < th) {
                            ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, curY + doorH + 1, cz + dz), pal.chiseled()));
                        }
                        continue;
                    }

                    for (int dy = 0; dy < th; dy++) {
                        if (ruined && dy > 1 && rand.nextFloat() < 0.2f) continue;
                        BlockState st;
                        if (isPillar) {
                            st = (dy == 0 || dy == th - 1) ? pal.gold() : pal.pillar();
                        } else if (dy == 0) {
                            st = pal.chiseled();
                        } else if (dy == th - 1) {
                            st = pal.trim();
                        } else if (dy >= 2 && dy <= th - 3 && Math.abs(dx + dz) % 2 == 0) {
                            st = (dy == th / 2) ? pal.window() : pal.lattice();
                        } else {
                            st = pal.wall();
                        }
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, curY + dy, cz + dz), st));
                    }
                }
            }

            // Interior hanging chandeliers on ground floor
            if (tier == 0 && !ruined && w >= 12) {
                for (int lx : new int[]{-w / 2, 0, w / 2}) {
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + lx, curY + th - 1, cz), Blocks.CHAIN.defaultBlockState()));
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + lx, curY + th - 2, cz), Blocks.CHAIN.defaultBlockState()));
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + lx, curY + th - 3, cz), pal.light()));
                }
            }

            int roofH = Math.max(5, Math.min(11, d / 2 + 3));
            addCurvedXieshanRoof(ops, origin, cx, curY + th, cz, w + 4, d + 4, roofH, pal, ruined, rand);
            curY += th + Math.max(3, roofH - 3);
            w = Math.max(4, w - Math.max(4, halfW / (tiers + 2)));
            d = Math.max(3, d - Math.max(2, halfD / (tiers + 2)));
        }
    }

    /**
     * Covered Chinese Cloister Corridor (飞檐回廊) with rhythmic pillars, balustrades, curved roof & hanging lanterns.
     */
    public static void addCoveredCloister(
            List<AsyncStructureQueue.BlockOp> ops, BlockPos origin,
            int x1, int y, int z1, int x2, int z2, Palette pal, boolean ruined, RandomSource rand
    ) {
        int steps = Math.max(Math.abs(x2 - x1), Math.abs(z2 - z1));
        if (steps <= 0) return;
        boolean alongX = Math.abs(x2 - x1) >= Math.abs(z2 - z1);
        for (int i = 0; i <= steps; i++) {
            int bx = x1 + (int) Math.round((x2 - x1) * (i / (double) steps));
            int bz = z1 + (int) Math.round((z2 - z1) * (i / (double) steps));
            for (int side = -2; side <= 2; side++) {
                int px = alongX ? bx : bx + side;
                int pz = alongX ? bz + side : bz;
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(px, y, pz), (Math.abs(side) == 2) ? pal.trim() : pal.base()));
                if (Math.abs(side) == 2) {
                    if (i % 5 == 0) {
                        for (int dy = 1; dy <= 5; dy++) {
                            ops.add(new AsyncStructureQueue.BlockOp(origin.offset(px, y + dy, pz), pal.pillar()));
                        }
                    } else if (!ruined || rand.nextFloat() > 0.25f) {
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(px, y + 1, pz), pal.balustrade()));
                    }
                }
                // Curved corridor roof
                int roofY = y + 6 + (2 - Math.abs(side));
                if (!ruined || rand.nextFloat() > 0.2f) {
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(px, roofY, pz), (side == 0) ? pal.gold() : pal.roof()));
                }
            }
            if (i % 6 == 0 && !ruined) {
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(bx, y + 6, bz), pal.hangingLantern()));
            }
        }
    }

    /**
     * Towering 60-to-72-block 5-to-6-story octagonal Chinese pagoda tower with high battered pedestal,
     * exterior wrap-around balconies on every floor, upturned eaves, corner lanterns, and tall lotus spire.
     */
    public static void addTallOctagonalTower(
            List<AsyncStructureQueue.BlockOp> ops, BlockPos origin,
            int cx, int baseY, int cz, int baseRad, int floors,
            Palette pal, boolean ruined, RandomSource rand
    ) {
        // High battered octagonal stone pedestal (16 blocks tall, hollow interior for speed)
        int pedH = 16;
        for (int dy = 0; dy < pedH; dy++) {
            double r = baseRad + 3.5 - dy * 0.22;
            int ir = (int) Math.ceil(r);
            for (int dx = -ir; dx <= ir; dx++) {
                for (int dz = -ir; dz <= ir; dz++) {
                    double d = Math.hypot(dx, dz);
                    if (d <= r && (dy == pedH - 1 || d >= r - 2.2)) {
                        boolean rim = d >= r - 1.1;
                        BlockState st = rim ? ((dy % 4 == 0) ? pal.gold() : pal.jade()) : pal.rockDark();
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, baseY + dy, cz + dz), st));
                    }
                }
            }
        }
        int curY = baseY + pedH;
        int rad = baseRad;
        for (int f = 0; f < floors; f++) {
            int fh = 7;
            // Wrap-around octagonal balcony + balustrade
            int br = rad + 2;
            for (int dx = -br; dx <= br; dx++) {
                for (int dz = -br; dz <= br; dz++) {
                    double d = Math.hypot(dx, dz);
                    if (d <= br + 0.3 && d >= rad - 0.5) {
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, curY - 1, cz + dz), pal.base()));
                        if (d >= br - 0.9 && (!ruined || rand.nextFloat() > 0.25f)) {
                            ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, curY, cz + dz), pal.balustrade()));
                        }
                    }
                }
            }
            // Octagonal walls with corner columns & glowing lattice windows
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dz = -rad; dz <= rad; dz++) {
                    double d = Math.hypot(dx, dz);
                    if (d <= rad + 0.35 && d >= rad - 1.15) {
                        boolean corner = (Math.abs(dx) == rad || Math.abs(dz) == rad || Math.abs(Math.abs(dx) - Math.abs(dz)) <= 1);
                        for (int dy = 0; dy < fh; dy++) {
                            if (ruined && rand.nextFloat() < 0.22f) continue;
                            BlockState st;
                            if (corner) st = (dy == 0 || dy == fh - 1) ? pal.gold() : pal.pillar();
                            else if (dy >= 2 && dy <= fh - 3 && (dx == 0 || dz == 0)) st = pal.window();
                            else st = pal.wall();
                            ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, curY + dy, cz + dz), st));
                        }
                    }
                }
            }
            addCurvedXieshanRoof(ops, origin, cx, curY + fh, cz, rad + 4, rad + 4, 5, pal, ruined, rand);
            curY += fh + 3;
            rad = Math.max(3, rad - 1);
        }
        // Tall 9-block Golden Lotus Spire (刹顶)
        if (!ruined) {
            for (int s = 0; s < 7; s++) {
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx, curY + 2 + s, cz), (s % 2 == 0) ? pal.gold() : pal.jade()));
            }
            ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx, curY + 9, cz), pal.light()));
            ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx, curY + 10, cz), Blocks.END_ROD.defaultBlockState()));
        }
    }

    /**
     * Sculpted 2x-Scale 3D Voxel Divine Dragon Sculpture:
     * - horizontalArc=true  -> 110-block swooping summit dragon (Style #4)
     * - horizontalArc=false -> 48-block vertical guardian coiling dragon (Style #3)
     * Includes tapering sinuous body, golden dorsal spine fins, 4 clawed legs, open jaws, fangs, glowing eyes & antlers.
     */
    public static void addCoilingDragonSculpture(
            List<AsyncStructureQueue.BlockOp> ops, BlockPos origin,
            int startX, int startY, int startZ, int lengthSteps, boolean horizontalArc,
            BlockState scaleMain, BlockState scaleBelly, BlockState hornGold
    ) {
        for (int i = 0; i < lengthSteps; i++) {
            double t = i / (double) lengthSteps;
            int bx, by, bz;
            if (horizontalArc) {
                // Colossal 110-block swooping dragon coiling across the cliff palace summit
                bx = startX + (int) Math.round((t - 0.5) * 108.0);
                by = startY + (int) Math.round(Math.sin(t * Math.PI * 2.5) * 16.0 + (1.0 - Math.abs(t - 0.5) * 2.0) * 14.0);
                bz = startZ + (int) Math.round(Math.cos(t * Math.PI * 2.2) * 16.0);
            } else {
                // Towering 48-block coiling guardian jade dragon statue
                double ang = t * Math.PI * 3.2;
                double coilR = 10.5 - t * 4.5;
                bx = startX + (int) Math.round(Math.cos(ang) * coilR);
                by = startY + (int) Math.round(t * 46.0);
                bz = startZ + (int) Math.round(Math.sin(ang) * coilR);
            }

            // Sleek tapered serpentine Eastern Dragon proportions (graceful neck -> muscular chest -> tapered sinuous tail)
            double bodyRad = (t < 0.06) ? 1.55
                    : (t < 0.16 ? 1.7 + (t - 0.06) * 6.5
                    : Math.max(0.85, 2.35 * (1.0 - (t - 0.16) * 0.78)));
            int ir = (int) Math.ceil(bodyRad);
            BlockState scaleMid = Blocks.PRISMARINE_BRICKS.defaultBlockState();
            for (int dx = -ir; dx <= ir; dx++) {
                for (int dy = -ir; dy <= ir; dy++) {
                    for (int dz = -ir; dz <= ir; dz++) {
                        // Slightly elliptical cross-section (taller & narrower like an Eastern dragon)
                        double normSq = (dx * dx) / (bodyRad * bodyRad * 0.85)
                                + (dy * dy) / (bodyRad * bodyRad * 1.15)
                                + (dz * dz) / (bodyRad * bodyRad * 0.85);
                        if (normSq <= 1.0 && (bodyRad <= 1.5 || normSq >= 0.32)) {
                            BlockState st = (dy <= -ir + 1) ? scaleBelly
                                    : ((dy >= ir - 1 && Math.abs(dx) == 0) ? hornGold
                                    : (((i + dx + dy) % 3 == 0) ? scaleMid : scaleMain));
                            ops.add(new AsyncStructureQueue.BlockOp(origin.offset(bx + dx, by + dy, bz + dz), st));
                        }
                    }
                }
            }
            // Flowing golden dorsal mane / fin crest along spine
            if (i >= 2 && i < lengthSteps - 3 && i % 2 == 0) {
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(bx, by + ir + 1, bz), hornGold));
                if (i % 6 == 0 && t < 0.75) {
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(bx, by + ir + 2, bz), hornGold));
                }
            }
            // Graceful golden tail tuft at tip
            if (i == lengthSteps - 1) {
                for (int k = 1; k <= 4; k++) {
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(bx, by + k / 2, bz - k), hornGold));
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(bx - 1, by + k / 2 + 1, bz - k), Blocks.SEA_LANTERN.defaultBlockState()));
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(bx + 1, by + k / 2 + 1, bz - k), hornGold));
                }
            }
            // Four slender clawed dragon limbs reaching out into the clouds
            if (i == (int) (lengthSteps * 0.24) || i == (int) (lengthSteps * 0.64)) {
                for (int side : new int[]{-1, 1}) {
                    for (int k = 1; k <= 5; k++) {
                        int lx = bx + side * (ir + (k <= 3 ? k : 3));
                        int ly = by - (k <= 2 ? k : 2 + (k - 2));
                        int lz = bz + k / 2;
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(lx, ly, lz), k >= 4 ? hornGold : scaleMain));
                    }
                    // 3 splayed golden talons
                    int cx0 = bx + side * (ir + 3);
                    int cy0 = by - 5;
                    int cz0 = bz + 3;
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx0 - 1, cy0, cz0 + 1), hornGold));
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx0, cy0 - 1, cz0 + 2), hornGold));
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx0 + 1, cy0, cz0 + 1), hornGold));
                }
            }
            // Sculpted Eastern Dragon Head: elongated snout, open jaw, whiskers, glowing pearl, ruby/lantern eyes, branching deer antlers!
            if (i == 0) {
                // Upper skull & elongated snout
                for (int sn = 0; sn <= 6; sn++) {
                    int hw = (sn <= 2) ? 2 : 1;
                    for (int ox = -hw; ox <= hw; ox++) {
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(bx + ox, by + 1, bz + sn), sn == 6 ? hornGold : scaleMain));
                        if (sn <= 3) ops.add(new AsyncStructureQueue.BlockOp(origin.offset(bx + ox, by + 2, bz + sn), scaleMid));
                    }
                }
                // Lower jaw slightly open
                for (int sn = 1; sn <= 5; sn++) {
                    for (int ox = -1; ox <= 1; ox++) {
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(bx + ox, by - 2, bz + sn), scaleBelly));
                    }
                }
                // White quartz fangs & glowing floating Dragon Pearl in front of jaws!
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(bx - 1, by, bz + 5), Blocks.QUARTZ_BLOCK.defaultBlockState()));
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(bx + 1, by, bz + 5), Blocks.QUARTZ_BLOCK.defaultBlockState()));
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(bx, by, bz + 9), Blocks.SEA_LANTERN.defaultBlockState()));
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(bx, by + 1, bz + 9), Blocks.END_ROD.defaultBlockState()));
                // Glowing eyes + golden eyebrows
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(bx - 2, by + 2, bz + 2), Blocks.OCHRE_FROGLIGHT.defaultBlockState()));
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(bx + 2, by + 2, bz + 2), Blocks.OCHRE_FROGLIGHT.defaultBlockState()));
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(bx - 2, by + 3, bz + 1), hornGold));
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(bx + 2, by + 3, bz + 1), hornGold));
                // Flowing golden whiskers curling sideways
                for (int side : new int[]{-1, 1}) {
                    for (int wStep = 1; wStep <= 5; wStep++) {
                        ops.add(new AsyncStructureQueue.BlockOp(
                                origin.offset(bx + side * (1 + wStep), by + (wStep % 2 == 0 ? 0 : -1), bz + 5 - wStep / 2),
                                hornGold
                        ));
                    }
                }
                // Swept-back branching golden deer antlers
                for (int h = 1; h <= 8; h++) {
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(bx - 2 - h / 3, by + 2 + h, bz - h / 2), hornGold));
                    ops.add(new AsyncStructureQueue.BlockOp(origin.offset(bx + 2 + h / 3, by + 2 + h, bz - h / 2), hornGold));
                    if (h == 5) {
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(bx - 5, by + 8, bz - 2), hornGold));
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(bx + 5, by + 8, bz - 2), hornGold));
                    }
                }
            }
        }
    }

    /**
     * Giant 20-block detailed Floating Sky Lantern with golden ribbed frame, glowing lattice & hanging chain tassels.
     */
    public static void addGiantSkyLantern(List<AsyncStructureQueue.BlockOp> ops, BlockPos origin, int cx, int cy, int cz) {
        for (int dx = -9; dx <= 9; dx++) {
            for (int dy = -11; dy <= 11; dy++) {
                for (int dz = -9; dz <= 9; dz++) {
                    double d = Math.hypot(Math.hypot(dx, dz) * 1.08, dy * 0.85);
                    if (d <= 9.4 && d >= 8.0) {
                        BlockState st = (Math.abs(dy) >= 9) ? Blocks.GOLD_BLOCK.defaultBlockState()
                                : ((Math.abs(dx) <= 1 || Math.abs(dz) <= 1) ? Blocks.GOLD_BLOCK.defaultBlockState()
                                : ((dy % 3 == 0) ? Blocks.SHROOMLIGHT.defaultBlockState() : Blocks.RED_CONCRETE.defaultBlockState()));
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, cy + dy, cz + dz), st));
                    }
                }
            }
        }
        // Hanging golden chain tassels below lantern
        for (int[] t : new int[][]{{0, 0}, {-4, 0}, {4, 0}, {0, -4}, {0, 4}}) {
            int len = (t[0] == 0 && t[1] == 0) ? 9 : 6;
            for (int k = 1; k <= len; k++) {
                ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + t[0], cy - 11 - k, cz + t[1]),
                        (k == len) ? Blocks.GOLD_BLOCK.defaultBlockState() : Blocks.CHAIN.defaultBlockState()));
            }
        }
    }

    /**
     * Floating Waterfall Jade Pavilion (2x refined scale for standalone & cliffside landmarks).
     */
    public static void addFloatingWaterfallPavilion(
            List<AsyncStructureQueue.BlockOp> ops, BlockPos origin,
            int cx, int topY, int cz, Palette pal, boolean ruined, RandomSource rand
    ) {
        for (int dy = 0; dy < 22; dy++) {
            double rad = Math.max(1.0, 12.0 * (1.0 - Math.pow(dy / 22.0, 1.25)));
            int ir = (int) Math.ceil(rad);
            for (int dx = -ir; dx <= ir; dx++) {
                for (int dz = -ir; dz <= ir; dz++) {
                    double d = Math.hypot(dx, dz);
                    if (d <= rad && (dy <= 1 || d >= rad - 2.0)) {
                        BlockState st = (dy == 0) ? (d < 10.2 ? pal.water() : pal.jade())
                                : (dy == 1 ? (d > 8.5 ? pal.jade() : pal.rock()) : (((dx + dz + dy) % 3 == 0) ? pal.rockDark() : pal.rock()));
                        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, topY - dy, cz + dz), st));
                    }
                }
            }
        }
        for (int deg : new int[]{15, 75, 135, 195, 255, 315}) {
            double a = Math.toRadians(deg);
            int wx = (int) Math.round(cx + Math.cos(a) * 10.5);
            int wz = (int) Math.round(cz + Math.sin(a) * 10.5);
            for (int fy = topY; fy >= topY - 24; fy--) ops.add(new AsyncStructureQueue.BlockOp(origin.offset(wx, fy, wz), pal.water()));
        }
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                if (Math.abs(dx) + Math.abs(dz) <= 8) ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + dx, topY + 1, cz + dz), pal.base()));
            }
        }
        for (int[] p : new int[][]{{-5, -2}, {-5, 2}, {5, -2}, {5, 2}, {-2, -5}, {2, -5}, {-2, 5}, {2, 5}}) {
            for (int dy = 2; dy <= 9; dy++) ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx + p[0], topY + dy, cz + p[1]), pal.pillar()));
        }
        addCurvedXieshanRoof(ops, origin, cx, topY + 10, cz, 8, 8, 5, pal, ruined, rand);
        addCurvedXieshanRoof(ops, origin, cx, topY + 15, cz, 5, 5, 4, pal, ruined, rand);
        ops.add(new AsyncStructureQueue.BlockOp(origin.offset(cx, topY + 20, cz), pal.gold()));
    }
}
