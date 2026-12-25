package com.example.militarymod.client;

import com.example.militarymod.MilitaryMod;
import com.example.militarymod.vehicle.ApacheEntity;
import com.example.militarymod.vehicle.HumveeEntity;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ClientRegistry;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = MilitaryMod.MOD_ID, value = Dist.CLIENT)
public final class VehicleSeatKeys {
    private static KeyMapping OPEN_SEATS;

    private VehicleSeatKeys() {}

    @Mod.EventBusSubscriber(modid = MilitaryMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Registration {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                OPEN_SEATS = new KeyMapping("key.militarymod.vehicle_seats", GLFW.GLFW_KEY_LEFT_ALT, "key.categories.gameplay");
                ClientRegistry.registerKeyBinding(OPEN_SEATS);
            });
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || OPEN_SEATS == null) return;
        Minecraft minecraft = Minecraft.getInstance();
        while (OPEN_SEATS.consumeClick()) {
            if (minecraft.player == null || minecraft.screen != null) continue;
            if (minecraft.player.getVehicle() instanceof HumveeEntity || minecraft.player.getVehicle() instanceof ApacheEntity) {
                minecraft.setScreen(new SeatMenuScreen(minecraft.player.getVehicle(), minecraft.player));
            }
        }
    }
}
