package com.example.militarymod.vehicle;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
/** Eight-wheeled Stryker-style armored personnel carrier prototype. */
public class StrykerEntity extends HumveeEntity {
    public StrykerEntity(EntityType<? extends StrykerEntity> type, Level level) { super(type, level); }
}
