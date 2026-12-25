package com.example.militarymod.network;

import com.example.militarymod.MilitaryMod;
import com.example.militarymod.client.FactionSelectScreen;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import java.util.function.Supplier;

public final class FactionNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MilitaryMod.MOD_ID, "factions"),
            () -> VERSION, VERSION::equals, VERSION::equals);
    private FactionNetwork() {}
    public static void register() {
        CHANNEL.registerMessage(0, OpenFactionScreen.class, OpenFactionScreen::encode, OpenFactionScreen::decode, OpenFactionScreen::handle);
        CHANNEL.registerMessage(1, ChooseFaction.class, ChooseFaction::encode, ChooseFaction::decode, ChooseFaction::handle);
    }
    public static void open(ServerPlayer player) { CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new OpenFactionScreen()); }
    public static void choose(String faction) { CHANNEL.sendToServer(new ChooseFaction(faction)); }

    public static class OpenFactionScreen {
        static void encode(OpenFactionScreen msg, FriendlyByteBuf buf) {}
        static OpenFactionScreen decode(FriendlyByteBuf buf) { return new OpenFactionScreen(); }
        static void handle(OpenFactionScreen msg, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> {
                if (net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient())
                    net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                        () -> () -> net.minecraft.client.Minecraft.getInstance().setScreen(new FactionSelectScreen()));
            });
            ctx.setPacketHandled(true);
        }
    }
    public static class ChooseFaction {
        private final String faction;
        public ChooseFaction(String faction) { this.faction = faction; }
        static void encode(ChooseFaction msg, FriendlyByteBuf buf) { buf.writeUtf(msg.faction, 24); }
        static ChooseFaction decode(FriendlyByteBuf buf) { return new ChooseFaction(buf.readUtf(24)); }
        static void handle(ChooseFaction msg, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> {
                ServerPlayer player = ctx.getSender();
                if (player == null) return;
                if (!msg.faction.equals("coalition") && !msg.faction.equals("police") && !msg.faction.equals("outlaw")) return;
                if (!player.getPersistentData().getString("militarymod_faction").isEmpty()) return;
                player.getPersistentData().putString("militarymod_faction", msg.faction);
                player.getPersistentData().putInt("militarymod_reputation", 1);
                String name = msg.faction.equals("coalition") ? "COALITION" : msg.faction.equals("police") ? "POLICE" : "OUTLAW SYNDICATE";
                player.displayClientMessage(new net.minecraft.network.chat.TextComponent("FACTION JOINED: " + name + " | Your career has begun."), false);
            });
            ctx.setPacketHandled(true);
        }
    }
}
