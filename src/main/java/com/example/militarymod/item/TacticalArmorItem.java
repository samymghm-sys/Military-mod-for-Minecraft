package com.example.militarymod.item;

import com.example.militarymod.MilitaryMod;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

public class TacticalArmorItem extends ArmorItem {
    public TacticalArmorItem(EquipmentSlot slot, Properties properties) {
        super(TacticalArmorMaterial.TACTICAL, slot, properties);
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        int layer = slot == EquipmentSlot.LEGS ? 2 : 1;
        return MilitaryMod.MOD_ID + ":textures/models/armor/tactical_layer_" + layer + ".png";
    }
}
