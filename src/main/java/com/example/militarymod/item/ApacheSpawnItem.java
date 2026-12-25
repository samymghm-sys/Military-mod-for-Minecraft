package com.example.militarymod.item;

import com.example.militarymod.registry.ModEntities;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ApacheSpawnItem extends Item {
    public ApacheSpawnItem(Properties properties) { super(properties.stacksTo(1)); }
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand) {
        ItemStack stack=player.getItemInHand(hand);
        if(player.isPassenger()) return InteractionResultHolder.fail(stack);
        if(!level.isClientSide) {
            Vec3 look=player.getLookAngle();
            var apache=ModEntities.APACHE.get().create(level);
            if(apache!=null) {
                apache.moveTo(player.getX()+look.x*3.0,player.getY()+1.0,player.getZ()+look.z*3.0,player.getYRot(),0);
                if(level.noCollision(apache)&&level.addFreshEntity(apache)) {
                    if(player.startRiding(apache)) {
                        if(!player.getAbilities().instabuild) stack.shrink(1);
                    } else {
                        // Avoid spawning an unclaimed helicopter if mounting fails.
                        apache.discard();
                    }
                }
            }
        }
        return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
    }
}
