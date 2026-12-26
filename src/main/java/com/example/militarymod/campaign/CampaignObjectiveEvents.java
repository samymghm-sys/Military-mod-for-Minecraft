package com.example.militarymod.campaign;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import com.example.militarymod.network.MissionNetwork;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Lightweight server-authoritative story objective runner.
 * Waypoints are generated from the player's mission briefing position and heading,
 * so missions work in existing worlds without requiring a prebuilt map.
 */
@Mod.EventBusSubscriber(modid = "militarymod")
public final class CampaignObjectiveEvents {
    private static final String ROOT = "militarymod_campaign";
    private static final double[] DISTANCES = {18.0D, 38.0D, 62.0D};
    private static final String[][] TASKS = {
            {"Rendezvous with the convoy", "Reach the marked route checkpoint", "Return to command with the convoy"},
            {"Reach the mountain road", "Cross the high-pass marker", "Reach the safe staging point"},
            {"Travel to the relay station", "Inspect the signal marker", "Return with the relay report"},
            {"Reach the alternate route", "Pass the night checkpoint", "Arrive at the safe route exit"},
            {"Locate the harbor approach", "Reach the staging marker", "Escort the group to the safe zone"},
            {"Reach the communications station", "Restore the field relay", "Return to the squad rendezvous"},
            {"Travel to the last known position", "Locate the support marker", "Bring the team back to the rally point"},
            {"Reach the old station", "Inspect the records marker", "Return to the command rendezvous"},
            {"Reach the supply depot", "Collect the relief marker", "Deliver supplies to the settlement"},
            {"Reach the operations briefing point", "Inspect the evidence marker", "Return to the team"},
            {"Reach the final route marker", "Confirm the operation choice", "Return to the command rally point"},
            {"Reach the homecoming route", "Meet the returning team", "Return to headquarters"}
    };

    private CampaignObjectiveEvents() {}

    public static void begin(ServerPlayer player, String missionId) {
        int index = CampaignCatalog.STORY_MISSIONS.indexOf(missionId);
        if (index < 0) return;
        var data = CampaignCatalog.data(player);
        data.putDouble("anchor_x", player.getX());
        data.putDouble("anchor_y", player.getY());
        data.putDouble("anchor_z", player.getZ());
        data.putFloat("anchor_yaw", player.getYRot());
        data.putInt("objective_stage", 0);
        data.putInt("objective_mission_index", index);
        player.displayClientMessage(new TextComponent("OBJECTIVE 1/3: " + TASKS[index][0]), false);
        player.displayClientMessage(new TextComponent("RADIO: Follow the cyan waypoint particles. The next marker is ahead."), false);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        var data = CampaignCatalog.data(player);
        String mission = data.getString("active_mission");
        if (mission.isEmpty() || !CampaignCatalog.isStoryMission(mission) || player.tickCount % 5 != 0) return;
        int index = CampaignCatalog.STORY_MISSIONS.indexOf(mission);
        if (index < 0) return;
        int stage = data.getInt("objective_stage");
        if (stage < 0 || stage >= DISTANCES.length) return;

        float yaw = data.getFloat("anchor_yaw");
        double radians = Math.toRadians(yaw);
        double anchorX = data.getDouble("anchor_x");
        double anchorZ = data.getDouble("anchor_z");
        double targetX = anchorX - Math.sin(radians) * DISTANCES[stage];
        double targetZ = anchorZ + Math.cos(radians) * DISTANCES[stage];
        double targetY = data.getDouble("anchor_y");
        if (player.level instanceof ServerLevel level) {
            if (player.tickCount % 20 == 0) {
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, targetX, targetY + 1.1D, targetZ,
                        5, 0.45D, 0.35D, 0.45D, 0.0D);
            }
        }
        double dx = player.getX() - targetX;
        double dz = player.getZ() - targetZ;
        if (dx * dx + dz * dz > 16.0D || Math.abs(player.getY() - targetY) > 8.0D) return;

        int next = stage + 1;
        data.putInt("objective_stage", next);
        if (next < DISTANCES.length) {
            player.displayClientMessage(new TextComponent("OBJECTIVE " + (next + 1) + "/3: " + TASKS[index][next]), false);
            player.displayClientMessage(new TextComponent("CHECKPOINT SECURED  •  NEXT WAYPOINT MARKED"), false);
            return;
        }

        CampaignCatalog.complete(player, mission);
        player.displayClientMessage(new TextComponent("MISSION COMPLETE: " + mission), false);
        int completed = CampaignCatalog.completedMissions(player);
        player.displayClientMessage(new TextComponent("CAMPAIGN PROGRESS: " + completed + "/12"), false);
        if (completed == CampaignCatalog.STORY_MISSIONS.size()) {
            player.displayClientMessage(new TextComponent("IRON HORIZON COMPLETE: Choose your campaign epilogue."), false);
            MissionNetwork.openEndingScreen(player);
        } else {
            player.displayClientMessage(new TextComponent("COMMAND: The next story chapter is now unlocked."), false);
        }
    }
}
