package net.zodiuss.addon.item;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ArmorItem.Type;
import net.zodiuss.platform.LegacyToolMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.Tool.Rule;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.zodiuss.Additions;

import java.util.List;

public final class AddonItemProperties {
    private static final float PLAYER_BASE_ATTACK_DAMAGE = 1.0F;
    private static final float PLAYER_BASE_ATTACK_SPEED = 4.0F;
    private static final int DEFAULT_ARMOR_DURABILITY_MULTIPLIER = 15;
    private static final int DEFAULT_ARMOR_ENCHANTABILITY = 10;

    private AddonItemProperties() {
    }

    public static Item.Properties applyShiny(Item.Properties properties, AdditionsItemDefinition definition) {
        if (!definition.shiny()) {
            return properties;
        }

        return properties.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
    }

    public static Item.Properties applyCooldown(Item.Properties properties, AdditionsItemDefinition definition) {
        if (definition.cooldown() == null) {
            return properties;
        }
        net.minecraft.nbt.CompoundTag data = new net.minecraft.nbt.CompoundTag();
        data.putFloat("additions_cooldown", definition.cooldown());
        return properties.component(DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(data));
    }

    public static Item.Properties applyComponents(Item.Properties properties, AdditionsItemDefinition definition) {
        if (definition.components().isEmpty()) {
            return properties;
        }

        if (definition.type() == ItemType.GENERIC || definition.type() == ItemType.LAUNCHER || definition.type() == ItemType.PROJECTILE || definition.type() == ItemType.FOOD) {
            properties = properties.attributes(AddonItemComponents.mergeAttributeModifiers(
                    ItemAttributeModifiers.EMPTY,
                    definition.components()
            ));
        }

        return AddonItemComponents.apply(properties, definition.components().get());
    }

    public static Item.Properties createFood(AdditionsItemDefinition definition, ResourceKey<Item> itemKey) {
        Item.Properties properties = new Item.Properties()
                
                .stacksTo(definition.stackSize())
                .food(definition.food().toFoodProperties());

        if (definition.maxDurability() != null) {
            properties.durability(definition.maxDurability());
        }

        return properties;
    }

    public static Item.Properties createArmor(AdditionsItemDefinition definition, ResourceKey<Item> itemKey) {
        ArmorDefinition armor = definition.armor();
        Type armorType = Type.valueOf(armor.armorType().name());
        int durability = definition.maxDurability() != null
                ? definition.maxDurability()
                : armorType.getDurability(DEFAULT_ARMOR_DURABILITY_MULTIPLIER);

        return new Item.Properties()
                
                .stacksTo(1)
                .durability(durability)
                .attributes(AddonItemComponents.mergeAttributeModifiers(
                        createArmorAttributes(armor, armorType),
                        definition.components()
                ));
    }

    private static ItemAttributeModifiers createArmorAttributes(ArmorDefinition armor, Type armorType) {
        EquipmentSlotGroup slotGroup = EquipmentSlotGroup.bySlot(armorType.getSlot());
        ResourceLocation modifierId = ResourceLocation.withDefaultNamespace("armor." + armorType.getName());
        ItemAttributeModifiers.Builder modifiers = ItemAttributeModifiers.builder()
                .add(
                        Attributes.ARMOR,
                        new AttributeModifier(modifierId, armor.armor(), Operation.ADD_VALUE),
                        slotGroup
                )
                .add(
                        Attributes.ARMOR_TOUGHNESS,
                        new AttributeModifier(modifierId, armor.toughness(), Operation.ADD_VALUE),
                        slotGroup
                );

        if (armor.knockbackResistance() > 0.0F) {
            modifiers.add(
                    Attributes.KNOCKBACK_RESISTANCE,
                    new AttributeModifier(modifierId, armor.knockbackResistance(), Operation.ADD_VALUE),
                    slotGroup
            );
        }

        return modifiers.build();
    }

    public static Item.Properties createTool(AdditionsItemDefinition definition, ResourceKey<Item> itemKey) {
        if (definition.type() == ItemType.SPEAR) {
            return createSpear(definition, itemKey);
        }

        LegacyToolMaterial tier = definition.tier();
        Item.Properties properties = new Item.Properties();

        applyTierCommon(properties, tier, definition.maxDurability());
        applyToolComponent(properties, definition);
        applyExactCombatAttributes(properties, definition, definition.attackDamage(), definition.attackSpeed());

        return properties;
    }

    public static Item.Properties createSpear(AdditionsItemDefinition definition, ResourceKey<Item> itemKey) {
        Item.Properties properties = new Item.Properties();
        applyTierCommon(properties, definition.tier(), definition.maxDurability());
        applyExactCombatAttributes(properties, definition, definition.attackDamage(), definition.attackSpeed());
        return properties;
    }

