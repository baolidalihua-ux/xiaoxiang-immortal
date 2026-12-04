package com.xiaoxiang.immortal.registry;

import com.xiaoxiang.immortal.XiaoxiangImmortalMod;
import com.xiaoxiang.immortal.block.HighTierSpiritFieldBlock;
import com.xiaoxiang.immortal.block.SpiritualCropBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, XiaoxiangImmortalMod.MOD_ID);

    public static final RegistryObject<Block> IMMORTAL_JADE_BLOCK = BLOCKS.register(
            "immortal_jade_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DIAMOND)
                    .strength(4.0F, 12.0F)
                    .sound(SoundType.AMETHYST)
                    .lightLevel(state -> 10)
                    .requiresCorrectToolForDrops())
    );

    public static final RegistryObject<Block> IMMORTAL_JADE_ORE = BLOCKS.register(
            "immortal_jade_ore",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.QUARTZ)
                    .strength(3.5F, 8.0F)
                    .sound(SoundType.STONE)
                    .lightLevel(state -> 6)
                    .requiresCorrectToolForDrops())
    );

    public static final RegistryObject<Block> HONGMENG_STONE = BLOCKS.register(
            "hongmeng_stone",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(8.0F, 36.0F)
                    .sound(SoundType.AMETHYST)
                    .lightLevel(state -> 14)
                    .requiresCorrectToolForDrops())
    );

    public static final RegistryObject<Block> IMMORTAL_LOTUS_CROP = BLOCKS.register(
            "immortal_lotus_crop",
            () -> new SpiritualCropBlock(
                    BlockBehaviour.Properties.copy(Blocks.WHEAT).lightLevel(s -> 7),
                    ModItems.IMMORTAL_LOTUS_SEEDS
            )
    );

    public static final RegistryObject<Block> HONGMENG_HERB_CROP = BLOCKS.register(
            "hongmeng_herb_crop",
            () -> new SpiritualCropBlock(
                    BlockBehaviour.Properties.copy(Blocks.WHEAT).lightLevel(s -> 10),
                    ModItems.HONGMENG_HERB_SEEDS
            )
    );

    public static final RegistryObject<Block> CELESTIAL_SPIRIT_FIELD = BLOCKS.register(
            "celestial_spirit_field",
            () -> new HighTierSpiritFieldBlock(
                    BlockBehaviour.Properties.copy(Blocks.FARMLAND).strength(1.8F, 6.0F).lightLevel(s -> 8),
                    8, 3.0, 0.15F, "天品灵田"
            )
    );

    public static final RegistryObject<Block> DIVINE_SPIRIT_FIELD = BLOCKS.register(
            "divine_spirit_field",
            () -> new HighTierSpiritFieldBlock(
                    BlockBehaviour.Properties.copy(Blocks.FARMLAND).strength(2.4F, 12.0F).lightLevel(s -> 11),
                    16, 5.0, 0.35F, "神品灵田"
            )
    );

    public static final RegistryObject<Block> PRIMORDIAL_SPIRIT_FIELD = BLOCKS.register(
            "primordial_spirit_field",
            () -> new HighTierSpiritFieldBlock(
                    BlockBehaviour.Properties.copy(Blocks.FARMLAND).strength(3.2F, 24.0F).lightLevel(s -> 14),
                    32, 8.0, 0.70F, "太初混沌灵田"
            )
    );
}
