package com.example.militarymod.infantry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.EnumSet;

public class SoldierEntity extends PathfinderMob {
    public SoldierEntity(EntityType<? extends SoldierEntity> type, Level level) {
        super(type, level);
        setCanPickUpLoot(false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new FollowNearbyPlayerGoal(this, 1.12D, 3.0D, 18.0D));
        goalSelector.addGoal(7, new RandomStrollGoal(this, 0.8D));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(9, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean isPersistenceRequired() {
        return true;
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
            if (soldier.isPassenger()) return false;
            Player nearest = soldier.level.getNearestPlayer(soldier, searchDistance);
            if (nearest == null || nearest.isSpectator()) return false;
            target = nearest;
            return soldier.distanceToSqr(target) > stopDistance * stopDistance;
        }

        @Override
        public boolean canContinueToUse() {
            return !soldier.isPassenger() && target != null && target.isAlive() && !target.isSpectator()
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
