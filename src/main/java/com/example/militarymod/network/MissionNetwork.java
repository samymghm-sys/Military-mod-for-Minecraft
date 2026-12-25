package com.example.militarymod.network;

import com.example.militarymod.MilitaryMod;
import com.example.militarymod.client.MissionCatalogScreen;
import com.example.militarymod.registry.ModEntities;
import com.example.militarymod.vehicle.HumveeEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import java.util.function.Supplier;

/** Server-authoritative mission briefing and patrol assignment flow. */
public final class MissionNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MilitaryMod.MOD_ID, "missions"),
            () -> VERSION, VERSION::equals, VERSION::equals);

    private MissionNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(0, OpenCommandScreen.class, OpenCommandScreen::encode,
                OpenCommandScreen::decode, OpenCommandScreen::handle);
        CHANNEL.registerMessage(1, StartPatrol.class, StartPatrol::encode,
                StartPatrol::decode, StartPatrol::handle);\n        CHANNEL.registerMessage(2, AcceptMission.class, AcceptMission::encode,\n                AcceptMission::decode, AcceptMission::handle);
    }

    public static void openFor(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new OpenCommandScreen());
    }

    public static void startPatrol(String role) {
        CHANNEL.sendToServer(new StartPatrol(role));
    }

    public static class OpenCommandScreen {
        static void encode(OpenCommandScreen msg, FriendlyByteBuf buf) {}
        static OpenCommandScreen decode(FriendlyByteBuf buf) { return new OpenCommandScreen(); }
        static void handle(OpenCommandScreen msg, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> {
                if (net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient()) {
                    net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(
                            net.minecraftforge.api.distmarker.Dist.CLIENT,
                            () -> () -> net.minecraft.client.Minecraft.getInstance()
                                    .setScreen(new MissionCatalogScreen()));
                }
            });
            ctx.setPacketHandled(true);
        }
    }

    public static class AcceptMission {\n        private final String missionId;\n        public AcceptMission(String missionId) { this.missionId = missionId; }\n        static void encode(AcceptMission msg, FriendlyByteBuf buf) { buf.writeUtf(msg.missionId, 32); }\n        static AcceptMission decode(FriendlyByteBuf buf) { return new AcceptMission(buf.readUtf(32)); }\n        static void handle(AcceptMission msg, Supplier<NetworkEvent.Context> supplier) {\n            NetworkEvent.Context ctx = supplier.get();\n            ctx.enqueueWork(() -> {\n                ServerPlayer player = ctx.getSender();\n                if (player == null || player.isRemoved()) return;\n                if (player.getPersistentData().getString("militarymod_faction").isEmpty()) {\n                    player.displayClientMessage(new TextComponent("COMMAND: Choose a faction before accepting assignments."), false);\n                    return;\n                }\n                String title;\n                String objective;\n                switch (msg.missionId) {\n                    case "border_watch": title = "Border watch"; objective = "Observe the frontier and report unusual activity."; break;\n                    case "checkpoint": title = "Checkpoint duty"; objective = "Staff the community checkpoint and keep the road orderly."; break;\n                    case "search_rescue": title = "Search and rescue"; objective = "Locate a missing traveller and escort them to safety."; break;\n                    case "medical_evac": title = "Medical evacuation"; objective = "Reach the aid station and escort the patient to the clinic."; break;\n                    case "convoy_escort": title = "Supply convoy"; objective = "Escort a supply truck to the outpost."; break;\n                    case "roadside_assist": title = "Roadside assistance"; objective = "Help a stranded civilian and get their vehicle moving."; break;\n                    case "fire_response": title = "Fire response"; objective = "Deliver emergency supplies to the fire crew."; break;\n                    case "recon_patrol": title = "Area patrol"; objective = "Survey the surrounding area and report back to command."; break;\n                    case "base_supply": title = "Base resupply"; objective = "Collect and deliver essential supplies to the base."; break;\n                    case "peacekeeping": title = "Community support"; objective = "Help residents and keep the settlement safe."; break;\n                    default: return;\n                }\n                player.getPersistentData().putString("militarymod_active_mission", msg.missionId);\n                player.getPersistentData().putLong("militarymod_mission_started", player.level.getGameTime());\n                player.displayClientMessage(new TextComponent("COMMAND: Assignment accepted - " + title + "."), false);\n                player.displayClientMessage(new TextComponent("OBJECTIVE: " + objective), false);\n                player.displayClientMessage(new TextComponent("RADIO: Return to command when the assignment is complete."), false);\n            });\n            ctx.setPacketHandled(true);\n        }\n    }\n\n    public static class StartPatrol {
        private final String role;
        public StartPatrol(String role) { this.role = role; }
        static void encode(StartPatrol msg, FriendlyByteBuf buf) { buf.writeUtf(msg.role, 16); }
        static StartPatrol decode(FriendlyByteBuf buf) { return new StartPatrol(buf.readUtf(16)); }
        static void handle(StartPatrol msg, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> {
                ServerPlayer player = ctx.getSender();
                if (player == null || player.isPassenger() || player.isRemoved()) return;
                if (player.getPersistentData().getString("militarymod_faction").isEmpty()) {
                    player.displayClientMessage(new TextComponent("COMMAND: Choose a faction before accepting missions."), false);
                    return;
                }
                int seat;
                String roleName;
                switch (msg.role) {
                    case "driver": seat = 0; roleName = "Driver"; break;
                    case "gunner": seat = 1; roleName = "Vehicle gunner"; break;
                    case "scout": seat = 2; roleName = "Scout"; break;
                    case "medic": seat = 3; roleName = "Medic"; break;
                    default: return;
                }
                if (player.getPersistentData().getLong("militarymod_patrol_cooldown") > player.level.getGameTime()) {
                    player.displayClientMessage(new TextComponent("COMMAND: Stand by. Your next patrol is not ready yet."), false);
                    return;
                }
                Vec3 look = player.getLookAngle();
                HumveeEntity vehicle = ModEntities.HUMVEE.get().create(player.level);
                if (vehicle == null) return;
                vehicle.moveTo(player.getX() + look.x * 3.0D, player.getY(),
                        player.getZ() + look.z * 3.0D, player.getYRot(), 0.0F);
                if (!player.level.noCollision(vehicle) || !player.level.addFreshEntity(vehicle)) {
                    player.displayClientMessage(new TextComponent("COMMAND: Vehicle bay is blocked. Clear some space and try again."), false);
                    return;
                }
                player.getPersistentData().putInt("militarymod_seat", seat);
                if (!player.startRiding(vehicle, true)) {
                    vehicle.discard();
                    player.displayClientMessage(new TextComponent("COMMAND: Could not assign your vehicle seat."), false);
                    return;
                }
                player.getPersistentData().putLong("militarymod_patrol_cooldown", player.level.getGameTime() + 1200L);
                player.getPersistentData().putString("militarymod_patrol_role", msg.role);
                player.displayClientMessage(new TextComponent("COMMANDER: Patrol approved. Your assignment: " + roleName + "."), false);
                player.displayClientMessage(new TextComponent("RADIO: Squad vehicle ready. W/S to move, SHIFT to dismount."), false);
            });
            ctx.setPacketHandled(true);
        }
    }
}
