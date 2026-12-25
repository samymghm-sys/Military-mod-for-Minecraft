package com.example.militarymod.vehicle;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class MilitaryTruckEntity extends HumveeEntity {
    public static final int CARGO_SLOTS = 27;
    private final NonNullList<ItemStack> cargo = NonNullList.withSize(CARGO_SLOTS, ItemStack.EMPTY);

    public MilitaryTruckEntity(EntityType<? extends HumveeEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!player.isCrouching() || held.is(com.example.militarymod.registry.ModItems.FIELD_REPAIR_KIT.get())) {
            return super.interact(player, hand);
        }
        if (level.isClientSide) return InteractionResult.SUCCESS;

        if (held.isEmpty()) {
            ItemStack recovered = takeFirstCargoStack();
            if (recovered.isEmpty()) {
                player.displayClientMessage(new TextComponent("CARGO BAY IS EMPTY"), true);
            } else if (!player.getInventory().add(recovered)) {
                player.drop(recovered, false);
            } else {
                player.displayClientMessage(new TextComponent("CARGO WITHDRAWN"), true);
            }
            return InteractionResult.CONSUME;
        }

        int moved = storeStack(held);
        if (moved <= 0) {
            player.displayClientMessage(new TextComponent("CARGO BAY IS FULL"), true);
        } else {
            held.shrink(moved);
            player.displayClientMessage(new TextComponent("CARGO STORED: " + moved + " | " + getCargoItemCount()
                    + "/" + CARGO_SLOTS + " SLOTS USED"), true);
        }
        return InteractionResult.CONSUME;
    }

    private int storeStack(ItemStack source) {
        int remaining = source.getCount();
        for (int i = 0; i < cargo.size() && remaining > 0; i++) {
            ItemStack current = cargo.get(i);
            if (!current.isEmpty() && ItemStack.isSameItemSameTags(current, source)) {
                int room = Math.min(current.getMaxStackSize(), 64) - current.getCount();
                int moved = Math.min(room, remaining);
                if (moved > 0) {
                    current.grow(moved);
                    remaining -= moved;
                }
            }
        }
        for (int i = 0; i < cargo.size() && remaining > 0; i++) {
            if (cargo.get(i).isEmpty()) {
                int moved = Math.min(source.getMaxStackSize(), remaining);
                ItemStack stored = source.copy();
                stored.setCount(moved);
                cargo.set(i, stored);
                remaining -= moved;
            }
        }
        return source.getCount() - remaining;
    }

    private ItemStack takeFirstCargoStack() {
        for (int i = 0; i < cargo.size(); i++) {
            if (!cargo.get(i).isEmpty()) {
                ItemStack result = cargo.get(i).copy();
                cargo.set(i, ItemStack.EMPTY);
                return result;
            }
        }
        return ItemStack.EMPTY;
    }

    public int getCargoItemCount() {
        int count = 0;
        for (ItemStack stack : cargo) if (!stack.isEmpty()) count++;
        return count;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        ListTag list = tag.getList("TruckCargo", Tag.TAG_COMPOUND);
        for (int i = 0; i < cargo.size(); i++) cargo.set(i, ItemStack.EMPTY);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            int slot = entry.getInt("Slot");
            if (slot >= 0 && slot < cargo.size()) cargo.set(slot, ItemStack.of(entry));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        ListTag list = new ListTag();
        for (int i = 0; i < cargo.size(); i++) {
            if (!cargo.get(i).isEmpty()) {
                CompoundTag entry = new CompoundTag();
                entry.putInt("Slot", i);
                cargo.get(i).save(entry);
                list.add(entry);
            }
        }
        tag.put("TruckCargo", list);
    }
}
