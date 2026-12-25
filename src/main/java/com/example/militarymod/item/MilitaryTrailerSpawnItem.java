package com.example.militarymod.item;

import com.example.militarymod.registry.ModEntities;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class MilitaryTrailerSpawnItem extends Item {
    public MilitaryTrailerSpawnItem(Properties properties) { super(properties.stacksTo(1)); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isPassenger()) return InteractionResultHolder.fail(stack);
        if (!level.isClientSide) {
            Vec3 look = player.getLookAngle();
            var trailer = ModEntities.MILITARY_TRAILER.get().create(level);
            if (trailer != null) {
                trailer.moveTo(player.getX() + look.x * 3.0, player.getY(),
                        player.getZ() + look.z * 3.0, player.getYRot(), 0);
                if (level.noCollision(trailer) && level.addFreshEntity(trailer)) {
                    if (!player.getAbilities().instabuild) stack.shrink(1);
                }
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
