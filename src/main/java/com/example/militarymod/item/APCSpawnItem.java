package com.example.militarymod.item;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import java.util.function.Supplier;
public class APCSpawnItem extends Item {
    private final Supplier<? extends EntityType<?>> entityType;
    public APCSpawnItem(Properties properties, Supplier<? extends EntityType<?>> entityType) {
        super(properties.stacksTo(1)); this.entityType = entityType;
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isPassenger()) return InteractionResultHolder.fail(stack);
        if (!level.isClientSide) {
            Vec3 look = player.getLookAngle();
            var vehicle = entityType.get().create(level);
            if (vehicle != null) {
                vehicle.moveTo(player.getX()+look.x*2.5D, player.getY(), player.getZ()+look.z*2.5D, player.getYRot(), 0.0F);
                if (level.noCollision(vehicle) && level.addFreshEntity(vehicle)) {
                    if (player.startRiding(vehicle)) { if (!player.getAbilities().instabuild) stack.shrink(1); }
                    else vehicle.discard();
                }
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
