package net.zodiuss.platform;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.zodiuss.additions.internal.dropengine.ItemDataFormat;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ActionDataFormatTest {
    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private ItemStack stoneStack() {
        return new ItemStack(Holder.direct(Items.STONE, DataComponents.COMMON_ITEM_COMPONENTS));
    }

    @Test
    void componentOverridesDetermineActualStackLimit() throws Exception {
        ItemStack stack = stoneStack();
        ItemDataFormat.applyItemData(stack, "{components:{\"minecraft:max_stack_size\":16}}", RegistryAccess.EMPTY);
        assertEquals(16, stack.getMaxStackSize());
    }

    @Test
    void arbitraryNbtMergesWithoutDiscardingExistingCustomData() throws Exception {
        ItemStack stack = stoneStack();
        ItemDataFormat.applyItemData(stack, "{existing:1}", RegistryAccess.EMPTY);
        ItemDataFormat.applyItemData(stack, "{added:2}", RegistryAccess.EMPTY);
        var data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        assertTrue(data.contains("existing"));
        assertTrue(data.contains("added"));
    }

    @Test
    void malformedNbtAndComponentsAreNotSilentlyDropped() {
        ItemStack stack = stoneStack();
        assertThrows(CommandSyntaxException.class, () -> ItemDataFormat.applyItemData(stack, "{broken", RegistryAccess.EMPTY));
        assertThrows(IllegalArgumentException.class, () -> ItemDataFormat.applyItemData(
                stack, "{components:{\"minecraft:max_stack_size\":0}}", RegistryAccess.EMPTY));
    }

    @Test
    void incompatibleComponentsAreRejectedRatherThanSilentlyRestored() {
        ItemStack stack = stoneStack();
        assertThrows(IllegalArgumentException.class, () -> ItemDataFormat.applyItemData(
                stack, "{components:{\"minecraft:max_damage\":100}}", RegistryAccess.EMPTY));
    }

    @Test
    void componentCustomDataAndArbitraryNbtAreBothPreserved() throws Exception {
        ItemStack stack = stoneStack();
        ItemDataFormat.applyItemData(stack,
                "{components:{\"minecraft:custom_data\":{component_value:1}},raw_value:2}", RegistryAccess.EMPTY);
        var data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        assertTrue(data.contains("component_value"));
        assertTrue(data.contains("raw_value"));
    }
}
