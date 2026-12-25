package com.example.militarymod;

import com.example.militarymod.registry.ModItems;
import com.example.militarymod.registry.ModEntities;
import com.example.militarymod.network.SeatNetwork;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(MilitaryMod.MOD_ID)
public final class MilitaryMod {
    public static final String MOD_ID = "militarymod";

    public MilitaryMod() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.register(bus);
        ModEntities.register(bus);
        SeatNetwork.register();
    }
}