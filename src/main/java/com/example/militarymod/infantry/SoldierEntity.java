package com.example.militarymod.infantry;

import com.example.militarymod.vehicle.DshKEmplacementEntity;
import com.example.militarymod.vehicle.HumveeEntity;
import com.example.militarymod.vehicle.ApacheEntity;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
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

public class SoldierEntity extends PathfinderMob {
    private int dialogueCooldown;
    private static final EntityDataAccessor<Integer> KNOCKDOWN_TICKS = SynchedEntityData.defineId(SoldierEntity.class, EntityDataSerializers.INT);
    public SoldierEntity(EntityType<? extends SoldierEntity> type, Level level) {
        super(type, level);
        setCanPickUpLoot(false);
    }

    @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(KNOCKDOWN_TICKS, 0); }

    public boolean isRagdolling() { return entityData.get(KNOCKDOWN_TICKS) > 0; }

    private double horizontalDistanceToSqr(net.minecraft.world.entity.Entity entity) { double dx=getX()-entity.getX(), dz=getZ()-entity.getZ(); return dx*dx+dz*dz; }

    @Override public boolean hurt(DamageSource source, float amount) {
        boolean hit=super.hurt(source,amount);
        if(hit && !level.isClientSide && amount >= 3.5F) {
            entityData.set(KNOCKDOWN_TICKS, source.isExplosion() ? 65 : 45);
            getNavigation().stop();
            setDeltaMovement(getDeltaMovement().add((random.nextDouble()-0.5D)*0.75D,0.32D,(random.nextDouble()-0.5D)*0.75D));
            hasImpulse=true;
        }
        return hit;
    }

    @Override public void tick() {
        super.tick();
        if (!level.isClientSide && !isPassenger() && tickCount % 10 == 0) {
            tryBoardSquadVehicle();
        }
        if(!level.isClientSide && tickCount%30==0 && !isPassenger() && !getPersistentData().getBoolean("militarymod_hold_position")) {
            DshKEmplacementEntity station=level.getEntitiesOfClass(DshKEmplacementEntity.class,getBoundingBox().inflate(10.0D),e->e.isAlive() && e.getPassengers().isEmpty()).stream().min(java.util.Comparator.comparingDouble(this::horizontalDistanceToSqr)).orElse(null);
            if(station!=null && horizontalDistanceToSqr(station)<36.0D) { getNavigation().stop(); startRiding(station,true); }
        }
        if (!level.isClientSide && dialogueCooldown > 0) dialogueCooldown--;
        if (!level.isClientSide && dialogueCooldown == 0 && tickCount > 100 && random.nextInt(420) == 0) {
            java.util.List<SoldierEntity> nearby = level.getEntitiesOfClass(SoldierEntity.class,
                    getBoundingBox().inflate(7.0D), other -> other != this && other.isAlive() && !other.isRagdolling());
            java.util.List<Player> listeners = level.getEntitiesOfClass(Player.class,
                    getBoundingBox().inflate(14.0D), Player::isAlive);
            if (!nearby.isEmpty() && !listeners.isEmpty()) {
                SoldierEntity partner = nearby.get(random.nextInt(nearby.size()));
                String[] lines = new String[] {
                        "INFANTRY: Sector looks quiet. Keep your eyes open.",
                        "INFANTRY: Did the supply truck arrive yet?",
                        "INFANTRY: I heard movement beyond the checkpoint.",
                        "INFANTRY: Stay close. We watch each other's backs.",
                        "INFANTRY: The outpost radio has been silent for hours."
                };
                String line = lines[random.nextInt(lines.length)];
                for (Player listener : listeners) {
                    listener.displayClientMessage(new net.minecraft.network.chat.TextComponent(
                            "[ " + getDisplayName().getString() + " ] " + line), false);
                }
                getLookControl().setLookAt(partner, 25.0F, 25.0F);
                partner.getLookControl().setLookAt(this, 25.0F, 25.0F);
                dialogueCooldown = 500 + random.nextInt(500);
            }
        }
        if(!level.isClientSide && isRagdolling()) {
            int ticks=entityData.get(KNOCKDOWN_TICKS)-1; entityData.set(KNOCKDOWN_TICKS,Math.max(0,ticks));
            getNavigation().stop();
            if(ticks<=0) setDeltaMovement(getDeltaMovement().multiply(0.35D,1.0D,0.35D));
        }
    }

    /**
     * Solo squad boarding: when the owner enters a supported vehicle, nearby
     * squad members take compatible free seats. Seat assignment is performed
     * on the server and uses the same seat index consumed by vehicle controls.
     */
    private void tryBoardSquadVehicle() {
        String ownerId = getPersistentData().getString("militarymod_squad_owner");
        if (ownerId.isEmpty() || getPersistentData().getString("militarymod_squad_mode").isEmpty()) return;

        Player owner = level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(24.0D),
                candidate -> candidate.isAlive() && ownerId.equals(candidate.getUUID().toString()))
                .stream().findFirst().orElse(null);
        if (owner == null) return;

        net.minecraft.world.entity.Entity ridden = owner.getVehicle();
        if (ridden == null) return;

        int capacity;
        int freeSeat;
        if (ridden instanceof ApacheEntity helicopter) {
            capacity = helicopter.getSeatCapacity();
            freeSeat = helicopter.getFirstFreeSeatIndex();
        } else if (ridden instanceof HumveeEntity groundVehicle) {
            capacity = groundVehicle.getSeatCapacityForSquad();
            freeSeat = groundVehicle.getFirstFreeSeatIndex();
        } else {
            return;
        }
        if (capacity <= 1 || freeSeat < 0) return;

        String role = getPersistentData().getString("militarymod_squad_role");
        int preferred = "driver".equals(role) ? 0 : "gunner".equals(role) ? 1 : -1;
        if (preferred >= capacity) preferred = -1;
        if (preferred >= 0 && isSquadSeatFree(ridden, preferred)) {
            freeSeat = preferred;
        } else if (preferred >= 0) {
            freeSeat = firstSquadSeatFreeFrom(ridden, capacity, 2);
        } else {
            freeSeat = firstSquadSeatFreeFrom(ridden, capacity, 2);
        }
        if (freeSeat < 0 || distanceToSqr(ridden) > 100.0D) return;

        if (distanceToSqr(ridden) > 12.25D) {
            getNavigation().moveTo(ridden, 1.15D);
            return;
        }

        getNavigation().stop();
        getPersistentData().putInt("militarymod_seat", freeSeat);
        if (!startRiding(ridden, true)) {
            getPersistentData().remove("militarymod_seat");
        }
    }

    private int firstSquadSeatFreeFrom(net.minecraft.world.entity.Entity vehicle, int capacity, int start) {
        for (int seat = Math.max(0, start); seat < capacity; seat++) {
            if (isSquadSeatFree(vehicle, seat)) return seat;
        }
        return -1;
    }

    private boolean isSquadSeatFree(net.minecraft.world.entity.Entity vehicle, int seat) {
        for (net.minecraft.world.entity.Entity passenger : vehicle.getPassengers()) {
            if (passenger.getPersistentData().getInt("militarymod_seat") == seat) return false;
        }
        return true;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 32.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.29D)
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.ATTACK_DAMAGE, 5.5D)
                .add(Attributes.ARMOR, 8.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new SeekDefensiveEmplacementGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.22D, true));
        goalSelector.addGoal(3, new FollowNearbyPlayerGoal(this, 1.22D, 3.0D, 24.0D));
        goalSelector.addGoal(7, new GuardStrollGoal(this, 0.82D));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 10.0F));
        goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers(SoldierEntity.class));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Monster.class, true));
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (player.isCrouching() && player.getItemInHand(hand).isEmpty()) {
            if (!level.isClientSide) {
                if (!claimOrAuthorize(player)) return InteractionResult.CONSUME;
                boolean hold = !getPersistentData().getBoolean("militarymod_hold_position");
                getPersistentData().putBoolean("militarymod_hold_position", hold);
                getNavigation().stop();
                player.displayClientMessage(new net.minecraft.network.chat.TextComponent(hold ? "SOLDIER: HOLD POSITION" : "SOLDIER: FOLLOW ME"), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (player.getItemInHand(hand).isEmpty() && !player.isCrouching()) {
            if (!level.isClientSide) {
                if (!claimOrAuthorize(player)) return InteractionResult.CONSUME;
                String faction = player.getPersistentData().getString("militarymod_faction");
                if (faction.isEmpty()) {
                    player.displayClientMessage(new net.minecraft.network.chat.TextComponent(
                            "SOLDIER: Choose your faction through the command briefing first."), true);
                } else {
                    String factionName = faction.equals("coalition") ? "COALITION"
                            : faction.equals("police") ? "CITY POLICE"
                            : faction.equals("outlaw") ? "OUTLAW SYNDICATE" : "UNKNOWN FACTION";
                    int reputation = player.getPersistentData().getInt("militarymod_reputation");
                    player.displayClientMessage(new net.minecraft.network.chat.TextComponent(
                            factionName + ": Welcome. Reputation: " + reputation
                                    + " | Our team could use your help."), true);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    private boolean claimOrAuthorize(Player player) {
        String owner = getPersistentData().getString("militarymod_squad_owner");
        if (owner.isEmpty()) {
            getPersistentData().putString("militarymod_squad_owner", player.getUUID().toString());
            player.displayClientMessage(new net.minecraft.network.chat.TextComponent(
                    "SQUAD: Soldier assigned to your team."), true);
            return true;
        }
        if (owner.equals(player.getUUID().toString())) return true;
        player.displayClientMessage(new net.minecraft.network.chat.TextComponent(
                "SQUAD: This soldier is assigned to another player."), true);
        return false;
    }

    @Override
    public boolean isPersistenceRequired() { return true; }

    private static final class SeekDefensiveEmplacementGoal extends Goal {
        private final SoldierEntity soldier;
        private DshKEmplacementEntity station;
        private SeekDefensiveEmplacementGoal(SoldierEntity soldier) {
            this.soldier = soldier;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }
        @Override public boolean canUse() {
            if (soldier.isPassenger() || soldier.getPersistentData().getBoolean("militarymod_hold_position") || soldier.isRagdolling()) return false;
            boolean threat = !soldier.level.getEntitiesOfClass(Monster.class, soldier.getBoundingBox().inflate(28.0D),
                    m -> m.isAlive() && soldier.hasLineOfSight(m)).isEmpty();
            if (!threat) return false;
            station = soldier.level.getEntitiesOfClass(DshKEmplacementEntity.class, soldier.getBoundingBox().inflate(36.0D),
                    e -> e.isAlive() && e.getPassengers().isEmpty()).stream()
                    .min(java.util.Comparator.comparingDouble(soldier::distanceToSqr)).orElse(null);
            return station != null;
        }
        @Override public boolean canContinueToUse() {
            return station != null && station.isAlive() && station.getPassengers().isEmpty()
                    && !soldier.isPassenger() && !soldier.getPersistentData().getBoolean("militarymod_hold_position")
                    && !soldier.isRagdolling() && soldier.distanceToSqr(station) > 2.5D * 2.5D;
        }
        @Override public void tick() {
            if (station == null) return;
            soldier.getLookControl().setLookAt(station, 30.0F, 30.0F);
            soldier.getNavigation().moveTo(station, 1.18D);
            if (soldier.distanceToSqr(station) <= 2.5D * 2.5D) {
                soldier.getNavigation().stop();
                soldier.startRiding(station, true);
            }
        }
        @Override public void stop() {
            station = null;
            soldier.getNavigation().stop();
        }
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
            String owner = soldier.getPersistentData().getString("militarymod_squad_owner");
            if (owner.isEmpty()) return false;
            Player squadLeader = soldier.level.getEntitiesOfClass(Player.class,
                    soldier.getBoundingBox().inflate(searchDistance),
                    candidate -> candidate.isAlive() && !candidate.isSpectator()
                            && owner.equals(candidate.getUUID().toString()))
                    .stream().findFirst().orElse(null);
            if (squadLeader == null) return false;
            target = squadLeader;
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
