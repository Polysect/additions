package net.zodiuss.client.render.item;

import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.zodiuss.addon.AddonRegistry;
import net.zodiuss.addon.item.ItemGrip;
import net.zodiuss.item.AddonItems;
import net.zodiuss.item.AddonLauncherItem;

public final class AddonLegacyItemProperties {
    private AddonLegacyItemProperties() {
    }

    public static void register() {
        for (var addon : AddonRegistry.getAddons()) {
            for (var definition : addon.items()) {
                if (definition.grip() != ItemGrip.BOW) {
                    continue;
                }
                AddonItems.getItem(definition.identifier()).ifPresent(item -> {
                    ItemProperties.register(item, ResourceLocation.withDefaultNamespace("pulling"), (stack, level, entity, seed) ->
                            entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
                    ItemProperties.register(item, ResourceLocation.withDefaultNamespace("pull"), (stack, level, entity, seed) -> {
                        if (entity == null || entity.getUseItem() != stack) {
                            return 0.0F;
                        }
                        int duration = item instanceof AddonLauncherItem launcher ? launcher.getDrawDuration(stack) : 20;
                        return pullProgress(stack.getUseDuration(entity), entity.getUseItemRemainingTicks(), duration);
                    });
                });
            }
        }
    }

    public static float pullProgress(int useDuration, int remainingTicks, int drawDuration) {
        return Math.clamp((useDuration - remainingTicks) / (float) Math.max(1, drawDuration), 0.0F, 1.0F);
    }
}
