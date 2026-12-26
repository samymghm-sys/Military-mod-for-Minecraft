package com.example.militarymod.network;

import com.example.militarymod.MilitaryMod;
import com.example.militarymod.client.GameModeSelectScreen;
import com.example.militarymod.infantry.SoldierEntity;
import com.example.militarymod.registry.ModEntities;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

/** Server-authoritative Solo / Multiplayer selection and Solo squad deployment. */
public final class GameModeNetwork {
    private static final String VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MilitaryMod.MOD_ID, "game_mode"),
            () -> VERSION, VERSION::equals, VERSION::equals);

    private GameModeNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(0, OpenScreen.class, OpenScreen::encode, OpenScreen::decode, OpenScreen::handle);
        CHANNEL.registerMessage(1, SelectMode.class, SelectMode::encode, SelectMode::decode, SelectMode::handle);
    }

    public static void open(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new OpenScreen());
    }

    public static void select(String mode) {
        CHANNEL.sendToServer(new SelectMode(mode));
    }

    private static final class OpenScreen {
        private static void encode(OpenScreen msg, FriendlyByteBuf buf) {}
        private static OpenScreen decode(FriendlyByteBuf buf) { return new OpenScreen(); }
        private static void handle(OpenScreen msg, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> net.minecraft.client.Minecraft.getInstance().setScreen(new GameModeSelectScreen())));
            ctx.setPacketHandled(true);
        }
    }

    private static final class SelectMode {
        private final String mode;
        private SelectMode(String mode) { this.mode = mode; }
        private static void encode(SelectMode msg, FriendlyByteBuf buf) { buf.writeUtf(msg.mode, 16); }
        private static SelectMode decode(FriendlyByteBuf buf) { return new SelectMode(buf.readUtf(16)); }
        private static void handle(SelectMode msg, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> {
                ServerPlayer player = ctx.getSender();
                if (player == null || player.isRemoved()) return;
                if (!"solo".equals(msg.mode) && !"multiplayer".equals(msg.mode)) return;
                if (player.getPersistentData().getString("militarymod_faction").isEmpty()) return;
                String previous = player.getPersistentData().getString("militarymod_game_mode");
                if (!previous.isEmpty() && !previous.equals(msg.mode)) {
                    player.displayClientMessage(new TextComponent("DEPLOYMENT: Your game mode is already set for this career."), true);
                    return;
                }
                player.getPersistentData().putString("militarymod_game_mode", msg.mode);
                if ("solo".equals(msg.mode)) {
                    deploySoloSquad(player);
                } else {
                    player.displayClientMessage(new TextComponent("MULTIPLAYER: Squad slots are ready for real players. Empty slots can be filled by AI in a later party-fill pass."), false);
                }
            });
            ctx.setPacketHandled(true);
        }
    }

    private static void deploySoloSquad(ServerPlayer player) {
        if (player.getPersistentData().getBoolean("militarymod_solo_squad_spawned")) {
            player.displayClientMessage(new TextComponent("SOLO: Your squad is already deployed."), true);
            return;
        }

        String[][] roles = {
                {"driver", "SQUAD DRIVER"},
                {"gunner", "WEAPONS SPECIALIST"},
                {"medic", "COMBAT MEDIC"},
                {"rifleman", "RIFLEMAN"}
        };
        Vec3 forward = player.getLookAngle().multiply(1.0D, 0.0D, 1.0D).normalize();
        if (forward.lengthSqr() < 0.001D) forward = new Vec3(0, 0, 1);
        Vec3 right = new Vec3(-forward.z, 0, forward.x);
        int spawned = 0;

        for (int i = 0; i < roles.length; i++) {
            SoldierEntity soldier = ModEntities.SOLDIER.get().create(player.level);
            if (soldier == null) continue;
            double side = (i % 2 == 0 ? -1.0D : 1.0D) * (1.3D + (i / 2) * 0.8D);
            double back = 2.0D + (i / 2) * 1.1D;
            Vec3 position = player.position().subtract(forward.scale(back)).add(right.scale(side));
            soldier.moveTo(position.x, position.y, position.z, player.getYRot(), 0.0F);
            soldier.setPersistenceRequired();
            soldier.setCustomName(new TextComponent(roles[i][1]));
            soldier.setCustomNameVisible(true);
            soldier.getPersistentData().putString("militarymod_squad_owner", player.getUUID().toString());
            soldier.getPersistentData().putString("militarymod_squad_role", roles[i][0]);
            soldier.getPersistentData().putString("militarymod_faction",
                    player.getPersistentData().getString("militarymod_faction"));
            soldier.getPersistentData().putString("militarymod_squad_mode", "solo");
            soldier.getPersistentData().putInt("militarymod_squad_slot", i + 1);
            if (player.level.noCollision(soldier) && player.level.addFreshEntity(soldier)) spawned++;
        }

        player.getPersistentData().putBoolean("militarymod_solo_squad_spawned", spawned > 0);
        player.displayClientMessage(new TextComponent("SOLO DEPLOYMENT: " + spawned
                + " AI squad members deployed. You are the Captain. Roles: Driver, Gunner, Medic, Rifleman."), false);
    }
}
