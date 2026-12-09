package net.zodiuss.additions.mixin.client;

import net.minecraft.client.player.LocalPlayer;
import net.zodiuss.item.LegacySpearItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
    @Redirect(method = {"aiStep", "canStartSprinting"}, at = @At(
            value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z"
    ))
    private boolean additions$movementUsePenalty(LocalPlayer player) {
        return player.isUsingItem() && !(player.getUseItem().getItem() instanceof LegacySpearItem);
    }
}
