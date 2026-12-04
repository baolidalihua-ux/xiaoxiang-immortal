package com.xiaoxiang.immortal.origin;

import com.xiaoxiang.immortal.compat.XiaoxiangCultivationBridge;
import com.xiaoxiang.immortal.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.UUID;

/**
 * v12.2.0 Supreme Endgame Realm「一」3-Stage Breakthrough System:
 * - Unlocked after reaching GREAT_DAO_SAINT (大道圣人):
 *   Stage 0 -> 1 【万物归三】: Dragon Egg + Nether Star + Guiyi Pill (归一丹)
 *   Stage 1 -> 2 【三归二】: All-Scriptures Unity (万法归一典) + All-Spells Unity (万术归一卷)
 *   Stage 2 -> 3 【二归一 · 至高境「一」】: Hidden auto-unlock ONLY if the world save was created
 *     WITHOUT Allow Cheats enabled (and never tainted by cheats); otherwise ascension is blocked.
 */
public class SupremeOneBreakthrough {
    public static final String NBT_ONE_STAGE = "xiaoxiang_immortal_one_stage";
    public static final String NBT_ONE_UNLOCKED = "xiaoxiang_immortal_one_unlocked";
    public static final String NBT_ONE_CREATIVE_UNLOCKED = "xiaoxiang_immortal_one_creative_unlocked";
    private static final UUID ONE_HP_LOCK_UUID = UUID.fromString("11111111-1111-4111-8111-111111111111");

    public static int getStage(Player player) {
        return player == null ? 0 : player.getPersistentData().getInt(NBT_ONE_STAGE);
    }

    public static void setStage(Player player, int stage) {
        if (player != null) player.getPersistentData().putInt(NBT_ONE_STAGE, Math.max(0, Math.min(3, stage)));
    }

    public static boolean isRealmOne(Player player) {
        return getStage(player) >= 3;
    }

    public static boolean isPureUncheatedWorld(ServerPlayer sp) {
        if (sp == null) return false;
        MinecraftServer server = sp.getServer();
        if (server == null) return false;
        SupremeOneWorldPurityData purity = SupremeOneWorldPurityData.get(server);
        if (server.getWorldData().getAllowCommands()) {
            purity.markTainted();
        } else if (server.isSingleplayer() && sp.hasPermissions(2)) {
            purity.markTainted();
        }
        return purity.isPure();
    }

    public static String getStageLabel(int stage) {
        return switch (stage) {
            case 1 -> "§e万物归三（已成）";
            case 2 -> "§d三归二（已成）";
            case 3 -> "§f§l【一】（返本归元 · 修为=1 · 血量=1）";
            default -> "§7未踏入归元";
        };
    }

    public static String getNextStepRequirementText(int stage) {
        return switch (stage) {
            case 0 -> "下一重【万物归三】：需 龙蛋×1 + 下界之星×1 + 归一丹×1";
            case 1 -> "下一重【三归二】：需 万法归一典(功法合一)×1 + 万术归一卷(法术合一)×1";
            case 2 -> "终极重【二归一】：？？？（隐藏条件，满足时自动解锁「一」）";
            default -> "已证至高终极境界「一」：万物归一，修为为一，血量为一";
        };
    }

