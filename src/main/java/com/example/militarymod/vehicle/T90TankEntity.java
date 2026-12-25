package com.example.militarymod.vehicle;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class T90TankEntity extends TankEntity {
    public T90TankEntity(EntityType<? extends T90TankEntity> type, Level level) { super(type, level); }
    @Override public float tankMaxHealth() { return 820.0F; }
    @Override public float shellDamage() { return 88.0F; }
    @Override public int shellCooldown() { return 75; }
    @Override public int tankStyle() { return 1; }
}
