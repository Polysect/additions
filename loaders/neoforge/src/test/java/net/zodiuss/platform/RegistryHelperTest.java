package net.zodiuss.platform;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegistryHelperTest {
    @Test
    void defersBlockItemConstructionUntilTheItemRegistryEvent() {
        assertTrue(RegistryHelper.isNeoForge());
        AtomicBoolean created = new AtomicBoolean();
        int previous = RegistryHelper.PENDING_ITEM_FACTORIES.size();
        RegistryHelper.registerItemFactory(Identifier.fromNamespaceAndPath("additions", "test_deferred_block_item"), () -> {
            created.set(true);
            return Items.STONE;
        });
        try {
            assertFalse(created.get());
            assertEquals(previous + 1, RegistryHelper.PENDING_ITEM_FACTORIES.size());
            assertEquals(Items.STONE, RegistryHelper.PENDING_ITEM_FACTORIES.get(previous).factory().get());
            assertTrue(created.get());
        } finally {
            RegistryHelper.PENDING_ITEM_FACTORIES.remove(previous);
        }
    }
}
