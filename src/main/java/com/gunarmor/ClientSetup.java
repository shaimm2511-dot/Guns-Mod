package com.gunarmor;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemModelsProperties;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public class ClientSetup {
    @Mod.EventBusSubscriber(modid = "gunarmor", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class Setup {
        @SubscribeEvent
        public static void setup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                for (Item gun : new Item[]{ModItems.PISTOL.get(), ModItems.SMG.get(), ModItems.AK47.get(), ModItems.SCAR.get(), ModItems.SHOTGUN.get(), ModItems.SNIPER.get()}) {
                    ItemModelsProperties.register(gun, new ResourceLocation("gunarmor", "attach"),
                            (stack, world, entity) -> (GunItem.has(stack, "silencer") ? 1 : 0)
                                    + (GunItem.has(stack, "scope") ? 2 : 0));
                }
            });
        }
    }

    @Mod.EventBusSubscriber(modid = "gunarmor", value = Dist.CLIENT)
    public static class Zoom {
        @SubscribeEvent
        public static void fov(FOVUpdateEvent event) {
            PlayerEntity player = event.getEntity();
            ItemStack gun = player.getMainHandItem();
            if (player.isShiftKeyDown() && GunItem.has(gun, "scope")) event.setNewfov(0.3F);
        }
    }
}
