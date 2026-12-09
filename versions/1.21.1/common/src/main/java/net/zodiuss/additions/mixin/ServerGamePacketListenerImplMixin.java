package net.zodiuss.additions.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.zodiuss.item.AddonActionItem;
import net.zodiuss.item.LegacyArmorItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {
    @Redirect(method = "handleUseItemOn", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerPlayerGameMode;useItemOn(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;"
    ))
    private InteractionResult additions$actionItemUseOn(
            ServerPlayerGameMode gameMode, ServerPlayer player, net.minecraft.world.level.Level level,
            ItemStack stack, InteractionHand hand, BlockHitResult hit
    ) {
        if (!player.isSpectator() && (stack.getItem() instanceof AddonActionItem || stack.getItem() instanceof LegacyArmorItem)) {
            return stack.useOn(new UseOnContext(player, hand, hit));
        }
        return gameMode.useItemOn(player, level, stack, hand, hit);
    }
}
