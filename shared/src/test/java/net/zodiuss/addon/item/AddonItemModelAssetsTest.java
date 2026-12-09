package net.zodiuss.addon.item;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class AddonItemModelAssetsTest {
    @Test
    void normalizationNeverTurnsAliasesIntoResourcePaths() {
        assertEquals("#0", AddonItemModelAssets.normalizeTextureReference(" #0 "));
        assertEquals("#particle", AddonItemModelAssets.normalizeTextureReference("./#particle"));
        assertEquals("additions:item/wand", AddonItemModelAssets.normalizeTextureReference("./textures/item/wand.PNG"));
    }

    @Test
    void preservesTextureAliasesGeometryAndDisplayWhileNormalizingExport() {
        String custom = """
                {"credit":"Blockbench", "textures":{"0":"textures/item/wand.png","particle":"#0"},
                 "elements":[{"from":[1,2,3],"to":[4,5,6],"rotation":{"angle":22.5,"axis":"y","origin":[8,8,8]},
                   "faces":{"north":{"texture":"#0","uv":[2,3,10,15],"rotation":90}}}],
                 "display":{"gui":{"rotation":[10,20,30]}}}
                """;
        JsonObject original = JsonParser.parseString(custom).getAsJsonObject();
        JsonObject normalized = JsonParser.parseString(new String(AddonItemModelAssets.normalizeIfNeeded(
                "assets/additions/models/item/wand.json", custom.getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8)).getAsJsonObject();
        assertEquals("#0", normalized.getAsJsonObject("textures").get("particle").getAsString());
        assertEquals("additions:item/wand", normalized.getAsJsonObject("textures").get("0").getAsString());
        assertEquals(original.get("elements"), normalized.get("elements"));
        assertEquals(original.get("display"), normalized.get("display"));
        assertFalse(normalized.has("credit"));
    }
}
