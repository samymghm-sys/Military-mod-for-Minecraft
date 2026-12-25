package com.example.militarymod.vehicle;

import com.example.militarymod.menu.TruckCargoMenu;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkHooks;
import java.util.UUID;

/** Persistent 27-slot cargo trailer with attach/detach and tow-follow behavior. */
public class MilitaryTrailerEntity extends Entity implements Container, MenuProvider {
    public static final int CARGO_SLOTS = 27;
    private static final net.minecraft.network.syncher.EntityDataAccessor<String> TOW_UUID =
            net.minecraft.network.syncher.SynchedEntityData.defineId(MilitaryTrailerEntity.class,
                    net.minecraft.network.syncher.EntityDataSerializers.STRING);
    private final NonNullList<ItemStack> cargo = NonNullList.withSize(CARGO_SLOTS, ItemStack.EMPTY);
    private UUID towVehicle;

    public MilitaryTrailerEntity(EntityType<? extends MilitaryTrailerEntity> type, Level level) { super(type, level); }

    @Override protected void defineSynchedData() { entityData.define(TOW_UUID, ""); }

    @Override public void tick() {
        super.tick();
        if (level.isClientSide || towVehicle == null) return;
        MilitaryTruckEntity truck = null;
        for (MilitaryTruckEntity candidate : level.getEntitiesOfClass(MilitaryTruckEntity.class, getBoundingBox().inflate(24.0D))) {
            if (candidate.getUUID().equals(towVehicle)) { truck = candidate; break; }
        }
        if (truck == null) return;
        if (!truck.isAlive()) { detach(); return; }
        double yaw = Math.toRadians(truck.getYRot());
        double distanceBehind = 3.15D;
        double targetX = truck.getX() + Math.sin(yaw) * distanceBehind;
        double targetZ = truck.getZ() - Math.cos(yaw) * distanceBehind;
        setPos(targetX, truck.getY() + 0.04D, targetZ);
        setYRot(truck.getYRot());
        setDeltaMovement(Vec3.ZERO);
        hasImpulse = true;
    }

    @Override public InteractionResult interact(Player player, InteractionHand hand) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (player.isCrouching()) {
            if (towVehicle != null) { detach(); player.displayClientMessage(new TextComponent("TRAILER DETACHED"), true); }
            else player.displayClientMessage(new TextComponent("NO TRUCK ATTACHED"), true);
            return InteractionResult.CONSUME;
        }
        if (towVehicle != null) {
            if (player instanceof ServerPlayer serverPlayer)
                NetworkHooks.openGui(serverPlayer, this, buffer -> buffer.writeVarInt(getId()));
            return InteractionResult.CONSUME;
        }
        MilitaryTruckEntity nearest = null;
        double nearestDistance = 64.0D;
        for (MilitaryTruckEntity candidate : level.getEntitiesOfClass(MilitaryTruckEntity.class, player.getBoundingBox().inflate(8.0D))) {
            double distance = candidate.distanceToSqr(this);
            if (distance < nearestDistance) { nearest = candidate; nearestDistance = distance; }
        }
        if (nearest == null) player.displayClientMessage(new TextComponent("MOVE THE TRUCK CLOSER TO THE TRAILER"), true);
        else { towVehicle = nearest.getUUID(); entityData.set(TOW_UUID, towVehicle.toString()); player.displayClientMessage(new TextComponent("TRAILER ATTACHED TO M939"), true); }
        return InteractionResult.CONSUME;
    }

    private void detach() { towVehicle = null; entityData.set(TOW_UUID, ""); }

    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        if (towVehicle != null) tag.putUUID("TowVehicle", towVehicle);
        ListTag list = new ListTag();
        for (int i = 0; i < cargo.size(); i++) if (!cargo.get(i).isEmpty()) {
            CompoundTag entry = new CompoundTag(); entry.putInt("Slot", i); cargo.get(i).save(entry); list.add(entry);
        }
        tag.put("TrailerCargo", list);
    }

    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        towVehicle = tag.hasUUID("TowVehicle") ? tag.getUUID("TowVehicle") : null;
        entityData.set(TOW_UUID, towVehicle == null ? "" : towVehicle.toString());
        for (int i = 0; i < cargo.size(); i++) cargo.set(i, ItemStack.EMPTY);
        ListTag list = tag.getList("TrailerCargo", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) { CompoundTag entry = list.getCompound(i); int slot = entry.getInt("Slot"); if (slot >= 0 && slot < cargo.size()) cargo.set(slot, ItemStack.of(entry)); }
    }

    @Override public int getContainerSize() { return CARGO_SLOTS; }
    @Override public boolean isEmpty() { for (ItemStack stack : cargo) if (!stack.isEmpty()) return false; return true; }
    @Override public ItemStack getItem(int slot) { return slot >= 0 && slot < cargo.size() ? cargo.get(slot) : ItemStack.EMPTY; }
    @Override public ItemStack removeItem(int slot, int amount) { ItemStack result = ContainerHelper.removeItem(cargo, slot, amount); if (!result.isEmpty()) setChanged(); return result; }
    @Override public ItemStack removeItemNoUpdate(int slot) { return ContainerHelper.takeItem(cargo, slot); }
    @Override public void setItem(int slot, ItemStack stack) { if (slot < 0 || slot >= cargo.size()) return; cargo.set(slot, stack); if (stack.getCount() > getMaxStackSize()) stack.setCount(getMaxStackSize()); setChanged(); }
    @Override public int getMaxStackSize() { return 64; }
    @Override public void setChanged() { if (!level.isClientSide && level.hasChunkAt(blockPosition())) level.getChunkAt(blockPosition()).setUnsaved(true); }
    @Override public boolean stillValid(Player player) { return isAlive() && player.distanceToSqr(this) <= 64.0D; }
    @Override public void startOpen(Player player) { }
    @Override public void stopOpen(Player player) { }
    @Override public void clearContent() { for (int i = 0; i < cargo.size(); i++) cargo.set(i, ItemStack.EMPTY); setChanged(); }
    @Override public Component getDisplayName() { return new TextComponent("Military Trailer Cargo"); }
    @Override public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) { return new TruckCargoMenu(id, inventory, this); }
    @Override public Packet<?> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
    @Override public boolean isPickable() { return true; }
}
