package com.example.militarymod.vehicle;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class LeopardTankEntity extends TankEntity {
    public LeopardTankEntity(EntityType<? extends LeopardTankEntity> type, Level level) { super(type, level); }
    @Override public float tankMaxHealth() { return 860.0F; }
    @Override public float shellDamage() { return 92.0F; }
    @Override public int shellCooldown() { return 78; }
    @Override public int tankStyle() { return 2; }
}
