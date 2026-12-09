package net.zodiuss.client.render.armor;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;

@Environment(EnvType.CLIENT)
public final class AddonArmorModels {
    private AddonArmorModels() {
    }

    public static void register() {
        SimpleSynchronousResourceReloadListener listener = new SimpleSynchronousResourceReloadListener() {
            @Override
            public Identifier getFabricId() {
                return AddonArmorModelRegistry.getInstance().getId();
            }

            @Override
            public void onResourceManagerReload(ResourceManager resourceManager) {
                AddonArmorModelRegistry.getInstance().onResourceManagerReload(resourceManager);
            }
        };
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES)
                .registerReloadListener(listener);

    }
}
