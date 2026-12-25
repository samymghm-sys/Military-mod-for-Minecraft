package com.example.militarymod.vehicle;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public class HumveeEntity extends Entity {
    public HumveeEntity(EntityType<? extends HumveeEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (isVehicle() && getControllingPassenger() instanceof Player driver) {
            Vec3 look = driver.getLookAngle();
            Vec3 forward = new Vec3(look.x, 0, look.z).normalize();
            double speed = driver.zza > 0 ? 0.24 : driver.zza < 0 ? -0.12 : 0.0;
            setYRot(driver.getYRot());
            setDeltaMovement(forward.scale(speed).add(0, getDeltaMovement().y, 0));
        } else {
            setDeltaMovement(getDeltaMovement().multiply(0.82, 1.0, 0.82));
        }
        if (!level.isClientSide) {
            move(MoverType.SELF, getDeltaMovement());
            if (isOnGround()) setDeltaMovement(getDeltaMovement().x, 0, getDeltaMovement().z);
        }
    }

    @Override
    protected void defineSynchedData() {}

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}

    @Override
    public Packet<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return getPassengers().isEmpty();
    }

    @Override
    public double getPassengersRidingOffset() {
        return 0.85;
    }

    @Override
    public void positionRider(Entity passenger) {
        if (hasPassenger(passenger)) {
            passenger.setPos(getX(), getY() + getPassengersRidingOffset(), getZ());
        }
    }

    @Override
    public boolean isPickable() {
        return true;
    }
}
