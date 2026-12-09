package net.zodiuss.neoforge;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.zodiuss.Additions;
import net.zodiuss.addon.AddonContentPersistence;
import net.zodiuss.addon.AddonTabContent;
import net.zodiuss.addon.action.runtime.ActionScheduler;
import net.zodiuss.block.AddonBlocks;
import net.zodiuss.creative.AddonCreativeTabs;
import net.zodiuss.entity.ModEntityTypes;
import net.zodiuss.item.AddonItems;
import net.zodiuss.platform.RegistryHelper;

@Mod(Additions.MOD_ID)
public class AdditionsNeoForge {
    private final AddonContentPersistence persistence;

    public AdditionsNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        Additions.initPreRegistry(FMLPaths.GAMEDIR.get());

        persistence = AddonContentPersistence.load();
        ModEntityTypes.register();

        modEventBus.addListener(this::onRegister);

        NeoForge.EVENT_BUS.register(this);
    }

    private void onRegister(RegisterEvent event) {
        var key = event.getRegistryKey();
        if (key.equals(Registries.BLOCK)) {
            event.register(Registries.BLOCK, helper -> {
                AddonBlocks.register(persistence);
                for (var e : RegistryHelper.PENDING_BLOCKS) {
                    helper.register(e.id(), e.block());
                }
            });
        } else if (key.equals(Registries.ITEM)) {
            event.register(Registries.ITEM, helper -> {
                for (var entry : RegistryHelper.PENDING_ITEM_FACTORIES) {
                    helper.register(entry.id(), entry.factory().get());
                }
                AddonItems.register(persistence);
                for (var e : RegistryHelper.PENDING_ITEMS) {
                    helper.register(e.id(), e.item());
                }
                int registered = RegistryHelper.PENDING_ITEMS.size();
                AddonTabContent.ensureRegistered(persistence);
                for (int index = registered; index < RegistryHelper.PENDING_ITEMS.size(); index++) {
                    var entry = RegistryHelper.PENDING_ITEMS.get(index);
                    helper.register(entry.id(), entry.item());
                }
                persistence.save();
                Additions.logLoadedAddons();
            });
        } else if (key.equals(Registries.BLOCK_ENTITY_TYPE)) {
            event.register(Registries.BLOCK_ENTITY_TYPE, helper -> {
                for (var e : RegistryHelper.PENDING_BLOCK_ENTITIES) {
                    helper.register(e.id(), e.type());
                    if (e.id().getPath().equals("addon_furnace")) {
                        net.zodiuss.block.entity.ModBlockEntities.setFromRegistered(e.type());
                    }
                }
                for (var e : RegistryHelper.PENDING_BLOCK_ENTITY_FACTORIES) {
                    var type = e.factory().get();
                    helper.register(e.id(), type);
                    if (e.id().getPath().equals("addon_furnace")) {
                        net.zodiuss.block.entity.ModBlockEntities.setFromRegistered(type);
                    }
                }
            });
        } else if (key.equals(Registries.ENTITY_TYPE)) {
            event.register(Registries.ENTITY_TYPE, helper -> {
                for (var e : RegistryHelper.PENDING_ENTITY_TYPES) {
                    helper.register(e.id(), e.type());
                    if (e.id().getPath().equals("addon_projectile")) {
                        ModEntityTypes.setFromRegistered(e.type());
                    }
                }
                for (var e : RegistryHelper.PENDING_ENTITY_TYPE_FACTORIES) {
                    var type = e.factory().get();
                    helper.register(e.id(), type);
                    if (e.id().getPath().equals("addon_projectile")) {
                        ModEntityTypes.setFromRegistered(type);
                    }
                }
            });
        } else if (key.equals(Registries.CREATIVE_MODE_TAB)) {
            event.register(Registries.CREATIVE_MODE_TAB, helper -> {
                AddonCreativeTabs.register();
                for (var e : RegistryHelper.PENDING_TABS) {
                    helper.register(e.id(), e.tab());
                }
            });
        }
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server != null) {
            ActionScheduler.tick(server);
        }
    }
}
