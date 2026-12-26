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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.entity.LivingEntity;
import com.example.militarymod.registry.ModItems;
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
    private static final EntityDataAccessor<Integer> GUNNER_AMMO_1 = SynchedEntityData.defineId(ApacheEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> GUNNER_AMMO_2 = SynchedEntityData.defineId(ApacheEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> GUNNER_RESERVE_1 = SynchedEntityData.defineId(ApacheEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> GUNNER_RESERVE_2 = SynchedEntityData.defineId(ApacheEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> GUNNER_RELOAD_1 = SynchedEntityData.defineId(ApacheEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> GUNNER_RELOAD_2 = SynchedEntityData.defineId(ApacheEntity.class, EntityDataSerializers.INT);
    private final long[] lastGunnerShot = {-1000L, -1000L, -1000L};
    private static final int GUNNER_MAGAZINE = 120;
    private static final int GUNNER_RELOAD_TIME = 60;

    public ApacheEntity(EntityType<? extends ApacheEntity> type, Level level) { super(type, level); }

    @Override protected void defineSynchedData() {
        entityData.define(HEALTH, MAX_HEALTH);
        entityData.define(ROTOR, 0.0F);
        entityData.define(ROTOR_SPEED, 0.0F);
        entityData.define(GUNNER_AMMO_1, GUNNER_MAGAZINE);
        entityData.define(GUNNER_AMMO_2, GUNNER_MAGAZINE);
        entityData.define(GUNNER_RESERVE_1, 480);
        entityData.define(GUNNER_RESERVE_2, 480);
        entityData.define(GUNNER_RELOAD_1, 0);
        entityData.define(GUNNER_RELOAD_2, 0);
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
            tickGunnerReload(1);
            tickGunnerReload(2);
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
        if (player.getItemInHand(hand).is(ModItems.FIELD_REPAIR_KIT.get())) {
            if (!level.isClientSide) {
                float before = getVehicleHealth();
                if (before >= MAX_HEALTH) player.displayClientMessage(new TextComponent("HELICOPTER IS ALREADY IN GOOD CONDITION"), true);
                else {
                    setHealth(before + 60.0F);
                    if (!player.getAbilities().instabuild) player.getItemInHand(hand).shrink(1);
                    player.displayClientMessage(new TextComponent("HELICOPTER REPAIRED: " + (int)getVehicleHealth() + "/" + (int)MAX_HEALTH), true);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide && !player.isCrouching() && getPassengers().size() < getSeatCapacity()) {
            int seat = firstFreeSeat();
            if (seat >= 0) {
                player.getPersistentData().putInt("militarymod_seat", seat);
                player.startRiding(this);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("ApacheHealth")) setHealth(tag.getFloat("ApacheHealth"));
        entityData.set(GUNNER_AMMO_1, tag.contains("GunnerAmmo1") ? tag.getInt("GunnerAmmo1") : GUNNER_MAGAZINE);
        entityData.set(GUNNER_AMMO_2, tag.contains("GunnerAmmo2") ? tag.getInt("GunnerAmmo2") : GUNNER_MAGAZINE);
        entityData.set(GUNNER_RESERVE_1, tag.contains("GunnerReserve1") ? tag.getInt("GunnerReserve1") : 480);
        entityData.set(GUNNER_RESERVE_2, tag.contains("GunnerReserve2") ? tag.getInt("GunnerReserve2") : 480);
    }
    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("ApacheHealth", getVehicleHealth());
        tag.putInt("GunnerAmmo1", entityData.get(GUNNER_AMMO_1));
        tag.putInt("GunnerAmmo2", entityData.get(GUNNER_AMMO_2));
        tag.putInt("GunnerReserve1", entityData.get(GUNNER_RESERVE_1));
        tag.putInt("GunnerReserve2", entityData.get(GUNNER_RESERVE_2));
    }
    @Override public Packet<?> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
    @Override protected boolean canAddPassenger(Entity passenger) { return getPassengers().size() < getSeatCapacity(); }
    private int firstFreeSeat() { return getFirstFreeSeatIndex(); }

    public int getFirstFreeSeatIndex() {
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
            if (getSeatIndex(passenger) == 0) return passenger;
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

    private EntityDataAccessor<Integer> ammoKey(int seat) { return seat == 1 ? GUNNER_AMMO_1 : GUNNER_AMMO_2; }
    private EntityDataAccessor<Integer> reserveKey(int seat) { return seat == 1 ? GUNNER_RESERVE_1 : GUNNER_RESERVE_2; }
    private EntityDataAccessor<Integer> reloadKey(int seat) { return seat == 1 ? GUNNER_RELOAD_1 : GUNNER_RELOAD_2; }
    private boolean isGunnerSeat(int seat) {
        if (this instanceof BlackHawkEntity || this instanceof ChinookEntity) return seat == 1 || seat == 2;
        return this.getClass() == ApacheEntity.class && seat == 1;
    }
    private void tickGunnerReload(int seat) {
        int remaining = entityData.get(reloadKey(seat));
        if (remaining <= 0) return;
        remaining--;
        entityData.set(reloadKey(seat), remaining);
        if (remaining == 0) {
            int need = GUNNER_MAGAZINE - entityData.get(ammoKey(seat));
            int loaded = Math.min(need, entityData.get(reserveKey(seat)));
            entityData.set(ammoKey(seat), entityData.get(ammoKey(seat)) + loaded);
            entityData.set(reserveKey(seat), entityData.get(reserveKey(seat)) - loaded);
            for (Entity passenger : getPassengers()) {
                if (passenger.getPersistentData().getInt("militarymod_seat") == seat && passenger instanceof Player p) {
                    p.displayClientMessage(new TextComponent("GUNNER RELOADED | " + entityData.get(ammoKey(seat)) + " / " + entityData.get(reserveKey(seat)) + " reserve"), true);
                }
            }
        }
    }
    public boolean reloadGunnerWeapon(Player gunner) {
        if (level.isClientSide || gunner == null || gunner.getVehicle() != this) return false;
        int seat = gunner.getPersistentData().getInt("militarymod_seat");
        if (!isGunnerSeat(seat) || entityData.get(reloadKey(seat)) > 0) return false;
        if (entityData.get(ammoKey(seat)) >= GUNNER_MAGAZINE || entityData.get(reserveKey(seat)) <= 0) return false;
        entityData.set(reloadKey(seat), GUNNER_RELOAD_TIME);
        gunner.displayClientMessage(new TextComponent("RELOADING GUNNER WEAPON..."), true);
        return true;
    }
    public int getGunnerAmmo(int seat) { return entityData.get(ammoKey(seat)); }
    public int getGunnerReserve(int seat) { return entityData.get(reserveKey(seat)); }
    public int getGunnerReloadTicks(int seat) { return entityData.get(reloadKey(seat)); }

    /** Server-authoritative arcade weapon for occupied gunner stations. */
    public boolean fireGunnerWeapon(Player gunner) {
        if (level.isClientSide || gunner == null || gunner.getVehicle() != this) return false;
        int seat = gunner.getPersistentData().getInt("militarymod_seat");
        boolean chinook = this instanceof ChinookEntity;
        boolean blackHawk = this instanceof BlackHawkEntity;
        boolean apache = this.getClass() == ApacheEntity.class;
        if (!isGunnerSeat(seat)) return false;

        boolean grenade = chinook && seat == 2;
        int cooldown = grenade ? 22 : 4;
        if (entityData.get(reloadKey(seat)) > 0 || entityData.get(ammoKey(seat)) <= 0
                || level.getGameTime() - lastGunnerShot[seat] < cooldown) return false;
        entityData.set(ammoKey(seat), entityData.get(ammoKey(seat)) - 1);
        lastGunnerShot[seat] = level.getGameTime();
        gunner.displayClientMessage(new TextComponent("GUNNER AMMO: " + entityData.get(ammoKey(seat))
                + " | RESERVE: " + entityData.get(reserveKey(seat))), true);

        Vec3 start = gunner.getEyePosition();
        Vec3 end = start.add(gunner.getLookAngle().scale(grenade ? 38.0D : 52.0D));
        BlockHitResult blockHit = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, gunner));
        Vec3 impact = blockHit.getType() == HitResult.Type.MISS ? end : blockHit.getLocation();

        if (grenade) {
            if (level instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.EXPLOSION, impact.x, impact.y, impact.z, 1, 0, 0, 0, 0);
                server.sendParticles(ParticleTypes.SMOKE, impact.x, impact.y, impact.z, 14, 0.55, 0.45, 0.55, 0.02);
            }
            level.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.9F, 1.25F);
            AABB blast = new AABB(impact, impact).inflate(3.2D);
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, blast,
                    e -> e.isAlive() && e != gunner && !getPassengers().contains(e))) {
                double distance = target.position().distanceTo(impact);
                target.hurt(DamageSource.playerAttack(gunner), (float)Math.max(3.0D, 18.0D - distance * 4.0D));
            }
        } else {
            Entity closest = null;
            double closestDistance = Double.MAX_VALUE;
            AABB search = gunner.getBoundingBox().expandTowards(end.subtract(start)).inflate(1.1D);
            for (Entity candidate : level.getEntities(gunner, search,
                    e -> e.isAlive() && e != this && !getPassengers().contains(e))) {
                java.util.Optional<Vec3> hit = candidate.getBoundingBox().inflate(0.25D).clip(start, impact);
                if (hit.isPresent()) {
                    double distance = start.distanceToSqr(hit.get());
                    if (distance < closestDistance) { closestDistance = distance; closest = candidate; }
                }
            }
            if (closest instanceof LivingEntity living) living.hurt(DamageSource.playerAttack(gunner), blackHawk ? 9.0F : 8.0F);
            level.playSound(null, blockPosition(), SoundEvents.CROSSBOW_SHOOT, SoundSource.PLAYERS, 0.65F, 0.72F + level.random.nextFloat() * 0.18F);
            if (level instanceof ServerLevel server) server.sendParticles(ParticleTypes.CRIT, impact.x, impact.y, impact.z, 3, 0.08, 0.08, 0.08, 0.02);
        }
        return true;
    }

    @Override public boolean isPickable() { return true; }
}
