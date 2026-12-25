package com.example.militarymod.client;

import com.example.militarymod.network.MissionNetwork;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TextComponent;

/** Hand-authored mission board with civilian, border, rescue and logistics assignments. */
public class MissionCatalogScreen extends Screen {
    private static final String[][] MISSIONS = {
        {"border_watch", "Border watch", "Observe the frontier and report unusual activity."},
        {"checkpoint", "Checkpoint duty", "Staff the community checkpoint and keep the road orderly."},
        {"search_rescue", "Search and rescue", "Locate a missing traveller and escort them to safety."},
        {"medical_evac", "Medical evacuation", "Reach the marked aid station and escort the patient to the clinic."},
        {"convoy_escort", "Supply convoy", "Escort a supply truck to the outpost."},
        {"roadside_assist", "Roadside assistance", "Help a stranded civilian and get their vehicle moving."},
        {"fire_response", "Fire response", "Deliver emergency supplies to the fire crew."},
        {"recon_patrol", "Area patrol", "Survey the surrounding area and report back to command."},
        {"base_supply", "Base resupply", "Collect and deliver essential supplies to the base."},
        {"peacekeeping", "Community support", "Help residents, resolve disputes and keep the settlement safe."},
        {"backup_request", "Backup request", "Respond to a support call and assist the assigned team at the marked rendezvous point."}
    };

    public MissionCatalogScreen() { super(new TextComponent("Mission Command")); }

    @Override protected void init() {
        clearWidgets();
        int center = width / 2;
        int top = Math.max(38, height / 2 - 112);
        int buttonWidth = Math.min(250, width - 24);
        for (int i = 0; i < MISSIONS.length; i++) {
            final String id = MISSIONS[i][0];
            final String name = MISSIONS[i][1];
            int y = top + i * 22;
            if (y + 20 > height - 28) break;
            addRenderableWidget(new Button(center - buttonWidth / 2, y, buttonWidth, 20,
                new TextComponent(name), b -> {
                    MissionNetwork.acceptMission(id);
                    onClose();
                }));
        }
        addRenderableWidget(new Button(center - 60, height - 24, 120, 20,
            new TextComponent("Close"), b -> onClose()));
    }

    @Override public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        renderBackground(pose);
        drawCenteredString(pose, font, "COMMAND: Select an assignment", width / 2, 14, 0xFFFFFF);
        super.render(pose, mouseX, mouseY, partialTick);
    }
    @Override public boolean isPauseScreen() { return false; }
}
