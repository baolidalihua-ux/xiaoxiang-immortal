package com.xiaoxiang.immortal.event;

import com.xiaoxiang.immortal.block.HighTierSpiritFieldBlock;
import com.xiaoxiang.immortal.block.SpiritualCropBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.lang.reflect.Method;
import java.util.List;

/**
 * Two-way Spirit Field harvest synergy:
 * 1. Any mature crop (main-mod alchemy herbs OR realm-exclusive crops) harvested on our HighTierSpiritFieldBlock
 *    receives the full 3x / 5x / 8x harvest multiplier drops.
 * 2. Our SpiritualCropBlock harvested on a main-mod SpiritFieldBlock reflects SpiritFieldBlock.harvestMultiplier()
 *    so realm-exclusive crops fully benefit from main-mod Spirit Fields too.
 */
public class SpiritFieldEvents {

    @SubscribeEvent
    public static void onCropBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (event.getPlayer() != null && event.getPlayer().isCreative()) return;

        BlockPos pos = event.getPos();
        BlockState cropState = event.getState();
        Block cropBlock = cropState.getBlock();
        BlockState soilState = level.getBlockState(pos.below());

        boolean isMature = false;
        if (cropBlock instanceof CropBlock cb) {
            isMature = cb.isMaxAge(cropState);
        } else {
            String desc = cropBlock.getDescriptionId();
            isMature = desc.contains("herb") || desc.contains("ganoderma") || desc.contains("ginseng")
                    || desc.contains("orchid") || desc.contains("lotus") || desc.contains("flower")
                    || desc.contains("bloom") || desc.contains("pepper") || desc.contains("chrysanthemum");
        }
        if (!isMature) return;

        double multiplier = 1.0;
        if (soilState.getBlock() instanceof HighTierSpiritFieldBlock htf) {
            multiplier = htf.getHarvestMultiplier();
        } else if (cropBlock instanceof SpiritualCropBlock && SpiritualCropBlock.isSpiritField(soilState)) {
            multiplier = resolveNativeSpiritFieldHarvestMultiplier(soilState.getBlock());
        }

        if (multiplier <= 1.01) return;

        int guaranteedExtraRolls = (int) Math.floor(multiplier - 1.0);
        double fractional = (multiplier - 1.0) - guaranteedExtraRolls;
        int totalExtraRolls = guaranteedExtraRolls + (level.random.nextDouble() < fractional ? 1 : 0);
        if (totalExtraRolls <= 0) return;

        ItemStack tool = event.getPlayer() != null ? event.getPlayer().getMainHandItem() : ItemStack.EMPTY;
        for (int i = 0; i < totalExtraRolls; i++) {
            List<ItemStack> drops = Block.getDrops(cropState, level, pos, null, event.getPlayer(), tool);
            for (ItemStack drop : drops) {
                if (!drop.isEmpty()) {
                    Block.popResource(level, pos, drop.copy());
                }
            }
        }
    }

    private static double resolveNativeSpiritFieldHarvestMultiplier(Block block) {
        try {
            Method m = block.getClass().getMethod("harvestMultiplier");
            Object res = m.invoke(block);
            if (res instanceof Number n) {
                return Math.max(1.0, n.doubleValue());
            }
        } catch (Throwable ignored) {}
        String id = block.getDescriptionId();
        if (id.contains("immortal_spirit_field")) return 2.5;
        if (id.contains("supreme_spirit_field")) return 2.0;
        if (id.contains("high_spirit_field")) return 1.6;
        if (id.contains("mid_spirit_field")) return 1.35;
        if (id.contains("low_spirit_field")) return 1.15;
        return 1.25;
    }
}
