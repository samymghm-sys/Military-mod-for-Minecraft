package com.example.militarymod.vehicle;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;

public abstract class TankEntity extends HumveeEntity {
    private static final EntityDataAccessor<Float> TANK_HEALTH =
            SynchedEntityData.defineId(TankEntity.class, EntityDataSerializers.FLOAT);
    private int cannonCooldown;
    protected TankEntity(EntityType<? extends HumveeEntity> type, Level level) { super(type, level); }

    public abstract float tankMaxHealth();
    public abstract float shellDamage();
    public abstract int shellCooldown();
    public abstract int tankStyle();

    @Override protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(TANK_HEALTH, tankMaxHealth());
    }

    public float getTankHealth() { return entityData.get(TANK_HEALTH); }
    private void setTankHealth(float value) { entityData.set(TANK_HEALTH, Math.max(0.0F, Math.min(tankMaxHealth(), value))); }

    @Override public boolean hurt(DamageSource source, float amount) {
        if (level.isClientSide || isInvulnerableTo(source) || amount <= 0.0F) return false;
        setTankHealth(getTankHealth() - amount);
        if (getTankHealth() <= 0.0F) {
            level.explode(this, getX(), getY() + 0.6D, getZ(), 2.0F, net.minecraft.world.level.Explosion.BlockInteraction.NONE);
            discard();
        }
        return true;
    }

    @Override public void tick() {
        super.tick();
        if (cannonCooldown > 0) cannonCooldown--;
        if (!level.isClientSide && getControllingPassenger() instanceof Player driver && tickCount % 20 == 0) {
            driver.displayClientMessage(new TextComponent("TANK | ARMOR " + (int)getTankHealth() + "/" + (int)tankMaxHealth()
                    + " | CROUCH + RIGHT CLICK: FIRE | W/S: DRIVE"), true);
        }
    }

    @Override public net.minecraft.world.InteractionResult interact(Player player, net.minecraft.world.InteractionHand hand) {
        if (player.isCrouching() && !level.isClientSide) {
            fireShell(player);
            return net.minecraft.world.InteractionResult.sidedSuccess(false);
        }
        return super.interact(player, hand);
    }

    private void fireShell(Player player) {
        if (cannonCooldown > 0) {
            player.displayClientMessage(new TextComponent("CANNON RELOADING: " + (cannonCooldown / 20 + 1) + "s"), true);
            return;
        }
        cannonCooldown = shellCooldown();
        Vec3 start = position().add(0.0D, 1.35D, 0.0D);
        Vec3 end = start.add(player.getLookAngle().scale(48.0D));
        BlockHitResult hit = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        Vec3 impact = hit.getType() == HitResult.Type.MISS ? end : hit.getLocation();
        for (net.minecraft.world.entity.Entity target : level.getEntities(this, getBoundingBox().expandTowards(impact.subtract(start)).inflate(1.1D))) {
            if (target != player && target != this && target != player.getVehicle() && target.isPickable()) {
                target.hurt(DamageSource.playerAttack(player), shellDamage());
                break;
            }
        }
        if (level instanceof net.minecraft.server.level.ServerLevel server) {
            server.sendParticles(ParticleTypes.EXPLOSION, impact.x, impact.y, impact.z, 1, 0.1D, 0.1D, 0.1D, 0.0D);
        }
        level.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.4F, 0.65F);
        player.displayClientMessage(new TextComponent("MAIN CANNON FIRED"), true);
    }

    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("TankHealth")) setTankHealth(tag.getFloat("TankHealth"));
    }
    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("TankHealth", getTankHealth());
    }
}