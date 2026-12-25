package com.example.militarymod.vehicle;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
/** MH-6 Little Bird prototype; dedicated registry identity, with shared helicopter flight core. */
public class LittleBirdEntity extends ApacheEntity {
 public LittleBirdEntity(EntityType<? extends LittleBirdEntity> type, Level level) {
  super((EntityType<? extends ApacheEntity>)(EntityType<?>)type, level);
 }

 @Override public int getSeatCapacity() { return 2; }
 @Override public String getSeatRoleName(int seat) {
  if (seat == 0) return "Pilot";
  if (seat == 1) return "Co-pilot";
  return super.getSeatRoleName(seat);
 }
}