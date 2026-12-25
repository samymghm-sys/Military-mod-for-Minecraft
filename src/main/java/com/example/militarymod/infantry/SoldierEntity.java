package com.example.militarymod.infantry;

import com.example.militarymod.vehicle.DshKEmplacementEntity;\nimport net.minecraft.network.syncher.EntityDataAccessor;\nimport net.minecraft.network.syncher.EntityDataSerializers;\nimport net.minecraft.network.syncher.SynchedEntityData;\nimport net.minecraft.world.damagesource.DamageSource;\nimport net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.EnumSet;

public class SoldierEntity extends PathfinderMob {\n    private static final EntityDataAccessor<Integer> KNOCKDOWN_TICKS = SynchedEntityData.defineId(SoldierEntity.class, EntityDataSerializers.INT);
    public SoldierEntity(EntityType<? extends SoldierEntity> type, Level level) {
        super(type, level);
        setCanPickUpLoot(false);
    }

    @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(KNOCKDOWN_TICKS, 0); }\n\n    public boolean isRagdolling() { return entityData.get(KNOCKDOWN_TICKS) > 0; }\n\n    @Override public boolean hurt(DamageSource source, float amount) {\n        boolean hit=super.hurt(source,amount);\n        if(hit && !level.isClientSide && amount >= 4.0F) {\n            entityData.set(KNOCKDOWN_TICKS, 45);\n            getNavigation().stop();\n            setDeltaMovement(getDeltaMovement().add((random.nextDouble()-0.5D)*0.75D,0.32D,(random.nextDouble()-0.5D)*0.75D));\n            hasImpulse=true;\n        }\n        return hit;\n    }\n\n    @Override public void tick() {\n        super.tick();\n        if(!level.isClientSide && tickCount%30==0 && !isPassenger() && !getPersistentData().getBoolean("militarymod_hold_position")) {\n            DshKEmplacementEntity station=level.getEntitiesOfClass(DshKEmplacementEntity.class,getBoundingBox().inflate(7.0D),e->e.isAlive() && e.getPassengers().isEmpty()).stream().min(java.util.Comparator.comparingDouble(this::distanceToSqr)).orElse(null);\n            if(station!=null && distanceToSqr(station)<49.0D) { getNavigation().stop(); startRiding(station,true); }\n        }\n        if(!level.isClientSide && isRagdolling()) {\n            int ticks=entityData.get(KNOCKDOWN_TICKS)-1; entityData.set(KNOCKDOWN_TICKS,Math.max(0,ticks));\n            getNavigation().stop();\n            if(ticks<=0) setDeltaMovement(getDeltaMovement().multiply(0.35D,1.0D,0.35D));\n        }\n    }\n\n    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.ARMOR, 6.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.15D, true));
        goalSelector.addGoal(2, new FollowNearbyPlayerGoal(this, 1.12D, 3.0D, 18.0D));
        goalSelector.addGoal(7, new GuardStrollGoal(this, 0.8D));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Monster.class, true));
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (player.isCrouching() && player.getItemInHand(hand).isEmpty()) {
            if (!level.isClientSide) {
                boolean hold = !getPersistentData().getBoolean("militarymod_hold_position");
                getPersistentData().putBoolean("militarymod_hold_position", hold);
                getNavigation().stop();
                player.displayClientMessage(new net.minecraft.network.chat.TextComponent(hold ? "SOLDIER: HOLD POSITION" : "SOLDIER: FOLLOW ME"), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean isPersistenceRequired() {
        return true;
    }

    private static final class GuardStrollGoal extends RandomStrollGoal {
        private final SoldierEntity soldier;
        private GuardStrollGoal(SoldierEntity soldier, double speed) { super(soldier, speed); this.soldier = soldier; }
        @Override public boolean canUse() { return !soldier.isPassenger() && !soldier.getPersistentData().getBoolean("militarymod_hold_position") && super.canUse(); }
    }

    private static final class FollowNearbyPlayerGoal extends Goal {
        private final SoldierEntity soldier;
        private final double speed;
        private final double stopDistance;
        private final double searchDistance;
        private Player target;

        private FollowNearbyPlayerGoal(SoldierEntity soldier, double speed, double stopDistance, double searchDistance) {
            this.soldier = soldier;
            this.speed = speed;
            this.stopDistance = stopDistance;
            this.searchDistance = searchDistance;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (soldier.isPassenger() || soldier.getPersistentData().getBoolean("militarymod_hold_position")) return false;
            Player nearest = soldier.level.getNearestPlayer(soldier, searchDistance);
            if (nearest == null || nearest.isSpectator()) return false;
            target = nearest;
            return soldier.distanceToSqr(target) > stopDistance * stopDistance;
        }

        @Override
        public boolean canContinueToUse() {
            return !soldier.isPassenger() && !soldier.getPersistentData().getBoolean("militarymod_hold_position") && target != null && target.isAlive() && !target.isSpectator()
                    && soldier.distanceToSqr(target) > stopDistance * stopDistance
                    && soldier.distanceToSqr(target) < searchDistance * searchDistance * 1.8D;
        }

        @Override
        public void tick() {
            if (target == null) return;
            soldier.getLookControl().setLookAt(target, 25.0F, 25.0F);
            if (soldier.distanceToSqr(target) > stopDistance * stopDistance) {
                soldier.getNavigation().moveTo(target, speed);
            }
        }

        @Override
        public void stop() {
            target = null;
            soldier.getNavigation().stop();
        }
    }
}
