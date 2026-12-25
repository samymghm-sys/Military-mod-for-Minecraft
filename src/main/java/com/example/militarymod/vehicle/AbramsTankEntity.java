package com.example.militarymod.vehicle;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class AbramsTankEntity extends TankEntity {
    public AbramsTankEntity(EntityType<? extends AbramsTankEntity> type, Level level) { super(type, level); }
    @Override public float tankMaxHealth() { return 900.0F; }
    @Override public float shellDamage() { return 95.0F; }
    @Override public int shellCooldown() { return 80; }
    @Override public int tankStyle() { return 0; }
}
