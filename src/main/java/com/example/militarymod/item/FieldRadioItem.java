package com.example.militarymod.item;

import net.minecraft.network.chat.TextComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Sends a short-range tactical position ping to nearby players. */
public class FieldRadioItem extends Item {
    public FieldRadioItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && !player.getCooldowns().isOnCooldown(this)) {
            String position = "GRID " + player.blockPosition().getX() + ", "
                    + player.blockPosition().getY() + ", " + player.blockPosition().getZ();
            String dimension = level.dimension().location().toString();
            for (Player receiver : level.getEntitiesOfClass(Player.class, player.getBoundingBox().inflate(64.0D))) {
                receiver.displayClientMessage(new TextComponent("[FIELD RADIO] " + player.getName().getString()
                        + ": POSITION CHECK — " + position + " — " + dimension), false);
            }
            level.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_PLING,
                    SoundSource.PLAYERS, 0.65F, 0.75F);
            player.getCooldowns().addCooldown(this, 100);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
