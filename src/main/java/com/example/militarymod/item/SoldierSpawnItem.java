package com.example.militarymod.item;

import com.example.militarymod.registry.ModEntities;
import com.example.militarymod.infantry.SoldierEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class SoldierSpawnItem extends Item {
    public SoldierSpawnItem(Properties properties) {
        super(properties.stacksTo(16));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            Vec3 look = player.getLookAngle();
            SoldierEntity soldier = ModEntities.SOLDIER.get().create(level);
            if (soldier != null) {
                soldier.moveTo(player.getX() + look.x * 1.8D, player.getY(),
                        player.getZ() + look.z * 1.8D, player.getYRot(), 0.0F);
                soldier.setPersistenceRequired();
                if (level.noCollision(soldier) && level.addFreshEntity(soldier)) {
                    if (!player.getAbilities().instabuild) stack.shrink(1);
                }
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
