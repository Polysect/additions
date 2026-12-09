package net.zodiuss.addon;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.zodiuss.addon.action.AdditionsActionDefinitions;
import net.zodiuss.addon.block.AdditionsBlockDefinition;
import net.zodiuss.addon.block.AdditionsBlockDefinitions;
import net.zodiuss.addon.block.BlockType;
import net.zodiuss.addon.item.AdditionsItemDefinitions;
import net.zodiuss.addon.item.ItemType;
import net.zodiuss.addon.recipe.AdditionsRecipeDefinition;
import net.zodiuss.addon.tab.AdditionsTabDefinitions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AddonDefinitionsTest {
    @TempDir
    Path directory;

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void loadsEveryBlockType() throws IOException {
        for (BlockType type : BlockType.values()) {
            write("additions/blocks/" + type.id() + ".json", """
                    {"name":"Smoke Block","identifier":"smoke_%s","type":"%s"}
                    """.formatted(type.id(), type.id()));
        }
        var blocks = AdditionsBlockDefinitions.load(directory);
        assertEquals(BlockType.values().length, blocks.size());
        assertEquals(Set.of(BlockType.values()), blocks.stream().map(AdditionsBlockDefinition::type).collect(Collectors.toSet()));
    }

    @Test
    void loadsToolsAndActionBindings() throws IOException {
        write("additions/actions/smoke.json", """
                [{"effect":{"id":"minecraft:speed","duration":20,"particles":false}},
                 {"item":{"id":"minecraft:stone","amount":2}}]
                """);
        var actions = AdditionsActionDefinitions.load(directory);
        assertEquals(1, actions.size());
        assertFalse(actions.getFirst().root().getAsJsonArray().get(0).getAsJsonObject()
                .getAsJsonObject("effect").get("particles").getAsBoolean());
        write("additions/items/generic.json", """
                {"name":"Smoke Wand","identifier":"smoke_wand","actions":{"right_click":"smoke"}}
                """);
        for (String type : Arrays.asList("pickaxe", "axe", "shovel", "hoe", "sword", "spear", "multitool")) {
            write("additions/items/" + type + ".json", """
                    {"name":"Smoke Tool","identifier":"smoke_%s","type":"%s","tier":"iron"}
                    """.formatted(type, type));
        }
        var items = AdditionsItemDefinitions.load(directory, Set.of("smoke"));
        assertEquals(8, items.size());
        assertEquals(7, items.stream().filter(item -> item.type().isTool()).count());
        assertTrue(items.stream().anyMatch(item -> item.type() == ItemType.GENERIC));
    }

    @Test
    void validatesHitboxesAndPreservesToolRequirements() throws IOException {
        Path valid = write("block.json", """
                {"name":"Partial Block","identifier":"partial","directional":true,
                 "hitbox":{"offset":[1,0,1],"size":[14,12,14]},
                 "tags":["minecraft:mineable/pickaxe","minecraft:needs_iron_tool"]}
                """);
        var block = AdditionsBlockDefinition.parse(valid);
        assertTrue(block.directional());
        assertTrue(block.requiresCorrectToolForDrops());
        Path invalid = write("invalid.json", """
                {"name":"Invalid","identifier":"invalid","hitbox":{"offset":[15,0,0],"size":[2,16,16]}}
                """);
        assertThrows(IOException.class, () -> AdditionsBlockDefinition.parse(invalid));
    }

    @Test
    void loadsRecipesAndCreativeTabs() throws IOException {
        Path recipe = write("smoke_recipe.json", """
                {"palette":{"S":"minecraft:stone"},"recipe":["S","","","","","","","",""],
                 "result":{"id":"minecraft:stone","count":2}}
                """);
        var parsed = AdditionsRecipeDefinition.parse(recipe);
        assertEquals("smoke_recipe", parsed.identifier());
        assertEquals(2, parsed.resultCount());
        assertEquals(1, parsed.pattern().size());
        write("additions/tabs/smoke.json", """
                {"name":"Smoke","identifier":"smoke","icon":"minecraft:stone","items":["minecraft:stone"]}
                """);
        assertEquals(1, AdditionsTabDefinitions.load(directory).size());
    }

    @Test
    void rejectsUnknownActionReferences() throws IOException {
        write("additions/items/bad.json", """
                {"name":"Bad Wand","identifier":"bad_wand","actions":{"right_click":"missing"}}
                """);
        assertTrue(AdditionsItemDefinitions.load(directory, Set.of()).isEmpty());
    }

    private Path write(String relative, String content) throws IOException {
        Path destination = directory.resolve(relative);
        Files.createDirectories(destination.getParent());
        return Files.writeString(destination, content);
    }
}
