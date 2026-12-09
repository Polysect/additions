package net.zodiuss.addon.action.runtime;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.zodiuss.Additions;
import net.zodiuss.additions.internal.dropengine.DropScheduler;

public final class ActionScheduler {
    private static final DropScheduler SCHEDULER = new DropScheduler(Additions.LOGGER);

    private ActionScheduler() {
    }

    public static void schedule(ServerLevel level, long time, Runnable action) {
        SCHEDULER.schedule(level, time, action);
    }

    public static void tick(MinecraftServer server) {
        SCHEDULER.tick(server);
    }
}
