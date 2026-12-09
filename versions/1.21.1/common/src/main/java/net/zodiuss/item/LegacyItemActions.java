package net.zodiuss.item;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.zodiuss.addon.AddonRegistry;
import net.zodiuss.addon.action.ActionTriggerHandler;

public final class LegacyItemActions {
    private LegacyItemActions() {
    }

    public static boolean isOnCooldown(Player player, ItemStack stack) {
        return player.getCooldowns().isOnCooldown(stack.getItem());
    }

    public static boolean use(Player player, InteractionHand hand, ItemStack stack, BlockHitResult hit) {
        if (isOnCooldown(player, stack)) {
            return false;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            ActionTriggerHandler.handleRightClick(serverPlayer, hand, stack, hit);
            applyCooldown(player, stack);
        }
        return true;
    }

    public static void applyCooldown(Player player, ItemStack stack) {
        AddonRegistry.getItemDefinition(stack.getItem()).ifPresent(definition -> {
            if (definition.cooldown() != null && definition.cooldown() > 0.0F) {
                player.getCooldowns().addCooldown(stack.getItem(), Math.max(1, (int) Math.ceil(definition.cooldown() * 20.0F)));
            }
        });
    }
}
