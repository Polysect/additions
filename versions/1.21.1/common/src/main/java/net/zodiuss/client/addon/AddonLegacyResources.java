package net.zodiuss.client.addon;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.zodiuss.addon.AdditionsAddon;
import net.zodiuss.addon.item.ItemGrip;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;

import java.nio.charset.StandardCharsets;
import java.util.Map;

public final class AddonLegacyResources {
    private static final String PREFIX = "assets/additions/";

    private AddonLegacyResources() {
    }

    public static PackResources.ResourceOutput filterModelScan(PackType type, String path, PackResources.ResourceOutput output) {
        if (type != PackType.CLIENT_RESOURCES || !(path.equals("models") || path.equals("models/"))) {
            return output;
        }
        return (location, supplier) -> {
            if (!location.getNamespace().equals("additions") || !location.getPath().startsWith("models/armor/")) {
                output.accept(location, supplier);
            }
        };
    }

    public static void finish(Map<String, byte[]> resources, AdditionsAddon addon) {
        for (var block : addon.blocks()) {
            String modelPath = PREFIX + "models/item/" + block.identifier() + ".json";
            if (!resources.containsKey(modelPath)) {
                JsonObject definition = read(resources.get(PREFIX + "items/" + block.identifier() + ".json"));
                JsonObject model = new JsonObject();
                model.addProperty("parent", definition.getAsJsonObject("model").get("model").getAsString());
                put(resources, modelPath, model);
            }
        }
        for (var item : addon.items()) {
            if (item.grip() == ItemGrip.BOW) {
                addBowOverrides(resources, item.identifier());
            }
        }
    }

    public static void addBowOverrides(Map<String, byte[]> resources, String identifier) {
        String modelPath = PREFIX + "models/item/" + identifier + ".json";
        JsonObject model = read(resources.get(modelPath));
        String baseReference = "additions:item/" + identifier;
        put(resources, PREFIX + "models/item/" + identifier + "_base.json", model.deepCopy());
        for (int stage = 0; stage < 3; stage++) {
            String pullingPath = PREFIX + "models/item/" + identifier + "_pulling_" + stage + ".json";
            JsonObject pulling = read(resources.get(pullingPath));
            if (pulling.has("parent") && pulling.get("parent").getAsString().equals(baseReference)) {
                pulling.addProperty("parent", baseReference + "_base");
                put(resources, pullingPath, pulling);
            }
        }
        JsonArray overrides = model.has("overrides") ? model.getAsJsonArray("overrides") : new JsonArray();
        float[] thresholds = {0.0F, 0.65F, 0.9F};
        for (int stage = 0; stage < thresholds.length; stage++) {
            JsonObject predicate = new JsonObject();
            predicate.addProperty("pulling", 1);
            predicate.addProperty("pull", thresholds[stage]);
            JsonObject override = new JsonObject();
            override.add("predicate", predicate);
            override.addProperty("model", baseReference + "_pulling_" + stage);
            overrides.add(override);
        }
        model.add("overrides", overrides);
        put(resources, modelPath, model);
    }

    private static JsonObject read(byte[] bytes) {
        return JsonParser.parseString(new String(bytes, StandardCharsets.UTF_8)).getAsJsonObject();
    }

    private static void put(Map<String, byte[]> resources, String path, JsonObject json) {
        resources.put(path, json.toString().getBytes(StandardCharsets.UTF_8));
    }
}
