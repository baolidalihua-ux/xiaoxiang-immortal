package com.xiaoxiang.immortal.event;

import com.xiaoxiang.immortal.compat.XiaoxiangCultivationBridge;
import com.xiaoxiang.immortal.origin.RealmOriginData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * v10.3.0 Cleanly separated Physique & Spirit Root runtime handlers:
 * - Physique handles body stats (MAX_HEALTH %, ATTACK_DAMAGE %, incoming takenMult, LUCK/alchemy/refining, bloodline passives)
 * - Spirit Root handles cultivationEfficiencyMultiplier, spellDmgBonus, Qi pool surge, and extraZhenyuanPerBreakthrough!
 */
public class RealmOriginEvents {
    private static final UUID ORIGIN_HP_UUID = UUID.fromString("c72a4f8b-90e1-4c22-8f6d-512a3e80419c");
    private static final UUID ORIGIN_ATK_UUID = UUID.fromString("a19f3d21-44b2-4e11-9c77-8421b6a0312d");
    private static final UUID ORIGIN_LUCK_UUID = UUID.fromString("e318b904-112c-4f5a-8a33-1904c2d5e88a");
    private static final String NBT_BODY_REVIVE_CD = "xiaoxiang_origin_revive_cd";
    private static final String NBT_ORIGIN_PROC_CD = "xiaoxiang_origin_proc_cd";
    private static final String NBT_LAST_REALM_ORD = "xiaoxiang_origin_last_realm";

