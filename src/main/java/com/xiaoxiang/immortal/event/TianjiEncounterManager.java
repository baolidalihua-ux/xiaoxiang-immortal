package com.xiaoxiang.immortal.event;

import com.xiaoxiang.immortal.compat.NativeCultivatorSpawner;
import com.xiaoxiang.immortal.compat.PrimordialLootCatalog;
import com.xiaoxiang.immortal.compat.XiaoxiangCultivationBridge;
import com.xiaoxiang.immortal.item.CultivationPillItem;
import com.xiaoxiang.immortal.registry.ModItems;
import com.xiaoxiang.immortal.world.ModDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * v12.0.0 Tianji Dynamic Encounters & Native Morality (正邪值) Choices:
 * 1. World Treasure Manifestations (天机秘宝出世): every 12-18 min, sky beam + coordinates, 45s unsealing 3-way fight -> 2 Lootr chests + sedimentation!
 * 2. 3 Wild Causal NPC Encounters (重伤仙尊/被围攻真传/黑市魔修) directly reading & modifying Xiaoxiang Cultivation's native CultivationData.addMorality(int)!
 */
public class TianjiEncounterManager {
    public static final String TAG_WOUNDED_IMMORTAL = "xiaoxiang_evt_wounded";
    public static final String TAG_BESIEGED_DISCIPLE = "xiaoxiang_evt_disciple";
    public static final String TAG_BLACK_MERCHANT = "xiaoxiang_evt_demon_merchant";
    private static final String NBT_GUARDIAN_SEAL = "xiaoxiang_immortal_guardian_seal";

    private static final ResourceLocation IMMORTAL_REWARD = new ResourceLocation("xiaoxiang_immortal", "chests/immortal_sect_reward");
    private static final ResourceLocation SAINT_REWARD = new ResourceLocation("xiaoxiang_immortal", "chests/saint_sect_reward");
    private static final ResourceLocation SAINT_SCRIPTURE = new ResourceLocation("xiaoxiang_immortal", "chests/saint_scripture_reward");

    private static class ActiveTreasureEvent {
        final ServerLevel level;
        final BlockPos pos;
        final boolean saintTier;
        final String title;
        final long expireTick;
        boolean unsealingStarted = false;
        int unsealTicksLeft = 900; // 45s
        final List<UUID> spawnedMobs = new ArrayList<>();

        ActiveTreasureEvent(ServerLevel level, BlockPos pos, boolean saintTier, String title, long expireTick) {
            this.level = level;
            this.pos = pos;
            this.saintTier = saintTier;
            this.title = title;
            this.expireTick = expireTick;
        }
    }

    private static final Map<ResourceLocation, ActiveTreasureEvent> ACTIVE_EVENTS = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, Long> NEXT_EVENT_TICK = new ConcurrentHashMap<>();

    public static String getStatusSummary(ServerPlayer player) {
        int morality = XiaoxiangCultivationBridge.getMorality(player);
        boolean hasSeal = player.getPersistentData().getBoolean(NBT_GUARDIAN_SEAL);
        ActiveTreasureEvent ev = ACTIVE_EVENTS.get(player.level().dimension().location());
        String evText = (ev == null)
                ? "当前维度暂无活跃天机秘宝"
                : String.format("§e%s §f位于 (%d, %d, %d) %s", ev.title, ev.pos.getX(), ev.pos.getY(), ev.pos.getZ(),
                ev.unsealingStarted ? "§a[解封中 " + (ev.unsealTicksLeft / 20) + "s]" : "§7[等待靠近触发]");
        return String.format("§6[天机动态] §f主模组正邪值: §e%d §7| 护道印: %s §7| 秘宝: %s",
                morality, hasSeal ? "§a已持有" : "§7无", evText);
    }

    public static boolean triggerTreasureNear(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        boolean isSaint = level.dimension().equals(ModDimensions.SAINT_REALM_KEY);
        RandomSource rand = level.random;
        double ang = rand.nextDouble() * Math.PI * 2.0;
        double dist = 56.0 + rand.nextDouble() * 40.0;
        int x = (int) Math.round(player.getX() + Math.cos(ang) * dist);
        int z = (int) Math.round(player.getZ() + Math.sin(ang) * dist);
        if (!level.isLoaded(new BlockPos(x, 64, z))) {
            x = (int) Math.round(player.getX() + Math.cos(ang) * 42.0);
            z = (int) Math.round(player.getZ() + Math.sin(ang) * 42.0);
        }
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (y < 58 || y > 215) return false;
        BlockPos pos = new BlockPos(x, y, z);

        String title = rand.nextFloat() < 0.22f
                ? "【灵潮道果现世】"
                : (isSaint ? "【鸿蒙太古神藏】" : "【九霄星陨秘匣】");
        ActiveTreasureEvent ev = new ActiveTreasureEvent(level, pos, isSaint, title, level.getGameTime() + 6000L);
        ACTIVE_EVENTS.put(level.dimension().location(), ev);

        for (ServerPlayer p : level.players()) {
            p.sendSystemMessage(Component.literal(String.format(
                    "§6✦ 天机异象 ✦ §d%s §f降临于坐标 §e(%d, %d, %d)§f！冲天灵柱已起，速往夺宝！",
                    title, pos.getX(), pos.getY(), pos.getZ()
            )));
            level.playSound(null, p.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.AMBIENT, 0.9F, 0.8F);
        }
        return true;
    }

