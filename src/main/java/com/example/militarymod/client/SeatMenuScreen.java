package com.example.militarymod.client;

import com.example.militarymod.network.SeatNetwork;
import com.example.militarymod.vehicle.ApacheEntity;
import com.example.militarymod.vehicle.HumveeEntity;
import com.example.militarymod.vehicle.APCEntity;
import net.minecraft.client.gui.screens.Screen;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.client.gui.components.Button;

public class SeatMenuScreen extends Screen {
    private final Entity vehicle;
    private final Player player;

    public SeatMenuScreen(Entity vehicle, Player player) {
        super(new TextComponent("Vehicle seats"));
        this.vehicle = vehicle;
        this.player = player;
    }

    private int capacity() {
        if (vehicle instanceof APCEntity) return 10;
        if (vehicle instanceof HumveeEntity) return 4;
        if (vehicle instanceof ApacheEntity apache) return apache.getSeatCapacity();
        return 1;
    }

    private String seatName(int index) {
        if (vehicle instanceof ApacheEntity apache) return apache.getSeatRoleName(index);
        if (index == 0) return "Driver";
        if (vehicle instanceof APCEntity && index == 1) return "Roof gunner";
        if (index == 1) return "Front passenger";
        return "Passenger " + (index - 1);
    }

    private String occupantName(int index) {
        if (vehicle instanceof APCEntity apc) return apc.getSeatOccupantName(index);
        if (vehicle instanceof HumveeEntity humvee) return humvee.getSeatOccupantName(index);
        if (vehicle instanceof ApacheEntity apache) return apache.getSeatOccupantName(index);
        return "";
    }

    private boolean occupiedByOther(int index) {
        String occupant = occupantName(index);
        return !occupant.isEmpty() && !occupant.equals(player.getName().getString());
    }

    @Override
    protected void init() {
        int count = capacity();
        int top = this.height / 2 - (count * 26) / 2;
        for (int i = 0; i < count; i++) {
            final int seat = i;
            boolean occupied = occupiedByOther(i);
            boolean ownSeat = player.getVehicle() == vehicle
                    && occupantName(i).equals(player.getName().getString());
            String status = ownSeat ? " (YOU)" : occupied ? " (OCCUPIED: " + occupantName(i) + ")" : " (FREE)";
            Button button = new Button(this.width / 2 - 105, top + i * 26, 210, 20,
                    new TextComponent(seatName(i) + status), b -> {
                if (!ownSeat && !occupied) SeatNetwork.selectSeat(vehicle.getId(), seat);
                onClose();
            });
            button.active = ownSeat || !occupied;
            addRenderableWidget(button);
        }
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        renderBackground(poseStack);
        drawCenteredString(poseStack, font, title, width / 2, height / 2 - (capacity() * 26) / 2 - 24, 0xFFFFFF);
        super.render(poseStack, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
