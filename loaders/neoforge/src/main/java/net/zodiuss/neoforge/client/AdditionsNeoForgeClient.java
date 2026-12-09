package net.zodiuss.neoforge.client;

import net.minecraft.client.renderer.entity.EntityRenderers;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.zodiuss.client.render.armor.AddonArmorModelRegistry;
import net.zodiuss.Additions;
import net.zodiuss.client.render.entity.AddonProjectileEntityRenderer;
import net.zodiuss.entity.ModEntityTypes;

@EventBusSubscriber(modid = Additions.MOD_ID, value = Dist.CLIENT)
public class AdditionsNeoForgeClient {

    @SubscribeEvent
    public static void onRegisterReloadListeners(AddClientReloadListenersEvent event) {
        var registry = AddonArmorModelRegistry.getInstance();
        event.addListener(registry.getId(), (ResourceManagerReloadListener) registry::onResourceManagerReload);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        try {
            event.registerEntityRenderer(ModEntityTypes.ADDON_PROJECTILE, AddonProjectileEntityRenderer::new);
        } catch (Exception e) {
            Additions.LOGGER.warn("Failed to register projectile renderer via event, falling back to EntityRenderers", e);
            EntityRenderers.register(ModEntityTypes.ADDON_PROJECTILE, AddonProjectileEntityRenderer::new);
        }
    }
}
