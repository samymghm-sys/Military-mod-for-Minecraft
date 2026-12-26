package com.example.militarymod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TextComponent;

/** Short, animated story prologue shown before the campaign mission terminal. */
public final class CampaignIntroScreen extends Screen {
    private int age;
    private static final String[] LINES = {
        "FRONTIER COMMAND  //  EMERGENCY BROADCAST",
        "Three regions have gone dark. Civilian routes are cut off.",
        "Your unit has been assigned to restore communications,",
        "protect the settlements and bring every team home.",
        "This is not a race for territory. It is a test of discipline."
    };

    public CampaignIntroScreen() { super(new TextComponent("Operation: Iron Horizon")); }

    @Override public void tick() { super.tick(); age++; }

    @Override protected void init() {
        clearWidgets();
        addRenderableWidget(new Button(width / 2 - 100, height - 54, 200, 24,
                new TextComponent("ENTER THE CAMPAIGN  ▶"),
                button -> minecraft.setScreen(new MissionCatalogScreen())));
        addRenderableWidget(new Button(width / 2 - 100, height - 26, 200, 18,
                new TextComponent("SKIP BRIEFING"),
                button -> minecraft.setScreen(new MissionCatalogScreen())));
    }

    @Override public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        renderBackground(pose);
        fill(pose, 0, 0, width, height, 0xF0060B12);
        // Cinematic letterbox and moving radar sweep.
        fill(pose, 0, 0, width, 28, 0xFF020509);
        fill(pose, 0, height - 76, width, height, 0xFF020509);
        int sweepX = (age * 5) % Math.max(1, width);
        fill(pose, sweepX - 24, 28, sweepX + 24, height - 76, 0x1235D6D0);
        fill(pose, sweepX, 28, sweepX + 2, height - 76, 0x5535D6D0);
        drawCenteredString(pose, font, "MILITARYMOD  PRESENTS", width / 2, 42, 0xFF7CA6B5);
        drawCenteredString(pose, font, "OPERATION", width / 2, height / 2 - 76, 0xFFB5C7D0);
        drawCenteredString(pose, font, "IRON HORIZON", width / 2, height / 2 - 58, 0xFFFFFFFF);
        drawCenteredString(pose, font, "A FIELD OPERATIONS CAMPAIGN", width / 2, height / 2 - 38, 0xFF35D6D0);

        int first = Math.max(0, (age - 20) / 42);
        for (int i = 0; i < LINES.length && i <= first; i++) {
            String line = LINES[i];
            int chars = i < first ? line.length() : Math.min(line.length(), Math.max(0, (age - 20) % 42));
            int y = height / 2 + 4 + i * 15;
            drawCenteredString(pose, font, line.substring(0, chars), width / 2, y,
                    i == 0 ? 0xFFFFC66D : 0xFFE0E8EC);
        }
        drawCenteredString(pose, font, "SECURE CHANNEL  •  ENCRYPTED  •  COMMAND LINK ACTIVE",
                width / 2, height - 88, 0xFF65C9B9);
        super.render(pose, mouseX, mouseY, partialTick);
    }

    @Override public boolean isPauseScreen() { return false; }
}