    public static void spawnCausalEncounterNear(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        boolean isSaint = level.dimension().equals(ModDimensions.SAINT_REALM_KEY);
        RandomSource rand = level.random;
        double ang = rand.nextDouble() * Math.PI * 2.0;
        double dist = 28.0 + rand.nextDouble() * 18.0;
        int x = (int) Math.round(player.getX() + Math.cos(ang) * dist);
        int z = (int) Math.round(player.getZ() + Math.sin(ang) * dist);
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (y < 58 || y > 215) return;
        BlockPos pos = new BlockPos(x, y, z);

        int pick = rand.nextInt(3);
        if (pick == 0) {
            LivingEntity npc = NativeCultivatorSpawner.spawnCultivator(level, pos, isSaint, false,
                    isSaint ? "§e【奇遇】重伤垂危的古圣尊（右键施药 / 潜行夺宝）" : "§b【奇遇】重伤垂危的九霄仙尊（右键施药 / 潜行夺宝）",
                    TAG_WOUNDED_IMMORTAL, false);
            if (npc != null) npc.setHealth(Math.max(10.0F, npc.getMaxHealth() * 0.25F));
            player.sendSystemMessage(Component.literal(String.format("§e【野外奇遇】你在附近 (%d, %d, %d) 感应到一位重伤垂危的大能气息！", x, y, z)));
        } else if (pick == 1) {
            NativeCultivatorSpawner.spawnCultivator(level, pos, isSaint, false,
                    isSaint ? "§a【奇遇】被围攻的圣宗真传（解围后右键领谢礼）" : "§a【奇遇】被围攻的仙宗真传（解围后右键领谢礼）",
                    TAG_BESIEGED_DISCIPLE, false);
            NativeCultivatorSpawner.spawnNativeSpiritBeast(level, pos.offset(5, 0, 0), isSaint);
            NativeCultivatorSpawner.spawnNativeSpiritBeast(level, pos.offset(-5, 0, 2), isSaint);
            player.sendSystemMessage(Component.literal(String.format("§a【野外奇遇】附近 (%d, %d, %d) 有宗门真传正遭神兽围攻！", x, y, z)));
        } else {
            NativeCultivatorSpawner.spawnCultivator(level, pos, isSaint, false,
                    "§5【奇遇】神秘黑市魔修（右键3层沉淀换宝 / 潜行斩魔）",
                    TAG_BLACK_MERCHANT, false);
            player.sendSystemMessage(Component.literal(String.format("§5【野外奇遇】附近 (%d, %d, %d) 现身一名神秘黑市魔修！", x, y, z)));
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        boolean isImmortal = level.dimension().equals(ModDimensions.IMMORTAL_REALM_KEY);
        boolean isSaint = level.dimension().equals(ModDimensions.SAINT_REALM_KEY);
        if (!isImmortal && !isSaint) return;
        if (level.players().isEmpty()) return;

        ResourceLocation dimId = level.dimension().location();
        long now = level.getGameTime();
        ActiveTreasureEvent ev = ACTIVE_EVENTS.get(dimId);

        if (ev == null) {
            long nextTick = NEXT_EVENT_TICK.computeIfAbsent(dimId, k -> now + 14400L + level.random.nextInt(7200));
            if (now >= nextTick) {
                ServerPlayer chosen = level.players().get(level.random.nextInt(level.players().size()));
                if (level.random.nextFloat() < 0.65f) {
                    triggerTreasureNear(chosen);
                } else {
                    spawnCausalEncounterNear(chosen);
                }
                NEXT_EVENT_TICK.put(dimId, now + 14400L + level.random.nextInt(7200));
            }
            return;
        }

        // Sky-piercing particle beam every 10 ticks
        if (now % 10L == 0L) {
            for (int h = 0; h <= 44; h += 2) {
                level.sendParticles(ev.saintTier ? ParticleTypes.DRAGON_BREATH : ParticleTypes.END_ROD,
                        ev.pos.getX() + 0.5, ev.pos.getY() + h, ev.pos.getZ() + 0.5, 2, 0.35, 0.2, 0.35, 0.02);
            }
        }

        // Timeout cleanup if nobody approaches
        if (!ev.unsealingStarted && now >= ev.expireTick) {
            ACTIVE_EVENTS.remove(dimId);
            return;
        }

        // Check if any player approached within 24 blocks to start 45s unsealing 3-way fight!
        if (!ev.unsealingStarted) {
            for (ServerPlayer p : level.players()) {
                if (p.blockPosition().distSqr(ev.pos) <= 24.0 * 24.0) {
                    ev.unsealingStarted = true;
                    p.displayClientMessage(Component.literal("§6" + ev.title + " §e封印开始松动（45秒）！夺宝散修与神兽正在赶来！"), true);
                    for (int i = 0; i < 2; i++) {
                        LivingEntity raider = NativeCultivatorSpawner.spawnCultivator(level, ev.pos.offset(i == 0 ? 10 : -10, 0, 6),
                                ev.saintTier, false, ev.saintTier ? "§c圣藏夺宝大能" : "§c仙匣夺宝散修", null, false);
                        if (raider != null) ev.spawnedMobs.add(raider.getUUID());
                    }
                    LivingEntity beast = NativeCultivatorSpawner.spawnNativeSpiritBeast(level, ev.pos.offset(0, 0, -10), ev.saintTier);
                    if (beast != null) ev.spawnedMobs.add(beast.getUUID());
                    break;
                }
            }
            return;
        }

        ev.unsealTicksLeft--;
        if (ev.unsealTicksLeft % 20 == 0 && ev.unsealTicksLeft > 0) {
            for (ServerPlayer p : level.players()) {
                if (p.blockPosition().distSqr(ev.pos) <= 48.0 * 48.0) {
                    p.displayClientMessage(Component.literal("§6" + ev.title + " §f解封倒计时：§e" + (ev.unsealTicksLeft / 20) + " 秒"), true);
                }
            }
        }

        if (ev.unsealTicksLeft <= 0) {
            ACTIVE_EVENTS.remove(dimId);
            placeLootrChest(level, ev.pos.offset(-1, 0, 0), ev.saintTier ? SAINT_SCRIPTURE : IMMORTAL_REWARD);
            placeLootrChest(level, ev.pos.offset(1, 0, 0), ev.saintTier ? SAINT_REWARD : IMMORTAL_REWARD);
            level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, ev.pos.getX() + 0.5, ev.pos.getY() + 1.5, ev.pos.getZ() + 0.5, 80, 1.5, 1.5, 1.5, 0.25);
            level.playSound(null, ev.pos, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.AMBIENT, 1.3F, 1.0F);
            for (ServerPlayer p : level.players()) {
                if (p.blockPosition().distSqr(ev.pos) <= 48.0 * 48.0) {
                    long gain = ev.saintTier ? 8L : 4L;
                    XiaoxiangCultivationBridge.addSedimentationBonus(p, gain, 2, 2);
                    p.sendSystemMessage(Component.literal("§6✦ " + ev.title + " 已彻底解封！§a落地生成双份至尊奖励箱，并悟道 +" + gain + " 层沉淀！"));
                }
            }
        }
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide || !(event.getEntity() instanceof ServerPlayer sp)) return;
        Entity target = event.getTarget();
        if (!(target instanceof LivingEntity npc) || !npc.isAlive()) return;
        ServerLevel level = sp.serverLevel();
        boolean isSaint = level.dimension().equals(ModDimensions.SAINT_REALM_KEY);

