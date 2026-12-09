package net.zodiuss.additions.mixin.client;

import net.minecraft.client.player.FirstPersonHandsAndItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.zodiuss.item.AddonLauncherItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(FirstPersonHandsAndItems.class)
public abstract class FirstPersonHandsAndItemsMixin {
    @Redirect(
            method = "evaluateWhichHandsToRender",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Ljava/lang/Object;)Z")
    )
    private static boolean additions$evaluateHandsBowLike(ItemStack stack, Object item) {
        if (item == Items.BOW) {
            return stack.is(Items.BOW) || stack.getItem() instanceof AddonLauncherItem;
        }
        return stack.is((Item) item);
    }
}
