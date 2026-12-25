package com.gunarmor;

import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.*;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "gunarmor");

    public static final ItemGroup TAB = new ItemGroup("gunarmor") {
        @Override
        public ItemStack makeIcon() { return new ItemStack(PISTOL.get()); }
    };

    public static final RegistryObject<Item> BULLET = ITEMS.register("bullet",
            () -> new Item(new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> SHELL = plain("shell");
    public static final RegistryObject<Item> ROCKET = plain("rocket");
    public static final RegistryObject<Item> FUEL = plain("fuel");
    public static final RegistryObject<Item> SILENCER = plain("silencer");
    public static final RegistryObject<Item> SCOPE = plain("scope");

    // damage, ticks between shots, pellets, spread, recoil, automatic, ammo, type
    public static final RegistryObject<Item> PISTOL = gun("pistol", 6, 8, 1, 0.015F, 2, false, BULLET, 0);
    public static final RegistryObject<Item> SMG = gun("smg", 4, 2, 1, 0.05F, 0.8F, true, BULLET, 0);
    public static final RegistryObject<Item> AK47 = gun("ak47", 7, 3, 1, 0.035F, 1.5F, true, BULLET, 0);
    public static final RegistryObject<Item> SCAR = gun("scar", 8, 4, 1, 0.02F, 1.2F, true, BULLET, 0);
    public static final RegistryObject<Item> SHOTGUN = gun("shotgun", 3, 20, 8, 0.09F, 6, false, SHELL, 0);
    public static final RegistryObject<Item> SNIPER = gun("sniper", 20, 35, 1, 0.002F, 7, false, BULLET, 0);
    public static final RegistryObject<Item> RPG = gun("rpg", 0, 50, 1, 0, 8, false, ROCKET, 1);
    public static final RegistryObject<Item> FLAMETHROWER = gun("flamethrower", 2, 4, 1, 0, 0, true, FUEL, 2);

    private static RegistryObject<Item> plain(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().tab(TAB)));
    }

    private static RegistryObject<Item> gun(String name, float damage, int delay, int pellets, float spread,
                                            float recoil, boolean auto, RegistryObject<Item> ammo, int type) {
        return ITEMS.register(name, () -> new GunItem(new Item.Properties().tab(TAB).stacksTo(1),
                damage, delay, pellets, spread, recoil, auto, ammo, type));
    }

    public static final RegistryObject<Item> HELMET = armor("steel_helmet", EquipmentSlotType.HEAD);
    public static final RegistryObject<Item> CHEST = armor("steel_chestplate", EquipmentSlotType.CHEST);
    public static final RegistryObject<Item> LEGS = armor("steel_leggings", EquipmentSlotType.LEGS);
    public static final RegistryObject<Item> BOOTS = armor("steel_boots", EquipmentSlotType.FEET);

    private static RegistryObject<Item> armor(String name, EquipmentSlotType slot) {
        return ITEMS.register(name, () -> new ArmorItem(SteelMaterial.INSTANCE, slot, new Item.Properties().tab(TAB)));
    }
}