    private static final Map<UUID, Long> LAST_CULTIVATION_PROGRESS = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LAST_QI_LAYER = new ConcurrentHashMap<>();

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        CompoundTag oldTag = event.getOriginal().getPersistentData();
        CompoundTag newTag = event.getEntity().getPersistentData();
        if (oldTag.contains(RealmOriginData.NBT_PHYSIQUE)) {
            newTag.putString(RealmOriginData.NBT_PHYSIQUE, oldTag.getString(RealmOriginData.NBT_PHYSIQUE));
        }
        if (oldTag.contains(RealmOriginData.NBT_SPIRIT_ROOT)) {
            newTag.putString(RealmOriginData.NBT_SPIRIT_ROOT, oldTag.getString(RealmOriginData.NBT_SPIRIT_ROOT));
        }
        if (oldTag.contains(NBT_LAST_REALM_ORD)) {
            newTag.putInt(NBT_LAST_REALM_ORD, oldTag.getInt(NBT_LAST_REALM_ORD));
        }
    }

    private static void syncModifier(ServerPlayer sp, Attribute attr, UUID uuid, String name, double amount, AttributeModifier.Operation op) {
        AttributeInstance inst = sp.getAttribute(attr);
        if (inst == null) return;
        AttributeModifier cur = inst.getModifier(uuid);
        if (amount <= 0.001) {
            if (cur != null) inst.removeModifier(uuid);
            return;
        }
        if (cur == null || Math.abs(cur.getAmount() - amount) > 0.001) {
            if (cur != null) inst.removeModifier(uuid);
            inst.addPermanentModifier(new AttributeModifier(uuid, name, amount, op));
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        if (!(event.player instanceof ServerPlayer sp)) return;
        if (sp.tickCount % 40 != 0) return;

        String physId = RealmOriginData.getPhysique(sp);
        String rootId = RealmOriginData.getSpiritRoot(sp);
        var pStat = RealmOriginData.getPhysiqueStats(physId);
        var rStat = RealmOriginData.getRootStats(rootId);

        // 1. Physique body attributes (Health %, Melee %, Fortune/Luck)
        syncModifier(sp, Attributes.MAX_HEALTH, ORIGIN_HP_UUID, "Realm Physique Health", pStat.healthBonus(), AttributeModifier.Operation.MULTIPLY_BASE);
        syncModifier(sp, Attributes.ATTACK_DAMAGE, ORIGIN_ATK_UUID, "Realm Physique Melee", pStat.meleeBonus(), AttributeModifier.Operation.MULTIPLY_BASE);
        syncModifier(sp, Attributes.LUCK, ORIGIN_LUCK_UUID, "Realm Physique Fortune", pStat.luckBonus(), AttributeModifier.Operation.ADDITION);

        if (XiaoxiangCultivationBridge.isAvailable()) {
            // 2. Spirit Root cultivationEfficiencyMultiplier + Physique Qi absorption
            double cultEff = pStat.cultivationBonus() + rStat.cultivationAssistBonus();
            double qiSurgeRate = rStat.qiPoolSurgeRate() + pStat.absorptionBonus() * 0.004;
            if (cultEff > 0.0 || qiSurgeRate > 0.0) {
                long curProg = XiaoxiangCultivationBridge.getCultivationProgress(sp);
                Long prevProg = LAST_CULTIVATION_PROGRESS.put(sp.getUUID(), curProg);
                long bonusProg = 0L;
                if (prevProg != null && curProg > prevProg) {
                    long gained = Math.min(curProg - prevProg, Math.max(50000L, XiaoxiangCultivationBridge.getMaxCultivation(sp) / 4));
                    bonusProg = Math.round(gained * cultEff);
                }
                long passiveQi = Math.round(XiaoxiangCultivationBridge.getMaxQi(sp) * qiSurgeRate);
                long passiveProg = Math.round(XiaoxiangCultivationBridge.getMaxCultivation(sp) * 0.0012 * cultEff);
                long totalProg = bonusProg + passiveProg;
                if (passiveQi > 0L || totalProg > 0L) {
                    XiaoxiangCultivationBridge.addQiAndProgress(sp, passiveQi, totalProg);
                    LAST_CULTIVATION_PROGRESS.put(sp.getUUID(), XiaoxiangCultivationBridge.getCultivationProgress(sp));
                }
            }


            // 4. Native Sedimentation (沉淀) Leap & Auto-Condense Traits!
            long curLayer = XiaoxiangCultivationBridge.getQiLayer(sp);
            Long prevLayer = LAST_QI_LAYER.put(sp.getUUID(), curLayer);
            if (prevLayer != null && curLayer > prevLayer) {
                long naturalStep = Math.min(curLayer - prevLayer, 50L);
                long extraLayers = naturalStep * pStat.extraLayersPerSediment();
                int allZy = (int) Math.min(500L, naturalStep * (pStat.allZhenyuanPerSediment() + rStat.allZhenyuanPerSediment()));
                int freeZy = (int) Math.min(500L, naturalStep * (pStat.freeZhenyuanPerSediment() + rStat.freeZhenyuanPerSediment()));
                if (extraLayers > 0L || allZy > 0 || freeZy > 0) {
                    long updated = XiaoxiangCultivationBridge.addSedimentationBonus(sp, extraLayers, allZy, freeZy);
                    LAST_QI_LAYER.put(sp.getUUID(), updated);
                    sp.displayClientMessage(Component.literal(
                            "§d【沉淀特性触发】额外连跳 +" + extraLayers + " 层（当前 " + updated + " 层）| 全五维 +" + allZy + " | 自由真元 +" + freeZy
                    ), true);
                }
            }
            // Hongmeng Chaos Saint Body: auto-condense 1 (or 2 if auto-sedimentation is ON) layer every 30s (600 ticks)
            if ("saint_hongmeng_body".equals(physId) && sp.tickCount % 600 == 0) {
                long autoAdd = XiaoxiangCultivationBridge.isAutoSedimentation(sp) ? 2L : 1L;
                long updated = XiaoxiangCultivationBridge.addSedimentationBonus(sp, autoAdd, 2, 1);
                LAST_QI_LAYER.put(sp.getUUID(), updated);
                sp.displayClientMessage(Component.literal("§d【混沌万层】自然凝练 +" + autoAdd + " 层沉淀（当前 " + updated + " 层）！"), true);
            }

            // 3. Spirit Root extraZhenyuanPerBreakthrough (auto-detects Realm advancement!)
            int extraZy = rStat.extraZhenyuanPerBreakthrough();
            int curOrd = XiaoxiangCultivationBridge.getRealmOrdinal(sp);
            CompoundTag pdata = sp.getPersistentData();
            if (!pdata.contains(NBT_LAST_REALM_ORD)) {
                pdata.putInt(NBT_LAST_REALM_ORD, curOrd);
            } else {
                int prevOrd = pdata.getInt(NBT_LAST_REALM_ORD);
                if (curOrd > prevOrd && extraZy > 0) {
                    int levelsGained = curOrd - prevOrd;
                    int grant = levelsGained * extraZy;
                    XiaoxiangCultivationBridge.grantPillBonuses(sp, 0L, 0L, 0, 0, grant);
                    sp.sendSystemMessage(Component.literal(
                            "§d【灵根道果】境界突破！" + rStat.name() + " §d额外赐予 §e+" + grant + " 点永久自由真元§d！"
                    ));
                }
                if (curOrd != prevOrd) {
                    pdata.putInt(NBT_LAST_REALM_ORD, curOrd);
                }
            }
        }

        // 4. Physique signature status effects
        switch (physId) {
            case "immortal_jiuxiao_body" -> {
                sp.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, false, false));
                sp.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 2, false, false));
            }
            case "saint_hongmeng_body" -> {
                sp.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 2, false, false));
                sp.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 2, false, false));
                sp.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 120, 0, false, false));
            }
            case "saint_taichu_dao_body" -> sp.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 2, false, false));
        }
    }

    @SubscribeEvent
    public static void onCombat(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide) return;
        ServerLevel level = (ServerLevel) event.getEntity().level();
        long now = level.getGameTime();

        // Physique incoming damage reduction (takenMult) + Taichu Dao Body counter
        if (event.getEntity() instanceof ServerPlayer defender) {
            double taken = RealmOriginData.getPhysiqueStats(RealmOriginData.getPhysique(defender)).takenMult();
            if (taken < 0.999) {
                event.setAmount((float) (event.getAmount() * taken));
            }
            if (event.getSource().getEntity() instanceof LivingEntity agg && agg != defender
                    && "saint_taichu_dao_body".equals(RealmOriginData.getPhysique(defender))
                    && now >= defender.getPersistentData().getLong(NBT_ORIGIN_PROC_CD) && level.random.nextFloat() < 0.60f) {
                defender.getPersistentData().putLong(NBT_ORIGIN_PROC_CD, now + 35L);
                double mult = XiaoxiangCultivationBridge.getSpellPowerMultiplier(defender);
                agg.hurt(level.damageSources().magic(), (float) (28.0 * mult));
                Vec3 push = agg.position().subtract(defender.position()).normalize().scale(1.4);
                agg.setDeltaMovement(push.x, 0.5, push.z);
                level.sendParticles(ParticleTypes.WITCH, defender.getX(), defender.getY() + 1.0, defender.getZ(), 20, 0.8, 0.8, 0.8, 0.05);
            }
        }

        // Offensive procs (Sword Bone Physique & Star Spirit Root)
        if (event.getSource().getEntity() instanceof ServerPlayer attacker && event.getEntity() != attacker) {
            LivingEntity target = event.getEntity();
            if ("immortal_sword_bone".equals(RealmOriginData.getPhysique(attacker))
                    && now >= attacker.getPersistentData().getLong(NBT_ORIGIN_PROC_CD) && level.random.nextFloat() < 0.50f) {
                attacker.getPersistentData().putLong(NBT_ORIGIN_PROC_CD, now + 25L);
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + 1.0, target.getZ(), 2, 0.3, 0.3, 0.3, 0.02);
                event.setAmount(event.getAmount() + (float) (24.0 * XiaoxiangCultivationBridge.getSpellPowerMultiplier(attacker)));
            }
            if ("saint_star_root".equals(RealmOriginData.getSpiritRoot(attacker))
                    && now >= attacker.getPersistentData().getLong(NBT_ORIGIN_PROC_CD) && level.random.nextFloat() < 0.50f) {
                attacker.getPersistentData().putLong(NBT_ORIGIN_PROC_CD, now + 25L);
                for (int h = 0; h <= 8; h++) {
                    level.sendParticles(ParticleTypes.END_ROD, target.getX(), target.getY() + h, target.getZ(), 2, 0.2, 0.2, 0.2, 0.02);
                }
                event.setAmount(event.getAmount() + (float) (28.0 * XiaoxiangCultivationBridge.getSpellPowerMultiplier(attacker)));
            }
        }
    }


    @SubscribeEvent
    public static void onKillSedimentation(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide) return;
        if (!(event.getSource().getEntity() instanceof ServerPlayer killer)) return;
        if (!"immortal_sword_bone".equals(RealmOriginData.getPhysique(killer))) return;
        long gain = (event.getEntity().getMaxHealth() >= 100.0F) ? 10L : 1L;
        long updated = XiaoxiangCultivationBridge.addSedimentationBonus(killer, gain, 1, 0);
        LAST_QI_LAYER.put(killer.getUUID(), updated);
        killer.displayClientMessage(Component.literal("§b【剑骨淬层】以战养沉 +" + gain + " 层沉淀（当前 " + updated + " 层）！"), true);
    }

    @SubscribeEvent
    public static void onFatal(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        if (!"saint_hongmeng_body".equals(RealmOriginData.getPhysique(sp))) return;

        long now = sp.serverLevel().getGameTime();
        if (now < sp.getPersistentData().getLong(NBT_BODY_REVIVE_CD)) return;

        event.setCanceled(true);
        sp.setHealth(sp.getMaxHealth());
        XiaoxiangCultivationBridge.addQiAndProgress(sp, XiaoxiangCultivationBridge.getMaxQi(sp), 0L);
        sp.getPersistentData().putLong(NBT_BODY_REVIVE_CD, now + 600L);
        sp.serverLevel().sendParticles(ParticleTypes.TOTEM_OF_UNDYING, sp.getX(), sp.getY() + 1.0, sp.getZ(), 50, 1.2, 1.2, 1.2, 0.25);
        sp.serverLevel().playSound(null, sp.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
        sp.sendSystemMessage(Component.literal("§d【鸿蒙混沌圣体】混沌不灭血脉爆发，逆转生死并回满灵气！（30秒冷却）"));
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player p && "immortal_jiuxiao_body".equals(RealmOriginData.getPhysique(p))) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onHerbBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (!(event.getPlayer() instanceof ServerPlayer sp) || sp.isCreative()) return;

        String id = event.getState().getBlock().getDescriptionId();
        if (id.contains("herb") || id.contains("lotus") || id.contains("ginseng") || id.contains("orchid") || id.contains("ganoderma")) {
            double extraChance = RealmOriginData.getPhysiqueStats(RealmOriginData.getPhysique(sp)).alchemyBonus()
                    + ("immortal_lotus_root".equals(RealmOriginData.getSpiritRoot(sp)) ? 1.0 : 0.0);
            if (extraChance > 0.0 && level.random.nextDouble() < extraChance) {
                sp.heal(2.0F);
                List<ItemStack> drops = Block.getDrops(event.getState(), level, event.getPos(), null, sp, sp.getMainHandItem());
                for (ItemStack d : drops) if (!d.isEmpty()) Block.popResource(level, event.getPos(), d.copy());
                if ("immortal_lotus_root".equals(RealmOriginData.getSpiritRoot(sp)) && level.random.nextFloat() < 0.50f) {
                    long updated = XiaoxiangCultivationBridge.addSedimentationBonus(sp, 1L, 0, 1);
                    LAST_QI_LAYER.put(sp.getUUID(), updated);
                    sp.displayClientMessage(Component.literal("§a【青莲造化】采药悟道 +1 层沉淀（当前 " + updated + " 层）！"), true);
                }
            }
        }
    }
}
