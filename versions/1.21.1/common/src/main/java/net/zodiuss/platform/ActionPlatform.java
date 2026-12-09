package net.zodiuss.platform;

import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.zodiuss.addon.action.runtime.ActionContext;

public final class ActionPlatform {
    private ActionPlatform() {
    }

    public static void syncVelocity(Entity target) {
        target.hurtMarked = true;
    }
    public static CommandSourceStack commandSource(ActionContext context) {
        ServerPlayer serverPlayer = context.player() instanceof ServerPlayer player ? player : null;
        return new CommandSourceStack(
                CommandSource.NULL,
                Vec3.atCenterOf(context.defaultPos()),
                Vec2.ZERO,
                context.level(),
                context.level().getServer().getOperatorUserPermissionLevel(),
                "Additions",
                Component.literal("Additions"),
                context.level().getServer(),
                serverPlayer
        );
    }
}
