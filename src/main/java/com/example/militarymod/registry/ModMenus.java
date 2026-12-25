package com.example.militarymod.registry;

import com.example.militarymod.MilitaryMod;
import com.example.militarymod.menu.TruckCargoMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModMenus {
    private static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.CONTAINERS, MilitaryMod.MOD_ID);

    public static final RegistryObject<MenuType<TruckCargoMenu>> TRUCK_CARGO =
            MENUS.register("truck_cargo", () -> IForgeMenuType.create(TruckCargoMenu::new));

    public static void register(IEventBus bus) { MENUS.register(bus); }
    private ModMenus() {}
}
