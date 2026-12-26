package com.example.militarymod.client;

import com.example.militarymod.network.MissionNetwork;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TextComponent;

/**
 * Cinematic campaign terminal. The animated HUD is deliberately rendered in code,
 * so it needs no external UI library or high-resolution texture pack.
 */
public final class MissionCatalogScreen extends Screen {
    private static final String[][] MISSIONS = {
        {"border_watch", "01  /  THE QUIET LINE", "Border Watch", "A routine watch turns uneasy when the frontier relay reports an unidentified signal.", "Reach the observation post, survey the area and report your findings.", "CHAPTER I  •  FIRST CONTACT"},
        {"checkpoint", "02  /  OPEN ROAD", "Checkpoint Duty", "Traffic has stopped at the eastern crossing. Command needs a calm, disciplined presence.", "Take position at the checkpoint and keep the road moving safely.", "CHAPTER I  •  FIRST CONTACT"},
        {"search_rescue", "03  /  LOST SIGNAL", "Search & Rescue", "A civilian locator beacon has gone silent beyond the old service road.", "Search the area, locate the missing traveller and escort them to safety.", "CHAPTER I  •  FIRST CONTACT"},
        {"medical_evac", "04  /  SAFE PASSAGE", "Medical Evacuation", "A field medic requests transport for a patient. Every minute matters.", "Reach the aid station and bring the patient to the clinic.", "CHAPTER I  •  FIRST CONTACT"},
        {"convoy_escort", "05  /  LONG HAUL", "Supply Convoy", "The outpost is running low. A supply convoy is preparing to depart.", "Rendezvous with the convoy and escort it to the outpost.", "CHAPTER II  •  THE LONG ROAD"},
        {"roadside_assist", "06  /  STRANDED", "Roadside Assistance", "A disabled vehicle is blocking a narrow route used by local residents.", "Find the stranded driver and help restore safe passage.", "CHAPTER II  •  THE LONG ROAD"},
        {"fire_response", "07  /  SMOKE ON THE RIDGE", "Fire Response", "A brush fire is spreading near a service settlement. The response crew needs supplies.", "Deliver emergency equipment to the fire crew.", "CHAPTER II  •  THE LONG ROAD"},
        {"recon_patrol", "08  /  EYES OUT", "Area Patrol", "Command has lost contact with a remote sensor station and needs a fresh report.", "Survey the surrounding area and report back to command.", "CHAPTER II  •  THE LONG ROAD"},
        {"base_supply", "09  /  LAST CRATE", "Base Resupply", "The forward base is short on essential equipment before the next rotation.", "Collect the requested supplies and deliver them to the base.", "CHAPTER III  •  HOME FRONT"},
        {"peacekeeping", "10  /  QUIET VOICES", "Community Support", "Tensions are rising in the settlement. The priority is protecting residents and de-escalating the situation.", "Assist residents and help restore calm in the community.", "CHAPTER III  •  HOME FRONT"},
        {"backup_request", "11  /  HOLD THE LINE", "Backup Request", "A friendly team has requested assistance at a remote rendezvous point. This is the campaign's final assignment.", "Reach the marked rendezvous and support the team until the situation is secure.", "CHAPTER III  •  HOME FRONT"}
    };

    private int selected = 0;
    private int page = 0;
    private int cinematicTick = 0;

    public MissionCatalogScreen() { super(new TextComponent("Operation: Iron Horizon")); }

    @Override public void tick() {
        super.tick();
        cinematicTick++;
    }

    @Override protected void init() {
        clearWidgets();
        int left = Math.max(18, width / 2 - 205);
        int top = Math.max(78, height / 2 - 105);
        int cardWidth = Math.min(390, width / 2 - 30);
        int visible = Math.max(1, Math.min(6, (height - top - 48) / 35));
        int start = page * visible;
        for (int slot = 0; slot < visible && start + slot < MISSIONS.length; slot++) {
            final int index = start + slot;
            int y = top + slot * 35;
            addRenderableWidget(new Button(left, y, cardWidth, 29,
                new TextComponent((selected == index ? "▶  " : "   ") + MISSIONS[index][2]),
                b -> { selected = index; init(); }));
        }
        if (page > 0) addRenderableWidget(new Button(left, height - 34, 72, 20,
            new TextComponent("‹ PREV"), b -> { page--; init(); }));
        if (start + visible < MISSIONS.length) addRenderableWidget(new Button(left + cardWidth - 72, height - 34, 72, 20,
            new TextComponent("NEXT ›"), b -> { page++; init(); }));

        int right = Math.min(width - 190, left + cardWidth + 24);
        int rightWidth = Math.max(150, width - right - 18);
        addRenderableWidget(new Button(right, height - 48, rightWidth, 24,
            new TextComponent("ACCEPT ASSIGNMENT  ▶"), b -> {
                MissionNetwork.acceptMission(MISSIONS[selected][0]);
                onClose();
            }));
        addRenderableWidget(new Button(right, height - 20, rightWidth, 16,
            new TextComponent("RETURN TO GAME"), b -> onClose()));
    }