        if (npc.getTags().contains(TAG_WOUNDED_IMMORTAL)) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            if (sp.isShiftKeyDown()) {
                // Opportunistic plunder -> Evil morality
                XiaoxiangCultivationBridge.addMorality(sp, -80);
                sp.sendSystemMessage(Component.literal("§c【趁火打劫】你强夺了重伤大能的秘宝！主模组正邪值 §4-80"));
                placeLootrChest(level, npc.blockPosition(), isSaint ? SAINT_REWARD : IMMORTAL_REWARD);
                npc.discard();
            } else {
                // Heal with a pill -> Righteous morality + Guardian Seal!
                ItemStack held = sp.getMainHandItem();
                boolean isPill = held.getItem() instanceof CultivationPillItem || held.getDescriptionId().contains("pill") || sp.isCreative();
                if (!isPill) {
                    sp.sendSystemMessage(Component.literal("§e【施药救治】请手持任意丹药右键救治大能（或潜行+右键趁火打劫夺宝）。"));
                    return;
                }
                if (!sp.isCreative()) held.shrink(1);
                XiaoxiangCultivationBridge.addMorality(sp, 50);
                sp.getPersistentData().putBoolean(NBT_GUARDIAN_SEAL, true);
                XiaoxiangCultivationBridge.addSedimentationBonus(sp, 3L, 2, 2);
                sp.sendSystemMessage(Component.literal("§a【大善结缘】你救下重伤大能！主模组正邪值 §e+50§a，获赠「仙尊护道印」（免死护体一次）与 +3 层沉淀！"));
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, npc.getX(), npc.getY() + 1.0, npc.getZ(), 40, 1.0, 1.0, 1.0, 0.1);
                npc.discard();
            }
        } else if (npc.getTags().contains(TAG_BESIEGED_DISCIPLE)) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            int hostiles = level.getEntitiesOfClass(LivingEntity.class, npc.getBoundingBox().inflate(18.0),
                    e -> e != npc && !(e instanceof Player) && e.isAlive()).size();
            if (hostiles > 0) {
                sp.sendSystemMessage(Component.literal("§e【宗门求援】周围仍有 " + hostiles + " 只敌手未清除，请先击退它们再来领取谢礼！"));
                return;
            }
            XiaoxiangCultivationBridge.addMorality(sp, 40);
            placeLootrChest(level, npc.blockPosition(), isSaint ? SAINT_REWARD : IMMORTAL_REWARD);
            sp.sendSystemMessage(Component.literal("§a【侠义解围】宗门真传拜谢相救！主模组正邪值 §e+40§a，奉上宗门秘匣奖励箱！"));
            npc.discard();
        } else if (npc.getTags().contains(TAG_BLACK_MERCHANT)) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            if (sp.isShiftKeyDown()) {
                XiaoxiangCultivationBridge.addMorality(sp, 45);
                npc.removeTag(TAG_BLACK_MERCHANT);
                npc.setCustomName(Component.literal("§4【黑市魔头】暴怒血魔"));
                sp.sendSystemMessage(Component.literal("§e【替天行道】你揭穿并讨伐黑市魔修！主模组正邪值 §a+45§e，击败后可搜刮其尸体！"));
            } else {
                long curLayer = XiaoxiangCultivationBridge.getQiLayer(sp);
                if (!sp.isCreative() && curLayer < 3L) {
                    sp.sendSystemMessage(Component.literal("§5【黑市交易】至少需要 3 层沉淀才可换取魔修珍宝（或潜行+右键替天行道斩魔）。"));
                    return;
                }
                if (!sp.isCreative()) XiaoxiangCultivationBridge.setQiLayerExact(sp, Math.max(0L, curLayer - 3L));
                XiaoxiangCultivationBridge.addMorality(sp, -40);
                ItemStack reward = isSaint
                        ? new ItemStack(ModItems.TAICHU_CHAOS_MIRROR.get(), 1)
                        : new ItemStack(ModItems.JIUXIAO_IMMORTAL_BELL.get(), 1);
                if (!sp.getInventory().add(reward)) sp.drop(reward, false);
                sp.sendSystemMessage(Component.literal("§5【黑市交易】消耗 3 层沉淀换得本命法宝！主模组正邪值 §c-40"));
                npc.discard();
            }
        }
    }

    @SubscribeEvent
    public static void onDeathEvent(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide) return;
        // 1. Guardian Seal death-defiance trigger
        if (event.getEntity() instanceof ServerPlayer sp && sp.getPersistentData().getBoolean(NBT_GUARDIAN_SEAL)) {
            event.setCanceled(true);
            sp.getPersistentData().putBoolean(NBT_GUARDIAN_SEAL, false);
            sp.setHealth(sp.getMaxHealth());
            ServerLevel level = sp.serverLevel();
            level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, sp.getX(), sp.getY() + 1.0, sp.getZ(), 60, 1.5, 1.5, 1.5, 0.25);
            level.playSound(null, sp.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.2F, 1.0F);
            sp.sendSystemMessage(Component.literal("§6【仙尊护道印】昔日善缘显灵，仙尊虚影为你挡下致命一击！"));
            Vec3 c = sp.position();
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(c.x - 8, c.y - 3, c.z - 8, c.x + 8, c.y + 5, c.z + 8), m -> m != sp && m.isAlive())) {
                Vec3 push = e.position().subtract(c).normalize().scale(2.2);
                e.setDeltaMovement(push.x, 0.8, push.z);
            }
            return;
        }
        // 2. Killing a Besieged Disciple directly -> Evil morality (-60)
        if (event.getEntity().getTags().contains(TAG_BESIEGED_DISCIPLE) && event.getSource().getEntity() instanceof ServerPlayer killer) {
            XiaoxiangCultivationBridge.addMorality(killer, -60);
            killer.sendSystemMessage(Component.literal("§c【渔翁得利】你趁乱斩杀了宗门真传！主模组正邪值 §4-60"));
        }
    }

    private static void placeLootrChest(ServerLevel level, BlockPos pos, ResourceLocation tableId) {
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
}
