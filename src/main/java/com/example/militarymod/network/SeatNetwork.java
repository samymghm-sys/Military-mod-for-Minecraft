package com.example.militarymod.network;

import com.example.militarymod.MilitaryMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

/** Small server-authoritative packet for changing a vehicle seat from the Alt menu. */
public final class SeatNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MilitaryMod.MOD_ID, "seats"),
            () -> VERSION, VERSION::equals, VERSION::equals);

    private SeatNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(0, SelectSeat.class, SelectSeat::encode, SelectSeat::decode, SelectSeat::handle);
        CHANNEL.registerMessage(1, FireGunner.class, FireGunner::encode, FireGunner::decode, FireGunner::handle);
        CHANNEL.registerMessage(2, ReloadGunner.class, ReloadGunner::encode, ReloadGunner::decode, ReloadGunner::handle);
    }

    public static void reloadGunner(int vehicleId) {
        CHANNEL.sendToServer(new ReloadGunner(vehicleId));
    }

    public static void fireGunner(int vehicleId) {
        CHANNEL.sendToServer(new FireGunner(vehicleId));
    }

    public static void selectSeat(int vehicleId, int seatIndex) {
        CHANNEL.sendToServer(new SelectSeat(vehicleId, seatIndex));
    }


    public static class ReloadGunner {
        private final int vehicleId;
        public ReloadGunner(int vehicleId) { this.vehicleId = vehicleId; }
        static void encode(ReloadGunner msg, FriendlyByteBuf buf) { buf.writeVarInt(msg.vehicleId); }
        static ReloadGunner decode(FriendlyByteBuf buf) { return new ReloadGunner(buf.readVarInt()); }
        static void handle(ReloadGunner msg, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player == null) return;
                Entity entity = player.level.getEntity(msg.vehicleId);
                if (!(entity instanceof com.example.militarymod.vehicle.ApacheEntity helicopter)) return;
                if (!helicopter.isAlive() || player.getVehicle() != helicopter || player.distanceToSqr(helicopter) > 64.0D) return;
                helicopter.reloadGunnerWeapon(player);
            });
            context.setPacketHandled(true);
        }
    }

    public static class FireGunner {
        private final int vehicleId;
        public FireGunner(int vehicleId) { this.vehicleId = vehicleId; }
        static void encode(FireGunner msg, FriendlyByteBuf buf) { buf.writeVarInt(msg.vehicleId); }
        static FireGunner decode(FriendlyByteBuf buf) { return new FireGunner(buf.readVarInt()); }
        static void handle(FireGunner msg, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player == null) return;
                Entity entity = player.level.getEntity(msg.vehicleId);
                if (!(entity instanceof com.example.militarymod.vehicle.ApacheEntity helicopter)) return;
                if (!helicopter.isAlive() || player.getVehicle() != helicopter || player.distanceToSqr(helicopter) > 64.0D) return;
                helicopter.fireGunnerWeapon(player);
            });
            context.setPacketHandled(true);
        }
    }

    public static class SelectSeat {
        private final int vehicleId;
        private final int seatIndex;

        public SelectSeat(int vehicleId, int seatIndex) {
            this.vehicleId = vehicleId;
            this.seatIndex = seatIndex;
        }

        static void encode(SelectSeat msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.vehicleId);
            buf.writeVarInt(msg.seatIndex);
        }

        static SelectSeat decode(FriendlyByteBuf buf) {
            return new SelectSeat(buf.readVarInt(), buf.readVarInt());
        }

        static void handle(SelectSeat msg, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player == null) return;
                Entity vehicle = player.level.getEntity(msg.vehicleId);
                if (vehicle == null || !vehicle.isAlive()) return;
                if (msg.seatIndex < 0 || msg.seatIndex >= seatCapacity(vehicle)) return;

                Entity current = player.getVehicle();
                // Seat changes are only valid for the vehicle the player is already riding.
                if (current != vehicle || player.distanceToSqr(vehicle) > 64.0D) return;

                // Validate the requested seat before dismounting. A stale client menu
                // must not eject a player when the target seat has become occupied.
                for (Entity passenger : vehicle.getPassengers()) {
                    if (passenger != player && passenger.getPersistentData().getInt("militarymod_seat") == msg.seatIndex) return;
                }
                if (current == vehicle) player.stopRiding();
                player.getPersistentData().putInt("militarymod_seat", msg.seatIndex);
                player.startRiding(vehicle, true);
            });
            context.setPacketHandled(true);
        }

        private static int seatCapacity(Entity entity) {
            if (entity instanceof com.example.militarymod.vehicle.APCEntity) return 10;
            if (entity instanceof com.example.militarymod.vehicle.HumveeEntity) return 4;
            if (entity instanceof com.example.militarymod.vehicle.ApacheEntity apache) return apache.getSeatCapacity();
            return 1;
        }
    }
}
