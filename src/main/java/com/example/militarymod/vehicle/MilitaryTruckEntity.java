package com.example.militarymod.vehicle;

import net.minecraft.core.NonNullList;
import net.minecraft.world.ContainerHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkHooks;
import com.example.militarymod.menu.TruckCargoMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class MilitaryTruckEntity extends HumveeEntity implements Container, MenuProvider {
    public static final int CARGO_SLOTS = 27;
    private final NonNullList<ItemStack> cargo = NonNullList.withSize(CARGO_SLOTS, ItemStack.EMPTY);

    public MilitaryTruckEntity(EntityType<? extends HumveeEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.is(com.example.militarymod.registry.ModItems.FIELD_REPAIR_KIT.get())) {
            return super.interact(player, hand);
        }
        if (player.isCrouching()) {
            if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
                NetworkHooks.openGui(serverPlayer, this, buffer -> buffer.writeVarInt(getId()));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.interact(player, hand);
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

    @Override
    public int getContainerSize() { return CARGO_SLOTS; }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : cargo) if (!stack.isEmpty()) return false;
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot >= 0 && slot < cargo.size() ? cargo.get(slot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack result = ContainerHelper.removeItem(cargo, slot, amount);
        if (!result.isEmpty()) setChanged();
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(cargo, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot < 0 || slot >= cargo.size()) return;
        cargo.set(slot, stack);
        if (stack.getCount() > getMaxStackSize()) stack.setCount(getMaxStackSize());
        setChanged();
    }

    @Override
    public int getMaxStackSize() { return 64; }

    @Override
    public void setChanged() {
        if (!level.isClientSide && level.hasChunkAt(blockPosition())) level.getChunkAt(blockPosition()).setUnsaved(true);
    }

    @Override
    public boolean stillValid(Player player) {
        return isAlive() && player.distanceToSqr(this) <= 64.0D;
    }

    @Override
    public void startOpen(Player player) { }

    @Override
    public void stopOpen(Player player) { }

    @Override
    public void clearContent() {
        for (int i = 0; i < cargo.size(); i++) cargo.set(i, ItemStack.EMPTY);
        setChanged();
    }

    @Override
    public Component getDisplayName() {
        return new TextComponent("M939 Cargo");
    }

    @Override
    public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new TruckCargoMenu(id, inventory, this);
    }

}
