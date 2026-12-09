package net.zodiuss.client.render.entity;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.zodiuss.addon.AddonRegistry;
import net.zodiuss.addon.item.ItemType;
import net.zodiuss.client.render.item.AddonClientItemModels;
import net.zodiuss.entity.AddonProjectileEntity;
import net.zodiuss.item.AddonItems;

public record AddonProjectileEntityRenderState(ResourceLocation texture, ItemStack item, float ageInTicks) {
    public static AddonProjectileEntityRenderState extract(AddonProjectileEntity entity, float partialTicks) {
        ItemStack item = ItemStack.EMPTY;
        String itemId = entity.sourceItemId();
        if (itemId != null && AddonRegistry.getItemDefinition(itemId).map(definition -> definition.type() == ItemType.PROJECTILE).orElse(false)
                && AddonClientItemModels.hasCustomModel(itemId)) {
            item = AddonItems.getItem(itemId).map(ItemStack::new).orElse(ItemStack.EMPTY);
        }
        return new AddonProjectileEntityRenderState(entity.getTexture(), item, entity.tickCount + partialTicks);
    }
}
