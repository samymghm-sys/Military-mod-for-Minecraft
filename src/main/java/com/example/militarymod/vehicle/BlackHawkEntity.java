package com.example.militarymod.vehicle;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
/** UH-60 Black Hawk prototype; shares the synchronized flight/seat/health core. */
public class BlackHawkEntity extends ApacheEntity {
 public BlackHawkEntity(EntityType<? extends BlackHawkEntity> type, Level level) {
  super((EntityType<? extends ApacheEntity>)(EntityType<?>)type, level);
 }

 @Override public int getSeatCapacity() { return 3; }
 @Override public String getSeatRoleName(int seat) {
  if (seat == 0) return "Pilot";
  if (seat == 1) return "Left gunner";
  if (seat == 2) return "Right gunner";
  return super.getSeatRoleName(seat);
 }
}