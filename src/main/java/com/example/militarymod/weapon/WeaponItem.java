package com.example.militarymod.weapon;

import com.example.militarymod.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

public class WeaponItem extends Item {
    private final int magazineSize;
    private final int reloadTicks;
    private final float damage;
    private final int cooldownTicks;
    private final AmmoKind ammoKind;
    private final double range;

    public WeaponItem(Properties properties, int magazineSize, int reloadTicks, float damage,
                      int cooldownTicks, AmmoKind ammoKind, double range) {
        super(properties.stacksTo(1));
        this.magazineSize = magazineSize;
        this.reloadTicks = reloadTicks;
        this.damage = damage;
        this.cooldownTicks = cooldownTicks;
        this.ammoKind = ammoKind;
        this.range = range;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack weapon = player.getItemInHand(hand);
        if (player.isCrouching()) {
            if (!level.isClientSide) reload(weapon, player);
            return InteractionResultHolder.sidedSuccess(weapon, level.isClientSide);
        }
        if (weapon.getOrCreateTag().getBoolean("Reloading")) {
            if (!level.isClientSide) player.displayClientMessage(new TextComponent("RELOADING..."), true);
            return InteractionResultHolder.fail(weapon);
        }
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(weapon);
        }
        if (level.isClientSide) {
            player.swing(hand);
        } else {
            int loaded = getLoaded(weapon);
            if (loaded <= 0) {
                player.displayClientMessage(new TextComponent("EMPTY — SNEAK + RIGHT CLICK TO RELOAD"), true);
                return InteractionResultHolder.fail(weapon);
            }
            playShotFeedback(level, player);
            fire(level, player);
            weapon.getOrCreateTag().putInt("LoadedAmmo", loaded - 1);
            player.getCooldowns().addCooldown(this, cooldownTicks);
        }
        return InteractionResultHolder.sidedSuccess(weapon, level.isClientSide);
    }

    private int getLoaded(ItemStack stack) {
        if (!stack.hasTag() || !stack.getTag().contains("LoadedAmmo")) {
            stack.getOrCreateTag().putInt("LoadedAmmo", magazineSize);
        }
        int loaded = Math.max(0, Math.min(magazineSize, stack.getTag().getInt("LoadedAmmo")));
        stack.getTag().putInt("LoadedAmmo", loaded);
        return loaded;
    }

    private int countAmmo(Player player) {
        int count = 0;
        Item ammoItem = ammoKind.item();
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack ammo = player.getInventory().getItem(slot);
            if (!ammo.isEmpty() && ammo.is(ammoItem)) count += ammo.getCount();
        }
        return count;
    }

    private int consumeAmmo(Player player, int requested) {
        int remaining = Math.max(0, requested);
        Item ammoItem = ammoKind.item();
        for (int slot = 0; slot < player.getInventory().getContainerSize() && remaining > 0; slot++) {
            ItemStack ammo = player.getInventory().getItem(slot);
            if (!ammo.isEmpty() && ammo.is(ammoItem)) {
                int moved = Math.min(remaining, ammo.getCount());
                ammo.shrink(moved);
                remaining -= moved;
            }
        }
        return requested - remaining;
    }

    private void reload(ItemStack weapon, Player player) {
        CompoundTag tag = weapon.getOrCreateTag();
        if (tag.getBoolean("Reloading")) {
            player.displayClientMessage(new TextComponent("ALREADY RELOADING"), true);
            return;
        }
        int loaded = getLoaded(weapon);
        int needed = magazineSize - loaded;
        if (needed <= 0) {
            player.displayClientMessage(new TextComponent("MAGAZINE FULL"), true);
            return;
        }
        // Reserve the intended amount without consuming it yet. Ammo is only
        // removed when the reload completes, so moving/dropping the weapon or
        // interrupting its inventory tick cannot silently delete ammunition.
        int reserved = Math.min(needed, countAmmo(player));
        if (reserved > 0) {
            tag.putBoolean("Reloading", true);
            tag.putInt("ReloadAmount", reserved);
            tag.putInt("ReloadTicksRemaining", Math.max(1, reloadTicks));
            player.displayClientMessage(new TextComponent("RELOADING..."), true);
        } else {
            player.displayClientMessage(new TextComponent("NO " + ammoKind.name() + " AMMO"), true);
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, net.minecraft.world.entity.Entity entity,
                              int slotId, boolean isSelected) {
        if (level.isClientSide || !stack.hasTag()) return;
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.getBoolean("Reloading")) return;
        int remaining = tag.getInt("ReloadTicksRemaining") - 1;
        if (remaining > 0) {
            tag.putInt("ReloadTicksRemaining", remaining);
            return;
        }
        if (!(entity instanceof Player player)) return;
        int loaded = getLoaded(stack);
        int reserved = Math.max(0, Math.min(tag.getInt("ReloadAmount"), magazineSize - loaded));
        int consumed = consumeAmmo(player, reserved);
        tag.putInt("LoadedAmmo", Math.min(magazineSize, loaded + consumed));
        tag.remove("Reloading");
        tag.remove("ReloadAmount");
        tag.remove("ReloadTicksRemaining");
        player.displayClientMessage(new TextComponent("RELOAD COMPLETE: "
                + tag.getInt("LoadedAmmo") + "/" + magazineSize), true);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        CompoundTag tag = stack.getTag();
        int loaded = tag != null && tag.contains("LoadedAmmo")
                ? tag.getInt("LoadedAmmo") : magazineSize;
        tooltip.add(new TextComponent("Magazine: " + loaded + "/" + magazineSize));
        tooltip.add(new TextComponent("Ammo: " + ammoKind.name()));
        tooltip.add(new TextComponent("Damage: " + damage));
        tooltip.add(new TextComponent("Reload: " + String.format(java.util.Locale.ROOT, "%.1f", reloadTicks / 20.0) + "s"));
        if (tag != null && tag.getBoolean("Reloading")) {
            tooltip.add(new TextComponent("Reloading: " + tag.getInt("ReloadTicksRemaining") + " ticks"));
        }
    }

    private void playShotFeedback(Level level, Player player) {
        String id = getRegistryName() == null ? "" : getRegistryName().getPath();
        SoundEvent sound = SoundEvents.CROSSBOW_SHOOT;
        float pitch = 0.92F;
        float volume = 0.8F;
        if ("glock_17".equals(id)) { sound = SoundEvents.CROSSBOW_SHOOT; pitch = 1.35F; volume = 0.55F; }
        else if ("desert_eagle".equals(id)) { sound = SoundEvents.GENERIC_EXPLODE; pitch = 1.25F; volume = 0.45F; }
        else if ("mp5".equals(id)) { sound = SoundEvents.CROSSBOW_SHOOT; pitch = 1.55F; volume = 0.65F; }
        else if ("ak_47".equals(id) || "ak_74".equals(id)) { sound = SoundEvents.CROSSBOW_SHOOT; pitch = 0.78F; volume = 0.95F; }
        else if ("m4a1".equals(id) || "scar_h".equals(id)) { sound = SoundEvents.CROSSBOW_SHOOT; pitch = 1.05F; volume = 0.85F; }
        else if ("m249".equals(id) || "pkm".equals(id)) { sound = SoundEvents.GENERIC_EXPLODE; pitch = 1.65F; volume = 0.35F; }
        else if ("svd_dragunov".equals(id) || "l96".equals(id) || "barrett_m82".equals(id)) {
            sound = SoundEvents.TRIDENT_THROW; pitch = 0.62F; volume = 1.0F;
        } else if ("rpg_7".equals(id) || "m72_law".equals(id)) {
            sound = SoundEvents.FIREWORK_ROCKET_BLAST; pitch = 0.72F; volume = 1.0F;
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), sound,
                SoundSource.PLAYERS, volume, pitch);
        if (level instanceof ServerLevel server) {
            Vec3 muzzle = player.getEyePosition().add(player.getLookAngle().scale(0.72));
            server.sendParticles(ParticleTypes.CRIT, muzzle.x, muzzle.y, muzzle.z, 5, 0.025, 0.025, 0.025, 0.02);
            server.sendParticles(ParticleTypes.SMOKE, muzzle.x, muzzle.y, muzzle.z, 2, 0.02, 0.02, 0.02, 0.005);
        }
    }

    private void fire(Level level, Player player) {
        Vec3 start = player.getEyePosition();
        Vec3 direction = player.getLookAngle().normalize();
        if (ammoKind == AmmoKind.SHOTGUN) {
            // Seven compact arcade pellets give the shotgun a short-range spread pattern.
            for (int pellet = 0; pellet < 7; pellet++) {
                Vec3 spread = direction.add(
                        (level.random.nextDouble() - 0.5D) * 0.14D,
                        (level.random.nextDouble() - 0.5D) * 0.14D,
                        (level.random.nextDouble() - 0.5D) * 0.14D).normalize();
                fireRay(level, player, start, spread, range, damage / 6.0F);
            }
            return;
        }
        fireRay(level, player, start, direction, range, damage);
    }

    private void fireRay(Level level, Player player, Vec3 start, Vec3 direction, double shotRange, float shotDamage) {
        Vec3 end = start.add(direction.scale(shotRange));
        BlockHitResult blockHit = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, player));
        Vec3 rayEnd = blockHit.getType() == HitResult.Type.MISS ? end : blockHit.getLocation();
        AABB search = new AABB(start, rayEnd).inflate(1.0);
        LivingEntity target = level.getEntitiesOfClass(LivingEntity.class, search,
                        entity -> entity != player && entity.isAlive() && entity.isPickable())
                .stream()
                .filter(entity -> {
                    Vec3 toTarget = entity.getBoundingBox().getCenter().subtract(start);
                    double along = toTarget.dot(direction);
                    if (along < 0 || along > start.distanceTo(rayEnd)) return false;
                    Vec3 closest = start.add(direction.scale(along));
                    return entity.getBoundingBox().inflate(0.15).contains(closest);
                })
                .min(Comparator.comparingDouble(entity -> entity.distanceToSqr(player)))
                .orElse(null);
        if (target != null) {
            boolean damaged = target.hurt(net.minecraft.world.damagesource.DamageSource.playerAttack(player), shotDamage);
            if (damaged && level instanceof ServerLevel server) {
                Vec3 impact = target.getBoundingBox().getCenter();
                server.sendParticles(ParticleTypes.CRIT, impact.x, impact.y, impact.z, 3,
                        0.12, 0.12, 0.12, 0.04);
                server.sendParticles(ParticleTypes.SMOKE, impact.x, impact.y, impact.z, 1,
                        0.04, 0.04, 0.04, 0.01);
            }
        }
    }

    public int getMagazineSize() { return magazineSize; }
    public int getReloadTicks() { return reloadTicks; }
    public float getWeaponDamage() { return damage; }
    public AmmoKind getAmmoKind() { return ammoKind; }

    public enum AmmoKind {
        HANDGUN, RIFLE, SNIPER, SHOTGUN, HEAVY;
        public Item item() {
            return switch (this) {
                case HANDGUN -> ModItems.HANDGUN_AMMO.get();
                case RIFLE -> ModItems.RIFLE_AMMO.get();
                case SNIPER -> ModItems.SNIPER_AMMO.get();
                case SHOTGUN -> ModItems.SHOTGUN_AMMO.get();
                case HEAVY -> ModItems.HEAVY_AMMO.get();
            };
        }
    }
}