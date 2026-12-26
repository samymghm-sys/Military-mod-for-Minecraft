package com.example.militarymod.client;

import com.example.militarymod.network.CharacterNetwork;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TextComponent;

/** Four playable campaign protagonists. Selection is validated and stored by the server. */
public final class CharacterSelectScreen extends Screen {
    private static final String[][] HEROES = {
            {"captain_sam", "CAPTAIN SAM", "Field leader • Convoy command"},
            {"captain_ashkan", "CAPTAIN ASHKAN", "Operations • Team coordination"},
            {"major_sepehr", "MAJOR SEPEHR", "Strategy • Communications"},
            {"captain_zaker", "CAPTAIN ZAKER", "Reconnaissance • Route planning"}
    };
    private int pulse;

    public CharacterSelectScreen() { super(new TextComponent("Choose Your Character")); }

    @Override public void tick() { super.tick(); pulse++; }

    @Override protected void init() {
        clearWidgets();
        int buttonWidth = Math.min(270, width - 32);
        int x = (width - buttonWidth) / 2;
        int startY = Math.max(70, height / 2 - 75);
        for (int i = 0; i < HEROES.length; i++) {
            final String id = HEROES[i][0];
            final String name = HEROES[i][1];
            addRenderableWidget(new Button(x, startY + i * 34, buttonWidth, 28,
                    new TextComponent(name + "  ›"),
                    b -> {
                        CharacterNetwork.select(id);
                        minecraft.setScreen(new MissionCatalogScreen());
                    }));
        }
        addRenderableWidget(new Button(x, height - 30, buttonWidth, 20,
                new TextComponent("BACK"), b -> minecraft.setScreen(new CampaignIntroScreen())));
    }

    @Override public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        renderBackground(pose);
        fill(pose, 0, 0, width, height, 0xE9081019);
        fill(pose, 0, 0, width, 3, 0xFF35D6D0);
        drawCenteredString(pose, font, "IRON HORIZON  //  PERSONNEL FILES", width / 2, 22, 0xFF75E5DC);
        drawCenteredString(pose, font, "SELECT YOUR PLAYABLE CHARACTER", width / 2, 43, 0xFFFFFFFF);
        drawCenteredString(pose, font, "Your choice is saved to your player campaign profile.", width / 2,
                height - 48, 0xFF8DA8B7);
        drawCenteredString(pose, font, pulse % 40 < 20 ? "SECURE PERSONNEL CHANNEL" : "AWAITING SELECTION",
                width / 2, height - 62, 0xFF65C9B9);
        super.render(pose, mouseX, mouseY, partialTick);
    }

    @Override public boolean isPauseScreen() { return false; }
}
