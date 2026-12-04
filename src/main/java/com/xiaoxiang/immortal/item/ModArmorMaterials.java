package com.xiaoxiang.immortal.item;

import com.xiaoxiang.immortal.registry.ModBlocks;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.EnumMap;
import java.util.function.Supplier;

public enum ModArmorMaterials implements ArmorMaterial {
    IMMORTAL_SOVEREIGN(
            "xiaoxiang_immortal:immortal_sovereign",
            180,
            new int[]{5, 8, 10, 5},
            24,
            SoundEvents.ARMOR_EQUIP_DIAMOND,
            5.0F,
            0.25F,
            () -> Ingredient.of(ModBlocks.IMMORTAL_JADE_BLOCK.get())
    ),
    SAINT_SOVEREIGN(
            "xiaoxiang_immortal:saint_sovereign",
            360,
            new int[]{7, 10, 12, 7},
            32,
            SoundEvents.ARMOR_EQUIP_NETHERITE,
            8.0F,
            0.40F,
            () -> Ingredient.of(ModBlocks.HONGMENG_STONE.get())
    );

    private static final EnumMap<ArmorItem.Type, Integer> BASE_DURABILITY = new EnumMap<>(ArmorItem.Type.class);
    static {
        BASE_DURABILITY.put(ArmorItem.Type.BOOTS, 13);
        BASE_DURABILITY.put(ArmorItem.Type.LEGGINGS, 15);
        BASE_DURABILITY.put(ArmorItem.Type.CHESTPLATE, 16);
        BASE_DURABILITY.put(ArmorItem.Type.HELMET, 11);
    }

    private final String name;
    private final int durabilityMultiplier;
    private final int[] slotProtections;
    private final int enchantmentValue;
    private final SoundEvent equipSound;
    private final float toughness;
    private final float knockbackResistance;
    private final Supplier<Ingredient> repairIngredient;

    ModArmorMaterials(
            String name, int durabilityMultiplier, int[] slotProtections, int enchantmentValue,
            SoundEvent equipSound, float toughness, float knockbackResistance, Supplier<Ingredient> repairIngredient
    ) {
        this.name = name;
        this.durabilityMultiplier = durabilityMultiplier;
        this.slotProtections = slotProtections;
        this.enchantmentValue = enchantmentValue;
        this.equipSound = equipSound;
        this.toughness = toughness;
        this.knockbackResistance = knockbackResistance;
        this.repairIngredient = repairIngredient;
    }

    @Override
    public int getDurabilityForType(ArmorItem.Type type) {
        return BASE_DURABILITY.get(type) * this.durabilityMultiplier;
    }

    @Override
    public int getDefenseForType(ArmorItem.Type type) {
        return switch (type) {
            case BOOTS -> slotProtections[0];
            case LEGGINGS -> slotProtections[1];
            case CHESTPLATE -> slotProtections[2];
            case HELMET -> slotProtections[3];
        };
    }

    @Override public int getEnchantmentValue() { return enchantmentValue; }
    @Override public SoundEvent getEquipSound() { return equipSound; }
    @Override public Ingredient getRepairIngredient() { return repairIngredient.get(); }
    @Override public String getName() { return name; }
    @Override public float getToughness() { return toughness; }
    @Override public float getKnockbackResistance() { return knockbackResistance; }
}
