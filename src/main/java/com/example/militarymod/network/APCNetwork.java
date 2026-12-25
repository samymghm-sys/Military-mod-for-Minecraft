package com.example.militarymod.network;

import com.example.militarymod.MilitaryMod;
import com.example.militarymod.vehicle.APCEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import java.util.function.Supplier;

/** Validated client-to-server input for the APC's fictional arcade roof station. */
public final class APCNetwork {
    private static final String VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MilitaryMod.MOD_ID, "apc_controls"), () -> VERSION, VERSION::equals, VERSION::equals);
    private APCNetwork() {}
    public static void register() {
        CHANNEL.registerMessage(0, FireRoofStation.class, FireRoofStation::encode, FireRoofStation::decode, FireRoofStation::handle);
    }
    public static void fire(int entityId) { CHANNEL.sendToServer(new FireRoofStation(entityId)); }
    private static class FireRoofStation {
        private final int id;
        FireRoofStation(int id) { this.id = id; }
        static void encode(FireRoofStation msg, FriendlyByteBuf buf) { buf.writeVarInt(msg.id); }
        static FireRoofStation decode(FriendlyByteBuf buf) { return new FireRoofStation(buf.readVarInt()); }
        static void handle(FireRoofStation msg, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player == null) return;
                Entity entity = player.level.getEntity(msg.id);
                if (!(entity instanceof APCEntity apc) || !apc.isAlive()
                        || player.getVehicle() != apc || player.getPersistentData().getInt("militarymod_seat") != 1
                        || player.distanceToSqr(apc) > 100.0D) return;
                apc.fireRoofStation(player);
            });
            context.setPacketHandled(true);
        }
    }
}
