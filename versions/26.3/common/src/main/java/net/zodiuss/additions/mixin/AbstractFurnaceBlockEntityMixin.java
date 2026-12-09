package net.zodiuss.additions.mixin;

import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.zodiuss.block.entity.AddonFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class AbstractFurnaceBlockEntityMixin {
    @Inject(
            method = "getTotalCookTime(Lnet/minecraft/world/item/crafting/RecipeHolder;Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;)I",
            at = @At("RETURN"),
            cancellable = true
    )
    private static void additions$applyCookSpeed(
            RecipeHolder<? extends AbstractCookingRecipe> recipe,
            AbstractFurnaceBlockEntity furnace,
            CallbackInfoReturnable<Integer> callback
    ) {
        callback.setReturnValue(AddonFurnaceBlockEntity.scaleCookTime(furnace, callback.getReturnValue()));
    }
}
