package com.example.militarymod.client;

import com.example.militarymod.MilitaryMod;
import com.example.militarymod.registry.ModEntities;
import com.example.militarymod.registry.ModMenus;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraft.client.gui.screens.MenuScreens;

@Mod.EventBusSubscriber(modid = MilitaryMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.SOLDIER.get(), SoldierRenderer::new);\n        event.registerEntityRenderer(ModEntities.DSHK_TURRET.get(), DshKEmplacementRenderer::new);
        event.registerEntityRenderer(ModEntities.M113.get(), c -> new APCRenderer<>(c, true));
        event.registerEntityRenderer(ModEntities.STRYKER.get(), c -> new APCRenderer<>(c, false));
        event.registerEntityRenderer(ModEntities.HUMVEE.get(), HumveeRenderer::new);
        event.registerEntityRenderer(ModEntities.MILITARY_TRUCK.get(), MilitaryTruckRenderer::new);
        event.registerEntityRenderer(ModEntities.MILITARY_TRAILER.get(), MilitaryTrailerRenderer::new);
        event.registerEntityRenderer(ModEntities.APACHE.get(), ApacheRenderer::new);
        event.registerEntityRenderer(ModEntities.BLACK_HAWK.get(), c -> new ApacheRenderer(c));
        event.registerEntityRenderer(ModEntities.CHINOOK.get(), c -> new ApacheRenderer(c));
        event.registerEntityRenderer(ModEntities.LITTLE_BIRD.get(), c -> new ApacheRenderer(c));
        event.registerEntityRenderer(ModEntities.M1_ABRAMS.get(), TankRenderer::new);
        event.registerEntityRenderer(ModEntities.T90.get(), TankRenderer::new);
        event.registerEntityRenderer(ModEntities.LEOPARD.get(), TankRenderer::new);
        event.registerEntityRenderer(ModEntities.CHALLENGER.get(), TankRenderer::new);
    }
    @SubscribeEvent
    public static void registerScreens(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(ModMenus.TRUCK_CARGO.get(), TruckCargoScreen::new));
    }
    private ClientModEvents() {}
}
