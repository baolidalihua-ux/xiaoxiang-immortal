package com.xiaoxiang.immortal.world;

import com.xiaoxiang.immortal.compat.NativeCultivatorSpawner;
import com.xiaoxiang.immortal.compat.PrimordialLootCatalog;
import com.xiaoxiang.immortal.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashSet;
import java.util.Set;

/**
 * Generates both Intact and Abandoned/Ruined structures & sects during exploration,
 * and populates Immortal & Saint Realms with native realm-appropriate WanderingCultivator NPCs.
 */
public class RealmWorldContentHandler {
    private static final Set<Long> GENERATED_SECTORS = new HashSet<>();

    @SubscribeEvent
    public static void onPlayerExploreTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        if (!(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount % 160 != 0) return;

        ServerLevel level = player.serverLevel();
        boolean isImmortal = level.dimension().equals(ModDimensions.IMMORTAL_REALM_KEY);
        boolean isSaint = level.dimension().equals(ModDimensions.SAINT_REALM_KEY);
        if (!isImmortal && !isSaint) return;

        // 192x192 exploration sectors (12x12 chunks) to give mega sects plenty of breathing room
        int rx = Math.floorDiv(player.blockPosition().getX(), 192);
        int rz = Math.floorDiv(player.blockPosition().getZ(), 192);
        if (rx == 0 && rz == 0) return;

        long key = (((long) rx) << 32) ^ (rz & 0xffffffffL) ^ (isSaint ? 0x5A17L : 0x1337L);
        if (!GENERATED_SECTORS.add(key)) return;

        RandomSource rand = level.random;
        int tx = rx * 192 + 48 + rand.nextInt(96);
        int tz = rz * 192 + 48 + rand.nextInt(96);
        if (!level.isLoaded(new BlockPos(tx, 100, tz))) return;

        int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, tx, tz);
        if (surfaceY < 55 || surfaceY > 200) return;

        BlockPos site = new BlockPos(tx, surfaceY, tz);
        float roll = rand.nextFloat();

        if (isImmortal) {
            if (roll < 0.35f) {
                RealmStructureBuilder.buildIntactRealmSect(level, site, false);
                player.displayClientMessage(Component.literal("§e前方仙山浮现一座完整【仙界仙宗】（坐标: " + tx + ", " + surfaceY + ", " + tz + "），宗内仙道修士云集！"), false);
            } else if (roll < 0.75f) {
                RealmStructureBuilder.buildGrandImmortalPavilion(level, site, true);
                player.displayClientMessage(Component.literal("§b感应到前方出现一座宏伟【重檐飞阁仙亭】（坐标: " + tx + ", " + surfaceY + ", " + tz + "）"), false);
            } else {
                RealmStructureBuilder.buildGrandImmortalPavilion(level, site, false);
                player.displayClientMessage(Component.literal("§7前方发现一座残破【古仙遗亭】（坐标: " + tx + ", " + surfaceY + ", " + tz + "）"), false);
            }
        } else {
            if (roll < 0.45f) {
                RealmStructureBuilder.buildSaintRuinsMegaSect(level, site);
                player.displayClientMessage(Component.literal("§5【圣墟降世】前方显现占地 4×4 区块的【圣墟巨型废弃宗门】（坐标: " + tx + ", " + surfaceY + ", " + tz + "），内藏混沌大道级无上圣法！"), false);
            } else {
                RealmStructureBuilder.buildIntactRealmSect(level, site, true);
                player.displayClientMessage(Component.literal("§d前方紫气东来，显现一座完整【鸿蒙圣宗】（坐标: " + tx + ", " + surfaceY + ", " + tz + "），圣境大能坐镇其中！"), false);
            }
        }

        // Also spawn 1 wandering native cultivator matching current world nearby
        NativeCultivatorSpawner.spawnCultivator(level, site.offset(12, 1, 12), isSaint, false, null, null);
    }

    @SubscribeEvent
    public static void onBossDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel level)) return;
        RandomSource rand = level.random;

        if (entity.getTags().contains(RealmStructureBuilder.TAG_IMMORTAL_BOSS)) {
            addDrop(event, PrimordialLootCatalog.resolveItem(PrimordialLootCatalog.CELESTIAL_STONE, 4));
            addDrop(event, PrimordialLootCatalog.resolveItem(PrimordialLootCatalog.DIVINE_STONE, 2));
            for (int i = 0; i < 3; i++) addDrop(event, PrimordialLootCatalog.randomImmortalMaterial(rand));
            addDrop(event, new ItemStack(ModItems.NINE_TURN_IMMORTAL_PILL.get(), 2));
        } else if (entity.getTags().contains(RealmStructureBuilder.TAG_SAINT_BOSS)) {
            addDrop(event, RealmStructureBuilder.randomSaintScripture(rand));
            addDrop(event, PrimordialLootCatalog.resolveItem(PrimordialLootCatalog.DIVINE_STONE, 4));
            addDrop(event, PrimordialLootCatalog.resolveItem(PrimordialLootCatalog.PRIMORDIAL_STONE, 3));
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
}
