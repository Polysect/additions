package net.zodiuss.client.render.armor;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.zodiuss.Additions;

import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class AddonArmorEquipmentLayers {
    private static final Map<Identifier, Map<String, List<Layer>>> EQUIPMENT = new HashMap<>();

    private AddonArmorEquipmentLayers() {
    }

    public static void reload(ResourceManager resources) {
        EQUIPMENT.clear();
        resources.listResources("equipment", location -> location.getPath().endsWith(".json")).forEach((location, resource) -> {
            try (Reader reader = resource.openAsReader()) {
                String path = location.getPath();
                var equipmentId = location.withPath(path.substring("equipment/".length(), path.length() - ".json".length()));
                EQUIPMENT.put(equipmentId, parse(reader));
            } catch (IOException | RuntimeException exception) {
                Additions.LOGGER.warn("Failed to load equipment layers '{}'", location, exception);
            }
        });
    }

    public static List<Layer> get(Identifier equipment, String layerType) {
        return EQUIPMENT.getOrDefault(equipment, Map.of()).getOrDefault(layerType, List.of());
    }

    static Map<String, List<Layer>> parse(Reader reader) {
        JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
        Map<String, List<Layer>> layers = new HashMap<>();
        for (var entry : json.getAsJsonObject("layers").entrySet()) {
            List<Layer> parsed = new ArrayList<>();
            for (JsonElement element : entry.getValue().getAsJsonArray()) {
                JsonObject layer = element.getAsJsonObject();
                Identifier texture = Identifier.parse(layer.get("texture").getAsString());
                boolean dyeable = layer.has("dyeable");
                JsonObject dye = dyeable ? layer.getAsJsonObject("dyeable") : new JsonObject();
                int undyed = dye.has("color_when_undyed") ? 0xFF000000 | dye.get("color_when_undyed").getAsInt() : 0;
                parsed.add(new Layer(texture, dyeable, undyed));
            }
            layers.put(entry.getKey(), List.copyOf(parsed));
        }
        return Map.copyOf(layers);
    }

    public record Layer(Identifier texture, boolean dyeable, int colorWhenUndyed) {
        public Identifier textureLocation(String layerType) {
            return texture.withPath(path -> {
                String resolved = path.startsWith("textures/") ? path
                        : path.startsWith("entity/") ? "textures/" + path
                        : "textures/entity/equipment/" + layerType + "/" + path;
                return resolved.endsWith(".png") ? resolved : resolved + ".png";
            });
        }

        public int color(int dyedColor) {
            return dyeable ? (dyedColor == 0 ? colorWhenUndyed : dyedColor | 0xFF000000) : -1;
        }
    }
}
