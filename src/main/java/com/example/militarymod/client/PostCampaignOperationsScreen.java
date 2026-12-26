package com.example.militarymod.client;

import com.example.militarymod.network.MissionNetwork;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TextComponent;

/** Post-story assignment board. The server remains the authority for unlocks and acceptance. */
public final class PostCampaignOperationsScreen extends Screen {
    private static final String[][] OPERATIONS = {
            {"border_watch", "01  BORDER WATCH", "Observe the frontier and report unusual activity."},
            {"checkpoint", "02  CHECKPOINT DUTY", "Staff a road checkpoint and assist travellers."},
            {"search_rescue", "03  SEARCH & RESCUE", "Locate a missing traveller and escort them to safety."},
            {"medical_evac", "04  MEDICAL EVACUATION", "Reach the aid station and escort a patient to the clinic."},
            {"convoy_escort", "05  SUPPLY CONVOY", "Escort a supply truck to the outpost."},
            {"roadside_assist", "06  ROADSIDE ASSISTANCE", "Help a stranded civilian and their vehicle."},
            {"fire_response", "07  FIRE RESPONSE", "Deliver emergency supplies to the response crew."},
            {"recon_patrol", "08  AREA PATROL", "Survey the surrounding area and report to command."},
            {"base_supply", "09  BASE RESUPPLY", "Deliver essential supplies to the base."},
            {"peacekeeping", "10  COMMUNITY SUPPORT", "Assist residents and keep the settlement safe."},
            {"backup_request", "11  BACKUP REQUEST", "Respond to the support call at the rally point."}
    };

    public PostCampaignOperationsScreen() {
        super(new TextComponent("Iron Horizon — Operations Board"));
    }

    @Override protected void init() {
        clearWidgets();
        int w = Math.min(330, width - 24);
        int x = (width - w) / 2;
        int rowH = Math.min(24, Math.max(17, (height - 105) / OPERATIONS.length));
        int top = Math.max(48, (height - rowH * OPERATIONS.length) / 2);
        for (int i = 0; i < OPERATIONS.length; i++) {
            final String id = OPERATIONS[i][0];
            final String title = OPERATIONS[i][1];
            addRenderableWidget(new Button(x, top + i * rowH, w, rowH - 2,
                    new TextComponent(title), button -> {
                        MissionNetwork.acceptMission(id);
                        onClose();
                    }));
        }
        addRenderableWidget(new Button(x, height - 28, w, 20,
                new TextComponent("RETURN TO EPILOGUE"), button ->
                        minecraft.setScreen(new CampaignEndingScreen())));
    }

    @Override public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        renderBackground(pose);
        fill(pose, 0, 0, width, height, 0xEF07121B);
        fill(pose, 0, 0, width, 3, 0xFF35D6D0);
        drawCenteredString(pose, font, "IRON HORIZON  //  OPERATIONS COMMAND", width / 2, 14, 0xFFFFFFFF);
        drawCenteredString(pose, font, "11 POST-CAMPAIGN ASSIGNMENTS", width / 2, 30, 0xFF75E5DC);
        super.render(pose, mouseX, mouseY, partialTick);
    }

    @Override public boolean isPauseScreen() { return false; }
}
