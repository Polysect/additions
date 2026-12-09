package net.zodiuss.item;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.zodiuss.addon.item.ItemType;

final class AddonToolInteractions {
    private AddonToolInteractions() {
    }

    static InteractionResult useOn(ItemType type, UseOnContext context) {
        return AddonToolInteractionAdapter.useOn(type, context);
    }
}
