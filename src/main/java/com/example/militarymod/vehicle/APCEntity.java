package com.example.militarymod.vehicle;

import com.example.militarymod.infantry.SoldierEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;

/** Shared transport systems for the M113 and Stryker APC prototypes. */
public abstract class APCEntity extends HumveeEntity {
    private int roofGunCooldown;
    private static final EntityDataAccessor<String>[] APC_SEAT_NAMES = createSeatKeys();
    private static final EntityDataAccessor<String>[] APC_SEAT_UUIDS = createSeatKeys();
    @SuppressWarnings("unchecked") private static EntityDataAccessor<String>[] createSeatKeys() {
        EntityDataAccessor<String>[] keys = new EntityDataAccessor[10];
        for (int i = 0; i < keys.length; i++) keys[i] = SynchedEntityData.defineId(APCEntity.class, EntityDataSerializers.STRING);
        return keys;
    }
    protected APCEntity(EntityType<? extends APCEntity> type, Level level) { super(type, level); }

    @Override protected int getPassengerCapacity() { return 10; }

    @Override protected boolean canAddPassenger(Entity passenger) { return getPassengers().size() < getPassengerCapacity(); }

    @Override protected void defineSynchedData() {
        super.defineSynchedData();
        for (int i = 0; i < 10; i++) { entityData.define(APC_SEAT_NAMES[i], ""); entityData.define(APC_SEAT_UUIDS[i], ""); }
    }



    private void syncAPCSeats() {
        String[] names = new String[10]; String[] uuids = new String[10];
        java.util.Arrays.fill(names, ""); java.util.Arrays.fill(uuids, "");
        for (Entity passenger : getPassengers()) {
            int seat = passenger.getPersistentData().getInt("militarymod_seat");
            if (seat >= 0 && seat < 10) { names[seat] = passenger.getName().getString(); uuids[seat] = passenger.getUUID().toString(); }
        }
        for (int i = 0; i < 10; i++) {
            if (!entityData.get(APC_SEAT_NAMES[i]).equals(names[i])) entityData.set(APC_SEAT_NAMES[i], names[i]);
            if (!entityData.get(APC_SEAT_UUIDS[i]).equals(uuids[i])) entityData.set(APC_SEAT_UUIDS[i], uuids[i]);
        }
    }

    private int firstFreeTroopSeat() {
        for (int seat = 2; seat < 10; seat++) {
            boolean occupied = false;
            for (Entity passenger : getPassengers()) if (passenger.getPersistentData().getInt("militarymod_seat") == seat) { occupied = true; break; }
            if (!occupied) return seat;
        }
        return -1;
    }

    @Override public String getSeatOccupantName(int seat) {
        return seat >= 0 && seat < 10 ? entityData.get(APC_SEAT_NAMES[seat]) : "";
    }

    @Override public void positionRider(Entity passenger) {
        if (!hasPassenger(passenger)) return;
        int seat = passenger.getPersistentData().getInt("militarymod_seat");
        if (level.isClientSide) {
            String uuid = passenger.getUUID().toString();
            for (int i = 0; i < 10; i++) if (uuid.equals(entityData.get(APC_SEAT_UUIDS[i]))) { seat = i; break; }
        }
        if (seat < 0 || seat >= 10) seat = Math.max(0, getPassengers().indexOf(passenger));
        double x, z, y = 0.92D;
        if (seat == 0) { x = -0.35D; z = -0.18D; }
        else if (seat == 1) { x = 0.35D; z = -0.18D; }
        else { int row = (seat - 2) / 2; x = ((seat - 2) % 2 == 0) ? -0.58D : 0.58D; z = 0.18D + row * 0.38D; }
        double yaw = Math.toRadians(getYRot());
        passenger.setPos(getX() + x * Math.cos(yaw) - z * Math.sin(yaw), getY() + y,
                getZ() + x * Math.sin(yaw) + z * Math.cos(yaw));
    }

    /** Server-authoritative arcade roof-station burst, operated from the right-side gunner seat. */
    public void fireRoofStation(Player player) {
        if (level.isClientSide || player.getVehicle() != this || player.getPersistentData().getInt("militarymod_seat") != 1) return;
        if (roofGunCooldown > 0) return;
        roofGunCooldown = 8;
        Vec3 start = position().add(0.0D, 1.55D, 0.0D);
        Vec3 end = start.add(player.getLookAngle().normalize().scale(38.0D));
        var blockHit = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        Vec3 impact = blockHit.getType() == HitResult.Type.MISS ? end : blockHit.getLocation();
        Entity target = null;
        double nearest = start.distanceToSqr(impact);
        for (Entity candidate : level.getEntities(this, getBoundingBox().expandTowards(impact.subtract(start)).inflate(1.0D))) {
            if (candidate == player || getPassengers().contains(candidate) || !candidate.isPickable()) continue;
            var intercept = candidate.getBoundingBox().inflate(0.3D).clip(start, impact);
            if (intercept.isPresent() && start.distanceToSqr(intercept.get()) < nearest) {
                nearest = start.distanceToSqr(intercept.get()); target = candidate; impact = intercept.get();
            }
        }
        if (target != null) target.hurt(net.minecraft.world.damagesource.DamageSource.playerAttack(player), 12.0F);
        if (level instanceof net.minecraft.server.level.ServerLevel server) server.sendParticles(ParticleTypes.CRIT, impact.x, impact.y, impact.z, 5, 0.08D, 0.08D, 0.08D, 0.02D);
        level.playSound(null, blockPosition(), SoundEvents.CROSSBOW_SHOOT, SoundSource.PLAYERS, 1.0F, 0.8F);
    }

    @Override public void tick() { super.tick(); if (!level.isClientSide) syncAPCSeats(); if (roofGunCooldown > 0) roofGunCooldown--; }

    /** Crouch-right-click toggles nearby infantry boarding or unloads the squad. */
    @Override public InteractionResult interact(Player player, InteractionHand hand) {
        if (player.isCrouching() && player.getItemInHand(hand).isEmpty()) {
            if (!level.isClientSide) {
                boolean hasSoldiers = getPassengers().stream().anyMatch(p -> p instanceof SoldierEntity);
                if (hasSoldiers) {
                    for (Entity passenger : java.util.List.copyOf(getPassengers())) {
                        if (passenger instanceof SoldierEntity) passenger.stopRiding();
                    }
                    player.displayClientMessage(new net.minecraft.network.chat.TextComponent("APC SQUAD UNLOADED"), true);
                } else {
                    int boarded = 0;
                    for (SoldierEntity soldier : level.getEntitiesOfClass(SoldierEntity.class, getBoundingBox().inflate(12.0D))) {
                        if (!soldier.isPassenger() && getPassengers().size() < getPassengerCapacity()) {
                            int seat = firstFreeTroopSeat();
                            if (seat < 0) break;
                            soldier.getPersistentData().putInt("militarymod_seat", seat);
                            if (soldier.startRiding(this)) boarded++;
                        }
                    }
                    player.displayClientMessage(new net.minecraft.network.chat.TextComponent("APC SQUAD BOARDED: " + boarded), true);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.interact(player, hand);
    }
}
