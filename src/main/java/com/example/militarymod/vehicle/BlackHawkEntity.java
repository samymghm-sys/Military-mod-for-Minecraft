package com.example.militarymod.vehicle;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
/** UH-60 Black Hawk prototype; shares the synchronized flight/seat/health core. */
public class BlackHawkEntity extends ApacheEntity {
 public BlackHawkEntity(EntityType<? extends BlackHawkEntity> type, Level level) {
  super((EntityType<? extends ApacheEntity>)(EntityType<?>)type, level);
 }
}