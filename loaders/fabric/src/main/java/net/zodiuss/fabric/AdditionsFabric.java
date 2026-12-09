package net.zodiuss.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.zodiuss.Additions;
import net.zodiuss.addon.action.runtime.ActionScheduler;

public class AdditionsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Additions.init(FabricLoader.getInstance().getGameDir());
        ServerTickEvents.END_SERVER_TICK.register(ActionScheduler::tick);
    }
}
