package com.example.militarymod.campaign;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Data-backed campaign identity and persistent player campaign state. */
public final class CampaignCatalog {
    public static final List<String> HEROES = Collections.unmodifiableList(Arrays.asList(
            "captain_sam", "captain_ashkan", "major_sepehr", "captain_zaker"));
    public static final List<String> STORY_MISSIONS = Collections.unmodifiableList(Arrays.asList(
            "story_01_convoy_departure", "story_02_mountain_pass", "story_03_broken_signal",
            "story_04_night_route", "story_05_safe_harbor", "story_06_blackout",
            "story_07_missing_team", "story_08_old_station", "story_09_last_supply",
            "story_10_the_reveal", "story_11_final_horizon", "story_12_homecoming"));
    public static final List<String> ENDINGS = Collections.unmodifiableList(Arrays.asList(
            "heroic_dawn", "broken_shield", "last_stand", "shadow_protocol", "home_together"));

    private static final String ROOT = "militarymod_campaign";

    private CampaignCatalog() {}

    public static boolean isHero(String id) { return HEROES.contains(id); }
    public static boolean isStoryMission(String id) { return STORY_MISSIONS.contains(id); }

    public static CompoundTag data(ServerPlayer player) {
        CompoundTag root = player.getPersistentData();
        if (!root.contains(ROOT)) root.put(ROOT, new CompoundTag());
        return root.getCompound(ROOT);
    }

    public static boolean chooseHero(ServerPlayer player, String heroId) {
        if (!isHero(heroId)) return false;
        data(player).putString("hero", heroId);
        return true;
    }

    public static String hero(ServerPlayer player) { return data(player).getString("hero"); }
    public static int completedMissions(ServerPlayer player) { return data(player).getInt("completed"); }
    public static String ending(ServerPlayer player) { return data(player).getString("ending"); }

    public static boolean canStart(ServerPlayer player, String missionId) {
        int index = STORY_MISSIONS.indexOf(missionId);
        return index >= 0 && index <= completedMissions(player) && !hero(player).isEmpty();
    }

    public static void start(ServerPlayer player, String missionId) {
        data(player).putString("active_mission", missionId);
        data(player).putLong("mission_started", player.level.getGameTime());
    }

    /** Advances only the next sequential chapter; repeated completion cannot skip chapters. */
    public static boolean complete(ServerPlayer player, String missionId) {
        int index = STORY_MISSIONS.indexOf(missionId);
        if (index < 0 || !missionId.equals(data(player).getString("active_mission"))) return false;
        int completed = completedMissions(player);
        if (index == completed) data(player).putInt("completed", completed + 1);
        data(player).remove("active_mission");
        if (completedMissions(player) == STORY_MISSIONS.size() && ending(player).isEmpty()) {
            data(player).putBoolean("open_operations", true);
        }
        return true;
    }

    public static boolean setEnding(ServerPlayer player, String endingId) {
        if (completedMissions(player) < STORY_MISSIONS.size() || !ENDINGS.contains(endingId)) return false;
        data(player).putString("ending", endingId);
        return true;
    }

    public static boolean operationsUnlocked(ServerPlayer player) {
        return data(player).getBoolean("open_operations");
    }
}
