package com.example.militarymod.vehicle;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** First ground-truck platform. It reuses the proven Humvee driving, seat and repair systems. */
public class MilitaryTruckEntity extends HumveeEntity {
    public MilitaryTruckEntity(EntityType<? extends HumveeEntity> type, Level level) {
        super(type, level);
    }
}
