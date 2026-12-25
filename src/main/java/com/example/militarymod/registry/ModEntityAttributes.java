package com.example.militarymod.registry;

import com.example.militarymod.MilitaryMod;
import com.example.militarymod.infantry.SoldierEntity;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MilitaryMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModEntityAttributes {
    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.SOLDIER.get(), SoldierEntity.createAttributes().build());
    }

    private ModEntityAttributes() {}
}
