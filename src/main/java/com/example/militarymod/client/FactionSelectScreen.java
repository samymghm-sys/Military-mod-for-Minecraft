package com.example.militarymod.client;

import com.example.militarymod.network.FactionNetwork;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.TextComponent;

public class FactionSelectScreen extends Screen {
    public FactionSelectScreen() { super(new TextComponent("Choose your faction")); }
    @Override protected void init() {
        int w = 230, x = width / 2 - w / 2, y = height / 2 - 42;
        addRenderableWidget(new Button(x, y, w, 24, new TextComponent("MILITARY COALITION"), b -> join("coalition")));
        addRenderableWidget(new Button(x, y + 32, w, 24, new TextComponent("CITY POLICE"), b -> join("police")));
        addRenderableWidget(new Button(x, y + 64, w, 24, new TextComponent("OUTLAW SYNDICATE"), b -> join("outlaw")));
    }
    private void join(String faction) { FactionNetwork.choose(faction); }
    @Override public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        renderBackground(pose);
        fill(pose, 0, 0, width, height, 0xE9081019);
        fill(pose, 0, 0, width, 3, 0xFF35D6D0);
        drawCenteredString(pose, font, "CHOOSE YOUR FACTION", width / 2, height / 2 - 82, 0xFFFFFF);
        drawCenteredString(pose, font, "Your faction determines your missions and allies.", width / 2, height / 2 + 105, 0xFFAAAAAA);
        super.render(pose, mouseX, mouseY, partialTick);
    }
    @Override public boolean isPauseScreen() { return false; }
}