    private static void applyTierCommon(Item.Properties properties, LegacyToolMaterial tier, Integer maxDurability) {
        int durability = maxDurability != null ? maxDurability : tier.getUses();
        properties.durability(durability);
    }

    private static void applyToolComponent(Item.Properties properties, AdditionsItemDefinition definition) {
        LegacyToolMaterial tier = definition.tier();
        ItemType type = definition.type();
        float miningEfficiency = definition.miningEfficiency() != null ? definition.miningEfficiency() : tier.getSpeed();
        HolderGetter<Block> blocks = BuiltInRegistries.BLOCK.asLookup();

        Tool tool = switch (type) {
            case SWORD -> new Tool(
                    List.of(
                            Rule.minesAndDrops(List.of(Blocks.COBWEB), 15.0F),
                            Rule.overrideSpeed(BlockTags.SWORD_EFFICIENT, 1.5F)
                    ),
                    1.0F,
                    2
            );
            case MULTITOOL -> createMultitool(blocks, tier, miningEfficiency);
            case PICKAXE -> createMiningTool(blocks, tier, BlockTags.MINEABLE_WITH_PICKAXE, miningEfficiency);
            case AXE -> createMiningTool(blocks, tier, BlockTags.MINEABLE_WITH_AXE, miningEfficiency);
            case SHOVEL -> createMiningTool(blocks, tier, BlockTags.MINEABLE_WITH_SHOVEL, miningEfficiency);
            case HOE -> createMiningTool(blocks, tier, BlockTags.MINEABLE_WITH_HOE, miningEfficiency);
            case SPEAR -> throw new IllegalArgumentException("Spear items do not use tool properties");
            case GENERIC, PROJECTILE, FOOD, LAUNCHER -> throw new IllegalArgumentException("Item type does not use tool properties");
            case ARMOR -> throw new IllegalArgumentException("Armor items do not use tool properties");
        };

        properties.component(DataComponents.TOOL, tool);
    }

    private static Tool createMiningTool(
            HolderGetter<Block> blocks,
            LegacyToolMaterial tier,
            net.minecraft.tags.TagKey<Block> mineableTag,
            float miningEfficiency
    ) {
        return new Tool(
                List.of(
                        Rule.deniesDrops(tier.getIncorrectBlocksForDrops()),
                        Rule.minesAndDrops(mineableTag, miningEfficiency)
                ),
                1.0F,
                1
        );
    }

    private static Tool createMultitool(HolderGetter<Block> blocks, LegacyToolMaterial tier, float miningEfficiency) {
        return new Tool(
                List.of(
                        Rule.deniesDrops(tier.getIncorrectBlocksForDrops()),
                        Rule.minesAndDrops(BlockTags.MINEABLE_WITH_PICKAXE, miningEfficiency),
                        Rule.minesAndDrops(BlockTags.MINEABLE_WITH_AXE, miningEfficiency),
                        Rule.minesAndDrops(BlockTags.MINEABLE_WITH_SHOVEL, miningEfficiency),
                        Rule.minesAndDrops(BlockTags.MINEABLE_WITH_HOE, miningEfficiency)
                ),
                1.0F,
                1
        );
    }

    private static void applyExactCombatAttributes(
            Item.Properties properties,
            AdditionsItemDefinition definition,
            float attackDamage,
            float attackSpeed
    ) {
        ItemAttributeModifiers base = ItemAttributeModifiers.builder()
                .add(
                        Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(
                                Item.BASE_ATTACK_DAMAGE_ID,
                                attackDamage - PLAYER_BASE_ATTACK_DAMAGE,
                                Operation.ADD_VALUE
                        ),
                        EquipmentSlotGroup.MAINHAND
                )
                .add(
                        Attributes.ATTACK_SPEED,
                        new AttributeModifier(
                                Item.BASE_ATTACK_SPEED_ID,
                                attackSpeed - PLAYER_BASE_ATTACK_SPEED,
                                Operation.ADD_VALUE
                        ),
                        EquipmentSlotGroup.MAINHAND
                )
                .build();
        if (definition.type() == ItemType.SPEAR) {
            base = base.withModifierAdded(
                    Attributes.ENTITY_INTERACTION_RANGE,
                    new AttributeModifier(Additions.id("spear_reach"), 1.5, Operation.ADD_VALUE),
                    EquipmentSlotGroup.MAINHAND
            );
        }
        properties.attributes(AddonItemComponents.mergeAttributeModifiers(base, definition.components()));
    }

}
