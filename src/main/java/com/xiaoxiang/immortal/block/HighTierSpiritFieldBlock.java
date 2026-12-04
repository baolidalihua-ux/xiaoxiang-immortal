package com.xiaoxiang.immortal.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.List;

/**
 * High-tier Spirit Field crafted with Celestial / Divine / Primordial spirit stones.
 * - Permanently hydrated (MOISTURE = 7), never dries out, never tramples into dirt
 * - Accelerates BOTH main-mod alchemy herbs/crops and Immortal/Saint realm-exclusive crops
 * - Multiplies harvest yields via SpiritFieldEvents
 */
public class HighTierSpiritFieldBlock extends FarmBlock {
    private final int growthMultiplier;
    private final double harvestMultiplier;
    private final float bonemealChance;
    private final String tierLabel;

    public HighTierSpiritFieldBlock(
            Properties properties,
            int growthMultiplier,
            double harvestMultiplier,
            float bonemealChance,
            String tierLabel
    ) {
        super(properties);
        this.growthMultiplier = growthMultiplier;
        this.harvestMultiplier = harvestMultiplier;
        this.bonemealChance = bonemealChance;
        this.tierLabel = tierLabel;
        this.registerDefaultState(this.stateDefinition.any().setValue(MOISTURE, 7));
    }

    public int getGrowthMultiplier() {
        return growthMultiplier;
    }

    public double getHarvestMultiplier() {
        return harvestMultiplier;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        // Immune to trampling: never reverts to dirt
        entity.causeFallDamage(fallDistance, 1.0F, level.damageSources().fall());
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // Never decays into dirt even if a solid block is temporarily placed above
        if (state.getValue(MOISTURE) < 7) {
            level.setBlock(pos, state.setValue(MOISTURE, 7), 2);
        }
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(MOISTURE) < 7) {
            level.setBlock(pos, state.setValue(MOISTURE, 7), 2);
        }
        BlockPos cropPos = pos.above();
        BlockState cropState = level.getBlockState(cropPos);
        if (cropState.isAir()) return;

        boolean isCrop = cropState.getBlock() instanceof CropBlock
                || cropState.getBlock() instanceof BonemealableBlock
                || cropState.getBlock().getDescriptionId().contains("herb")
                || cropState.getBlock().getDescriptionId().contains("spirit");
        if (!isCrop) return;

        int extraTicks = Math.max(1, growthMultiplier - 1);
        for (int i = 0; i < extraTicks; i++) {
            BlockState current = level.getBlockState(cropPos);
            if (!current.is(cropState.getBlock())) break;
            if (current.isRandomlyTicking()) {
                current.randomTick(level, cropPos, random);
            }
        }
        if (bonemealChance > 0.0F && random.nextFloat() < bonemealChance) {
            BlockState current = level.getBlockState(cropPos);
            if (current.getBlock() instanceof BonemealableBlock bonemealable
                    && bonemealable.isValidBonemealTarget(level, cropPos, current, false)) {
                bonemealable.performBonemeal(level, random, cropPos, current);
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§b" + tierLabel + " §7| §a生长加速 ×" + growthMultiplier + " §7| §e收获倍率 ×" + String.format("%.1f", harvestMultiplier)));
        tooltip.add(Component.literal("§7特性：永不干涸、防踩踏，适配主模组炼丹灵草与仙圣独有灵植"));
        if (bonemealChance > 0.0F) {
            tooltip.add(Component.literal("§d灵脉涌动：随机刻 " + Math.round(bonemealChance * 100) + "% 触发高阶催熟"));
        }
    }
}
