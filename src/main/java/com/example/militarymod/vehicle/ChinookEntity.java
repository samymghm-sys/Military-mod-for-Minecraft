package com.example.militarymod.vehicle;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
/** CH-47 Chinook prototype; dedicated registry identity, with shared helicopter flight core. */
public class ChinookEntity extends ApacheEntity {
 public ChinookEntity(EntityType<? extends ChinookEntity> type, Level level) {
  super((EntityType<? extends ApacheEntity>)(EntityType<?>)type, level);
 }
}