package com.example.militarymod.registry;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ModTabs {
    public static final CreativeModeTab MILITARY = new CreativeModeTab("militarymod") {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(ModItems.FIELD_REPAIR_KIT.get());
        }
    };
    private ModTabs() {}
}