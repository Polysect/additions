package net.zodiuss.neoforge.client;

import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.zodiuss.Additions;
import net.zodiuss.client.render.armor.AddonArmorModelRegistry;
import net.zodiuss.client.render.entity.AddonProjectileEntityRenderer;
import net.zodiuss.client.render.item.AddonLegacyItemProperties;
import net.zodiuss.entity.ModEntityTypes;

@EventBusSubscriber(modid = Additions.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class AdditionsNeoForgeClient {
    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntityTypes.ADDON_PROJECTILE, AddonProjectileEntityRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) AddonArmorModelRegistry.getInstance()::onResourceManagerReload);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(AddonLegacyItemProperties::register);
    }
}
