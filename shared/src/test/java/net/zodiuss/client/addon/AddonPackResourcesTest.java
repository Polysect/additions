package net.zodiuss.client.addon;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.PackSource;
import net.zodiuss.addon.AdditionsAddon;
import net.zodiuss.addon.AdditionsAddonConfig;
import net.zodiuss.addon.block.AdditionsBlockDefinitions;
import net.zodiuss.addon.item.AdditionsItemDefinitions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AddonPackResourcesTest {
    @TempDir
    Path directory;

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void customModelsKeepGeometryAliasesAndExactTextureBytes() throws IOException {
        write("additions/items/wand.json", """
                {"name":"Wand","identifier":"wand"}
                """);
        write("assets/additions/models/item/wand.json", """
                {"textures":{"0":"additions:item/wand","particle":"#0"},
                 "elements":[{"from":[2,0,2],"to":[14,15,14],
                 "faces":{"north":{"uv":[1,2,13,14],"texture":"#0","rotation":90}}}]}
                """);
        byte[] png = Base64.getDecoder().decode(
                "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+a3ioAAAAASUVORK5CYII=");
        Path texture = directory.resolve("assets/additions/textures/item/wand.png");
        Files.createDirectories(texture.getParent());
        Files.write(texture, png);
        try (AddonPackResources pack = pack()) {
            JsonObject model = json(pack, "models/item/wand.json");
            assertEquals("#0", model.getAsJsonObject("textures").get("particle").getAsString());
            var element = model.getAsJsonArray("elements").get(0).getAsJsonObject();
            assertEquals(15, element.getAsJsonArray("to").get(1).getAsInt());
            assertEquals(90, element.getAsJsonObject("faces").getAsJsonObject("north").get("rotation").getAsInt());
            assertArrayEquals(png, resource(pack, "textures/item/wand.png"));
        }
    }

    @Test
    void blockGeometryAndArmorAssetsAreExposedWithoutRewriting() throws IOException {
        write("additions/blocks/sculpture.json", """
                {"name":"Sculpture","identifier":"sculpture","directional":true,
                 "hitbox":{"offset":[2,0,2],"size":[12,12,12]}}
                """);
        String model = """
                {"textures":{"0":"additions:block/sculpture","particle":"#0"},
                 "elements":[{"from":[2,0,2],"to":[14,12,14],
                 "faces":{"up":{"uv":[0,0,16,16],"texture":"#0"}}}]}
                """;
        write("assets/additions/models/block/sculpture.json", model);
        String equipment = """
                {"layers":{"humanoid":[{"texture":"additions:custom_armor"}]}}
                """;
        write("assets/additions/equipment/custom_armor.json", equipment);
        String armor = """
                {"texture_size":[64,32],"head":{"cubes":[{"origin":[-4,-8,-4],"size":[8,8,8]}]}}
                """;
        write("assets/additions/models/armor/helmet.json", armor);
        try (AddonPackResources pack = pack()) {
            assertEquals(model, new String(resource(pack, "models/block/sculpture.json"), StandardCharsets.UTF_8));
            assertEquals(equipment, new String(resource(pack, "equipment/custom_armor.json"), StandardCharsets.UTF_8));
            assertEquals(armor, new String(resource(pack, "models/armor/helmet.json"), StandardCharsets.UTF_8));
            assertFalse(json(pack, "blockstates/sculpture.json").getAsJsonObject("variants").isEmpty());
        }
    }

    @Test
    void customLauncherStagesKeepTheirTexturesAndAvoidLegacyParentCycles() throws IOException {
        write("additions/items/launcher.json", """
                {"name":"Launcher","identifier":"launcher","type":"launcher","grip":"bow",
                 "projectile":{"texture":"item/launcher.png","draw_time":32}}
                """);
        write("assets/additions/models/item/launcher.json", """
                {"textures":{"0":"additions:item/launcher"},"elements":[{"from":[0,0,0],"to":[1,16,1]}]}
                """);
        for (int stage = 0; stage < 3; stage++) {
            write("assets/additions/models/item/launcher_pulling_" + stage + ".json", """
                    {"parent":"additions:item/launcher","textures":{"0":"additions:item/stage_%d"}}
                    """.formatted(stage));
        }
        try (AddonPackResources pack = pack()) {
            JsonObject base = json(pack, "models/item/launcher.json");
            assertTrue(base.has("elements"));
            for (int stage = 0; stage < 3; stage++) {
                JsonObject pulling = json(pack, "models/item/launcher_pulling_" + stage + ".json");
                assertEquals("additions:item/stage_" + stage,
                        pulling.getAsJsonObject("textures").get("0").getAsString());
                if (base.has("overrides")) {
                    assertEquals("additions:item/launcher_base", pulling.get("parent").getAsString());
                    assertFalse(json(pack, "models/item/launcher_base.json").has("overrides"));
                } else {
                    assertEquals("additions:item/launcher", pulling.get("parent").getAsString());
                    assertTrue(json(pack, "items/launcher.json").getAsJsonObject("model").has("on_true"));
                }
            }
        }
    }

    private AddonPackResources pack() throws IOException {
        var addon = new AdditionsAddon("resources_test", directory, null,
                new AdditionsAddonConfig("Resource Test", "resources_test"),
                AdditionsBlockDefinitions.load(directory), List.of(),
                AdditionsItemDefinitions.load(directory, Set.of()), List.of(), List.of());
        return new AddonPackResources(new PackLocationInfo(addon.packId(), Component.literal("Resource Test"),
                PackSource.BUILT_IN, Optional.empty()), addon);
    }

    private byte[] resource(AddonPackResources pack, String path) throws IOException {
        var supplier = pack.getResource(PackType.CLIENT_RESOURCES, Identifier.fromNamespaceAndPath("additions", path));
        assertNotNull(supplier, path);
        try (var input = supplier.get()) {
            return input.readAllBytes();
        }
    }

    private JsonObject json(AddonPackResources pack, String path) throws IOException {
        return JsonParser.parseString(new String(resource(pack, path), StandardCharsets.UTF_8)).getAsJsonObject();
    }

    private void write(String path, String content) throws IOException {
        Path destination = directory.resolve(path);
        Files.createDirectories(destination.getParent());
        Files.writeString(destination, content);
    }
}
