package net.zodiuss.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.zodiuss.addon.item.ItemType;
import net.zodiuss.platform.LegacyToolMaterial;

public class LegacyToolItem extends AddonActionItem {
    private final LegacyToolMaterial tier;
    private final ItemType type;

    public LegacyToolItem(Properties properties, LegacyToolMaterial tier, ItemType type) {
        super(properties);
        this.tier = tier;
        this.type = type;
    }

    @Override
    public int getEnchantmentValue() {
        return tier.getEnchantmentValue();
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack ingredient) {
        return tier.getRepairIngredient().test(ingredient) || super.isValidRepairItem(stack, ingredient);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        return true;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(type == ItemType.SWORD || type == ItemType.SPEAR ? 1 : 2, attacker, EquipmentSlot.MAINHAND);
    }

    @Override
    public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext context) {
        var player = context.getPlayer();
        if (player != null && LegacyItemActions.isOnCooldown(player, context.getItemInHand())) {
            return net.minecraft.world.InteractionResult.CONSUME;
        }
        ItemStack used = context.getItemInHand().copy();
        net.minecraft.world.InteractionResult result = AddonToolInteractions.useOn(type, context);
        if (result.consumesAction()) {
            if (player != null) {
                LegacyItemActions.use(player, context.getHand(), used, new net.minecraft.world.phys.BlockHitResult(
                        context.getClickLocation(), context.getClickedFace(), context.getClickedPos(), context.isInside()
                ));
            }
            return result;
        }
        return super.useOn(context);
    }
}
