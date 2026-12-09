package net.zodiuss.additions.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.zodiuss.addon.action.ActionTriggerHandler;
import net.zodiuss.item.LegacySpearItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerMixin extends LivingEntity {
    protected PlayerMixin(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    @Unique
    private boolean additions$piercing;

    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
    private void additions$spearJab(Entity target, CallbackInfo callback) {
        Player player = (Player) (Object) this;
        if (additions$piercing || !(player.getMainHandItem().getItem() instanceof LegacySpearItem)) {
            return;
        }
        callback.cancel();
        if (!(player instanceof ServerPlayer) || player.isUsingItem() || player.getAttackStrengthScale(0.5F) < 1.0F) {
            return;
        }
        var targets = LegacySpearItem.targets(player);
        if (!targets.contains(target)) {
            return;
        }
        int attackCharge = attackStrengthTicker;
        additions$piercing = true;
        try {
            for (Entity pierced : targets) {
                attackStrengthTicker = attackCharge;
                player.attack(pierced);
                if (player.getMainHandItem().isEmpty()) {
                    break;
                }
            }
        } finally {
            additions$piercing = false;
            player.resetAttackStrengthTicker();
        }
    }

    @Redirect(method = "attack", at = @At(
            value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"
    ))
    private boolean additions$handleHit(Entity target, DamageSource source, float damage) {
        ItemStack weapon = ((Player) (Object) this).getWeaponItem().copy();
        boolean hit = target.hurt(source, damage);
        if (hit && (Object) this instanceof ServerPlayer player) {
            ActionTriggerHandler.handleHit(player, weapon, target);
        }
        return hit;
    }
}
