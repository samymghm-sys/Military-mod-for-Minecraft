package com.example.militarymod.item;

import com.example.militarymod.registry.ModEntities;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class HumveeSpawnItem extends Item {
    public HumveeSpawnItem(Properties properties) { super(properties.stacksTo(1)); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isPassenger()) {
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide) {
            Vec3 look = player.getLookAngle();
            var vehicle = ModEntities.HUMVEE.get().create(level);
            if (vehicle != null) {
                vehicle.moveTo(player.getX() + look.x * 2.5, player.getY(),
                        player.getZ() + look.z * 2.5, player.getYRot(), 0);
                if (level.noCollision(vehicle) && level.addFreshEntity(vehicle)) {
                    if (player.startRiding(vehicle)) {
                        if (!player.getAbilities().instabuild) stack.shrink(1);
                    } else {
                        // Never leave behind a free vehicle when mounting fails.
                        vehicle.discard();
                    }
                }
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
