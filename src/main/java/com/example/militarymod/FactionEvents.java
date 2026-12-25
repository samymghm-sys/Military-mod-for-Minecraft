package com.example.militarymod;

import com.example.militarymod.network.FactionNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MilitaryMod.MOD_ID)
public final class FactionEvents {
    private FactionEvents() {}
    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        if (player.getPersistentData().getString("militarymod_faction").isEmpty()) {
            player.getServer().execute(() -> FactionNetwork.open(player));
        }
    }
}
