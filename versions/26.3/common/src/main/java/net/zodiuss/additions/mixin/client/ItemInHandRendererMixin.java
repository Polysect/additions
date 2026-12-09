package net.zodiuss.additions.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.zodiuss.item.AddonLauncherItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class ItemInHandRendererMixin {
    @ModifyConstant(
            method = "submitArmWithItem",
            constant = @Constant(floatValue = 20.0F),
            require = 1
    )
    private float additions$projectileDrawDuration(
            float original,
            PlayerRenderState playerState,
            FirstPersonHandsAndItemsRenderState state,
            float tickProgress,
            float pitch,
            InteractionHand hand,
            float swingProgress,
            ItemStack stack,
            float equipProgress,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int light
    ) {
        if (stack.getItem() instanceof AddonLauncherItem launcherItem) {
            return launcherItem.getDrawDuration(stack);
        }
        return original;
    }
}
