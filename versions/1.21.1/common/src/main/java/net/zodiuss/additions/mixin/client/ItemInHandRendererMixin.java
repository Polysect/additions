package net.zodiuss.additions.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.zodiuss.item.AddonLauncherItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    @ModifyConstant(method = "renderArmWithItem", constant = @Constant(floatValue = 20.0F))
    private float additions$drawDuration(float original, AbstractClientPlayer player, float partialTicks, float pitch,
                                         InteractionHand hand, float swing, ItemStack stack, float equip,
                                         PoseStack poses, MultiBufferSource buffers, int light) {
        return stack.getItem() instanceof AddonLauncherItem launcher ? launcher.getDrawDuration(stack) : original;
    }

    @Redirect(method = {"evaluateWhichHandsToRender", "selectionUsingItemWhileHoldingBowLike"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
    private static boolean additions$bowLike(ItemStack stack, Item item) {
        return stack.is(item) || item == Items.BOW && stack.getItem() instanceof AddonLauncherItem;
    }
}
