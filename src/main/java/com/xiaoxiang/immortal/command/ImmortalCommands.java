package com.xiaoxiang.immortal.command;

import com.mojang.brigadier.CommandDispatcher;
import com.xiaoxiang.immortal.compat.XiaoxiangCultivationBridge;
import com.xiaoxiang.immortal.event.ImmortalLootEvents;
import com.xiaoxiang.immortal.event.SaintScriptureEvents;
import com.xiaoxiang.immortal.item.RealmTokenItem;
import com.xiaoxiang.immortal.world.RealmStructureBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class ImmortalCommands {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("immortal")
                .then(Commands.literal("status")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            String art = SaintScriptureEvents.getActiveArt(player);
                            String artStr = art.isEmpty() ? "未参悟" : art;
                            if (!XiaoxiangCultivationBridge.isAvailable()) {
                                ctx.getSource().sendSuccess(() ->
                                        Component.literal("§c未检测到主模组 API | 当前圣法: §d" + artStr), false);
                                return 1;
                            }
                            String realm = XiaoxiangCultivationBridge.getRealmDisplayName(player);
                            String enumName = XiaoxiangCultivationBridge.getRealmEnumName(player);
                            String tier = XiaoxiangCultivationBridge.getDaoTierLabel(player);
                            double qi = XiaoxiangCultivationBridge.getCurrentQi(player);
                            double maxQi = XiaoxiangCultivationBridge.getMaxQi(player);
                            double prog = XiaoxiangCultivationBridge.getCultivationProgress(player);
                            ctx.getSource().sendSuccess(() -> Component.literal(
                                    String.format("§b[仙道联动] 境界: §e%s(%s) §b| 位阶: §d%s §b| 灵气: §a%.1f/%.1f §b| 修为: §6%.1f §b| 主修圣法: §5%s",
                                            realm, enumName, tier, qi, maxQi, prog, artStr)), false);
                            return 1;
                        }))
                .then(Commands.literal("rates")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            var p = ImmortalLootEvents.profileFor(player.level().dimension());
                            ctx.getSource().sendSuccess(() -> Component.literal(String.format(
                                    "§6[当前世界掉率 - %s] §b天品灵石: §f%.2f%% §e| 神品灵石: §f%.2f%% §d| 太初品灵石: §f%.2f%% §a| 仙道突破材: §f%.1f%% §5| 圣世突破材: §f%.1f%%",
                                    p.label(),
                                    p.celestialChance() * 100.0,
                                    p.divineChance() * 100.0,
                                    p.primordialChance() * 100.0,
                                    p.immortalMaterialChance() * 100.0,
                                    p.saintMaterialChance() * 100.0)), false);
                            return 1;
                        }))
                .then(Commands.literal("go")
                        .requires(src -> src.hasPermission(2))
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            return RealmTokenItem.teleport(player, false, true) ? 1 : 0;
                        }))
                .then(Commands.literal("saint")
                        .requires(src -> src.hasPermission(2))
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            return RealmTokenItem.teleport(player, true, true) ? 1 : 0;
                        }))
                .then(Commands.literal("boss")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.literal("immortal")
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    BlockPos pos = player.blockPosition().offset(4, 1, 0);
                                    RealmStructureBuilder.spawnRealmBoss(player.serverLevel(), pos, false);
                                    ctx.getSource().sendSuccess(() -> Component.literal("§6已召唤【仙界之主】九霄仙尊残魂！"), true);
                                    return 1;
                                }))
                        .then(Commands.literal("saint")
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    BlockPos pos = player.blockPosition().offset(4, 1, 0);
                                    RealmStructureBuilder.spawnRealmBoss(player.serverLevel(), pos, true);
                                    ctx.getSource().sendSuccess(() -> Component.literal("§d已召唤【圣墟古宗主】混沌道尊残魂！"), true);
                                    return 1;
                                })))
                .then(Commands.literal("structure")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.literal("pavilion")
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    RealmStructureBuilder.buildImmortalPavilion(player.serverLevel(), player.blockPosition().offset(6, -1, 0));
                                    ctx.getSource().sendSuccess(() -> Component.literal("§e已在前方生成【仙道藏宝亭】！"), false);
                                    return 1;
                                }))
                        .then(Commands.literal("altar")
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    RealmStructureBuilder.buildHongmengAltar(player.serverLevel(), player.blockPosition().offset(6, -1, 0));
                                    ctx.getSource().sendSuccess(() -> Component.literal("§d已在前方生成【鸿蒙问道台】！"), false);
                                    return 1;
                                }))
                        .then(Commands.literal("ruins")
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    RealmStructureBuilder.buildSaintRuinsMegaSect(player.serverLevel(), player.blockPosition().offset(0, -1, -20));
                                    ctx.getSource().sendSuccess(() -> Component.literal("§5已在前方生成 33×33【圣墟巨型废弃宗门建筑群】！"), false);
                                    return 1;
                                })))
        );
    }
}
