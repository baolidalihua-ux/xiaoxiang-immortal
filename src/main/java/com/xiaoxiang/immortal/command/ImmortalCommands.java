package com.xiaoxiang.immortal.command;

import com.mojang.brigadier.CommandDispatcher;
import com.xiaoxiang.immortal.compat.XiaoxiangCultivationBridge;
import com.xiaoxiang.immortal.event.ImmortalLootEvents;
import com.xiaoxiang.immortal.event.SaintScriptureEvents;
import com.xiaoxiang.immortal.event.TianjiEncounterManager;
import com.xiaoxiang.immortal.origin.RealmOriginData;
import com.xiaoxiang.immortal.origin.SupremeOneBreakthrough;
import com.xiaoxiang.immortal.item.RealmTokenItem;
import com.xiaoxiang.immortal.world.RealmStructureBuilder;
import com.xiaoxiang.immortal.world.XianxiaLandmarkBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class ImmortalCommands {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("immortal")
                .then(Commands.literal("status").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    String art = SaintScriptureEvents.getActiveArt(player);
                    String artStr = art.isEmpty() ? "未参悟" : art;
                    if (!XiaoxiangCultivationBridge.isAvailable()) {
                        ctx.getSource().sendSuccess(() -> Component.literal("§c未检测到主模组 API | 圣法: §d" + artStr), false);
                        return 1;
                    }
                    ctx.getSource().sendSuccess(() -> Component.literal(String.format(
                            "§b[仙道联动] 境界: §e%s §b| 位阶: §d%s §b| 灵气: §a%d/%d §b| 法术倍率: §6×%.2f §b| 主修圣法: §5%s",
                            XiaoxiangCultivationBridge.getRealmDisplayName(player),
                            XiaoxiangCultivationBridge.getDaoTierLabel(player),
                            XiaoxiangCultivationBridge.getCurrentQi(player),
                            XiaoxiangCultivationBridge.getMaxQi(player),
                            XiaoxiangCultivationBridge.getSpellPowerMultiplier(player),
                            artStr)), false);
                    return 1;
                }))
                .then(Commands.literal("event")
                        .executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            ctx.getSource().sendSuccess(() -> Component.literal(TianjiEncounterManager.getStatusSummary(p)), false);
                            return 1;
                        })
                        .then(Commands.literal("treasure").requires(s -> s.hasPermission(2)).executes(ctx -> {
                            TianjiEncounterManager.triggerTreasureNear(ctx.getSource().getPlayerOrException());
                            return 1;
                        }))
                        .then(Commands.literal("encounter").requires(s -> s.hasPermission(2)).executes(ctx -> {
                            TianjiEncounterManager.spawnCausalEncounterNear(ctx.getSource().getPlayerOrException());
                            return 1;
                        })))
                .then(Commands.literal("origin")
                        .executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            String phName = RealmOriginData.getPhysiqueDisplay(RealmOriginData.getPhysique(p));
                            String rtName = RealmOriginData.getRootDisplay(RealmOriginData.getSpiritRoot(p));
                            ctx.getSource().sendSuccess(() -> Component.literal(
                                    "§6[仙圣本源] 当前体质: §d" + phName
                                            + " §7| 当前灵根: §b" + rtName
                                            + " §7（输入 /immortal origin next 可直接轮换切换）"
                            ), false);
                            return 1;
                        })
                        .then(Commands.literal("next").executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            int nextP = (RealmOriginData.getPhysiqueIndex(p) + 1) % RealmOriginData.PHYSIQUES.length;
                            int nextR = (RealmOriginData.getRootIndex(p) + 1) % RealmOriginData.ROOTS.length;
                            RealmOriginData.setOrigin(p, RealmOriginData.PHYSIQUES[nextP].id(), RealmOriginData.ROOTS[nextR].id());
                            ctx.getSource().sendSuccess(() -> Component.literal(
                                    "§6[仙圣本源] 已切换体质为 §d" + RealmOriginData.PHYSIQUES[nextP].name()
                                            + " §6，灵根为 §b" + RealmOriginData.ROOTS[nextR].name()
                            ), false);
                            return 1;
                        })))
                .then(Commands.literal("one")
                        .executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            int st = SupremeOneBreakthrough.getStage(p);
                            ctx.getSource().sendSuccess(() -> Component.literal(
                                    "§6[至高归元] 当前阶段: " + SupremeOneBreakthrough.getStageLabel(st) + " §7| " + SupremeOneBreakthrough.getNextStepRequirementText(st)
                            ), false);
                            return 1;
                        })
                        .then(Commands.literal("advance").executes(ctx -> {
                            SupremeOneBreakthrough.attemptAdvance(ctx.getSource().getPlayerOrException());
                            return 1;
                        })))
                .then(Commands.literal("rates").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    var p = ImmortalLootEvents.profileFor(player.level().dimension());
                    ctx.getSource().sendSuccess(() -> Component.literal(String.format(
                            "§6[当前世界掉率 - %s] §b天品: §f%.2f%% §e| 神品: §f%.2f%% §d| 太初品: §f%.2f%% §a| 仙道材: §f%.1f%% §5| 圣世材: §f%.1f%%",
                            p.label(), p.celestialChance() * 100.0, p.divineChance() * 100.0,
                            p.primordialChance() * 100.0, p.immortalMaterialChance() * 100.0, p.saintMaterialChance() * 100.0)), false);
                    return 1;
                }))
                .then(Commands.literal("go").requires(s -> s.hasPermission(2))
                        .executes(ctx -> RealmTokenItem.teleport(ctx.getSource().getPlayerOrException(), false, true) ? 1 : 0))
                .then(Commands.literal("saint").requires(s -> s.hasPermission(2))
                        .executes(ctx -> RealmTokenItem.teleport(ctx.getSource().getPlayerOrException(), true, true) ? 1 : 0))
                .then(Commands.literal("boss").requires(s -> s.hasPermission(2))
                        .then(Commands.literal("immortal").executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            RealmStructureBuilder.spawnRealmBoss(p.serverLevel(), p.blockPosition().offset(6, 1, 0), false);
                            ctx.getSource().sendSuccess(() -> Component.literal("§6已召唤【仙界之主】九霄仙尊残魂！"), true);
                            return 1;
                        }))
                        .then(Commands.literal("saint").executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            RealmStructureBuilder.spawnRealmBoss(p.serverLevel(), p.blockPosition().offset(6, 1, 0), true);
                            ctx.getSource().sendSuccess(() -> Component.literal("§d已召唤【圣墟古宗主】混沌道尊残魂！"), true);
                            return 1;
                        })))
                .then(Commands.literal("structure").requires(s -> s.hasPermission(2))
                        .then(Commands.literal("swordtomb").executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            XianxiaLandmarkBuilder.buildImmortalSwordTomb(p.serverLevel(), p.blockPosition().offset(0, -1, -24));
                            ctx.getSource().sendSuccess(() -> Component.literal("§b正在前方构建【仙界 · 古剑冢（含地下隐藏剑窟密室）】！"), false);
                            return 1;
                        }))
                        .then(Commands.literal("alchemycave").executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            XianxiaLandmarkBuilder.buildImmortalAlchemyCave(p.serverLevel(), p.blockPosition().offset(0, -1, -24));
                            ctx.getSource().sendSuccess(() -> Component.literal("§a正在前方构建【仙界 · 丹仙洞府（含假墙暗室药库）】！"), false);
                            return 1;
                        }))
                        .then(Commands.literal("monolith").executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            XianxiaLandmarkBuilder.buildSaintDaoMonolith(p.serverLevel(), p.blockPosition().offset(0, -1, -24));
                            ctx.getSource().sendSuccess(() -> Component.literal("§d正在前方构建【圣世 · 太古道碑祭坛（含地下圣道地宫）】！"), false);
                            return 1;
                        }))
                        .then(Commands.literal("sealedtower").executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            XianxiaLandmarkBuilder.buildSaintSealedTower(p.serverLevel(), p.blockPosition().offset(0, -1, -24));
                            ctx.getSource().sendSuccess(() -> Component.literal("§5正在前方构建【圣世 · 镇魔古塔（含塔底封印密室）】！"), false);
                            return 1;
                        }))
                        .then(Commands.literal("chaospavilion").executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            XianxiaLandmarkBuilder.buildSaintChaosPavilion(p.serverLevel(), p.blockPosition().offset(0, -1, -24));
                            ctx.getSource().sendSuccess(() -> Component.literal("§d正在前方构建【圣世 · 混沌古亭（含地下虚空暗库）】！"), false);
                            return 1;
                        }))
                        .then(Commands.literal("palace1").executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            RealmStructureBuilder.buildImmortalStyle1CloudWaterfallPalace(p.serverLevel(), p.blockPosition().offset(0, -1, -70));
                            ctx.getSource().sendSuccess(() -> Component.literal("§b正在前方 9×9 区块构建【1号·云海巨瀑天宫】！"), false);
                            return 1;
                        }))
                        .then(Commands.literal("city2").executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            RealmStructureBuilder.buildImmortalStyle2BlackGoldCity(p.serverLevel(), p.blockPosition().offset(0, -1, -75));
                            ctx.getSource().sendSuccess(() -> Component.literal("§e正在前方 9×9 区块构建【2号·黑金巨门仙城】！"), false);
                            return 1;
                        }))
                        .then(Commands.literal("dragon3").executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            RealmStructureBuilder.buildImmortalStyle3JadeDragonPalace(p.serverLevel(), p.blockPosition().offset(0, -1, -75));
                            ctx.getSource().sendSuccess(() -> Component.literal("§a正在前方 9×9 区块构建【3号·青瓦盘龙玉殿】！"), false);
                            return 1;
                        }))
                        .then(Commands.literal("cliff4").executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            RealmStructureBuilder.buildSaintStyle4CliffDragonSect(p.serverLevel(), p.blockPosition().offset(0, -1, -75), false);
                            ctx.getSource().sendSuccess(() -> Component.literal("§d正在前方 9×9 区块构建【4号·峭壁盘龙巨宗（完整圣宗）】！"), false);
                            return 1;
                        }))
                        .then(Commands.literal("ruins4").executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            RealmStructureBuilder.buildSaintStyle4CliffDragonSect(p.serverLevel(), p.blockPosition().offset(0, -1, -75), true);
                            ctx.getSource().sendSuccess(() -> Component.literal("§5正在前方 9×9 区块构建【4号·峭壁盘龙圣墟（废弃古宗）】！"), false);
                            return 1;
                        }))
                        .then(Commands.literal("towers5").executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            RealmStructureBuilder.buildSaintStyle5TwinTowerSanctum(p.serverLevel(), p.blockPosition().offset(0, -1, -75), false);
                            ctx.getSource().sendSuccess(() -> Component.literal("§d正在前方 9×9 区块构建【5号·双塔御道圣门（完整圣宗）】！"), false);
                            return 1;
                        }))
                        .then(Commands.literal("ruins5").executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            RealmStructureBuilder.buildSaintStyle5TwinTowerSanctum(p.serverLevel(), p.blockPosition().offset(0, -1, -75), true);
                            ctx.getSource().sendSuccess(() -> Component.literal("§5正在前方 9×9 区块构建【5号·双塔御道圣墟（废弃古宗）】！"), false);
                            return 1;
                        }))
                        .then(Commands.literal("pavilion").executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            RealmStructureBuilder.buildGrandImmortalPavilion(p.serverLevel(), p.blockPosition().offset(0, -1, -18), true);
                            ctx.getSource().sendSuccess(() -> Component.literal("§b正在前方构建【悬空飞瀑重檐玉亭】！"), false);
                            return 1;
                        })))
        );
    }
}
