package net.zodiuss.client.render.armor;

import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;

import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.*;

class AddonArmorEquipmentLayersTest {
    @Test
    void readsOrderedEquipmentLayersWithSeparateLeggingsAndDyeDefaults() {
        var layers = AddonArmorEquipmentLayers.parse(new StringReader("""
                {"layers":{"humanoid":[{"texture":"additions:suit","dyeable":{"color_when_undyed":1122867}},
                 {"texture":"other:overlay"},{"texture":"additions:tint_only","dyeable":{}}],
                 "humanoid_leggings":[{"texture":"additions:leggings"}]}}
                """));
        var outer = layers.get("humanoid");
        assertEquals(3, outer.size());
        assertEquals("additions:textures/entity/equipment/humanoid/suit.png", outer.getFirst().textureLocation("humanoid").toString());
        assertEquals(0xFF112233, outer.getFirst().color(0));
        assertEquals(0xFFABCDEF, outer.getFirst().color(0xABCDEF));
        assertEquals(-1, outer.get(1).color(0xABCDEF));
        assertEquals(0, outer.get(2).color(0));
        assertEquals("additions:textures/entity/equipment/humanoid_leggings/leggings.png",
                layers.get("humanoid_leggings").getFirst().textureLocation("humanoid_leggings").toString());
    }

    @Test
    void explicitModelTexturePathsAreNotPrefixedOrSuffixedTwice() {
        for (String path : new String[] {"entity/equipment/humanoid/smoke", "textures/entity/equipment/humanoid/smoke.png"}) {
            var layer = new AddonArmorEquipmentLayers.Layer(Identifier.fromNamespaceAndPath("additions", path), false, 0);
            assertEquals("additions:textures/entity/equipment/humanoid/smoke.png", layer.textureLocation("humanoid").toString());
        }
    }
}
