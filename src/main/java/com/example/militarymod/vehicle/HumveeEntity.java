package com.example.militarymod.vehicle;

import com.example.militarymod.registry.ModItems;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public class HumveeEntity extends Entity {
    private static final EntityDataAccessor<Float> HEALTH =
            SynchedEntityData.defineId(HumveeEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> WHEEL_ANGLE =
            SynchedEntityData.defineId(HumveeEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<String> SEAT_0 = SynchedEntityData.defineId(HumveeEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> SEAT_1 = SynchedEntityData.defineId(HumveeEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> SEAT_2 = SynchedEntityData.defineId(HumveeEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> SEAT_3 = SynchedEntityData.defineId(HumveeEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> SEAT_UUID_0 = SynchedEntityData.defineId(HumveeEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> SEAT_UUID_1 = SynchedEntityData.defineId(HumveeEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> SEAT_UUID_2 = SynchedEntityData.defineId(HumveeEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> SEAT_UUID_3 = SynchedEntityData.defineId(HumveeEntity.class, EntityDataSerializers.STRING);
    public static final float MAX_HEALTH = 160.0F;

    public HumveeEntity(EntityType<? extends HumveeEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level.isClientSide) {
            float speed = (float)getDeltaMovement().horizontalDistance();
            syncSeatOccupants();
            entityData.set(WHEEL_ANGLE, (entityData.get(WHEEL_ANGLE) + speed * 95.0F) % 360.0F);
            if (getVehicleHealth() < getMaxVehicleHealth() * 0.4F && tickCount % 10 == 0 && level instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.SMOKE, getX(), getY() + 1.05, getZ() - 0.55,
                        2, 0.18, 0.08, 0.18, 0.005);
            }
        }
        if (isVehicle() && getControllingPassenger() instanceof Player driver) {
            if (!level.isClientSide && tickCount % 20 == 0) {
                driver.displayClientMessage(new TextComponent("HUMVEE | CONDITION " + (int)getVehicleHealth()
                        + "/" + (int)getMaxVehicleHealth() + " | W/S: DRIVE | SHIFT: EXIT"), true);
            }
            double input = driver.zza;
            double speed = input > 0 ? 0.24 : input < 0 ? -0.12 : 0.0;
            if (this instanceof TankEntity) {
                // Tank hull steering is independent from the gunner's mouse aim.
                setYRot(getYRot() - driver.xxa * 2.0F);
                double yaw = Math.toRadians(getYRot());
                Vec3 forward = new Vec3(-Math.sin(yaw), 0.0D, Math.cos(yaw));
                setDeltaMovement(forward.scale(speed).add(0, getDeltaMovement().y, 0));
            } else {
                Vec3 look = driver.getLookAngle();
                Vec3 forward = new Vec3(look.x, 0, look.z);
                if (forward.lengthSqr() > 1.0E-5) forward = forward.normalize();
                setYRot(driver.getYRot());
                setDeltaMovement(forward.scale(speed).add(0, getDeltaMovement().y, 0));
            }
        } else {
            setDeltaMovement(getDeltaMovement().multiply(0.82, 1.0, 0.82));
        }
        if (!level.isClientSide) {
            // Apply gravity explicitly: this custom Entity does not inherit the
            // falling behavior of LivingEntity, so without this it can hover
            // after driving off a ledge.
            if (!isNoGravity()) {
                double vertical = isOnGround() ? 0.0D : getDeltaMovement().y - 0.08D;
                setDeltaMovement(getDeltaMovement().x, vertical, getDeltaMovement().z);
            }
            move(MoverType.SELF, getDeltaMovement());
            if (isOnGround() && getDeltaMovement().y < 0.0D) {
                setDeltaMovement(getDeltaMovement().x, 0.0D, getDeltaMovement().z);
            }
        }
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(HEALTH, getMaxVehicleHealth());
        entityData.define(WHEEL_ANGLE, 0.0F);
        entityData.define(SEAT_0, ""); entityData.define(SEAT_1, "");
        entityData.define(SEAT_2, ""); entityData.define(SEAT_3, "");
        entityData.define(SEAT_UUID_0, "");
        entityData.define(SEAT_UUID_1, "");
        entityData.define(SEAT_UUID_2, "");
        entityData.define(SEAT_UUID_3, "");
    }

    public float getWheelAngle(float partialTick) { return entityData.get(WHEEL_ANGLE); }

    public String getSeatOccupantName(int seat) {
        switch (seat) {
            case 0: return entityData.get(SEAT_0);
            case 1: return entityData.get(SEAT_1);
            case 2: return entityData.get(SEAT_2);
            case 3: return entityData.get(SEAT_3);
            default: return "";
        }
    }

    private void syncSeatOccupants() {
        String[] names = {"", "", "", ""};
        String[] uuids = {"", "", "", ""};
        for (Entity passenger : getPassengers()) {
            int seat = getSeatIndex(passenger);
            if (seat >= 0 && seat < names.length) {
                names[seat] = passenger.getName().getString();
                uuids[seat] = passenger.getUUID().toString();
            }
        }
        if (!entityData.get(SEAT_0).equals(names[0])) entityData.set(SEAT_0, names[0]);
        if (!entityData.get(SEAT_UUID_0).equals(uuids[0])) entityData.set(SEAT_UUID_0, uuids[0]);
        if (!entityData.get(SEAT_1).equals(names[1])) entityData.set(SEAT_1, names[1]);
        if (!entityData.get(SEAT_UUID_1).equals(uuids[1])) entityData.set(SEAT_UUID_1, uuids[1]);
        if (!entityData.get(SEAT_2).equals(names[2])) entityData.set(SEAT_2, names[2]);
        if (!entityData.get(SEAT_UUID_2).equals(uuids[2])) entityData.set(SEAT_UUID_2, uuids[2]);
        if (!entityData.get(SEAT_3).equals(names[3])) entityData.set(SEAT_3, names[3]);
        if (!entityData.get(SEAT_UUID_3).equals(uuids[3])) entityData.set(SEAT_UUID_3, uuids[3]);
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
        return getPassengers().indexOf(passenger);
    }

    public float getVehicleHealth() {
        return entityData.get(HEALTH);
    }

    public float getMaxVehicleHealth() { return MAX_HEALTH; }
    protected int getPassengerCapacity() { return 4; }

    protected void repairVehicleHealth(float amount) { setVehicleHealth(getVehicleHealth() + amount); }

    protected void setVehicleHealth(float value) {
        entityData.set(HEALTH, Math.max(0.0F, Math.min(getMaxVehicleHealth(), value)));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level.isClientSide || isInvulnerableTo(source) || amount <= 0.0F) return false;
        setVehicleHealth(getVehicleHealth() - amount);
        if (getVehicleHealth() <= 0.0F) {
            if (level instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 0.7, getZ(), 1, 0, 0, 0, 0);
                level.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 1.1F, 0.85F);
            }
            discard();
        } else if (getControllingPassenger() instanceof Player driver) {
            driver.displayClientMessage(new TextComponent("HUMVEE CONDITION: " + (int)getVehicleHealth() + "/" + (int)getMaxVehicleHealth()), true);
        }
        return true;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.is(ModItems.FIELD_REPAIR_KIT.get())) {
            if (!level.isClientSide) {
                float before = getVehicleHealth();
                if (before >= getMaxVehicleHealth()) {
                    player.displayClientMessage(new TextComponent("HUMVEE IS ALREADY IN GOOD CONDITION"), true);
                } else {
                    repairVehicleHealth(45.0F);
                    if (!player.getAbilities().instabuild) held.shrink(1);
                    player.displayClientMessage(new TextComponent("HUMVEE REPAIRED: " + (int)getVehicleHealth() + "/" + (int)getMaxVehicleHealth()), true);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide && !player.isCrouching() && getPassengers().size() < getPassengerCapacity()) {
            int seat = firstFreeSeat();
            if (seat >= 0) {
                player.getPersistentData().putInt("militarymod_seat", seat);
                player.startRiding(this);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("VehicleHealth")) setVehicleHealth(tag.getFloat("VehicleHealth"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("VehicleHealth", getVehicleHealth());
    }

    @Override
    public Packet<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return getPassengers().size() < getPassengerCapacity();
    }

    public int getSeatCapacityForSquad() { return getPassengerCapacity(); }

    protected int firstFreeSeat() { return getFirstFreeSeatIndex(); }

    public int getFirstFreeSeatIndex() {
        for (int seat = 0; seat < getPassengerCapacity(); seat++) {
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

    @Override
    public double getPassengersRidingOffset() {
        return 0.85;
    }

    @Override
    public void positionRider(Entity passenger) {
        if (!hasPassenger(passenger)) return;
        int seat = getSeatIndex(passenger);
        double[][] offsets = {{-0.35, 0.85, -0.18}, {0.35, 0.85, -0.18},
                {-0.35, 0.85, 0.48}, {0.35, 0.85, 0.48}};
        if (seat < 0 || seat >= getPassengerCapacity()) seat = 0;
        double localX;
        double localZ;
        double localY = 0.92D;
        if (seat < 4) {
            localX = offsets[seat][0];
            localZ = offsets[seat][2];
        } else {
            int row = (seat - 4) / 2;
            localX = ((seat - 4) % 2 == 0) ? -0.58D : 0.58D;
            localZ = 0.12D + row * 0.42D;
            localY = 0.92D;
        }
        double yaw = Math.toRadians(getYRot());
        double x = localX * Math.cos(yaw) - localZ * Math.sin(yaw);
        double z = localX * Math.sin(yaw) + localZ * Math.cos(yaw);
        passenger.setPos(getX() + x, getY() + localY, getZ() + z);
    }

    @Override
    public boolean isPickable() {
        return true;
    }
}
