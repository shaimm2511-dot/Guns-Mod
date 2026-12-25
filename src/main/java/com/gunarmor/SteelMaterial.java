package com.gunarmor;

import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.Items;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;

public enum SteelMaterial implements IArmorMaterial {
    INSTANCE;

    // order: feet, legs, chest, head
    private static final int[] DURABILITY = {13, 15, 16, 11};
    private static final int[] DEFENSE = {3, 6, 8, 3};

    public int getDurabilityForSlot(EquipmentSlotType slot) { return DURABILITY[slot.getIndex()] * 25; }
    public int getDefenseForSlot(EquipmentSlotType slot) { return DEFENSE[slot.getIndex()]; }
    public int getEnchantmentValue() { return 12; }
    public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_IRON; }
    public Ingredient getRepairIngredient() { return Ingredient.of(Items.IRON_INGOT); }
    public String getName() { return "gunarmor:steel"; }
    public float getToughness() { return 1.0F; }
    public float getKnockbackResistance() { return 0.0F; }
}
