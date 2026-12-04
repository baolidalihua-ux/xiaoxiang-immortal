package com.xiaoxiang.immortal.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Supplier;

/**
 * Realm-exclusive spiritual crops (Immortal Lotus & Hongmeng Herb):
 * - Strictly requires a Spirit Field (xiaoxiang_cultivation:spirit_fields or HighTierSpiritFieldBlock)
 * - Rejects ordinary vanilla farmland, dirt, and grass
 * - Benefits from both main-mod SpiritFieldBlock and HighTierSpiritFieldBlock growth & harvest bonuses
 */
public class SpiritualCropBlock extends CropBlock {
    public static final int MAX_AGE = 3;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
    public static final TagKey<Block> SPIRIT_FIELDS_TAG = TagKey.create(
            Registries.BLOCK, new ResourceLocation("xiaoxiang_cultivation", "spirit_fields")
    );

    private final Supplier<Item> seedSupplier;

    public SpiritualCropBlock(Properties properties, Supplier<Item> seedSupplier) {
        super(properties);
        this.seedSupplier = seedSupplier;
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return seedSupplier.get();
    }

    @Override
    public IntegerProperty getAgeProperty() {
        return AGE;
    }

    @Override
    public int getMaxAge() {
        return MAX_AGE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    public static boolean isSpiritField(BlockState state) {
        if (state.getBlock() instanceof HighTierSpiritFieldBlock) return true;
        if (state.is(SPIRIT_FIELDS_TAG)) return true;
        ResourceLocation key = ForgeRegistries.BLOCKS.getKey(state.getBlock());
        return key != null && key.getPath().contains("spirit_field");
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return isSpiritField(state);
    }
}
