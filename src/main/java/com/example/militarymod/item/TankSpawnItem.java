package com.example.militarymod.item;

import java.util.function.Supplier;
import com.example.militarymod.vehicle.TankEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class TankSpawnItem extends Item {
    private final Supplier<? extends EntityType<? extends TankEntity>> tankType;
    public TankSpawnItem(Properties properties, Supplier<? extends EntityType<? extends TankEntity>> tankType) {
        super(properties.stacksTo(1));
        this.tankType = tankType;
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isPassenger()) return InteractionResultHolder.fail(stack);
        if (!level.isClientSide) {
            Vec3 look = player.getLookAngle();
            TankEntity tank = tankType.get().create(level);
            if (tank != null) {
                tank.moveTo(player.getX() + look.x * 3.0D, player.getY(), player.getZ() + look.z * 3.0D, player.getYRot(), 0.0F);
                if (level.noCollision(tank) && level.addFreshEntity(tank) && player.startRiding(tank)) {
                    if (!player.getAbilities().instabuild) stack.shrink(1);
                } else tank.discard();
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}