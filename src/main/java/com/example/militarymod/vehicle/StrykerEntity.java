package com.example.militarymod.vehicle;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
/** Eight-wheeled Stryker-style APC with expanded troop capacity and reinforced hull. */
public class StrykerEntity extends APCEntity {
    public StrykerEntity(EntityType<? extends StrykerEntity> type, Level level) { super(type, level); }
    @Override public float getMaxVehicleHealth() { return 420.0F; }
}
