package com.example.militarymod.vehicle;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
/** Tracked M113-style APC with expanded troop capacity and reinforced hull. */
public class M113Entity extends APCEntity {
    public M113Entity(EntityType<? extends M113Entity> type, Level level) { super(type, level); }
    @Override public float getMaxVehicleHealth() { return 360.0F; }
}
