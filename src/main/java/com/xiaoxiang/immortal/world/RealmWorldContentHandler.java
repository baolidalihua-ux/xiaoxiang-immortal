package com.xiaoxiang.immortal.world;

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

public class RealmWorldContentHandler {
    private static final Set<Long> GENERATED_REGIONS = new HashSet<>();

    @SubscribeEvent
    public static void onPlayerExploreTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        if (!(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount % 160 != 0) return;

        ServerLevel level = player.serverLevel();
        boolean isImmortal = level.dimension().equals(ModDimensions.IMMORTAL_REALM_KEY);
        boolean isSaint = level.dimension().equals(ModDimensions.SAINT_REALM_KEY);
        if (!isImmortal && !isSaint) return;

        int rx = Math.floorDiv(player.blockPosition().getX(), 128);
        int rz = Math.floorDiv(player.blockPosition().getZ(), 128);
        if (rx == 0 && rz == 0) return;

        long key = (((long) rx) << 32) ^ (rz & 0xffffffffL) ^ (isSaint ? 0x5A17L : 0x1337L);
        if (!GENERATED_REGIONS.add(key)) return;

        RandomSource rand = level.random;
        int tx = rx * 128 + 32 + rand.nextInt(64);
        int tz = rz * 128 + 32 + rand.nextInt(64);
        if (!level.isLoaded(new BlockPos(tx, 100, tz))) return;

        int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, tx, tz);
        if (surfaceY < 40 || surfaceY > 235) return;

        BlockPos site = new BlockPos(tx, surfaceY, tz);
        if (isImmortal) {
            RealmStructureBuilder.buildImmortalPavilion(level, site);
            player.displayClientMessage(Component.literal("§e感应到附近浮岛浮现一座【仙道藏宝亭】（坐标: " + tx + ", " + surfaceY + ", " + tz + "）"), false);
        } else {
            if (rand.nextFloat() < 0.42f) {
                RealmStructureBuilder.buildSaintRuinsMegaSect(level, site);
                player.displayClientMessage(Component.literal("§5【圣墟异象】前方虚空浮现一座巨型废弃古宗——【圣墟古宗遗迹】（坐标: " + tx + ", " + surfaceY + ", " + tz + "），内藏混沌大道级无上圣法！"), false);
            } else {
                RealmStructureBuilder.buildHongmengAltar(level, site);
                player.displayClientMessage(Component.literal("§d感应到前方虚空显现一座【鸿蒙问道台】（坐标: " + tx + ", " + surfaceY + ", " + tz + "）"), false);
            }
        }
    }

    @SubscribeEvent
    public static void onBossDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel level)) return;
        RandomSource rand = level.random;

        if (entity.getTags().contains(RealmStructureBuilder.TAG_IMMORTAL_BOSS)) {
            addDrop(event, PrimordialLootCatalog.resolveItem(PrimordialLootCatalog.CELESTIAL_STONE, 4));
            addDrop(event, PrimordialLootCatalog.resolveItem(PrimordialLootCatalog.DIVINE_STONE, 2));
            for (int i = 0; i < 3; i++) {
                addDrop(event, PrimordialLootCatalog.randomImmortalMaterial(rand));
            }
            addDrop(event, new ItemStack(ModItems.NINE_TURN_IMMORTAL_PILL.get(), 2));
        } else if (entity.getTags().contains(RealmStructureBuilder.TAG_SAINT_BOSS)) {
            addDrop(event, RealmStructureBuilder.randomSaintScripture(rand));
            addDrop(event, PrimordialLootCatalog.resolveItem(PrimordialLootCatalog.DIVINE_STONE, 4));
            addDrop(event, PrimordialLootCatalog.resolveItem(PrimordialLootCatalog.PRIMORDIAL_STONE, 3));
            for (int i = 0; i < 3; i++) {
                addDrop(event, PrimordialLootCatalog.randomSaintMaterial(rand));
            }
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
