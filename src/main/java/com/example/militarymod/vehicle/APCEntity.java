package com.example.militarymod.vehicle;

import com.example.militarymod.infantry.SoldierEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Shared transport systems for the M113 and Stryker APC prototypes. */
public abstract class APCEntity extends HumveeEntity {
    protected APCEntity(EntityType<? extends APCEntity> type, Level level) { super(type, level); }

    @Override protected int getPassengerCapacity() { return 10; }

    /** Crouch-right-click toggles nearby infantry boarding or unloads the squad. */
    @Override public InteractionResult interact(Player player, InteractionHand hand) {
        if (player.isCrouching() && player.getItemInHand(hand).isEmpty()) {
            if (!level.isClientSide) {
                boolean hasSoldiers = getPassengers().stream().anyMatch(p -> p instanceof SoldierEntity);
                if (hasSoldiers) {
                    for (Entity passenger : java.util.List.copyOf(getPassengers())) {
                        if (passenger instanceof SoldierEntity) passenger.stopRiding();
                    }
                    player.displayClientMessage(new net.minecraft.network.chat.TextComponent("APC SQUAD UNLOADED"), true);
                } else {
                    int boarded = 0;
                    for (SoldierEntity soldier : level.getEntitiesOfClass(SoldierEntity.class, getBoundingBox().inflate(12.0D))) {
                        if (!soldier.isPassenger() && getPassengers().size() < getPassengerCapacity()) {
                            int seat = firstFreeSeat();
                            if (seat < 0) break;
                            soldier.getPersistentData().putInt("militarymod_seat", seat);
                            if (soldier.startRiding(this)) boarded++;
                        }
                    }
                    player.displayClientMessage(new net.minecraft.network.chat.TextComponent("APC SQUAD BOARDED: " + boarded), true);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.interact(player, hand);
    }
}
