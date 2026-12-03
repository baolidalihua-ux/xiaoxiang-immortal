package com.xiaoxiang.immortal.event;

import com.xiaoxiang.immortal.compat.PrimordialLootCatalog;
import com.xiaoxiang.immortal.registry.ModBlocks;
import com.xiaoxiang.immortal.world.ModDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Cross-world high-tier spirit stone (天品/神品/太初品) & breakthrough material drops
 * with distinct per-dimension probabilities.
 */
public class ImmortalLootEvents {

    public record WorldDropProfile(
            String label,
            double celestialChance,
            double divineChance,
            double primordialChance,
            double immortalMaterialChance,
            double saintMaterialChance
    ) {}

    public static WorldDropProfile profileFor(ResourceKey<Level> dimension) {
        if (dimension.equals(ModDimensions.SAINT_REALM_KEY)) {
            return new WorldDropProfile("圣世", 0.25, 0.20, 0.12, 0.0, 0.30);
        }
        if (dimension.equals(ModDimensions.IMMORTAL_REALM_KEY)) {
            return new WorldDropProfile("仙界", 0.18, 0.08, 0.015, 0.25, 0.0);
        }
        String dimId = dimension.location().toString();
        if (dimId.contains("lingjie") || dimId.contains("spirit") || dimId.contains("outer_space") || dimId.contains("planetary")) {
            return new WorldDropProfile("灵界 / 星穹", 0.06, 0.02, 0.004, 0.04, 0.0);
        }
        if (dimension.equals(Level.NETHER) || dimension.equals(Level.END) || dimId.contains("demon") || dimId.contains("mojie") || dimId.contains("difu") || dimId.contains("underworld")) {
            return new WorldDropProfile("异界（下界/末地/魔界/地府）", 0.025, 0.006, 0.001, 0.01, 0.0);
        }
        // Overworld and any other worlds
        return new WorldDropProfile("人界 / 主世界", 0.008, 0.0015, 0.0002, 0.0, 0.0);
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        Player player = event.getPlayer();
        if (player == null || player.isCreative()) return;

        Block block = event.getState().getBlock();
        boolean isImmortalOre = block == ModBlocks.IMMORTAL_JADE_ORE.get();
        boolean isHongmengStone = block == ModBlocks.HONGMENG_STONE.get();
        boolean isOre = isImmortalOre || isHongmengStone
                || event.getState().is(Tags.Blocks.ORES)
                || block.getDescriptionId().contains("spirit_stone_ore")
                || block.getDescriptionId().contains("_ore");

        if (!isOre) return;

        WorldDropProfile profile = profileFor(level.dimension());
        RandomSource random = level.random;
        BlockPos pos = event.getPos();

        // Cross-world high-tier spirit stones (天品 / 神品 / 太初品)
        rollAndSpawn(level, pos, random, profile.primordialChance(), PrimordialLootCatalog.PRIMORDIAL_STONE);
        rollAndSpawn(level, pos, random, profile.divineChance(), PrimordialLootCatalog.DIVINE_STONE);
        rollAndSpawn(level, pos, random, profile.celestialChance(), PrimordialLootCatalog.CELESTIAL_STONE);

        // Immortal Realm ore -> Immortal Dao breakthrough materials (地仙 ~ 混元金仙)
        if (isImmortalOre && profile.immortalMaterialChance() > 0 && random.nextDouble() < profile.immortalMaterialChance()) {
            spawnStack(level, pos, PrimordialLootCatalog.randomImmortalMaterial(random));
        }

        // Saint Realm ore -> Saint Era breakthrough materials (圣人 ~ 大道圣人)
        if (isHongmengStone && profile.saintMaterialChance() > 0 && random.nextDouble() < profile.saintMaterialChance()) {
            spawnStack(level, pos, PrimordialLootCatalog.randomSaintMaterial(random));
        }
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel level)) return;
        if (entity instanceof Player) return;

        // Only grant bonus high-tier drops on strong mobs or inside Immortal/Saint realms
        boolean inCustomRealm = level.dimension().equals(ModDimensions.IMMORTAL_REALM_KEY)
                || level.dimension().equals(ModDimensions.SAINT_REALM_KEY);
        if (!inCustomRealm && entity.getMaxHealth() < 60.0F) return;

        WorldDropProfile profile = profileFor(level.dimension());
        RandomSource random = level.random;

        addMobDrop(event, random, profile.primordialChance() * 1.2, PrimordialLootCatalog.resolveItem(PrimordialLootCatalog.PRIMORDIAL_STONE, 1));
        addMobDrop(event, random, profile.divineChance() * 1.2, PrimordialLootCatalog.resolveItem(PrimordialLootCatalog.DIVINE_STONE, 1));
        addMobDrop(event, random, profile.celestialChance() * 1.2, PrimordialLootCatalog.resolveItem(PrimordialLootCatalog.CELESTIAL_STONE, 1));

        if (profile.immortalMaterialChance() > 0 && random.nextDouble() < profile.immortalMaterialChance()) {
            addDropDirect(event, PrimordialLootCatalog.randomImmortalMaterial(random));
        }
        if (profile.saintMaterialChance() > 0 && random.nextDouble() < profile.saintMaterialChance()) {
            addDropDirect(event, PrimordialLootCatalog.randomSaintMaterial(random));
        }
    }

    private static void rollAndSpawn(ServerLevel level, BlockPos pos, RandomSource random, double chance, String itemPath) {
        if (chance > 0 && random.nextDouble() < chance) {
            spawnStack(level, pos, PrimordialLootCatalog.resolveItem(itemPath, 1));
        }
    }

    private static void spawnStack(ServerLevel level, BlockPos pos, ItemStack stack) {
        if (!stack.isEmpty()) {
            Block.popResource(level, pos, stack);
        }
    }

    private static void addMobDrop(LivingDropsEvent event, RandomSource random, double chance, ItemStack stack) {
        if (chance > 0 && !stack.isEmpty() && random.nextDouble() < chance) {
            addDropDirect(event, stack);
        }
    }

    private static void addDropDirect(LivingDropsEvent event, ItemStack stack) {
        if (!stack.isEmpty()) {
            LivingEntity e = event.getEntity();
            event.getDrops().add(new ItemEntity(e.level(), e.getX(), e.getY() + 0.5, e.getZ(), stack));
        }
    }
}
