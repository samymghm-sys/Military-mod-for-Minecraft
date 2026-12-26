package com.example.militarymod.network;

import com.example.militarymod.MilitaryMod;
import com.example.militarymod.campaign.CampaignCatalog;
import com.example.militarymod.client.CharacterSelectScreen;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import java.util.function.Supplier;

/** Server-validated player hero selection for the Iron Horizon campaign. */
public final class CharacterNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MilitaryMod.MOD_ID, "character_select"),
            () -> VERSION, VERSION::equals, VERSION::equals);

    private CharacterNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(0, OpenScreen.class, OpenScreen::encode, OpenScreen::decode, OpenScreen::handle);
        CHANNEL.registerMessage(1, SelectHero.class, SelectHero::encode, SelectHero::decode, SelectHero::handle);
    }

    public static void open(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new OpenScreen());
    }

    public static void select(String heroId) { CHANNEL.sendToServer(new SelectHero(heroId)); }

    public static class OpenScreen {
        static void encode(OpenScreen msg, FriendlyByteBuf buf) {}
        static OpenScreen decode(FriendlyByteBuf buf) { return new OpenScreen(); }
        static void handle(OpenScreen msg, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> net.minecraft.client.Minecraft.getInstance().setScreen(new CharacterSelectScreen())));
            ctx.setPacketHandled(true);
        }
    }

    public static class SelectHero {
        private final String heroId;
        public SelectHero(String heroId) { this.heroId = heroId; }
        static void encode(SelectHero msg, FriendlyByteBuf buf) { buf.writeUtf(msg.heroId, 32); }
        static SelectHero decode(FriendlyByteBuf buf) { return new SelectHero(buf.readUtf(32)); }
        static void handle(SelectHero msg, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> {
                ServerPlayer player = ctx.getSender();
                if (player == null || player.isRemoved()) return;
                if (!CampaignCatalog.chooseHero(player, msg.heroId)) {
                    player.displayClientMessage(new TextComponent("CAMPAIGN: Unknown character selection."), false);
                    return;
                }
                player.displayClientMessage(new TextComponent("CAMPAIGN: Character selected — " + msg.heroId + "."), false);
            });
            ctx.setPacketHandled(true);
        }
    }
}
