package com.example.militarymod.client;

import com.example.militarymod.network.MissionNetwork;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TextComponent;

/** Sequential twelve-mission story campaign terminal. */
public final class StoryCampaignScreen extends Screen {
    private static final String[][] MISSIONS = {
            {"story_01_convoy_departure","01  CONVOY DEPARTURE","Meet the relief convoy."},
            {"story_02_mountain_pass","02  MOUNTAIN PASS","Guide the team along the high road."},
            {"story_03_broken_signal","03  BROKEN SIGNAL","Restore the forward relay link."},
            {"story_04_night_route","04  NIGHT ROUTE","Lead the alternate route."},
            {"story_05_safe_harbor","05  SAFE HARBOR","Bring the passengers to safety."},
            {"story_06_blackout","06  BLACKOUT","Coordinate the unit after communications fail."},
            {"story_07_missing_team","07  MISSING TEAM","Locate the separated support crew."},
            {"story_08_old_station","08  OLD STATION","Recover the missing operation records."},
            {"story_09_last_supply","09  LAST SUPPLY","Deliver essential relief supplies."},
            {"story_10_the_reveal","10  THE REVEAL","Discover why the region went silent."},
            {"story_11_final_horizon","11  FINAL HORIZON","Make the decisive operation choices."},
            {"story_12_homecoming","12  HOMECOMING","Resolve the mission and its consequences."}
    };
    private int tick;

    public StoryCampaignScreen() { super(new TextComponent("Iron Horizon — Story Campaign")); }

    @Override public void tick() { super.tick(); tick++; }

    @Override protected void init() {
        clearWidgets();
        int w = Math.min(310, width - 24);
        int x = (width - w) / 2;
        int rowH = Math.min(24, Math.max(18, (height - 105) / 12));
        int top = Math.max(52, (height - rowH * 12) / 2);
        for (int i = 0; i < MISSIONS.length; i++) {
            final String id = MISSIONS[i][0];
            final String title = MISSIONS[i][1];
            addRenderableWidget(new Button(x, top + i * rowH, w, rowH - 2,
                    new TextComponent(title), b -> {
                        MissionNetwork.acceptMission(id);
                        onClose();
                    }));
        }
        addRenderableWidget(new Button(x, height - 28, w, 20,
                new TextComponent("BACK TO PERSONNEL"), b -> minecraft.setScreen(new CharacterSelectScreen())));
    }

    @Override public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        renderBackground(pose);
        fill(pose, 0, 0, width, height, 0xE9081019);
        fill(pose, 0, 0, width, 3, 0xFF35D6D0);
        drawCenteredString(pose, font, "OPERATION: IRON HORIZON", width / 2, 15, 0xFFFFFFFF);
        drawCenteredString(pose, font, "12 STORY MISSIONS  •  3 CHAPTERS  •  MULTIPLE OUTCOMES",
                width / 2, 31, 0xFF75E5DC);
        drawCenteredString(pose, font, tick % 60 < 30 ? "SELECT THE NEXT AVAILABLE ASSIGNMENT" : "PROGRESS IS SAVED TO YOUR PLAYER PROFILE",
                width / 2, height - 43, 0xFF8DA8B7);
        super.render(pose, mouseX, mouseY, partialTick);
    }

    @Override public boolean isPauseScreen() { return false; }
}
