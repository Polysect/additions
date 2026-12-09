package net.zodiuss;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.zodiuss.client.render.armor.AddonArmorModels;
import net.zodiuss.client.render.entity.AddonProjectileEntityRenderer;
import net.zodiuss.client.render.item.AddonLegacyItemProperties;
import net.zodiuss.entity.ModEntityTypes;

public final class AdditionsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntityTypes.ADDON_PROJECTILE, AddonProjectileEntityRenderer::new);
        AddonArmorModels.register();
        AddonLegacyItemProperties.register();
    }
}
