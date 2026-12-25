package com.example.militarymod.network;

import com.example.militarymod.MilitaryMod;
import com.example.militarymod.vehicle.TankEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import java.util.function.Supplier;

public final class TankNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MilitaryMod.MOD_ID, "tanks"), () -> VERSION, VERSION::equals, VERSION::equals);
    private TankNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(0, AimTank.class, AimTank::encode, AimTank::decode, AimTank::handle);
        CHANNEL.registerMessage(1, FireTank.class, FireTank::encode, FireTank::decode, FireTank::handle);
    }
    public static void aim(int id, float yaw, float pitch) { CHANNEL.sendToServer(new AimTank(id, yaw, pitch)); }
    public static void fire(int id) { CHANNEL.sendToServer(new FireTank(id)); }

    private static class AimTank {
        private final int id; private final float yaw, pitch;
        AimTank(int id,float yaw,float pitch){this.id=id;this.yaw=yaw;this.pitch=pitch;}
        static void encode(AimTank m,FriendlyByteBuf b){b.writeVarInt(m.id);b.writeFloat(m.yaw);b.writeFloat(m.pitch);}
        static AimTank decode(FriendlyByteBuf b){return new AimTank(b.readVarInt(),b.readFloat(),b.readFloat());}
        static void handle(AimTank m,Supplier<NetworkEvent.Context> s){
            NetworkEvent.Context c=s.get(); c.enqueueWork(()->{
                ServerPlayer p=c.getSender(); if(p==null)return;
                Entity e=p.level.getEntity(m.id);
                if(!(e instanceof TankEntity tank)||!tank.isAlive()||p.getVehicle()!=tank||tank.getControllingPassenger()!=p||p.distanceToSqr(tank)>100.0D)return;
                if(!Float.isFinite(m.yaw)||!Float.isFinite(m.pitch))return;
                tank.setTurretAim(m.yaw,m.pitch);
            }); c.setPacketHandled(true);
        }
    }
    private static class FireTank {
        private final int id; FireTank(int id){this.id=id;}
        static void encode(FireTank m,FriendlyByteBuf b){b.writeVarInt(m.id);}
        static FireTank decode(FriendlyByteBuf b){return new FireTank(b.readVarInt());}
        static void handle(FireTank m,Supplier<NetworkEvent.Context> s){
            NetworkEvent.Context c=s.get(); c.enqueueWork(()->{
                ServerPlayer p=c.getSender(); if(p==null)return;
                Entity e=p.level.getEntity(m.id);
                if(!(e instanceof TankEntity tank)||!tank.isAlive()||p.getVehicle()!=tank||tank.getControllingPassenger()!=p||p.distanceToSqr(tank)>100.0D)return;
                tank.fireMainCannon(p);
            }); c.setPacketHandled(true);
        }
    }
}
