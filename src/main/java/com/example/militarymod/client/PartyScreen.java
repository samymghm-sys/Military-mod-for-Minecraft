package com.example.militarymod.client;

import com.example.militarymod.network.PartyNetwork;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TextComponent;

import java.util.ArrayList;
import java.util.List;

/** Same-server friends list, party roster and invitation screen. */
public class PartyScreen extends Screen {
    private static boolean waitingForData;
    private static List<String> onlinePlayers = new ArrayList<>();
    private static List<String> partyMembers = new ArrayList<>();
    private static boolean isLeader;
    private static String pendingInviter = "";
    private static PartyScreen activeScreen;

    public PartyScreen() {
        super(new TextComponent("Social / Party"));
        activeScreen = this;
    }

    public static void applyServerData(boolean open, List<String> online, List<String> members,
                                       boolean leader, String inviter) {
        onlinePlayers = new ArrayList<>(online);
        partyMembers = new ArrayList<>(members);
        isLeader = leader;
        pendingInviter = inviter;
        waitingForData = false;
        Minecraft minecraft = Minecraft.getInstance();
        if (open && minecraft.player != null) minecraft.setScreen(new PartyScreen());
        else if (activeScreen != null && minecraft.screen == activeScreen) activeScreen.rebuildWidgets();
    }

    @Override protected void init() {
        clearWidgets();
        int center = width / 2;
        int left = Math.max(12, center - 190);
        int right = Math.min(width - 202, center + 12);
        drawButtons(left, right);
    }

    private void drawButtons(int left, int right) {
        int y = 52;
        if (!pendingInviter.isEmpty()) {
            addRenderableWidget(new Button(left, y, 178, 20,
                    new TextComponent("ACCEPT INVITE: " + pendingInviter), b -> {
                PartyNetwork.action("accept", "");
                waitingForData = true;
            }));
            addRenderableWidget(new Button(left, y + 23, 178, 20,
                    new TextComponent("DECLINE INVITE"), b -> PartyNetwork.action("decline", "")));
            y += 52;
        }
        if (partyMembers.isEmpty()) {
            addRenderableWidget(new Button(left, y, 178, 20, new TextComponent("No active party"), b -> {}));
        } else {
            int row = y;
            for (String member : partyMembers) {
                if (row > height - 58) break;
                addRenderableWidget(new Button(left, row, 178, 20,
                        new TextComponent((isLeader && member.equals(Minecraft.getInstance().player.getGameProfile().getName()) ? "★ " : "• ") + member), b -> {}));
                row += 23;
            }
            addRenderableWidget(new Button(left, Math.min(row, height - 52), 178, 20,
                    new TextComponent(isLeader ? "DISBAND PARTY" : "LEAVE PARTY"),
                    b -> PartyNetwork.action("leave", "")));
        }

        addRenderableWidget(new Button(right, 52, 178, 20, new TextComponent("ONLINE PLAYERS"), b -> {}));
        int row = 78;
        for (String name : onlinePlayers) {
            if (row > height - 36) break;
            addRenderableWidget(new Button(right, row, 178, 20, new TextComponent("INVITE  " + name), b -> {
                PartyNetwork.action("invite", name);
                waitingForData = true;
            }));
            row += 23;
        }
        addRenderableWidget(new Button(width / 2 - 60, height - 26, 120, 20,
                new TextComponent("CLOSE"), b -> onClose()));
    }

    @Override public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        renderBackground(pose);
        drawCenteredString(pose, font, "SOCIAL  /  PARTY", width / 2, 14, 0xFFFFFF);
        drawCenteredString(pose, font, "Invite players who are online in this server", width / 2, 31, 0xA0A0A0);
        drawString(pose, font, "YOUR PARTY", Math.max(12, width / 2 - 190), 39, 0x55DDAA);
        super.render(pose, mouseX, mouseY, partialTick);
    }

    @Override public void onClose() {
        activeScreen = null;
        super.onClose();
    }

    @Override public boolean isPauseScreen() { return false; }
}
