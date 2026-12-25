package com.example.militarymod.vehicle;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

/** Network-synchronized, pilot-controlled Apache-style attack helicopter prototype. */
public class ApacheEntity extends Entity {
    private static final EntityDataAccessor<Float> HEALTH = SynchedEntityData.defineId(ApacheEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> ROTOR = SynchedEntityData.defineId(ApacheEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> ROTOR_SPEED = SynchedEntityData.defineId(ApacheEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<String> SEAT_0 = SynchedEntityData.defineId(ApacheEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> SEAT_1 = SynchedEntityData.defineId(ApacheEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> SEAT_UUID_0 = SynchedEntityData.defineId(ApacheEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> SEAT_UUID_1 = SynchedEntityData.defineId(ApacheEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> SEAT_2 = SynchedEntityData.defineId(ApacheEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> SEAT_3 = SynchedEntityData.defineId(ApacheEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> SEAT_4 = SynchedEntityData.defineId(ApacheEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> SEAT_5 = SynchedEntityData.defineId(ApacheEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> SEAT_UUID_2 = SynchedEntityData.defineId(ApacheEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> SEAT_UUID_3 = SynchedEntityData.defineId(ApacheEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> SEAT_UUID_4 = SynchedEntityData.defineId(ApacheEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> SEAT_UUID_5 = SynchedEntityData.defineId(ApacheEntity.class, EntityDataSerializers.STRING);
    public static final float MAX_HEALTH = 260.0F;

    public ApacheEntity(EntityType<? extends ApacheEntity> type, Level level) { super(type, level); }

    @Override protected void defineSynchedData() {
        entityData.define(HEALTH, MAX_HEALTH);
        entityData.define(ROTOR, 0.0F);
        entityData.define(ROTOR_SPEED, 0.0F);
        entityData.define(SEAT_0, ""); entityData.define(SEAT_1, "");
        entityData.define(SEAT_UUID_0, "");
        entityData.define(SEAT_UUID_1, "");
        entityData.define(SEAT_2, ""); entityData.define(SEAT_3, "");
        entityData.define(SEAT_4, ""); entityData.define(SEAT_5, "");
        entityData.define(SEAT_UUID_2, ""); entityData.define(SEAT_UUID_3, "");
        entityData.define(SEAT_UUID_4, ""); entityData.define(SEAT_UUID_5, "");
    }
    /** Resolves seat identity on both sides; player persistent NBT is server-only. */
    private int getSeatIndex(Entity passenger) {
        // Persistent data is authoritative on the server. On clients it is not
        // synchronized, so resolve the seat through the synchronized UUID slots.
        if (!level.isClientSide) return passenger.getPersistentData().getInt("militarymod_seat");
        String uuid = passenger.getUUID().toString();
        if (uuid.equals(entityData.get(SEAT_UUID_0))) return 0;
        if (uuid.equals(entityData.get(SEAT_UUID_1))) return 1;
        if (uuid.equals(entityData.get(SEAT_UUID_2))) return 2;
        if (uuid.equals(entityData.get(SEAT_UUID_3))) return 3;
        if (uuid.equals(entityData.get(SEAT_UUID_4))) return 4;
        if (uuid.equals(entityData.get(SEAT_UUID_5))) return 5;
        return passenger.getPersistentData().getInt("militarymod_seat");
    }

    public float getVehicleHealth() { return entityData.get(HEALTH); }
    public int getSeatCapacity() { return 2; }
    public String getSeatRoleName(int seat) {
        if (seat == 0) return "Pilot";
        if (seat == 1) return "Co-pilot / Gunner";
        return "Passenger " + (seat - 1);
    }
    public String getSeatOccupantName(int seat) {
        switch (seat) {
            case 0: return entityData.get(SEAT_0); case 1: return entityData.get(SEAT_1);
            case 2: return entityData.get(SEAT_2); case 3: return entityData.get(SEAT_3);
            case 4: return entityData.get(SEAT_4); case 5: return entityData.get(SEAT_5);
            default: return "";
        }
    }
    private void syncSeatOccupants() {
        String[] names = new String[6], uuids = new String[6];
        java.util.Arrays.fill(names, ""); java.util.Arrays.fill(uuids, "");
        for (Entity passenger : getPassengers()) {
            int seat = passenger.getPersistentData().getInt("militarymod_seat");
            if (seat >= 0 && seat < getSeatCapacity()) {
                names[seat] = passenger.getName().getString();
                uuids[seat] = passenger.getUUID().toString();
            }
        }
        String[] currentNames = {entityData.get(SEAT_0), entityData.get(SEAT_1), entityData.get(SEAT_2), entityData.get(SEAT_3), entityData.get(SEAT_4), entityData.get(SEAT_5)};
        String[] currentUuids = {entityData.get(SEAT_UUID_0), entityData.get(SEAT_UUID_1), entityData.get(SEAT_UUID_2), entityData.get(SEAT_UUID_3), entityData.get(SEAT_UUID_4), entityData.get(SEAT_UUID_5)};
        EntityDataAccessor<String>[] nameKeys = new EntityDataAccessor[]{SEAT_0, SEAT_1, SEAT_2, SEAT_3, SEAT_4, SEAT_5};
        EntityDataAccessor<String>[] uuidKeys = new EntityDataAccessor[]{SEAT_UUID_0, SEAT_UUID_1, SEAT_UUID_2, SEAT_UUID_3, SEAT_UUID_4, SEAT_UUID_5};
        for (int i = 0; i < 6; i++) {
            if (!currentNames[i].equals(names[i])) entityData.set(nameKeys[i], names[i]);
            if (!currentUuids[i].equals(uuids[i])) entityData.set(uuidKeys[i], uuids[i]);
        }
    }
    public float getRotorAngle(float partial) { return entityData.get(ROTOR) + partial * entityData.get(ROTOR_SPEED); }
    public float getRotorSpeed() { return entityData.get(ROTOR_SPEED); }
    private void setHealth(float h) { entityData.set(HEALTH, Math.max(0, Math.min(MAX_HEALTH, h))); }

    @Override public void tick() {
        super.tick();
        if (!level.isClientSide) {
            syncSeatOccupants();
            float targetRotorSpeed = getControllingPassenger() == null ? 0.0F : 48.0F;
            float currentRotorSpeed = entityData.get(ROTOR_SPEED);
            float nextRotorSpeed = currentRotorSpeed + (targetRotorSpeed - currentRotorSpeed) * 0.035F;
            if (Math.abs(nextRotorSpeed - targetRotorSpeed) < 0.05F) nextRotorSpeed = targetRotorSpeed;
            entityData.set(ROTOR_SPEED, nextRotorSpeed);
            entityData.set(ROTOR, (entityData.get(ROTOR) + nextRotorSpeed) % 360.0F);
            if (getVehicleHealth() < MAX_HEALTH * 0.4F && tickCount % 10 == 0 && level instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.SMOKE, getX(), getY() + 1.25, getZ() + 0.35,
                        3, 0.22, 0.12, 0.28, 0.008);
            }
        }
        Vec3 motion = getDeltaMovement();
        if (getControllingPassenger() instanceof Player pilot) {
            setYRot(pilot.getYRot());
            float yaw = (float)Math.toRadians(-getYRot());
            Vec3 forward = new Vec3(-Math.sin(yaw), 0, Math.cos(yaw));
            Vec3 side = new Vec3(forward.z, 0, -forward.x);
            double forwardInput = pilot.zza;
            double sideInput = pilot.xxa;
            double rotorPower = Math.min(1.0, getRotorSpeed() / 48.0);
            double lift = pilot.isCrouching() ? -0.075 : 0.035 * rotorPower;
            Vec3 desired = forward.scale(forwardInput * 0.12).add(side.scale(sideInput * 0.075))
                    .add(0, lift, 0);
            setDeltaMovement(motion.scale(0.82).add(desired));
            if (!level.isClientSide && tickCount % 20 == 0) {
                pilot.displayClientMessage(new TextComponent("AH-64 APACHE | CONDITION " + (int)getVehicleHealth()
                        + "/" + (int)MAX_HEALTH + " | W/S: PITCH  A/D: BANK  SHIFT: DESCEND  HOVER: AUTO"), true);
            }
        } else {
            setDeltaMovement(motion.multiply(0.94, 0.96, 0.94).add(0, -0.015, 0));
        }
        if (!level.isClientSide) move(MoverType.SELF, getDeltaMovement());
    }

    @Override public boolean hurt(DamageSource source, float amount) {
        if (level.isClientSide || isInvulnerableTo(source) || amount <= 0) return false;
        setHealth(getVehicleHealth() - amount);
        if (getVehicleHealth() <= 0) {
            if (level instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 0.8, getZ(), 1, 0, 0, 0, 0);
                level.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 1.3F, 0.72F);
            }
            discard();
        }
        else if (getControllingPassenger() instanceof Player p)
            p.displayClientMessage(new TextComponent("APACHE CONDITION: " + (int)getVehicleHealth() + "/" + (int)MAX_HEALTH), true);
        return true;
    }

    @Override public InteractionResult interact(Player player, InteractionHand hand) {
        if (!level.isClientSide && !player.isCrouching() && getPassengers().size() < getSeatCapacity()) {
            int seat = firstFreeSeat();
            if (seat >= 0) {
                player.getPersistentData().putInt("militarymod_seat", seat);
                player.startRiding(this);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override protected void readAdditionalSaveData(CompoundTag tag) { if(tag.contains("ApacheHealth")) setHealth(tag.getFloat("ApacheHealth")); }
    @Override protected void addAdditionalSaveData(CompoundTag tag) { tag.putFloat("ApacheHealth", getVehicleHealth()); }
    @Override public Packet<?> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
    @Override protected boolean canAddPassenger(Entity passenger) { return getPassengers().size() < getSeatCapacity(); }
    private int firstFreeSeat() {
        for (int seat = 0; seat < getSeatCapacity(); seat++) {
            boolean occupied = false;
            for (Entity passenger : getPassengers()) {
                if (passenger.getPersistentData().getInt("militarymod_seat") == seat) occupied = true;
            }
            if (!occupied) return seat;
        }
        return -1;
    }
    @Override
    public Entity getControllingPassenger() {
        for (Entity passenger : getPassengers()) {
            if (passenger.getPersistentData().getInt("militarymod_seat") == 0) return passenger;
        }
        return null;
    }

    @Override public double getPassengersRidingOffset() { return 0.05; }
    @Override public void positionRider(Entity passenger) {
        if (!hasPassenger(passenger)) return;
        int seat = Math.max(0, Math.min(getSeatCapacity() - 1, getSeatIndex(passenger)));
        double localX = seat == 0 ? -0.22 : seat == 1 ? 0.22 : (seat % 2 == 0 ? -0.52 : 0.52);
        double localZ = seat < 2 ? -0.18 : 0.45 + (seat - 2) * 0.42;
        double yaw = Math.toRadians(getYRot());
        double x = localX * Math.cos(yaw) - localZ * Math.sin(yaw);
        double z = localX * Math.sin(yaw) + localZ * Math.cos(yaw);
        passenger.setPos(getX() + x, getY() + 0.05, getZ() + z);
    }
    @Override public boolean isPickable() { return true; }
}
