package com.example.militarymod.network;

import com.example.militarymod.MilitaryMod;
import com.example.militarymod.campaign.CampaignCatalog;
import com.example.militarymod.campaign.CampaignObjectiveEvents;
import com.example.militarymod.campaign.OperationObjectiveEvents;
import com.example.militarymod.client.CampaignEndingScreen;
import com.example.militarymod.client.CharacterSelectScreen;
import com.example.militarymod.client.CampaignIntroScreen;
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
                StartPatrol::decode, StartPatrol::handle);
        CHANNEL.registerMessage(2, AcceptMission.class, AcceptMission::encode,
                AcceptMission::decode, AcceptMission::handle);
        CHANNEL.registerMessage(3, SelectEnding.class, SelectEnding::encode, SelectEnding::decode, SelectEnding::handle);
        CHANNEL.registerMessage(4, OpenEndingScreen.class, OpenEndingScreen::encode, OpenEndingScreen::decode, OpenEndingScreen::handle);
        CHANNEL.registerMessage(5, OpenOperationsScreen.class, OpenOperationsScreen::encode, OpenOperationsScreen::decode, OpenOperationsScreen::handle);
    }

    public static void openFor(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new OpenCommandScreen());
    }

    public static void startPatrol(String role) {
        CHANNEL.sendToServer(new StartPatrol(role));
    }

    public static void acceptMission(String missionId) {
        CHANNEL.sendToServer(new AcceptMission(missionId));
    }

    public static void chooseEnding(String endingId) { CHANNEL.sendToServer(new SelectEnding(endingId)); }

    public static void openEndingScreen(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new OpenEndingScreen());
    }

    public static void openOperationsBoard() { CHANNEL.sendToServer(new OpenOperationsScreen()); }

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
                                    .setScreen(new CampaignIntroScreen()));
                }
            });
            ctx.setPacketHandled(true);
        }
    }

    public static class AcceptMission {
        private final String missionId;
        public AcceptMission(String missionId) { this.missionId = missionId; }
        static void encode(AcceptMission msg, FriendlyByteBuf buf) { buf.writeUtf(msg.missionId, 32); }
        static AcceptMission decode(FriendlyByteBuf buf) { return new AcceptMission(buf.readUtf(32)); }
        static void handle(AcceptMission msg, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> {
                ServerPlayer player = ctx.getSender();
                if (player == null || player.isRemoved()) return;
                if (CampaignCatalog.isStoryMission(msg.missionId)) {
                    if (CampaignCatalog.hero(player).isEmpty()) {
                        player.displayClientMessage(new TextComponent("CAMPAIGN: Choose one of the four protagonists first."), false);
                        return;
                    }
                    if (!CampaignCatalog.canStart(player, msg.missionId)) {
                        player.displayClientMessage(new TextComponent("CAMPAIGN: Complete the previous chapter before starting this mission."), false);
                        return;
                    }
                    CampaignCatalog.start(player, msg.missionId);
                    CampaignObjectiveEvents.begin(player, msg.missionId);
                    player.displayClientMessage(new TextComponent("IRON HORIZON: Story mission accepted — " + msg.missionId + "."), false);
                    player.displayClientMessage(new TextComponent("OBJECTIVE: Follow the active story briefing and complete the mission to unlock the next chapter."), false);
                    return;
                }
                if (!CampaignCatalog.operationsUnlocked(player)) {
                    player.displayClientMessage(new TextComponent("IRON HORIZON: Complete all twelve story missions to unlock the post-campaign operations board."), false);
                    return;
                }
                if (player.getPersistentData().getString("militarymod_faction").isEmpty()) {
                    player.displayClientMessage(new TextComponent("COMMAND: Choose a faction before accepting assignments."), false);
                    return;
                }
                if (OperationObjectiveEvents.isOperation(msg.missionId)
                        && !player.getPersistentData().getString("militarymod_operation_active").isEmpty()) {
                    player.displayClientMessage(new TextComponent("COMMAND: Finish your current field assignment before accepting another."), false);
                    return;
                }
                String title;
                String objective;
                switch (msg.missionId) {
                    case "border_watch": title = "Border watch"; objective = "Observe the frontier and report unusual activity."; break;
                    case "checkpoint": title = "Checkpoint duty"; objective = "Staff the community checkpoint and keep the road orderly."; break;
                    case "search_rescue": title = "Search and rescue"; objective = "Locate a missing traveller and escort them to safety."; break;
                    case "medical_evac": title = "Medical evacuation"; objective = "Reach the aid station and escort the patient to the clinic."; break;
                    case "convoy_escort": title = "Supply convoy"; objective = "Escort a supply truck to the outpost."; break;
                    case "roadside_assist": title = "Roadside assistance"; objective = "Help a stranded civilian and get their vehicle moving."; break;
                    case "fire_response": title = "Fire response"; objective = "Deliver emergency supplies to the fire crew."; break;
                    case "recon_patrol": title = "Area patrol"; objective = "Survey the surrounding area and report back to command."; break;
                    case "base_supply": title = "Base resupply"; objective = "Collect and deliver essential supplies to the base."; break;
                    case "peacekeeping": title = "Community support"; objective = "Help residents and keep the settlement safe."; break;
                    case "backup_request": title = "Backup request"; objective = "Respond to the support call and assist the assigned team at the marked rendezvous point."; break;
                    default: return;
                }
                player.getPersistentData().putString("militarymod_active_mission", msg.missionId);
                player.getPersistentData().putLong("militarymod_mission_started", player.level.getGameTime());
                OperationObjectiveEvents.begin(player, msg.missionId);
                player.displayClientMessage(new TextComponent("COMMAND: Assignment accepted - " + title + "."), false);
                player.displayClientMessage(new TextComponent("OBJECTIVE: " + objective), false);
                player.displayClientMessage(new TextComponent("RADIO: Return to command when the assignment is complete."), false);
            });
            ctx.setPacketHandled(true);
        }
    }

    public static class StartPatrol {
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

    public static class SelectEnding {
        private final String endingId;
        public SelectEnding(String endingId) { this.endingId = endingId; }
        static void encode(SelectEnding msg, FriendlyByteBuf buf) { buf.writeUtf(msg.endingId, 32); }
        static SelectEnding decode(FriendlyByteBuf buf) { return new SelectEnding(buf.readUtf(32)); }
        static void handle(SelectEnding msg, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> {
                ServerPlayer player = ctx.getSender();
                if (player == null || player.isRemoved()) return;
                if (!CampaignCatalog.setEnding(player, msg.endingId)) {
                    player.displayClientMessage(new TextComponent("CAMPAIGN: Finish all twelve story missions before selecting an epilogue."), false);
                    return;
                }
                player.displayClientMessage(new TextComponent("IRON HORIZON EPILOGUE LOCKED IN: " + msg.endingId), false);
            });
            ctx.setPacketHandled(true);
        }
    }


    /** Client requests the board; server validates progression and sends the screen packet back. */
    public static class OpenOperationsScreen {
        static void encode(OpenOperationsScreen msg, FriendlyByteBuf buf) {}
        static OpenOperationsScreen decode(FriendlyByteBuf buf) { return new OpenOperationsScreen(); }
        static void handle(OpenOperationsScreen msg, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> {
                ServerPlayer player = ctx.getSender();
                if (player != null) {
                    if (player.isRemoved() || !CampaignCatalog.operationsUnlocked(player)) {
                        player.displayClientMessage(new TextComponent("COMMAND: Complete all twelve story missions to unlock this operations board."), false);
                        return;
                    }
                    CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new OpenOperationsScreen());
                    return;
                }
                net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(
                        net.minecraftforge.api.distmarker.Dist.CLIENT,
                        () -> () -> net.minecraft.client.Minecraft.getInstance()
                                .setScreen(new com.example.militarymod.client.PostCampaignOperationsScreen()));
            });
            ctx.setPacketHandled(true);
        }
    }

    public static class OpenEndingScreen {
        static void encode(OpenEndingScreen msg, FriendlyByteBuf buf) {}
        static OpenEndingScreen decode(FriendlyByteBuf buf) { return new OpenEndingScreen(); }
        static void handle(OpenEndingScreen msg, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(
                    net.minecraftforge.api.distmarker.Dist.CLIENT,
                    () -> () -> net.minecraft.client.Minecraft.getInstance()
                            .setScreen(new CampaignEndingScreen())));
            ctx.setPacketHandled(true);
        }
    }
}