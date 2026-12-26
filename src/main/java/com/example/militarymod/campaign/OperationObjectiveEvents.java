package com.example.militarymod.campaign;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Repeatable server-authoritative objective flow for the eleven post-campaign assignments. */
@Mod.EventBusSubscriber(modid = "militarymod")
public final class OperationObjectiveEvents {
    private static final String[] IDS = {
            "border_watch", "checkpoint", "search_rescue", "medical_evac", "convoy_escort",
            "roadside_assist", "fire_response", "recon_patrol", "base_supply", "peacekeeping",
            "backup_request"
    };
    private static final String[][] TASKS = {
            {"Reach the frontier observation point", "Inspect the marked boundary sector", "Return to the command rendezvous"},
            {"Reach the checkpoint", "Inspect the road approach", "Report back to checkpoint command"},
            {"Reach the last known location", "Search the marked area", "Return to the rescue rendezvous"},
            {"Reach the aid station", "Collect the evacuation marker", "Reach the medical handover point"},
            {"Rendezvous with the supply route", "Reach the convoy waypoint", "Deliver the convoy to the outpost"},
            {"Reach the stranded vehicle", "Inspect the roadside assistance marker", "Return to the service rendezvous"},
            {"Reach the emergency staging point", "Collect the response supplies", "Deliver them to the fire crew"},
            {"Reach the patrol sector", "Inspect the marked observation point", "Return to the patrol base"},
            {"Reach the supply depot", "Collect the base resupply marker", "Deliver supplies to headquarters"},
            {"Reach the community center", "Visit the marked assistance point", "Return to the community liaison"},
            {"Reach the backup rally point", "Assist the marked support position", "Report back to command"}
    };
    private static final double[] DISTANCES = {16.0D, 34.0D, 54.0D};

    private OperationObjectiveEvents() {}

    public static boolean isOperation(String id) {
        for (String candidate : IDS) if (candidate.equals(id)) return true;
        return false;
    }

    public static void begin(ServerPlayer player, String id) {
        int index = indexOf(id);
        if (index < 0) return;
        var data = player.getPersistentData();
        data.putString("militarymod_operation_active", id);
        data.putDouble("militarymod_operation_x", player.getX());
        data.putDouble("militarymod_operation_y", player.getY());
        data.putDouble("militarymod_operation_z", player.getZ());
        data.putFloat("militarymod_operation_yaw", player.getYRot());
        data.putInt("militarymod_operation_stage", 0);
        player.displayClientMessage(new TextComponent("ASSIGNMENT 1/3: " + TASKS[index][0]), false);
        player.displayClientMessage(new TextComponent("RADIO: Follow the marked field waypoints."), false);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || player.tickCount % 5 != 0) return;
        var data = player.getPersistentData();
        String id = data.getString("militarymod_operation_active");
        int index = indexOf(id);
        if (index < 0) return;
        int stage = data.getInt("militarymod_operation_stage");
        if (stage < 0 || stage >= DISTANCES.length) return;

        double yaw = Math.toRadians(data.getFloat("militarymod_operation_yaw"));
        double targetX = data.getDouble("militarymod_operation_x") - Math.sin(yaw) * DISTANCES[stage];
        double targetZ = data.getDouble("militarymod_operation_z") + Math.cos(yaw) * DISTANCES[stage];
        double targetY = data.getDouble("militarymod_operation_y");
        if (player.level instanceof ServerLevel level && player.tickCount % 20 == 0) {
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, targetX, targetY + 1.0D, targetZ,
                    4, 0.35D, 0.3D, 0.35D, 0.0D);
        }
        double dx = player.getX() - targetX;
        double dz = player.getZ() - targetZ;
        if (dx * dx + dz * dz > 16.0D || Math.abs(player.getY() - targetY) > 8.0D) return;

        int next = stage + 1;
        data.putInt("militarymod_operation_stage", next);
        if (next < DISTANCES.length) {
            player.displayClientMessage(new TextComponent("ASSIGNMENT " + (next + 1) + "/3: " + TASKS[index][next]), false);
            player.displayClientMessage(new TextComponent("FIELD CHECKPOINT COMPLETE  •  NEXT WAYPOINT MARKED"), false);
            return;
        }

        data.putString("militarymod_operation_active", "");
        data.putInt("militarymod_operations_completed", data.getInt("militarymod_operations_completed") + 1);
        player.displayClientMessage(new TextComponent("ASSIGNMENT COMPLETE: " + id), false);
        player.displayClientMessage(new TextComponent("COMMAND: Return to the operations board for another assignment."), false);
    }

    private static int indexOf(String id) {
        for (int i = 0; i < IDS.length; i++) if (IDS[i].equals(id)) return i;
        return -1;
    }
}
