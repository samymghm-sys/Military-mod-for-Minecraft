package com.example.militarymod.menu;

import com.example.militarymod.registry.ModMenus;
import com.example.militarymod.vehicle.MilitaryTruckEntity;
import com.example.militarymod.vehicle.MilitaryTrailerEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class TruckCargoMenu extends AbstractContainerMenu {
    private final Container cargo;
    private final Entity cargoEntity;

    public TruckCargoMenu(int id, Inventory playerInventory, FriendlyByteBuf data) {
        this(id, playerInventory, findCargoEntity(playerInventory, data));
    }

    private static Entity findCargoEntity(Inventory inventory, FriendlyByteBuf data) {
        int entityId = data.readVarInt();
        Entity found = inventory.player.level.getEntity(entityId);
        return found instanceof Container ? found : null;
    }

    public TruckCargoMenu(int id, Inventory playerInventory, MilitaryTruckEntity truck) { this(id, playerInventory, (Entity)truck); }

    public TruckCargoMenu(int id, Inventory playerInventory, MilitaryTrailerEntity trailer) { this(id, playerInventory, (Entity)trailer); }

    private TruckCargoMenu(int id, Inventory playerInventory, Entity cargoEntity) {
        super(ModMenus.TRUCK_CARGO.get(), id);
        this.cargoEntity = cargoEntity;
        this.cargo = cargoEntity instanceof Container container ? container : new SimpleContainer(MilitaryTruckEntity.CARGO_SLOTS);

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(cargo, column + row * 9, 8 + column * 18, 18 + row * 18));
            }
        }
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(playerInventory, column, 8 + column * 18, 142));
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return cargoEntity != null && cargoEntity.isAlive() && player.distanceToSqr(cargoEntity) <= 64.0D;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack empty = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem()) return empty;
        ItemStack source = slot.getItem();
        ItemStack original = source.copy();
        if (index < MilitaryTruckEntity.CARGO_SLOTS) {
            if (!moveItemStackTo(source, MilitaryTruckEntity.CARGO_SLOTS, slots.size(), true)) return empty;
        } else {
            if (!moveItemStackTo(source, 0, MilitaryTruckEntity.CARGO_SLOTS, false)) return empty;
        }
        if (source.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        if (source.getCount() == original.getCount()) return empty;
        slot.onTake(player, source);
        return original;
    }
}
