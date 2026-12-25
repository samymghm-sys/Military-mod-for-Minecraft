package com.example.militarymod.vehicle;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class ChallengerTankEntity extends TankEntity {
    public ChallengerTankEntity(EntityType<? extends ChallengerTankEntity> type, Level level) { super(type, level); }
    @Override public float tankMaxHealth() { return 940.0F; }
    @Override public float shellDamage() { return 98.0F; }
    @Override public int shellCooldown() { return 84; }
    @Override public int tankStyle() { return 3; }
}
