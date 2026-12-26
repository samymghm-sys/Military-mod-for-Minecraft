package com.example.militarymod;

import com.example.militarymod.registry.ModItems;
import com.example.militarymod.registry.ModEntities;
import com.example.militarymod.registry.ModMenus;
import com.example.militarymod.network.SeatNetwork;
import com.example.militarymod.network.TankNetwork;
import com.example.militarymod.network.APCNetwork;
import com.example.militarymod.network.FactionNetwork;
import com.example.militarymod.network.GameModeNetwork;
import com.example.militarymod.network.MissionNetwork;
import com.example.militarymod.network.PartyNetwork;
import com.example.militarymod.network.CharacterNetwork;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(MilitaryMod.MOD_ID)
public final class MilitaryMod {
    public static final String MOD_ID = "militarymod";

    public MilitaryMod() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.register(bus);
        ModEntities.register(bus);
        ModMenus.register(bus);
        SeatNetwork.register();
        TankNetwork.register();
        APCNetwork.register();
        FactionNetwork.register();
        GameModeNetwork.register();
        MissionNetwork.register();
        PartyNetwork.register();
        CharacterNetwork.register();
    }
}