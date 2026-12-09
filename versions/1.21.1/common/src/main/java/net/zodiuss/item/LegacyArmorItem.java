package net.zodiuss.item;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.zodiuss.Additions;
import net.zodiuss.addon.item.ArmorDefinition;

import java.util.List;
import java.util.Map;

public final class LegacyArmorItem extends ArmorItem {
    public LegacyArmorItem(Properties properties, ArmorDefinition armor) {
        super(material(armor), Type.valueOf(armor.armorType().name()), properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!LegacyItemActions.use(player, hand, stack, null)) {
            return InteractionResultHolder.fail(stack);
        }
        InteractionResultHolder<ItemStack> equipped = super.use(level, player, hand);
        return equipped.getResult().consumesAction() ? equipped : InteractionResultHolder.consume(stack);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null) {
            LegacyItemActions.use(player, context.getHand(), context.getItemInHand(), new BlockHitResult(
                    context.getClickLocation(), context.getClickedFace(), context.getClickedPos(), context.isInside()
            ));
        }
        return InteractionResult.CONSUME;
    }

    private static Holder<ArmorMaterial> material(ArmorDefinition armor) {
        Type type = Type.valueOf(armor.armorType().name());
        return Holder.direct(new ArmorMaterial(
                Map.of(type, armor.armor()),
                10,
                SoundEvents.ARMOR_EQUIP_GENERIC,
                () -> Ingredient.EMPTY,
                List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(Additions.MOD_ID, armor.equipment()))),
                armor.toughness(),
                armor.knockbackResistance()
        ));
    }
}
