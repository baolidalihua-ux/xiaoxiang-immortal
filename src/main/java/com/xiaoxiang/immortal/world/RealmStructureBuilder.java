package com.xiaoxiang.immortal.world;

import com.xiaoxiang.immortal.compat.PrimordialLootCatalog;
import com.xiaoxiang.immortal.registry.ModBlocks;
import com.xiaoxiang.immortal.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Procedural ancient Chinese cultivation landmarks, treasure pavilions, altars,
 * Mega Abandoned Saint Ruins Sect (圣墟巨型废弃宗门), and realm bosses.
 */
public class RealmStructureBuilder {
    public static final String TAG_IMMORTAL_GUARD = "xiaoxiang_immortal_guard";
    public static final String TAG_IMMORTAL_BOSS = "xiaoxiang_immortal_boss";
    public static final String TAG_SAINT_GUARD = "xiaoxiang_saint_guard";
    public static final String TAG_SAINT_BOSS = "xiaoxiang_saint_boss";

    public static ItemStack randomSaintScripture(RandomSource rand) {
        Item[] pool = {
                ModItems.TAICHU_STAR_SCRIPTURE.get(),
                ModItems.HONGMENG_THUNDER_SCRIPTURE.get(),
                ModItems.HUNYUAN_IMMORTAL_SCRIPTURE.get()
        };
        return new ItemStack(pool[rand.nextInt(pool.length)]);
    }

    public static void buildGrandArrivalPlatform(ServerLevel level, BlockPos center, boolean saintTier) {
        BlockState floor = saintTier
                ? ModBlocks.HONGMENG_STONE.get().defaultBlockState()
                : ModBlocks.IMMORTAL_JADE_BLOCK.get().defaultBlockState();
        BlockState trim = saintTier
                ? Blocks.CRYING_OBSIDIAN.defaultBlockState()
                : Blocks.QUARTZ_BLOCK.defaultBlockState();
        BlockState pillar = saintTier
                ? Blocks.PURPUR_PILLAR.defaultBlockState()
                : Blocks.QUARTZ_PILLAR.defaultBlockState();
        BlockState light = saintTier
                ? Blocks.END_ROD.defaultBlockState()
                : Blocks.SEA_LANTERN.defaultBlockState();

        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                if (Math.abs(dx) == 4 && Math.abs(dz) == 4) continue;
                BlockPos pos = center.offset(dx, 0, dz);
                boolean isBorder = Math.abs(dx) == 4 || Math.abs(dz) == 4 || (Math.abs(dx) == 3 && Math.abs(dz) == 3);
                level.setBlockAndUpdate(pos, isBorder ? trim : floor);
                for (int dy = 1; dy <= 6; dy++) {
                    BlockPos up = center.offset(dx, dy, dz);
                    if (!level.isEmptyBlock(up)) {
                        level.setBlockAndUpdate(up, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
        int[][] corners = {{-3, -3}, {3, -3}, {-3, 3}, {3, 3}};
        for (int[] c : corners) {
            for (int dy = 1; dy <= 4; dy++) {
                level.setBlockAndUpdate(center.offset(c[0], dy, c[1]), pillar);
            }
            level.setBlockAndUpdate(center.offset(c[0], 5, c[1]), light);
        }
    }

    public static void buildImmortalPavilion(ServerLevel level, BlockPos base) {
        BlockState jade = ModBlocks.IMMORTAL_JADE_BLOCK.get().defaultBlockState();
        BlockState ore = ModBlocks.IMMORTAL_JADE_ORE.get().defaultBlockState();
        BlockState pillar = Blocks.QUARTZ_PILLAR.defaultBlockState();
        BlockState roof = Blocks.PRISMARINE_BRICKS.defaultBlockState();

        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                boolean isCorner = Math.abs(dx) == 3 && Math.abs(dz) == 3;
                level.setBlockAndUpdate(base.offset(dx, 0, dz), isCorner ? ore : jade);
                for (int dy = 1; dy <= 5; dy++) {
                    level.setBlockAndUpdate(base.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
                }
            }
        }
        int[][] posts = {{-2, -2}, {2, -2}, {-2, 2}, {2, 2}};
        for (int[] p : posts) {
            for (int dy = 1; dy <= 4; dy++) {
                level.setBlockAndUpdate(base.offset(p[0], dy, p[1]), pillar);
            }
        }
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                level.setBlockAndUpdate(base.offset(dx, 5, dz), roof);
            }
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                level.setBlockAndUpdate(base.offset(dx, 6, dz), roof);
            }
        }
        level.setBlockAndUpdate(base.offset(0, 7, 0), Blocks.SEA_LANTERN.defaultBlockState());

