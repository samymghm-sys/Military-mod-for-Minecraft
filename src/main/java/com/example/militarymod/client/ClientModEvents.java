package com.example.militarymod.client;

import com.example.militarymod.MilitaryMod;
import com.example.militarymod.registry.ModEntities;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.EntityRenderersEvent;

@Mod.EventBusSubscriber(modid = MilitaryMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.HUMVEE.get(), HumveeRenderer::new);
        event.registerEntityRenderer(ModEntities.APACHE.get(), ApacheRenderer::new);
        event.registerEntityRenderer(ModEntities.APACHE.get(), ApacheRenderer::new);
    }
    private ClientModEvents() {}
}
