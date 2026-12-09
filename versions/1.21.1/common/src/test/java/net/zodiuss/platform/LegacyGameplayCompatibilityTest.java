package net.zodiuss.platform;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.SharedConstants;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.zodiuss.addon.block.BlockHitboxDefinition;
import net.zodiuss.addon.item.AddonItemComponents;
import net.zodiuss.addon.recipe.AdditionsRecipeDefinition;
import net.zodiuss.addon.recipe.AddonRecipes;
import net.zodiuss.block.LegacyBlockCodecs;
import net.zodiuss.item.LegacySpearProfile;
import net.zodiuss.additions.internal.dropengine.ItemDataFormat;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyGameplayCompatibilityTest {
    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void generatedRecipesDecodeThroughTheRealLegacySerializer() {
        var registries = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        for (int count : List.of(1, 4)) {
            var definition = new AdditionsRecipeDefinition("legacy", Map.of('S', "minecraft:stone", 'U', "minecraft:dirt"),
                    List.of("SS"), "minecraft:cobblestone", count, "misc");
            var json = JsonParser.parseString(AddonRecipes.toVanillaJson(definition));
            var recipe = ShapedRecipe.Serializer.CODEC.codec().parse(RegistryOps.create(JsonOps.INSTANCE, registries), json).getOrThrow();
            assertEquals(count, recipe.getResultItem(registries).getCount());
            assertEquals(Items.COBBLESTONE, recipe.getResultItem(registries).getItem());
            assertEquals(2, recipe.getIngredients().size());
            assertFalse(json.getAsJsonObject().getAsJsonObject("key").has("U"));
        }
    }

    @Test
    void actionItemsAcceptStructuredAndLegacyJsonTextWithoutDroppingFormatting() throws Exception {
        var registries = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        ItemStack structured = ItemDataFormat.parseItem(registries,
                "minecraft:stone[minecraft:custom_name={text:'Legacy Wand',color:'red',bold:true}]");
        assertEquals("Legacy Wand", structured.getHoverName().getString());
        assertTrue(structured.getHoverName().getStyle().isBold());
        ItemStack legacy = ItemDataFormat.parseItem(registries,
                "minecraft:stone[minecraft:custom_name='{" + "\"text\":\"Old Name\",\"italic\":true}']");
        assertEquals("Old Name", legacy.getHoverName().getString());
        assertTrue(legacy.getHoverName().getStyle().isItalic());
        assertThrows(Exception.class, () -> ItemDataFormat.parseItem(registries, "minecraft:stone trailing"));
    }

    @Test
    void itemDefinitionAndActionNbtTextUseTheLegacyFlatComponentCodec() throws Exception {
        var components = JsonParser.parseString("""
                {"minecraft:custom_name":{"text":"Definition Name","bold":true},
                 "minecraft:lore":[{"text":"Lore","italic":true}]}
                """).getAsJsonObject();
        var patch = AddonItemComponents.parseOptional(components).orElseThrow();
        assertEquals("Definition Name", patch.split().added().get(DataComponents.CUSTOM_NAME).getString());
        assertTrue(patch.split().added().get(DataComponents.CUSTOM_NAME).getStyle().isBold());
        ItemStack stack = new ItemStack(Items.STONE);
        ItemDataFormat.applyItemData(stack,
                "{components:{'minecraft:custom_name':{text:'NBT Name',italic:true}}}", RegistryAccess.EMPTY);
        assertEquals("NBT Name", stack.getHoverName().getString());
        assertTrue(stack.getHoverName().getStyle().isItalic());
    }

    @Test
    void hitboxCodecRoundTripsAndRejectsInvalidBounds() {
        var hitbox = new BlockHitboxDefinition(1, 2, 3, 8, 7, 6);
        var json = LegacyBlockCodecs.HITBOX.encodeStart(JsonOps.INSTANCE, hitbox).getOrThrow();
        assertEquals(hitbox, LegacyBlockCodecs.HITBOX.parse(JsonOps.INSTANCE, json).getOrThrow());
        assertTrue(LegacyBlockCodecs.HITBOX.encodeStart(JsonOps.INSTANCE,
                new BlockHitboxDefinition(12, 0, 0, 8, 16, 16)).error().isPresent());
        assertTrue(LegacyBlockCodecs.HITBOX.encodeStart(JsonOps.INSTANCE,
                new BlockHitboxDefinition(0, 0, 0, 0, 16, 16)).error().isPresent());
    }

    @Test
    void spearProfilesRetainTierSpecificChargeWindowsAndMovementThresholds() {
        var iron = LegacySpearProfile.forTier(LegacyToolMaterial.IRON);
        assertEquals(12, iron.delayTicks());
        assertFalse(iron.canDamage(-1, 20));
        assertFalse(iron.canDamage(0, 4.5));
        assertTrue(iron.canDamage(0, 5));
        assertTrue(iron.canDamage(225, 5));
        assertFalse(iron.canDamage(226, 5));
        assertTrue(iron.canDismount(50, 11));
        assertFalse(iron.canDismount(51, 11));
        assertFalse(iron.canKnockback(0, 5));
        assertTrue(iron.canKnockback(0, 5.2));
        assertEquals(8, LegacySpearProfile.forTier(LegacyToolMaterial.NETHERITE).delayTicks());
        assertEquals(15, LegacySpearProfile.forTier(LegacyToolMaterial.WOOD).delayTicks());
    }
}
