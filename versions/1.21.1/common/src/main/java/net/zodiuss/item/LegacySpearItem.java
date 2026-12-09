package net.zodiuss.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.zodiuss.addon.action.ActionTriggerHandler;
import net.zodiuss.addon.item.ItemType;
import net.zodiuss.platform.LegacyToolMaterial;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

public final class LegacySpearItem extends LegacyToolItem {
    private final LegacySpearProfile profile;
    private final Map<LivingEntity, Map<UUID, Integer>> contacts = new WeakHashMap<>();

    public LegacySpearItem(Properties properties, LegacyToolMaterial tier) {
        super(properties, tier, ItemType.SPEAR);
        this.profile = LegacySpearProfile.forTier(tier);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!LegacyItemActions.use(player, hand, stack, null)) {
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        if (!level.isClientSide()) {
            contacts.put(player, new HashMap<>());
            level.playSound(null, player, SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return context.getPlayer() == null ? InteractionResult.PASS : use(context.getLevel(), context.getPlayer(), context.getHand()).getResult();
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.SPEAR;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remainingTime) {
        if (!level.isClientSide()) {
            contacts.remove(entity);
        }
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingTime) {
        if (!(level instanceof ServerLevel serverLevel) || !(entity instanceof ServerPlayer player)) {
            return;
        }
        int elapsed = getUseDuration(stack, entity) - remainingTime - profile.delayTicks();
        if (elapsed < 0) {
            return;
        }
        Map<UUID, Integer> recent = contacts.computeIfAbsent(entity, ignored -> new HashMap<>());
        recent.values().removeIf(tick -> entity.tickCount - tick >= 10);
        Vec3 look = entity.getLookAngle();
        double attackerSpeed = look.dot(motion(entity));
        for (Entity target : targets(player)) {
            if (recent.containsKey(target.getUUID())) {
                continue;
            }
            recent.put(target.getUUID(), entity.tickCount);
            double relativeSpeed = Math.max(0.0, attackerSpeed - look.dot(motion(target)));
            boolean damage = profile.canDamage(elapsed, relativeSpeed);
            boolean knockback = profile.canKnockback(elapsed, attackerSpeed);
            boolean dismount = profile.canDismount(elapsed, attackerSpeed);
            if (!damage && !knockback && !dismount) {
                continue;
            }
            boolean affected = false;
            if (damage) {
                float amount = (float) entity.getAttributeBaseValue(Attributes.ATTACK_DAMAGE)
                        + (float) Math.floor(relativeSpeed * profile.damageMultiplier());
                var source = entity.damageSources().playerAttack(player);
                amount = EnchantmentHelper.modifyDamage(serverLevel, stack, target, source, amount);
                affected = target.hurt(source, amount);
                if (affected) {
                    EnchantmentHelper.doPostAttackEffectsWithItemSource(serverLevel, target, source, stack);
                    ActionTriggerHandler.handleHit(player, stack, target);
                }
            }
            if (knockback && target instanceof LivingEntity livingTarget) {
                livingTarget.knockback(0.4, -look.x, -look.z);
                affected = true;
            }
            if (dismount && target.isPassenger()) {
                target.stopRiding();
                affected = true;
            }
            if (affected) {
                stack.hurtAndBreak(1, entity, LivingEntity.getSlotForHand(entity.getUsedItemHand()));
                player.awardStat(Stats.ITEM_USED.get(this));
                level.playSound(null, target, SoundEvents.TRIDENT_HIT, SoundSource.PLAYERS, 1.0F, 1.0F);
                if (stack.isEmpty()) {
                    entity.stopUsingItem();
                    break;
                }
            }
        }
    }

    public static List<Entity> targets(Player player) {
        Vec3 start = player.getEyePosition();
        double reach = player.isCreative() ? 6.5 : 4.5;
        Vec3 end = start.add(player.getLookAngle().scale(reach));
        Vec3 clipped = player.level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
        return player.level().getEntities(player, player.getBoundingBox().expandTowards(clipped.subtract(start)).inflate(1.0),
                        target -> target.isPickable() && target.isAttackable() && !target.isSpectator()
                                && !player.isAlliedTo(target) && !player.isPassengerOfSameVehicle(target)
                                && (!(target instanceof Player other) || player.canHarmPlayer(other)))
                .stream()
                .filter(target -> target.getBoundingBox().inflate(0.125).clip(start, clipped)
                        .filter(hit -> hit.distanceToSqr(start) >= 4.0).isPresent())
                .sorted(Comparator.comparingDouble(target -> target.distanceToSqr(player)))
                .toList();
    }

    private static Vec3 motion(Entity entity) {
        Entity moving = entity.isPassenger() ? entity.getRootVehicle() : entity;
        return moving.getKnownMovement().scale(20.0);
    }
}
