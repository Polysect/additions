package net.zodiuss.platform;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

public enum LegacyToolMaterial implements Tier {
    WOOD(Tiers.WOOD),
    STONE(Tiers.STONE),
    COPPER(null),
    IRON(Tiers.IRON),
    GOLD(Tiers.GOLD),
    DIAMOND(Tiers.DIAMOND),
    NETHERITE(Tiers.NETHERITE);

    private final Tier delegate;

    LegacyToolMaterial(Tier delegate) {
        this.delegate = delegate;
    }

    @Override
    public int getUses() {
        return this == COPPER ? 190 : delegate.getUses();
    }

    @Override
    public float getSpeed() {
        return this == COPPER ? 5.0F : delegate.getSpeed();
    }

    @Override
    public float getAttackDamageBonus() {
        return this == COPPER ? 1.0F : delegate.getAttackDamageBonus();
    }

    @Override
    public TagKey<Block> getIncorrectBlocksForDrops() {
        return this == COPPER ? BlockTags.INCORRECT_FOR_STONE_TOOL : delegate.getIncorrectBlocksForDrops();
    }

    @Override
    public int getEnchantmentValue() {
        return this == COPPER ? 13 : delegate.getEnchantmentValue();
    }

    @Override
    public Ingredient getRepairIngredient() {
        return this == COPPER ? Ingredient.of(Items.COPPER_INGOT) : delegate.getRepairIngredient();
    }
}
