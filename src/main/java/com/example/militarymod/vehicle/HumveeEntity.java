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
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public class HumveeEntity extends Entity {
    private static final EntityDataAccessor<Float> HEALTH =
            SynchedEntityData.defineId(HumveeEntity.class, EntityDataSerializers.FLOAT);
    public static final float MAX_HEALTH = 160.0F;

    public HumveeEntity(EntityType<? extends HumveeEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (isVehicle() && getControllingPassenger() instanceof Player driver) {
            if (!level.isClientSide && tickCount % 20 == 0) {
                driver.displayClientMessage(new TextComponent("HUMVEE | CONDITION " + (int)getVehicleHealth()
                        + "/" + (int)MAX_HEALTH + " | W/S: DRIVE | SHIFT: EXIT"), true);
            }
            Vec3 look = driver.getLookAngle();
            Vec3 forward = new Vec3(look.x, 0, look.z);
            if (forward.lengthSqr() > 1.0E-5) forward = forward.normalize();
            double input = driver.zza;
            double speed = input > 0 ? 0.24 : input < 0 ? -0.12 : 0.0;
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
    protected void defineSynchedData() {
        entityData.define(HEALTH, MAX_HEALTH);
    }

    public float getVehicleHealth() {
        return entityData.get(HEALTH);
    }

    private void setVehicleHealth(float value) {
        entityData.set(HEALTH, Math.max(0.0F, Math.min(MAX_HEALTH, value)));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level.isClientSide || isInvulnerableTo(source) || amount <= 0.0F) return false;
        setVehicleHealth(getVehicleHealth() - amount);
        if (getVehicleHealth() <= 0.0F) {
            discard();
        } else if (getControllingPassenger() instanceof Player driver) {
            driver.displayClientMessage(new TextComponent("HUMVEE CONDITION: " + (int)getVehicleHealth() + "/" + (int)MAX_HEALTH), true);
        }
        return true;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.is(ModItems.FIELD_REPAIR_KIT.get())) {
            if (!level.isClientSide) {
                float before = getVehicleHealth();
                if (before >= MAX_HEALTH) {
                    player.displayClientMessage(new TextComponent("HUMVEE IS ALREADY IN GOOD CONDITION"), true);
                } else {
                    setVehicleHealth(before + 45.0F);
                    if (!player.getAbilities().instabuild) held.shrink(1);
                    player.displayClientMessage(new TextComponent("HUMVEE REPAIRED: " + (int)getVehicleHealth() + "/" + (int)MAX_HEALTH), true);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide && !player.isCrouching() && getPassengers().isEmpty()) {
            player.startRiding(this);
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
        return getPassengers().isEmpty();
    }

    @Override
    public double getPassengersRidingOffset() {
        return 0.85;
    }

    @Override
    public void positionRider(Entity passenger) {
        if (hasPassenger(passenger)) passenger.setPos(getX(), getY() + getPassengersRidingOffset(), getZ());
    }

    @Override
    public boolean isPickable() {
        return true;
    }
}
