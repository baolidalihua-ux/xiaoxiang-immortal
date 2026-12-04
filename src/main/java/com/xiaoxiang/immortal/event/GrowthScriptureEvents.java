package com.xiaoxiang.immortal.event;

import com.xiaoxiang.immortal.item.CultivationPillItem;
import com.xiaoxiang.immortal.item.GrowthScriptureItem;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Tracks progression for all 3 Growth-Type Cultivation Scriptures across player sessions & respawns,
 * triggers quality tier-up celebrations & unlocks new spells automatically!
 */
public class GrowthScriptureEvents {
    private static final String NBT_ACTIVE_GROWTH = "xiaoxiang_growth_active_path";
    private static final String NBT_PROG_PREFIX = "xiaoxiang_growth_prog_";

    public static String getActiveGrowthPath(Player player) {
        return player.getPersistentData().getString(NBT_ACTIVE_GROWTH);
    }

    public static void activateGrowthPath(Player player, String pathId) {
        player.getPersistentData().putString(NBT_ACTIVE_GROWTH, pathId);
    }

    public static int getProgress(Player player, String pathId) {
        return player.getPersistentData().getInt(NBT_PROG_PREFIX + pathId);
    }

    public static void addProgress(ServerPlayer player, String pathId, int delta) {
        if (delta <= 0) return;
        GrowthScriptureItem item = findOwnedGrowthScripture(player, pathId);
        if (item == null && !pathId.equals(getActiveGrowthPath(player))) return;

        int oldProg = getProgress(player, pathId);
        int newProg = oldProg + delta;
        player.getPersistentData().putInt(NBT_PROG_PREFIX + pathId, newProg);

        if (item != null) {
            int oldTier = item.computeTier(oldProg);
            int newTier = item.computeTier(newProg);
            syncAllMatchingStacks(player, pathId, newProg, newTier);

            if (newTier > oldTier) {
                ServerLevel level = player.serverLevel();
                level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY() + 1.2, player.getZ(), 70, 1.5, 1.5, 1.5, 0.25);
                level.playSound(null, player.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0F, 1.1F);
                player.sendSystemMessage(Component.literal(
                        "§6【成长功法进阶】§e" + item.getTitle() + " §6品质晋升至 " + GrowthScriptureItem.TIER_NAMES[newTier - 1]
                                + "§6！领悟全新法术：§b【" + item.getSpellNames()[newTier - 1] + "】§6！"
                ));
            }
        }
    }

    private static GrowthScriptureItem findOwnedGrowthScripture(ServerPlayer player, String pathId) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack st = player.getInventory().getItem(i);
            if (st.getItem() instanceof GrowthScriptureItem gs && gs.getPathId().equals(pathId)) {
                return gs;
            }
        }
        return null;
    }

    private static void syncAllMatchingStacks(ServerPlayer player, String pathId, int prog, int tier) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack st = player.getInventory().getItem(i);
            if (st.getItem() instanceof GrowthScriptureItem gs && gs.getPathId().equals(pathId)) {
                GrowthScriptureItem.syncItemDisplayTag(st, prog, tier);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        CompoundTag oldTag = event.getOriginal().getPersistentData();
        CompoundTag newTag = event.getEntity().getPersistentData();
        if (oldTag.contains(NBT_ACTIVE_GROWTH)) newTag.putString(NBT_ACTIVE_GROWTH, oldTag.getString(NBT_ACTIVE_GROWTH));
        for (String p : new String[]{GrowthScriptureItem.PATH_SWORD, GrowthScriptureItem.PATH_BODY, GrowthScriptureItem.PATH_STAR}) {
            if (oldTag.contains(NBT_PROG_PREFIX + p)) newTag.putInt(NBT_PROG_PREFIX + p, oldTag.getInt(NBT_PROG_PREFIX + p));
        }
    }

    @SubscribeEvent
    public static void onKill(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer killer)) return;
        LivingEntity victim = event.getEntity();
        int swordGain = (victim.getMaxHealth() >= 100.0F) ? 25 : 1;
        addProgress(killer, GrowthScriptureItem.PATH_SWORD, swordGain);
        addProgress(killer, GrowthScriptureItem.PATH_STAR, (victim.getMaxHealth() >= 100.0F) ? 30 : 8);
    }

    @SubscribeEvent
    public static void onDamageTaken(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer defender)) return;
        int dmg = Math.max(1, Math.min(200, Math.round(event.getAmount())));
        addProgress(defender, GrowthScriptureItem.PATH_BODY, dmg);
    }

    @SubscribeEvent
    public static void onItemFinishUse(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        ItemStack stack = event.getItem();
        if (stack.getItem() instanceof CultivationPillItem || stack.getDescriptionId().contains("pill") || stack.getDescriptionId().contains("dan")) {
            addProgress(sp, GrowthScriptureItem.PATH_STAR, 60);
        }
    }

    @SubscribeEvent
    public static void onHerbHarvest(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer sp)) return;
        String id = event.getState().getBlock().getDescriptionId();
        if (id.contains("herb") || id.contains("lotus") || id.contains("ginseng") || id.contains("orchid") || id.contains("ganoderma")) {
            addProgress(sp, GrowthScriptureItem.PATH_STAR, 15);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        if (!(event.player instanceof ServerPlayer sp)) return;
        if (sp.tickCount % 100 == 0) {
            addProgress(sp, GrowthScriptureItem.PATH_STAR, 2);
        }
    }
}
