package com.example.militarymod.vehicle;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import java.util.UUID;

public class MilitaryTrailerEntity extends Entity {
    private static final EntityDataAccessor<String> TOW_UUID =
            SynchedEntityData.defineId(MilitaryTrailerEntity.class, EntityDataSerializers.STRING);
    private UUID towVehicle;

    public MilitaryTrailerEntity(EntityType<? extends MilitaryTrailerEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(TOW_UUID, "");
    }

    @Override
    public void tick() {
        super.tick();
        if (level.isClientSide || towVehicle == null) return;

        MilitaryTruckEntity truck = null;
        AABB search = getBoundingBox().inflate(18.0D);
        for (MilitaryTruckEntity candidate : level.getEntitiesOfClass(MilitaryTruckEntity.class, search)) {
            if (candidate.getUUID().equals(towVehicle)) {
                truck = candidate;
                break;
            }
        }
        if (truck == null) return; // The truck may simply be outside the currently loaded area.
        if (!truck.isAlive()) {
            detach();
            return;
        }

        double yaw = Math.toRadians(truck.getYRot());
        double distanceBehind = 3.15D;
        double targetX = truck.getX() + Math.sin(yaw) * distanceBehind;
        double targetZ = truck.getZ() - Math.cos(yaw) * distanceBehind;
        setPos(targetX, truck.getY() + 0.04D, targetZ);
        setYRot(truck.getYRot());
        setDeltaMovement(Vec3.ZERO);
        hasImpulse = true;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (player.isCrouching()) {
            if (towVehicle != null) {
                detach();
                player.displayClientMessage(new TextComponent("TRAILER DETACHED"), true);
            } else {
                player.displayClientMessage(new TextComponent("NO TRUCK ATTACHED"), true);
            }
            return InteractionResult.CONSUME;
        }

        MilitaryTruckEntity nearest = null;
        double nearestDistance = 64.0D;
        for (MilitaryTruckEntity candidate : level.getEntitiesOfClass(MilitaryTruckEntity.class,
                player.getBoundingBox().inflate(8.0D))) {
            double distance = candidate.distanceToSqr(this);
            if (distance < nearestDistance) {
                nearest = candidate;
                nearestDistance = distance;
            }
        }
        if (nearest == null) {
            player.displayClientMessage(new TextComponent("MOVE THE TRUCK CLOSER TO THE TRAILER"), true);
        } else if (towVehicle != null) {
            player.displayClientMessage(new TextComponent("TRAILER IS ALREADY ATTACHED"), true);
        } else {
            towVehicle = nearest.getUUID();
            entityData.set(TOW_UUID, towVehicle.toString());
            player.displayClientMessage(new TextComponent("TRAILER ATTACHED TO M939"), true);
        }
        return InteractionResult.CONSUME;
    }

    private void detach() {
        towVehicle = null;
        entityData.set(TOW_UUID, "");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (towVehicle != null) tag.putUUID("TowVehicle", towVehicle);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        towVehicle = tag.hasUUID("TowVehicle") ? tag.getUUID("TowVehicle") : null;
        entityData.set(TOW_UUID, towVehicle == null ? "" : towVehicle.toString());
    }

    @Override
    public Packet<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public boolean isPickable() { return true; }
}
