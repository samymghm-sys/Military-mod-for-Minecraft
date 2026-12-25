package com.example.militarymod.item;

import com.example.militarymod.network.MissionNetwork;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;

/** Opens the faction commander's in-game mission briefing. */
public class FieldRadioItem extends Item {
    public FieldRadioItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            if (serverPlayer.getPersistentData().getString("militarymod_faction").isEmpty()) {
                serverPlayer.displayClientMessage(new net.minecraft.network.chat.TextComponent(
                        "COMMAND: Select your faction before requesting orders."), false);
            } else {
                MissionNetwork.openFor(serverPlayer);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
