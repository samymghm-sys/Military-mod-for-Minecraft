package com.example.militarymod.network;

import com.example.militarymod.MilitaryMod;
import com.example.militarymod.client.PartyScreen;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.*;
import java.util.function.Supplier;

/** Server-authoritative, same-server party and invitation system. */
@Mod.EventBusSubscriber(modid = MilitaryMod.MOD_ID)
public final class PartyNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MilitaryMod.MOD_ID, "party"),
            () -> VERSION, VERSION::equals, VERSION::equals);

    private static final int MAX_PARTY_SIZE = 4;
    private static final Map<UUID, UUID> LEADER_BY_MEMBER = new HashMap<>();
    private static final Map<UUID, LinkedHashSet<UUID>> MEMBERS_BY_LEADER = new HashMap<>();
    private static final Map<UUID, UUID> INVITES = new HashMap<>();
    private static final Map<UUID, Long> INVITE_COOLDOWNS = new HashMap<>();

    private PartyNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(0, RequestScreen.class, RequestScreen::encode, RequestScreen::decode, RequestScreen::handle);
        CHANNEL.registerMessage(1, PartyAction.class, PartyAction::encode, PartyAction::decode, PartyAction::handle);
        CHANNEL.registerMessage(2, PartyData.class, PartyData::encode, PartyData::decode, PartyData::handle);
    }

    public static void requestScreen() {
        CHANNEL.sendToServer(new RequestScreen());
    }

    public static void action(String action, String targetName) {
        CHANNEL.sendToServer(new PartyAction(action, targetName));
    }

    private static void sendData(ServerPlayer player, boolean open) {
        MinecraftServer server = player.getServer();
        if (server == null) return;
        UUID leader = LEADER_BY_MEMBER.get(player.getUUID());
        List<String> online = new ArrayList<>();
        for (ServerPlayer other : server.getPlayerList().getPlayers()) {
            if (!other.getUUID().equals(player.getUUID())) online.add(other.getGameProfile().getName());
        }
        List<String> members = new ArrayList<>();
        if (leader != null) {
            Set<UUID> ids = MEMBERS_BY_LEADER.get(leader);
            if (ids != null) for (UUID id : ids) {
                ServerPlayer member = server.getPlayerList().getPlayer(id);
                if (member != null) members.add(member.getGameProfile().getName());
            }
        }
        UUID pendingLeader = INVITES.get(player.getUUID());
        ServerPlayer inviter = pendingLeader == null ? null : server.getPlayerList().getPlayer(pendingLeader);
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new PartyData(open, online, members, leader != null && leader.equals(player.getUUID()),
                        inviter == null ? "" : inviter.getGameProfile().getName()));
    }

    private static void message(ServerPlayer player, String value) {
        player.displayClientMessage(new TextComponent("PARTY: " + value), false);
    }

    private static void handleAction(ServerPlayer player, PartyAction action) {
        String verb = action.action;
        if ("invite".equals(verb)) {
            UUID existingParty = LEADER_BY_MEMBER.get(player.getUUID());
            if (existingParty != null && !existingParty.equals(player.getUUID())) {
                message(player, "Only the party leader can invite players.");
                return;
            }
            long now = player.level.getGameTime();
            long nextInviteAt = INVITE_COOLDOWNS.getOrDefault(player.getUUID(), 0L);
            if (now < nextInviteAt) {
                message(player, "Please wait before sending another invitation.");
                return;
            }
            ServerPlayer target = player.getServer().getPlayerList().getPlayerByName(action.targetName);
            if (target == null || target == player) {
                message(player, "That player is not online on this server.");
                return;
            }
            if (INVITES.containsKey(target.getUUID())) {
                message(player, "That player already has a pending party invitation.");
                return;
            }
            if (LEADER_BY_MEMBER.containsKey(target.getUUID())) {
                message(player, "That player is already in a party.");
                return;
            }
            LinkedHashSet<UUID> members = MEMBERS_BY_LEADER.computeIfAbsent(player.getUUID(), key -> {
                LinkedHashSet<UUID> set = new LinkedHashSet<>();
                set.add(player.getUUID());
                LEADER_BY_MEMBER.put(player.getUUID(), player.getUUID());
                return set;
            });
            if (members.size() >= MAX_PARTY_SIZE) {
                message(player, "Your party is full (maximum 4 players).");
                return;
            }
            INVITES.put(target.getUUID(), player.getUUID());
            INVITE_COOLDOWNS.put(player.getUUID(), now + 40L);
            message(player, "Invitation sent to " + target.getGameProfile().getName() + ".");
            message(target, player.getGameProfile().getName() + " invited you. Press P and choose ACCEPT INVITE.");
            sendData(target, true);
            sendData(player, false);
            return;
        }

        if ("accept".equals(verb)) {
            UUID leaderId = INVITES.remove(player.getUUID());
            ServerPlayer leader = leaderId == null ? null : player.getServer().getPlayerList().getPlayer(leaderId);
            if (leader == null || LEADER_BY_MEMBER.containsKey(player.getUUID())) {
                message(player, "That invitation is no longer available.");
                sendData(player, false);
                return;
            }
            LinkedHashSet<UUID> members = MEMBERS_BY_LEADER.get(leaderId);
            if (members == null || members.size() >= MAX_PARTY_SIZE) {
                message(player, "That party is full or no longer exists.");
                sendData(player, false);
                return;
            }
            members.add(player.getUUID());
            LEADER_BY_MEMBER.put(player.getUUID(), leaderId);
            message(player, "You joined " + leader.getGameProfile().getName() + "'s party.");
            message(leader, player.getGameProfile().getName() + " joined your party.");
            sendPartyData(leaderId, player.getServer());
            return;
        }

        if ("decline".equals(verb)) {
            UUID leaderId = INVITES.remove(player.getUUID());
            ServerPlayer leader = leaderId == null ? null : player.getServer().getPlayerList().getPlayer(leaderId);
            message(player, "Invitation declined.");
            if (leader != null) message(leader, player.getGameProfile().getName() + " declined your invitation.");
            sendData(player, false);
            return;
        }

        if ("leave".equals(verb)) {
            UUID leaderId = LEADER_BY_MEMBER.get(player.getUUID());
            if (leaderId == null) {
                message(player, "You are not in a party.");
                return;
            }
            if (leaderId.equals(player.getUUID())) {
                Set<UUID> members = MEMBERS_BY_LEADER.remove(leaderId);
                if (members != null) for (UUID id : members) {
                    LEADER_BY_MEMBER.remove(id);
                    ServerPlayer member = player.getServer().getPlayerList().getPlayer(id);
                    if (member != null) {
                        if (member != player) message(member, "The party leader disbanded the party.");
                        sendData(member, false);
                    }
                }
                message(player, "Party disbanded.");
            } else {
                LEADER_BY_MEMBER.remove(player.getUUID());
                Set<UUID> members = MEMBERS_BY_LEADER.get(leaderId);
                if (members != null) members.remove(player.getUUID());
                ServerPlayer leader = player.getServer().getPlayerList().getPlayer(leaderId);
                if (leader != null) message(leader, player.getGameProfile().getName() + " left your party.");
                message(player, "You left the party.");
            }
            sendPartyData(leaderId, player.getServer());
        }
    }

    private static void sendPartyData(UUID leaderId, MinecraftServer server) {
        Set<UUID> members = MEMBERS_BY_LEADER.get(leaderId);
        if (members == null) return;
        for (UUID id : new ArrayList<>(members)) {
            ServerPlayer player = server.getPlayerList().getPlayer(id);
            if (player != null) sendData(player, false);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getPlayer() instanceof ServerPlayer player) onLogout(player);
    }

    public static void onLogout(ServerPlayer player) {
        UUID id = player.getUUID();
        INVITES.remove(id);
        INVITES.values().removeIf(id::equals);
        INVITE_COOLDOWNS.remove(id);
        UUID leaderId = LEADER_BY_MEMBER.get(id);
        if (leaderId == null) return;
        if (leaderId.equals(id)) {
            Set<UUID> members = MEMBERS_BY_LEADER.remove(id);
            if (members != null) for (UUID memberId : members) {
                LEADER_BY_MEMBER.remove(memberId);
                ServerPlayer member = player.getServer().getPlayerList().getPlayer(memberId);
                if (member != null && !memberId.equals(id)) {
                    message(member, "Party ended because the leader left the server.");
                    sendData(member, false);
                }
            }
        } else {
            LEADER_BY_MEMBER.remove(id);
            Set<UUID> members = MEMBERS_BY_LEADER.get(leaderId);
            if (members != null) members.remove(id);
            sendPartyData(leaderId, player.getServer());
        }
    }

    public static class RequestScreen {
        static void encode(RequestScreen msg, FriendlyByteBuf buf) {}
        static RequestScreen decode(FriendlyByteBuf buf) { return new RequestScreen(); }
        static void handle(RequestScreen msg, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> {
                ServerPlayer player = ctx.getSender();
                if (player != null) sendData(player, true);
            });
            ctx.setPacketHandled(true);
        }
    }

    public static class PartyAction {
        private final String action;
        private final String targetName;
        public PartyAction(String action, String targetName) { this.action = action; this.targetName = targetName; }
        static void encode(PartyAction msg, FriendlyByteBuf buf) {
            buf.writeUtf(msg.action, 16);
            buf.writeUtf(msg.targetName == null ? "" : msg.targetName, 16);
        }
        static PartyAction decode(FriendlyByteBuf buf) { return new PartyAction(buf.readUtf(16), buf.readUtf(16)); }
        static void handle(PartyAction msg, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> {
                ServerPlayer player = ctx.getSender();
                if (player != null) handleAction(player, msg);
            });
            ctx.setPacketHandled(true);
        }
    }

    public static class PartyData {
        private final boolean open;
        private final List<String> online;
        private final List<String> members;
        private final boolean leader;
        private final String inviter;
        public PartyData(boolean open, List<String> online, List<String> members, boolean leader, String inviter) {
            this.open = open; this.online = online; this.members = members; this.leader = leader; this.inviter = inviter;
        }
        static void encode(PartyData msg, FriendlyByteBuf buf) {
            buf.writeBoolean(msg.open);
            buf.writeVarInt(msg.online.size());
            for (String name : msg.online) buf.writeUtf(name, 16);
            buf.writeVarInt(msg.members.size());
            for (String name : msg.members) buf.writeUtf(name, 16);
            buf.writeBoolean(msg.leader);
            buf.writeUtf(msg.inviter, 16);
        }
        static PartyData decode(FriendlyByteBuf buf) {
            boolean open = buf.readBoolean();
            int onlineCount = Math.min(buf.readVarInt(), 100);
            List<String> online = new ArrayList<>();
            for (int i = 0; i < onlineCount; i++) online.add(buf.readUtf(16));
            int memberCount = Math.min(buf.readVarInt(), MAX_PARTY_SIZE);
            List<String> members = new ArrayList<>();
            for (int i = 0; i < memberCount; i++) members.add(buf.readUtf(16));
            return new PartyData(open, online, members, buf.readBoolean(), buf.readUtf(16));
        }
        static void handle(PartyData msg, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> PartyScreen.applyServerData(msg.open, msg.online, msg.members, msg.leader, msg.inviter)));
            ctx.setPacketHandled(true);
        }
    }
}
