package com.xiaoxiang.immortal.item;

import com.xiaoxiang.immortal.compat.XiaoxiangCultivationBridge;
import com.xiaoxiang.immortal.event.SaintScriptureEvents;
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
 * v13.0.0 Native-Integrated Realm Scriptures:
 * Right-clicking studies & activates the scripture (consuming 1 book unless Creative),
 * grants its passive aura/buffs, and directly unlocks its signature high-tier spell
 * into Xiaoxiang Cultivation's native Spell Wheel!
 */
public class SaintScriptureItem extends Item {
    public static final String ART_SWORD = "jiuxiao_sword";
    public static final String ART_FROST = "qionghua_frost";
    public static final String ART_FLAME = "tianhuang_flame";
    public static final String ART_BODY = "xuanhuang_body";
    public static final String ART_STAR = "taichu_star";
    public static final String ART_THUNDER = "hongmeng_thunder";
    public static final String ART_LOTUS = "hunyuan_lotus";
    public static final String ART_VOID = "void_time";

    private final String artId;
    private final String title;
    private final String minRealmEnum;
    private final String minRealmLabel;
    private final String passiveDesc;
    private final String activeDesc;

    public SaintScriptureItem(
            Properties properties,
            String artId,
            String title,
            String minRealmEnum,
            String minRealmLabel,
            String passiveDesc,
            String activeDesc
    ) {
        super(properties);
        this.artId = artId;
        this.title = title;
        this.minRealmEnum = minRealmEnum;
        this.minRealmLabel = minRealmLabel;
        this.passiveDesc = passiveDesc;
        this.activeDesc = activeDesc;
    }

    private String signatureNativeSpell() {
        return switch (artId) {
            case ART_SWORD -> "sky_splitting_sword_aura";
            case ART_FROST -> "permafrost_domain";
            case ART_FLAME -> "buddha_fire_lotus";
            case ART_BODY -> "five_peaks_seal";
            case ART_STAR -> "star_fall";
            case ART_THUNDER -> "nine_heavens_thunder_prison";
            case ART_LOTUS -> "tide_of_renewal";
            case ART_VOID -> "time_stasis";
            default -> "sky_splitting_sword_aura";
        };
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            if (!sp.isCreative() && !XiaoxiangCultivationBridge.hasReachedRealm(sp, minRealmEnum)) {
                String cur = XiaoxiangCultivationBridge.getPlayerRealmDisplayName(sp);
                sp.sendSystemMessage(Component.literal(
                        "§c【境界不足】参悟功法 " + title + " 需要达到 §e" + minRealmLabel + " §c，你当前境界为 §7" + cur + "§c！"
                ));
                player.getCooldowns().addCooldown(this, 20);
                return InteractionResultHolder.fail(stack);
            }

            SaintScriptureEvents.setActiveArt(sp, artId);
            boolean unlockedSpell = false;
            if (!SupremeOneBreakthrough.isRealmOne(sp)) {
                unlockedSpell = XiaoxiangCultivationBridge.learnAndEquipNativeSpell(sp, signatureNativeSpell(), false);
            }
            if (!sp.isCreative()) {
                stack.shrink(1);
            }
            ServerLevel sLevel = sp.serverLevel();
            sLevel.sendParticles(ParticleTypes.END_ROD, sp.getX(), sp.getY() + 1.2, sp.getZ(), 55, 1.2, 1.2, 1.2, 0.08);
            sLevel.playSound(null, sp.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 1.2F);
            sp.sendSystemMessage(Component.literal(
                    "§d【大道参悟】已研习并激活功法 §e" + title + "§d！被动神通已生效"
                            + (unlockedSpell ? "，并同步解锁专属高阶法术至主模组【法术轮盘】！" : "。")
            ));
            player.getCooldowns().addCooldown(this, 25);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§6【本界功法典籍 · 接入主模组法术体系】"));
        tooltip.add(Component.literal("§e参悟境界：" + minRealmLabel));
        tooltip.add(Component.literal("§b被动神通：" + passiveDesc));
        tooltip.add(Component.literal("§d附带术法：" + activeDesc));
        tooltip.add(Component.literal("§a右键参悟：研习功法并直接解锁对应法术至主模组法术栏位"));
    }
}
