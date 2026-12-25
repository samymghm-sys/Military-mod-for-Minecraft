package com.example.militarymod.client;

import com.example.militarymod.menu.TruckCargoMenu;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.world.entity.player.Inventory;
import com.mojang.blaze3d.vertex.PoseStack;

public class TruckCargoScreen extends AbstractContainerScreen<TruckCargoMenu> {
    public TruckCargoScreen(TruckCargoMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void renderBg(PoseStack poseStack, float partialTick, int mouseX, int mouseY) {
        int left = leftPos;
        int top = topPos;
        fill(poseStack, left, top, left + imageWidth, top + imageHeight, 0xFF242A2E);
        fill(poseStack, left + 4, top + 4, left + imageWidth - 4, top + 76, 0xFF424B50);
        fill(poseStack, left + 4, top + 80, left + imageWidth - 4, top + 162, 0xFF343B40);
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                drawSlot(poseStack, left + 7 + column * 18, top + 17 + row * 18);
                drawSlot(poseStack, left + 7 + column * 18, top + 83 + row * 18);
            }
        }
        for (int column = 0; column < 9; column++) {
            drawSlot(poseStack, left + 7 + column * 18, top + 141);
        }
    }

    private void drawSlot(PoseStack poseStack, int x, int y) {
        fill(poseStack, x, y, x + 18, y + 18, 0xFF171B1E);
        fill(poseStack, x + 1, y + 1, x + 17, y + 17, 0xFF8A9296);
    }

    @Override
    protected void renderLabels(PoseStack poseStack, int mouseX, int mouseY) {
        font.draw(poseStack, new TextComponent("VEHICLE CARGO"), 8, 6, 0xFFFFFF);
        font.draw(poseStack, new TextComponent("PLAYER"), 8, 72, 0xFFFFFF);
    }
}