        BlockPos chestPos = base.offset(0, 1, 0);
        level.setBlockAndUpdate(chestPos, Blocks.CHEST.defaultBlockState());
        if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            fillImmortalChest(chest, level.random);
        }
        spawnGuard(level, base.offset(2, 1, 0), false);
    }

    public static void buildHongmengAltar(ServerLevel level, BlockPos base) {
        BlockState hongmeng = ModBlocks.HONGMENG_STONE.get().defaultBlockState();
        BlockState dark = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        BlockState pillar = Blocks.PURPUR_PILLAR.defaultBlockState();

        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                if (Math.abs(dx) + Math.abs(dz) > 6) continue;
                boolean inner = Math.abs(dx) <= 2 && Math.abs(dz) <= 2;
                level.setBlockAndUpdate(base.offset(dx, 0, dz), inner ? hongmeng : dark);
                for (int dy = 1; dy <= 6; dy++) {
                    level.setBlockAndUpdate(base.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
                }
            }
        }
        int[][] posts = {{-3, -3}, {3, -3}, {-3, 3}, {3, 3}};
        for (int[] p : posts) {
            for (int dy = 1; dy <= 5; dy++) {
                level.setBlockAndUpdate(base.offset(p[0], dy, p[1]), pillar);
            }
            level.setBlockAndUpdate(base.offset(p[0], 6, p[1]), Blocks.END_ROD.defaultBlockState());
        }

        BlockPos chestPos = base.offset(0, 1, 0);
        level.setBlockAndUpdate(chestPos, Blocks.CHEST.defaultBlockState());
        if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            fillSaintChest(chest, level.random, false);
        }
        spawnGuard(level, base.offset(2, 1, 0), true);
    }

    /**
     * Builds the 33x33 Mega Abandoned Saint Ruins Sect (圣墟巨型废弃宗门建筑群):
     * - Ruined Mountain Gate (south, z=+14)
     * - Cracked Martial Plaza & Broken Protection Array (center, z=0)
     * - Ruined Main Hall / Lingxiao Sanctum (north, z=-11) with guaranteed Chaos-Dao Scripture Chest + Sect Master Boss
     * - East Scripture Library Ruins (x=+12) with bookshelves & bonus scripture/stone chest
     * - West Alchemy Hall Ruins (x=-12) with cauldron & Saint pills chest
     */
    public static void buildSaintRuinsMegaSect(ServerLevel level, BlockPos center) {
        RandomSource rand = level.random;
        BlockState stone = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        BlockState cracked = Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        BlockState hongmeng = ModBlocks.HONGMENG_STONE.get().defaultBlockState();
        BlockState crying = Blocks.CRYING_OBSIDIAN.defaultBlockState();
        BlockState pillar = Blocks.PURPUR_PILLAR.defaultBlockState();
        BlockState gold = Blocks.GILDED_BLACKSTONE.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Foundation terrace (33x33, dx:-16..16, dz:-16..16) with weathered ruin gaps at outer edge
        for (int dx = -16; dx <= 16; dx++) {
            for (int dz = -16; dz <= 16; dz++) {
                boolean outerEdge = Math.abs(dx) == 16 || Math.abs(dz) == 16;
                if (outerEdge && rand.nextFloat() < 0.35f) continue;

                // Support underside slightly
                level.setBlockAndUpdate(center.offset(dx, -1, dz), Blocks.DEEPSLATE_BRICKS.defaultBlockState());
                BlockState tile;
                if (Math.abs(dx) <= 3 && Math.abs(dz) <= 3) {
                    tile = ((dx + dz) % 2 == 0) ? hongmeng : crying;
                } else if (Math.abs(dx) == 15 || Math.abs(dz) == 15) {
                    tile = rand.nextFloat() < 0.25f ? gold : stone;
                } else {
                    tile = rand.nextFloat() < 0.32f ? cracked : stone;
                }
                level.setBlockAndUpdate(center.offset(dx, 0, dz), tile);

                // Clear air volume above
                for (int dy = 1; dy <= 13; dy++) {
                    BlockPos p = center.offset(dx, dy, dz);
                    if (!level.isEmptyBlock(p)) {
                        level.setBlockAndUpdate(p, air);
                    }
                }
            }
        }

        // 2. Broken perimeter walls with weathered heights
        for (int i = -15; i <= 15; i++) {
            if (Math.abs(i) > 3) {
                buildRuinedWallCol(level, center.offset(i, 1, 15), rand, stone, cracked, 2, 5);
            }
            buildRuinedWallCol(level, center.offset(i, 1, -15), rand, stone, cracked, 3, 6);
            buildRuinedWallCol(level, center.offset(-15, 1, i), rand, stone, cracked, 2, 5);
            buildRuinedWallCol(level, center.offset(15, 1, i), rand, stone, cracked, 2, 5);
        }

        // 3. South Grand Ruined Mountain Gate (z=+14)
        for (int gx : new int[]{-4, 4}) {
            int h = (gx == -4) ? 9 : 7; // Asymmetric broken arch
            for (int dy = 1; dy <= h; dy++) {
                level.setBlockAndUpdate(center.offset(gx, dy, 14), pillar);
                level.setBlockAndUpdate(center.offset(gx, dy, 15), stone);
            }
        }
        for (int gx = -5; gx <= 4; gx++) {
            if (gx <= 2 || rand.nextFloat() < 0.5f) {
                level.setBlockAndUpdate(center.offset(gx, 9, 14), gold);
                level.setBlockAndUpdate(center.offset(gx, 10, 14), Blocks.PURPUR_SLAB.defaultBlockState());
            }
        }
        level.setBlockAndUpdate(center.offset(-4, 10, 14), Blocks.END_ROD.defaultBlockState());

        // 4. Central Broken Protection Array (z=0)
        for (int[] p : new int[][]{{-4, -4}, {4, -4}, {-4, 4}, {4, 4}}) {
            int h = 3 + rand.nextInt(4);
            for (int dy = 1; dy <= h; dy++) {
                level.setBlockAndUpdate(center.offset(p[0], dy, p[1]), pillar);
            }
            level.setBlockAndUpdate(center.offset(p[0], h + 1, p[1]), Blocks.END_ROD.defaultBlockState());
        }
        level.setBlockAndUpdate(center.offset(0, 1, 0), Blocks.AMETHYST_CLUSTER.defaultBlockState());

        // 5. North Main Hall - Ruined Lingxiao Sanctum (dx:-7..7, dz:-14..-7)
        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -14; dz <= -7; dz++) {
                level.setBlockAndUpdate(center.offset(dx, 1, dz), (Math.abs(dx) <= 2 && dz <= -10) ? hongmeng : stone);
            }
        }
        int[][] hallPillars = {{-6, -8}, {-2, -8}, {2, -8}, {6, -8}, {-6, -13}, {6, -13}};
        for (int[] hp : hallPillars) {
            int h = 7 + rand.nextInt(4);
            for (int dy = 2; dy <= h; dy++) {
                level.setBlockAndUpdate(center.offset(hp[0], dy, hp[1]), pillar);
            }
            if (h >= 9) {
                level.setBlockAndUpdate(center.offset(hp[0], h + 1, hp[1]), Blocks.END_ROD.defaultBlockState());
            }
        }
        // Partially collapsed grand roof
        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -14; dz <= -8; dz++) {
                if (rand.nextFloat() < 0.62f) {
                    level.setBlockAndUpdate(center.offset(dx, 10, dz), Blocks.PURPUR_BLOCK.defaultBlockState());
                }
            }
        }
        // Main Hall Supreme Scripture Inheritance Chest
        BlockPos mainChest = center.offset(0, 2, -12);
        level.setBlockAndUpdate(mainChest, Blocks.CHEST.defaultBlockState());
        if (level.getBlockEntity(mainChest) instanceof ChestBlockEntity chest) {
            fillSaintChest(chest, rand, true);
        }

        // 6. East Wing: Ruined Scripture Library (x:+9..14, z:-3..4)
        for (int dz = -3; dz <= 4; dz++) {
            for (int dy = 1; dy <= 4; dy++) {
                if (rand.nextFloat() < 0.7f) {
                    level.setBlockAndUpdate(center.offset(14, dy, dz), Blocks.BOOKSHELF.defaultBlockState());
                }
            }
        }
        BlockPos libChest = center.offset(11, 1, 0);
        level.setBlockAndUpdate(libChest, Blocks.CHEST.defaultBlockState());
        if (level.getBlockEntity(libChest) instanceof ChestBlockEntity chest) {
            chest.setItem(0, randomSaintScripture(rand));
            ItemStack pri = PrimordialLootCatalog.resolveItem(PrimordialLootCatalog.PRIMORDIAL_STONE, 1 + rand.nextInt(2));
            if (!pri.isEmpty()) chest.setItem(1, pri);
            ItemStack mat = PrimordialLootCatalog.randomSaintMaterial(rand);
            if (!mat.isEmpty()) chest.setItem(2, mat);
        }

        // 7. West Wing: Ruined Alchemy Hall (x:-14..-9, z:-3..4)
        level.setBlockAndUpdate(center.offset(-11, 1, 0), Blocks.CAULDRON.defaultBlockState());
        level.setBlockAndUpdate(center.offset(-11, 1, 2), Blocks.BREWING_STAND.defaultBlockState());
        BlockPos alcChest = center.offset(-12, 1, -2);
        level.setBlockAndUpdate(alcChest, Blocks.CHEST.defaultBlockState());
        if (level.getBlockEntity(alcChest) instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(ModItems.HONGMENG_SAINT_PILL.get(), 2 + rand.nextInt(3)));
            chest.setItem(1, new ItemStack(ModItems.NINE_TURN_IMMORTAL_PILL.get(), 3 + rand.nextInt(3)));
            ItemStack div = PrimordialLootCatalog.resolveItem(PrimordialLootCatalog.DIVINE_STONE, 2 + rand.nextInt(3));
            if (!div.isEmpty()) chest.setItem(2, div);
        }

        // 8. Spawn Sect Ruins Guardians & Ancient Sect Master Boss
        spawnGuard(level, center.offset(-5, 1, 3), true);
        spawnGuard(level, center.offset(5, 1, 3), true);
        spawnRealmBoss(level, center.offset(0, 2, -9), true);
    }

    private static void buildRuinedWallCol(ServerLevel level, BlockPos base, RandomSource rand, BlockState a, BlockState b, int minH, int maxH) {
        int h = minH + rand.nextInt(maxH - minH + 1);
        for (int dy = 0; dy < h; dy++) {
            level.setBlockAndUpdate(base.above(dy), rand.nextFloat() < 0.4f ? b : a);
        }
    }

    private static void fillImmortalChest(ChestBlockEntity chest, RandomSource rand) {
        int slot = 0;
        ItemStack cel = PrimordialLootCatalog.resolveItem(PrimordialLootCatalog.CELESTIAL_STONE, 1 + rand.nextInt(3));
        if (!cel.isEmpty()) chest.setItem(slot++, cel);
        if (rand.nextFloat() < 0.65f) {
            ItemStack div = PrimordialLootCatalog.resolveItem(PrimordialLootCatalog.DIVINE_STONE, 1 + rand.nextInt(2));
            if (!div.isEmpty()) chest.setItem(slot++, div);
        }
        for (int i = 0; i < 2; i++) {
            ItemStack mat = PrimordialLootCatalog.randomImmortalMaterial(rand);
            if (!mat.isEmpty()) chest.setItem(slot++, mat);
        }
        chest.setItem(slot++, new ItemStack(ModItems.NINE_TURN_IMMORTAL_PILL.get(), 1 + rand.nextInt(2)));
        chest.setItem(slot, new ItemStack(ModItems.IMMORTAL_JADE_BLOCK_ITEM.get(), 2 + rand.nextInt(4)));
    }

    private static void fillSaintChest(ChestBlockEntity chest, RandomSource rand, boolean guaranteedScripture) {
        int slot = 0;
        if (guaranteedScripture || rand.nextFloat() < 0.35f) {
            chest.setItem(slot++, randomSaintScripture(rand));
        }
        ItemStack div = PrimordialLootCatalog.resolveItem(PrimordialLootCatalog.DIVINE_STONE, 2 + rand.nextInt(3));
        if (!div.isEmpty()) chest.setItem(slot++, div);
        ItemStack pri = PrimordialLootCatalog.resolveItem(PrimordialLootCatalog.PRIMORDIAL_STONE, 1 + rand.nextInt(2));
        if (!pri.isEmpty()) chest.setItem(slot++, pri);
        for (int i = 0; i < 2; i++) {
            ItemStack mat = PrimordialLootCatalog.randomSaintMaterial(rand);
            if (!mat.isEmpty()) chest.setItem(slot++, mat);
        }
        chest.setItem(slot++, new ItemStack(ModItems.HONGMENG_SAINT_PILL.get(), 1 + rand.nextInt(2)));
        chest.setItem(slot, new ItemStack(ModItems.HONGMENG_STONE_ITEM.get(), 2 + rand.nextInt(4)));
    }

    public static void spawnGuard(ServerLevel level, BlockPos pos, boolean saintTier) {
        WitherSkeleton guard = EntityType.WITHER_SKELETON.create(level);
        if (guard == null) return;
        guard.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.random.nextFloat() * 360F, 0F);
        guard.addTag(saintTier ? TAG_SAINT_GUARD : TAG_IMMORTAL_GUARD);
        guard.setCustomName(Component.literal(saintTier ? "§5鸿蒙圣卫" : "§e金甲仙兵"));
        guard.setCustomNameVisible(true);

        var hp = guard.getAttribute(Attributes.MAX_HEALTH);
        if (hp != null) hp.setBaseValue(saintTier ? 420.0 : 180.0);
        guard.setHealth(saintTier ? 420.0F : 180.0F);
        var atk = guard.getAttribute(Attributes.ATTACK_DAMAGE);
        if (atk != null) atk.setBaseValue(saintTier ? 28.0 : 14.0);

        guard.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(saintTier ? ModItems.HONGMENG_SAINT_SWORD.get() : ModItems.TAIXU_IMMORTAL_SWORD.get()));
        guard.setItemSlot(EquipmentSlot.HEAD, new ItemStack(saintTier ? Items.NETHERITE_HELMET : Items.GOLDEN_HELMET));
        guard.setItemSlot(EquipmentSlot.CHEST, new ItemStack(saintTier ? Items.NETHERITE_CHESTPLATE : Items.GOLDEN_CHESTPLATE));
        guard.setDropChance(EquipmentSlot.MAINHAND, 0.02F);
        guard.setPersistenceRequired();
        level.addFreshEntity(guard);
    }

    public static void spawnRealmBoss(ServerLevel level, BlockPos pos, boolean saintTier) {
        WitherSkeleton boss = EntityType.WITHER_SKELETON.create(level);
        if (boss == null) return;
        boss.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0F, 0F);
        boss.addTag(saintTier ? TAG_SAINT_BOSS : TAG_IMMORTAL_BOSS);
        boss.setCustomName(Component.literal(saintTier ? "§d【圣墟古宗主】混沌道尊残魂" : "§6【仙界之主】九霄仙尊残魂"));
        boss.setCustomNameVisible(true);

        var hp = boss.getAttribute(Attributes.MAX_HEALTH);
        if (hp != null) hp.setBaseValue(saintTier ? 2400.0 : 950.0);
        boss.setHealth(saintTier ? 2400.0F : 950.0F);
        var atk = boss.getAttribute(Attributes.ATTACK_DAMAGE);
        if (atk != null) atk.setBaseValue(saintTier ? 52.0 : 26.0);
        var armor = boss.getAttribute(Attributes.ARMOR);
        if (armor != null) armor.setBaseValue(saintTier ? 24.0 : 14.0);

        boss.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 600, saintTier ? 1 : 0, false, false));
        boss.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20 * 600, 0, false, false));
        boss.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(saintTier ? ModItems.HONGMENG_SAINT_SWORD.get() : ModItems.TAIXU_IMMORTAL_SWORD.get()));
        boss.setItemSlot(EquipmentSlot.HEAD, new ItemStack(saintTier ? Items.NETHERITE_HELMET : Items.DIAMOND_HELMET));
        boss.setItemSlot(EquipmentSlot.CHEST, new ItemStack(saintTier ? Items.NETHERITE_CHESTPLATE : Items.DIAMOND_CHESTPLATE));
        boss.setItemSlot(EquipmentSlot.LEGS, new ItemStack(saintTier ? Items.NETHERITE_LEGGINGS : Items.DIAMOND_LEGGINGS));
        boss.setItemSlot(EquipmentSlot.FEET, new ItemStack(saintTier ? Items.NETHERITE_BOOTS : Items.DIAMOND_BOOTS));
        boss.setDropChance(EquipmentSlot.MAINHAND, 0.08F);
        boss.setPersistenceRequired();
        level.addFreshEntity(boss);
    }
}
