package com.example.militarymod.vehicle;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
/** CH-47 Chinook prototype; dedicated registry identity, with shared helicopter flight core. */
public class ChinookEntity extends ApacheEntity {
 public ChinookEntity(EntityType<? extends ChinookEntity> type, Level level) {
  super((EntityType<? extends ApacheEntity>)(EntityType<?>)type, level);
 }

 @Override public int getSeatCapacity() { return 4; }
 @Override public String getSeatRoleName(int seat) {
  if (seat == 0) return "Pilot";
  if (seat == 1) return "Left gunner";
  if (seat == 2) return "Right gunner";
  if (seat == 3) return "Cargo passenger";
  return super.getSeatRoleName(seat);
 }
}