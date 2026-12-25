package com.example.militarymod.client;

import com.example.militarymod.network.MissionNetwork;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TextComponent;

/** Two-step in-game briefing: accept a patrol, then choose a vehicle crew role. */
public class MissionCommandScreen extends Screen {
    private boolean choosingRole = false;

    public MissionCommandScreen() {
        super(new TextComponent("Field Command"));
    }

    @Override
    protected void init() {
        clearWidgets();
        int center = width / 2;
        int top = height / 2 - 34;
        if (!choosingRole) {
            addRenderableWidget(new Button(center - 100, top, 200, 20,
                    new TextComponent("Accept patrol assignment"), button -> {
                choosingRole = true;
                init();
            }));
            addRenderableWidget(new Button(center - 100, top + 28, 200, 20,
                    new TextComponent("Not now"), button -> onClose()));
        } else {
            addRenderableWidget(roleButton(center, top, "Driver", "driver"));
            addRenderableWidget(roleButton(center, top + 25, "Vehicle gunner", "gunner"));
            addRenderableWidget(roleButton(center, top + 50, "Scout", "scout"));
            addRenderableWidget(roleButton(center, top + 75, "Medic", "medic"));
            addRenderableWidget(new Button(center - 100, top + 103, 200, 20,
                    new TextComponent("Back"), button -> {
                choosingRole = false;
                init();
            }));
        }
    }

    private Button roleButton(int center, int y, String label, String role) {
        return new Button(center - 100, y, 200, 20, new TextComponent(label), button -> {
            MissionNetwork.startPatrol(role);
            onClose();
        });
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        renderBackground(poseStack);
        if (!choosingRole) {
            drawCenteredString(poseStack, font, "COMMANDER: We need a patrol on the road.", width / 2, height / 2 - 65, 0xFFFFFF);
            drawCenteredString(poseStack, font, "Accept the assignment or report back later.", width / 2, height / 2 - 52, 0xAAAAAA);
        } else {
            drawCenteredString(poseStack, font, "COMMANDER: Choose your squad position.", width / 2, height / 2 - 65, 0xFFFFFF);
            drawCenteredString(poseStack, font, "A patrol Humvee will be assigned to your squad.", width / 2, height / 2 - 52, 0xAAAAAA);
        }
        super.render(poseStack, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