    @Override public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        renderBackground(pose);
        fill(pose, 0, 0, width, height, 0xE9081019);
        // Animated tactical grid and scanning beam.
        int grid = 0x183A91A8;
        for (int x = 0; x < width; x += 32) fill(pose, x, 0, x + 1, height, grid);
        for (int y = 0; y < height; y += 32) fill(pose, 0, y, width, y + 1, grid);
        int beamY = (cinematicTick * 2) % Math.max(1, height);
        fill(pose, 0, beamY, width, beamY + 2, 0x4435D6D0);
        fill(pose, 0, 0, width, 3, 0xFF35D6D0);
        drawString(pose, font, "MILITARYMOD  //  FIELD OPERATIONS", 18, 14, 0xFF75E5DC);
        drawString(pose, font, "OPERATION", 18, 31, 0xFF9AAEBB);
        drawString(pose, font, "IRON HORIZON", 18, 43, 0xFFFFFFFF);
        drawString(pose, font, "CAMPAIGN TERMINAL     •     CLASSIFIED BRIEFING", 18, 59, 0xFF6D8797);

        int left = Math.max(18, width / 2 - 205);
        int top = Math.max(78, height / 2 - 105);
        int cardWidth = Math.min(390, width / 2 - 30);
        int visible = Math.max(1, Math.min(6, (height - top - 48) / 35));
        fill(pose, left - 7, top - 12, left + cardWidth + 7, height - 42, 0xAA07111B);
        drawString(pose, font, "AVAILABLE OPERATIONS", left, top - 25, 0xFF35D6D0);
        int right = Math.min(width - 190, left + cardWidth + 24);
        int panelTop = top - 12;
        fill(pose, right - 8, panelTop, width - 12, height - 58, 0xBB07111B);
        drawString(pose, font, "MISSION INTELLIGENCE", right, top - 25, 0xFF35D6D0);
        drawString(pose, font, MISSIONS[selected][5], right, top + 2, 0xFFFFC66D);
        drawString(pose, font, MISSIONS[selected][1], right, top + 20, 0xFFFFFFFF);
        drawString(pose, font, MISSIONS[selected][2], right, top + 35, 0xFFBDE9E5);
        drawString(pose, font, "SITUATION", right, top + 62, 0xFF35D6D0);
        drawWrapped(pose, MISSIONS[selected][3], right, top + 75, Math.max(18, width - right - 28), 0xFFE0E8EC);
        drawString(pose, font, "PRIMARY OBJECTIVE", right, top + 135, 0xFF35D6D0);
        drawWrapped(pose, MISSIONS[selected][4], right, top + 148, Math.max(18, width - right - 28), 0xFFE0E8EC);
        drawString(pose, font, "11 ASSIGNMENTS  /  3 CHAPTERS", 18, height - 17, 0xFF7895A5);
        drawString(pose, font, "SYSTEM ONLINE  •  " + (cinematicTick % 80 < 40 ? "AWAITING ORDERS" : "SECURE CHANNEL"),
                Math.max(20, width - 205), 14, 0xFF65C9B9);
        super.render(pose, mouseX, mouseY, partialTick);
    }

    private void drawWrapped(PoseStack pose, String value, int x, int y, int maxWidth, int color) {
        StringBuilder line = new StringBuilder();
        int cursorY = y;
        for (String word : value.split(" ")) {
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (font.width(candidate) > maxWidth && line.length() > 0) {
                drawString(pose, font, line.toString(), x, cursorY, color);
                cursorY += 11;
                line.setLength(0);
                line.append(word);
            } else {
                if (line.length() > 0) line.append(' ');
                line.append(word);
            }
        }
        if (line.length() > 0) drawString(pose, font, line.toString(), x, cursorY, color);
    }

    @Override public boolean isPauseScreen() { return false; }
}
