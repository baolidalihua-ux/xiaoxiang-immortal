package com.xiaoxiang.immortal.item;

import com.xiaoxiang.immortal.compat.XiaoxiangCultivationBridge;
import com.xiaoxiang.immortal.origin.SupremeOneBreakthrough;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * v13.0.0 Native-Integrated Dao Spell Scrolls:
 * Right-click consumes the scroll and directly unlocks & equips the corresponding high-tier spell
 * into Xiaoxiang Cultivation's native Spell Wheel (instead of acting like a swing weapon).
 */
public class DaoSpellScrollItem extends Item {
    public static final String SPELL_SWORD_RAIN = "sword_rain";
    public static final String SPELL_VOID_BLINK = "void_blink";
    public static final String SPELL_JADE_HEAL = "jade_heal";
    public static final String SPELL_CHAOS_METEOR = "chaos_meteor";
    public static final String SPELL_SAINT_DOMAIN = "saint_domain";
    public static final String SPELL_DAO_ANNIHILATION = "dao_annihilation";

    private final String spellId;
    private final String title;
    private final String minRealmEnum;
    private final String minRealmLabel;
    private final int cooldownTicks;
    private final String desc;

    public DaoSpellScrollItem(
            Properties properties,
            String spellId,
            String title,
            String minRealmEnum,
            String minRealmLabel,
            int cooldownTicks,
            String desc
    ) {
        super(properties);
        this.spellId = spellId;
        this.title = title;
        this.minRealmEnum = minRealmEnum;
        this.minRealmLabel = minRealmLabel;
        this.cooldownTicks = cooldownTicks;
        this.desc = desc;
    }

    private String mapToNativeSpellId() {
        return switch (spellId) {
            case SPELL_SWORD_RAIN -> "sword_convergence";
            case SPELL_VOID_BLINK -> "shrink_earth";
            case SPELL_JADE_HEAL -> "tide_of_renewal";
            case SPELL_CHAOS_METEOR -> "star_fall";
            case SPELL_SAINT_DOMAIN -> "realm_pressure";
            case SPELL_DAO_ANNIHILATION -> "shatter_void";
            default -> "sword_convergence";
        };
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            if (SupremeOneBreakthrough.isRealmOne(sp)) {
                sp.sendSystemMessage(Component.literal("§f【至高境 · 一】万术归寂，此境唯余唯一法术「归一」，无法再铭刻其余诸术！"));
                player.getCooldowns().addCooldown(this, 20);
                return InteractionResultHolder.fail(stack);
            }
            if (!sp.isCreative() && !XiaoxiangCultivationBridge.hasReachedRealm(sp, minRealmEnum)) {
                String cur = XiaoxiangCultivationBridge.getPlayerRealmDisplayName(sp);
                sp.sendSystemMessage(Component.literal(
                        "§c【境界不足】参悟法术 " + title + " 需要达到 §e" + minRealmLabel + " §c，你当前境界为 §7" + cur + "§c！"
                ));
                player.getCooldowns().addCooldown(this, 20);
                return InteractionResultHolder.fail(stack);
            }

            String nativeSpell = mapToNativeSpellId();
            boolean learned = XiaoxiangCultivationBridge.learnAndEquipNativeSpell(sp, nativeSpell, false);
            ServerLevel sLevel = sp.serverLevel();
            sLevel.sendParticles(ParticleTypes.ENCHANT, sp.getX(), sp.getY() + 1.2, sp.getZ(), 50, 1.0, 1.0, 1.0, 0.2);
            sLevel.playSound(null, sp.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0F, 1.2F);
            if (!sp.isCreative()) {
                stack.shrink(1);
            }
            if (learned) {
                sp.sendSystemMessage(Component.literal("§d【法术参悟】已成功研习 " + title + " §d并自动解锁装配至主模组【法术轮盘】！"));
            } else {
                sp.sendSystemMessage(Component.literal("§e【法术参悟】已参悟 " + title + "，请确认主模组法术轮盘有空闲槽位。"));
            }
            player.getCooldowns().addCooldown(this, 20);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§d【仙圣法术秘卷 · 接入主模组术轮】"));
        tooltip.add(Component.literal("§e境界要求：" + minRealmLabel));
        tooltip.add(Component.literal("§7" + desc));
        tooltip.add(Component.literal("§a右键参悟：消耗秘卷并直接解锁对应高阶法术至主模组法术栏位"));
    }
}
