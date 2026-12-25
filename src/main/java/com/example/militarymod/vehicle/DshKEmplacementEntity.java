package com.example.militarymod.vehicle;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class DshKEmplacementEntity extends TankEntity {
    private int burstCooldown;
    public DshKEmplacementEntity(EntityType<? extends DshKEmplacementEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    @Override public float tankMaxHealth() { return 180.0F; }
    @Override public float shellDamage() { return 6.0F; }
    @Override public int shellCooldown() { return 3; }
    @Override public int tankStyle() { return 0; }

    @Override public void tick() {
        double fixedX=getX(), fixedY=getY(), fixedZ=getZ();
        float fixedYaw=getYRot();
        super.tick();
        if (burstCooldown>0) burstCooldown--;
        setPos(fixedX,fixedY,fixedZ);
        setYRot(fixedYaw);
        setDeltaMovement(Vec3.ZERO);
        for (Entity passenger : getPassengers()) positionRider(passenger);
    }

    @Override public void fireMainCannon(Player player) {
        if (level.isClientSide || player != getControllingPassenger()) return;
        if (burstCooldown>0) return;
        burstCooldown=3;
        float yaw=getYRot()+getTurretYaw();
        float pitch=getTurretPitch();
        double yr=Math.toRadians(yaw), pr=Math.toRadians(pitch);
        Vec3 direction=new Vec3(-Math.sin(yr)*Math.cos(pr),-Math.sin(pr),Math.cos(yr)*Math.cos(pr)).normalize();
        Vec3 start=position().add(0.0D,1.05D,0.0D).add(direction.scale(0.75D));
        Vec3 end=start.add(direction.scale(48.0D));
        BlockHitResult block=level.clip(new ClipContext(start,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this));
        Vec3 impact=block.getType()==HitResult.Type.MISS?end:block.getLocation();
        Entity closest=null;
        double nearest=start.distanceToSqr(impact);
        for(Entity target:level.getEntities(this,getBoundingBox().expandTowards(impact.subtract(start)).inflate(0.8D))) {
            if(target==player||target==this||getPassengers().contains(target)||!target.isPickable()) continue;
            var intercept=target.getBoundingBox().inflate(0.15D).clip(start,impact);
            if(intercept.isPresent()) {
                double distance=start.distanceToSqr(intercept.get());
                if(distance<nearest) { nearest=distance; closest=target; impact=intercept.get(); }
            }
        }
        if(closest!=null) closest.hurt(DamageSource.playerAttack(player),6.0F);
        if(level instanceof net.minecraft.server.level.ServerLevel server)
            server.sendParticles(ParticleTypes.CRIT,impact.x,impact.y,impact.z,5,0.04D,0.04D,0.04D,0.02D);
        level.playSound(null,blockPosition(),SoundEvents.CROSSBOW_SHOOT,SoundSource.PLAYERS,0.9F,0.65F+level.random.nextFloat()*0.15F);
        player.displayClientMessage(new TextComponent("HEAVY TURRET | BURST FIRED"),true);
    }
}
