package com.example.militarymod.client;

import com.example.militarymod.MilitaryMod;
import com.example.militarymod.vehicle.ApacheEntity;
import com.example.militarymod.vehicle.HumveeEntity;
import com.example.militarymod.vehicle.TankEntity;
import com.example.militarymod.vehicle.APCEntity;
import com.example.militarymod.network.APCNetwork;
import com.example.militarymod.network.TankNetwork;
import com.example.militarymod.network.SeatNetwork;
import com.example.militarymod.network.PartyNetwork;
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
    private static KeyMapping GUNNER_FIRE;
    private static KeyMapping GUNNER_RELOAD;
    private static KeyMapping OPEN_PARTY;

    private VehicleSeatKeys() {}

    @Mod.EventBusSubscriber(modid = MilitaryMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Registration {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                OPEN_SEATS = new KeyMapping("key.militarymod.vehicle_seats", GLFW.GLFW_KEY_LEFT_ALT, "key.categories.gameplay");
                ClientRegistry.registerKeyBinding(OPEN_SEATS);
                GUNNER_FIRE = new KeyMapping("key.militarymod.gunner_fire", GLFW.GLFW_KEY_G, "key.categories.gameplay");
                ClientRegistry.registerKeyBinding(GUNNER_FIRE);
                GUNNER_RELOAD = new KeyMapping("key.militarymod.gunner_reload", GLFW.GLFW_KEY_R, "key.categories.gameplay");
                ClientRegistry.registerKeyBinding(GUNNER_RELOAD);
                OPEN_PARTY = new KeyMapping("key.militarymod.open_party", GLFW.GLFW_KEY_P, "key.categories.gameplay");
                ClientRegistry.registerKeyBinding(OPEN_PARTY);
            });
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || OPEN_SEATS == null || GUNNER_FIRE == null || GUNNER_RELOAD == null || OPEN_PARTY == null) return;
        Minecraft minecraft = Minecraft.getInstance();
        while (OPEN_PARTY.consumeClick()) {
            if (minecraft.player != null && minecraft.screen == null && minecraft.getConnection() != null) {
                PartyNetwork.requestScreen();
            }
        }
        if (minecraft.player != null && minecraft.player.getVehicle() instanceof TankEntity tank) {
            float turretYaw = net.minecraft.util.Mth.wrapDegrees(minecraft.player.getYRot() - tank.getYRot());
            TankNetwork.aim(tank.getId(), turretYaw, minecraft.player.getXRot());
            while (GUNNER_FIRE.consumeClick()) TankNetwork.fire(tank.getId());
        }
        if (!(minecraft.player != null && minecraft.player.getVehicle() instanceof TankEntity)) {
            while (GUNNER_FIRE.consumeClick()) { /* clear queued presses outside tanks */ }
        }
        if (minecraft.player != null && minecraft.player.getVehicle() instanceof APCEntity apc && GUNNER_FIRE.isDown()) {
            APCNetwork.fire(apc.getId());
        }
        if (minecraft.player != null && minecraft.player.getVehicle() instanceof ApacheEntity helicopter) {
            if (GUNNER_FIRE.isDown()) SeatNetwork.fireGunner(helicopter.getId());
            while (GUNNER_RELOAD.consumeClick()) SeatNetwork.reloadGunner(helicopter.getId());
        }
        while (OPEN_SEATS.consumeClick()) {
            if (minecraft.player == null || minecraft.screen != null) continue;
            if (minecraft.player.getVehicle() instanceof HumveeEntity || minecraft.player.getVehicle() instanceof ApacheEntity) {
                minecraft.setScreen(new SeatMenuScreen(minecraft.player.getVehicle(), minecraft.player));
            }
        }
    }
}
