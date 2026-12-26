package com.example.militarymod.client;

import com.example.militarymod.network.GameModeNetwork;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TextComponent;

/** Mode selection shown immediately after the player joins a faction. */
public final class GameModeSelectScreen extends Screen {
    public GameModeSelectScreen() { super(new TextComponent("Select Deployment Mode")); }

    @Override
    protected void init() {
        int w = Math.min(280, width - 32);
        int x = (width - w) / 2;
        int y = height / 2 - 24;
        addRenderableWidget(new Button(x, y, w, 32, new TextComponent("SOLO  //  COMMAND YOUR AI SQUAD"),
                b -> { GameModeNetwork.select("solo"); onClose(); }));
        addRenderableWidget(new Button(x, y + 44, w, 32, new TextComponent("MULTIPLAYER  //  PLAY WITH FRIENDS"),
                b -> { GameModeNetwork.select("multiplayer"); onClose(); }));
    }

    @Override
    public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        renderBackground(pose);
        fill(pose, 0, 0, width, height, 0xE9081019);
        fill(pose, 0, 0, width, 3, 0xFF35D6D0);
        drawCenteredString(pose, font, "DEPLOYMENT  //  SELECT YOUR OPERATION STYLE", width / 2, 35, 0xFF75E5DC);
        drawCenteredString(pose, font, "SOLO: You lead an AI squad. Multiplayer: team up with real players.",
                width / 2, height / 2 + 70, 0xFFB7C9D3);
        drawCenteredString(pose, font, "Your choice is saved to this career.", width / 2, height / 2 + 84, 0xFF8197A5);
        super.render(pose, mouseX, mouseY, partialTick);
    }

    @Override public boolean isPauseScreen() { return false; }
}
