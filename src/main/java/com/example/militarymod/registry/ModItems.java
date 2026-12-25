package com.example.militarymod.registry;

import com.example.militarymod.MilitaryMod;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MilitaryMod.MOD_ID);

    public static final RegistryObject<Item> FIELD_REPAIR_KIT = ITEMS.register(
            "field_repair_kit", () -> new Item(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> HUMVEE_SPAWN = ITEMS.register(
            "humvee_spawn", () -> new Item(new Item.Properties().stacksTo(1)));

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }

    private ModItems() {}
}