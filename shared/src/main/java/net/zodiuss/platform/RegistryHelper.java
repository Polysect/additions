package net.zodiuss.platform;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.ArrayList;
import java.util.List;

public final class RegistryHelper {
    private static final boolean IS_NEOFORGE = PlatformHelper.isNeoForge();

    // Queues for NeoForge deferred registration
    public static final List<PendingBlock> PENDING_BLOCKS = new ArrayList<>();
    public static final List<PendingItem> PENDING_ITEMS = new ArrayList<>();
    public static final List<PendingItemFactory> PENDING_ITEM_FACTORIES = new ArrayList<>();
    public static final List<PendingBlockEntity> PENDING_BLOCK_ENTITIES = new ArrayList<>();
    public static final List<PendingBlockEntityFactory> PENDING_BLOCK_ENTITY_FACTORIES = new ArrayList<>();
    public static final List<PendingEntityType> PENDING_ENTITY_TYPES = new ArrayList<>();
    public static final List<PendingEntityTypeFactory> PENDING_ENTITY_TYPE_FACTORIES = new ArrayList<>();
    public static final List<PendingTab> PENDING_TABS = new ArrayList<>();

    public record PendingBlock(Identifier id, Block block) {}
    public record PendingItem(Identifier id, Item item) {}
    public record PendingItemFactory(Identifier id, java.util.function.Supplier<Item> factory) {}
    public record PendingBlockEntity(Identifier id, BlockEntityType<?> type) {}
    public record PendingBlockEntityFactory(Identifier id, java.util.function.Supplier<BlockEntityType<?>> factory) {}
    public record PendingEntityType(Identifier id, EntityType<?> type) {}
    public record PendingEntityTypeFactory(Identifier id, java.util.function.Supplier<EntityType<?>> factory) {}
    public record PendingTab(Identifier id, CreativeModeTab tab) {}

    private RegistryHelper() {}

    public static Block registerBlock(Identifier id, Block block) {
        if (IS_NEOFORGE) {
            PENDING_BLOCKS.add(new PendingBlock(id, block));
            return block;
        } else {
            return Registry.register(BuiltInRegistries.BLOCK, id, block);
        }
    }

    public static Item registerItem(Identifier id, Item item) {
        if (IS_NEOFORGE) {
            PENDING_ITEMS.add(new PendingItem(id, item));
            return item;
        } else {
            return Registry.register(BuiltInRegistries.ITEM, id, item);
        }
    }

    public static void registerItemFactory(Identifier id, java.util.function.Supplier<Item> factory) {
        if (IS_NEOFORGE) {
            PENDING_ITEM_FACTORIES.add(new PendingItemFactory(id, factory));
        } else {
            Registry.register(BuiltInRegistries.ITEM, id, factory.get());
        }
    }

    public static BlockEntityType<?> registerBlockEntity(Identifier id, BlockEntityType<?> type) {
        if (IS_NEOFORGE) {
            PENDING_BLOCK_ENTITIES.add(new PendingBlockEntity(id, type));
            return type;
        } else {
            return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id, type);
        }
    }

    public static void queueBlockEntityFactory(Identifier id, java.util.function.Supplier<BlockEntityType<?>> factory) {
        PENDING_BLOCK_ENTITY_FACTORIES.add(new PendingBlockEntityFactory(id, factory));
    }

    public static EntityType<?> registerEntityType(Identifier id, EntityType<?> type) {
        if (IS_NEOFORGE) {
            PENDING_ENTITY_TYPES.add(new PendingEntityType(id, type));
            return type;
        } else {
            return Registry.register(BuiltInRegistries.ENTITY_TYPE, id, type);
        }
    }

    public static void queueEntityTypeFactory(Identifier id, java.util.function.Supplier<EntityType<?>> factory) {
        PENDING_ENTITY_TYPE_FACTORIES.add(new PendingEntityTypeFactory(id, factory));
    }

    public static CreativeModeTab registerTab(Identifier id, CreativeModeTab tab) {
        if (IS_NEOFORGE) {
            PENDING_TABS.add(new PendingTab(id, tab));
            return tab;
        } else {
            return Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id, tab);
        }
    }

    public static boolean isNeoForge() {
        return IS_NEOFORGE;
    }

    public static void clearPending() {
        PENDING_BLOCKS.clear();
        PENDING_ITEMS.clear();
        PENDING_ITEM_FACTORIES.clear();
        PENDING_BLOCK_ENTITIES.clear();
        PENDING_BLOCK_ENTITY_FACTORIES.clear();
        PENDING_ENTITY_TYPES.clear();
        PENDING_ENTITY_TYPE_FACTORIES.clear();
        PENDING_TABS.clear();
    }
}