    private static boolean hasItem(ServerPlayer player, Item item) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack st = player.getInventory().getItem(i);
            if (st.is(item) && st.getCount() >= 1) return true;
        }
        return false;
    }

    private static void consumeOne(ServerPlayer player, Item item) {
        if (player.isCreative()) return;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack st = player.getInventory().getItem(i);
            if (st.is(item) && st.getCount() >= 1) {
                st.shrink(1);
                return;
            }
        }
    }


    public static void castGuiyiSpell(ServerPlayer sp) {
        if (sp == null) return;
        if (!isRealmOne(sp)) {
            sp.sendSystemMessage(Component.literal("§c【法术 · 归一】唯有证道至高境「一」者方可施展此唯一法术！"));
            return;
        }
        ServerLevel sLevel = sp.serverLevel();
        boolean alreadyUnlocked = sp.getPersistentData().getBoolean(NBT_ONE_CREATIVE_UNLOCKED);
        sLevel.sendParticles(ParticleTypes.END_ROD, sp.getX(), sp.getY() + 1.2, sp.getZ(), 90, 1.5, 1.5, 1.5, 0.12);
        sLevel.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, sp.getX(), sp.getY() + 1.0, sp.getZ(), 40, 1.0, 1.0, 1.0, 0.15);

        if (!alreadyUnlocked) {
            sp.getPersistentData().putBoolean(NBT_ONE_CREATIVE_UNLOCKED, true);
            sp.setGameMode(GameType.CREATIVE);
            sLevel.playSound(null, sp.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.4F, 1.0F);
            sp.sendSystemMessage(Component.literal("§f§l【至高法术 · 归一】万象归虚，执掌造化——已解锁【创造模式】！（按 V 键或右键法术可自由切换创造/生存）"));
        } else {
            if (sp.gameMode.getGameModeForPlayer() == GameType.CREATIVE) {
                sp.setGameMode(GameType.SURVIVAL);
                sLevel.playSound(null, sp.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.0F, 1.2F);
                sp.displayClientMessage(Component.literal("§f【法术 · 归一】已归返【生存模式】（0 消耗）"), true);
            } else {
                sp.setGameMode(GameType.CREATIVE);
                sLevel.playSound(null, sp.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 1.2F);
                sp.displayClientMessage(Component.literal("§f§l【法术 · 归一】已切入【创造模式】（0 消耗）"), true);
            }
        }
    }

    public static void bindSoleGuiyiSpellSlot(ServerPlayer sp) {
        XiaoxiangCultivationBridge.learnAndEquipNativeSpell(sp, "shatter_void", true);
        grantGuiyiSpellIfMissing(sp);
    }

    public static void grantGuiyiSpellIfMissing(ServerPlayer player) {
        if (player == null || !isRealmOne(player)) return;
        if (!hasItem(player, ModItems.SPELL_GUIYI.get())) {
            ItemStack spellStack = new ItemStack(ModItems.SPELL_GUIYI.get(), 1);
            if (!player.getInventory().add(spellStack)) {
                player.drop(spellStack, false);
            }
        }
    }

    private static void tryAutoUnlockHiddenOne(ServerPlayer player) {
        if (getStage(player) != 2) return;
        if (player.getPersistentData().getBoolean(NBT_ONE_UNLOCKED)) return;
        if (!isPureUncheatedWorld(player)) return;

        player.getPersistentData().putBoolean(NBT_ONE_UNLOCKED, true);
        if (!hasItem(player, ModItems.DAO_ONE_ITEM.get())) {
            ItemStack oneStack = new ItemStack(ModItems.DAO_ONE_ITEM.get(), 1);
            if (!player.getInventory().add(oneStack)) {
                player.drop(oneStack, false);
            }
        }
        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.5, player.getZ(), 80, 1.5, 1.5, 1.5, 0.1);
        level.playSound(null, player.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.2F, 1.1F);
        player.sendSystemMessage(Component.literal("§f§l【天道感应 · 隐藏奇物「一」自动解锁】此界初辟无瑕、未染虚妄外力，终极奇物「一」自虚空凝现于掌中！"));
    }

    public static void attemptAdvance(ServerPlayer player) {
        if (!player.isCreative() && !XiaoxiangCultivationBridge.hasReachedRealm(player, "GREAT_DAO_SAINT")) {
            player.sendSystemMessage(Component.literal("§c【至高突破】需先达到最高境界 §d大道圣人 §c后，方可开启万物归三至「一」的归元突破！"));
            return;
        }
        int stage = getStage(player);
        if (stage >= 3) {
            grantGuiyiSpellIfMissing(player);
            player.sendSystemMessage(Component.literal("§f§l【一】你已证道至高之「一」：修为是一，血量是一，唯余唯一法术「归一」（0消耗解锁创造模式）。"));
            return;
        }

        if (stage == 0) {
            boolean ok = player.isCreative() || (hasItem(player, Items.DRAGON_EGG) && hasItem(player, Items.NETHER_STAR) && hasItem(player, ModItems.GUIYI_PILL.get()));
            if (!ok) {
                player.sendSystemMessage(Component.literal("§c【万物归三 · 材料不足】需要：§e龙蛋×1 + 下界之星×1 + 归一丹×1"));
                return;
            }
            consumeOne(player, Items.DRAGON_EGG);
            consumeOne(player, Items.NETHER_STAR);
            consumeOne(player, ModItems.GUIYI_PILL.get());
            setStage(player, 1);
            celebrate(player, "§e【至高突破 · 万物归三】三千大道收束为一元三象！下一步：三归二。");
        } else if (stage == 1) {
            boolean ok = player.isCreative() || (hasItem(player, ModItems.ALL_SCRIPTURES_UNITY.get()) && hasItem(player, ModItems.ALL_SPELLS_UNITY.get()));
            if (!ok) {
                player.sendSystemMessage(Component.literal("§c【三归二 · 材料不足】需要最高炼器炼成的：§d万法归一典×1 + 万术归一卷×1"));
                return;
            }
            consumeOne(player, ModItems.ALL_SCRIPTURES_UNITY.get());
            consumeOne(player, ModItems.ALL_SPELLS_UNITY.get());
            setStage(player, 2);
            celebrate(player, "§d【至高突破 · 三归二】万法与万术两仪合道！终极一步：二归一。");
            tryAutoUnlockHiddenOne(player);
        } else if (stage == 2) {
            // Strict hidden gate: NEVER bypassed by creative mode or /give!
            if (!isPureUncheatedWorld(player)) {
                player.sendSystemMessage(Component.literal("§c【二归一 · 无法晋升】天道察觉此界已染虚妄外力，隐藏之「一」永闭其门，无法证道！"));
                return;
            }
            tryAutoUnlockHiddenOne(player);
            if (hasItem(player, ModItems.DAO_ONE_ITEM.get())) {
                consumeOne(player, ModItems.DAO_ONE_ITEM.get());
            }
            setStage(player, 3);
            bindSoleGuiyiSpellSlot(player);
            enforceOneState(player);
            celebrate(player, "§f§l【大道终极 · 二归一】无瑕道心返本归元，证道至高境界「一」——修为是一，血量是一，万术归寂，唯余唯一法术「归一」（0消耗解锁创造模式）！");
        }
    }


    /**
     * Direct ascension helper for the dedicated QA testing item (bypasses save purity & stage prerequisites).
     */
    public static void forceAscendToOneForTest(ServerPlayer player) {
        if (player == null) return;
        setStage(player, 3);
        player.getPersistentData().putBoolean(NBT_ONE_UNLOCKED, true);
        bindSoleGuiyiSpellSlot(player);
        enforceOneState(player);
        celebrate(player, "§f§l【测试直证 · 一】已直接晋升至高境界「一」：修为=1，血量=1，万术归寂，并已赐予唯一法术「归一」！§7（潜行右键可重置）");
    }

    /**
     * Resets Supreme Realm「一」state back to Stage 0 and removes the 1-HP lock for repeated testing.
     */
    public static void resetOneStateForTest(ServerPlayer player) {
        if (player == null) return;
        setStage(player, 0);
        player.getPersistentData().remove(NBT_ONE_UNLOCKED);
        player.getPersistentData().remove(NBT_ONE_CREATIVE_UNLOCKED);
        AttributeInstance hpAttr = player.getAttribute(Attributes.MAX_HEALTH);
        if (hpAttr != null && hpAttr.getModifier(ONE_HP_LOCK_UUID) != null) {
            hpAttr.removeModifier(ONE_HP_LOCK_UUID);
            player.setHealth(Math.min(player.getMaxHealth(), Math.max(20.0F, player.getHealth())));
        }
        player.sendSystemMessage(Component.literal("§b【测试重置】已重置至高境「一」状态并解除 1 血量锁定，可重新测试突破流程。"));
    }

    private static void celebrate(ServerPlayer player, String msg) {
        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.5, player.getZ(), 100, 2.0, 2.0, 2.0, 0.12);
        level.playSound(null, player.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.4F, 0.85F);
        player.sendSystemMessage(Component.literal(msg));
    }

    public static void enforceOneState(ServerPlayer sp) {
        if (!isRealmOne(sp)) return;
        AttributeInstance hpAttr = sp.getAttribute(Attributes.MAX_HEALTH);
        if (hpAttr != null) {
            if (Math.abs(hpAttr.getValue() - 1.0) > 0.01) {
                if (hpAttr.getModifier(ONE_HP_LOCK_UUID) != null) hpAttr.removeModifier(ONE_HP_LOCK_UUID);
                double baseWithoutLock = hpAttr.getValue();
                double delta = 1.0 - baseWithoutLock;
                hpAttr.addPermanentModifier(new AttributeModifier(ONE_HP_LOCK_UUID, "Realm One HP Lock", delta, AttributeModifier.Operation.ADDITION));
            }
            if (sp.getHealth() > 1.0F) sp.setHealth(1.0F);
        }
        XiaoxiangCultivationBridge.setCultivationProgressExact(sp, 1L);
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        SupremeOneWorldPurityData.get(event.getServer());
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        CompoundTag oldTag = event.getOriginal().getPersistentData();
        if (oldTag.contains(NBT_ONE_STAGE)) {
            event.getEntity().getPersistentData().putInt(NBT_ONE_STAGE, oldTag.getInt(NBT_ONE_STAGE));
        }
        if (oldTag.contains(NBT_ONE_UNLOCKED)) {
            event.getEntity().getPersistentData().putBoolean(NBT_ONE_UNLOCKED, oldTag.getBoolean(NBT_ONE_UNLOCKED));
        }
        if (oldTag.contains(NBT_ONE_CREATIVE_UNLOCKED)) {
            event.getEntity().getPersistentData().putBoolean(NBT_ONE_CREATIVE_UNLOCKED, oldTag.getBoolean(NBT_ONE_CREATIVE_UNLOCKED));
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp && isRealmOne(sp)) {
            grantGuiyiSpellIfMissing(sp);
            enforceOneState(sp);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        if (!(event.player instanceof ServerPlayer sp)) return;
        if (sp.tickCount % 20 == 0) {
            if (isRealmOne(sp)) {
                enforceOneState(sp);
            } else if (getStage(sp) == 2 && sp.tickCount % 40 == 0) {
                tryAutoUnlockHiddenOne(sp);
            }
        }
    }
}
