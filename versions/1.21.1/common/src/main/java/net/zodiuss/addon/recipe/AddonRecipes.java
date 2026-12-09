package net.zodiuss.addon.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.zodiuss.Additions;

public final class AddonRecipes {
    private AddonRecipes() {
    }

    public static String toResourcePath(String identifier) {
        return "data/" + Additions.MOD_ID + "/recipe/" + identifier + ".json";
    }

    public static String toVanillaJson(AdditionsRecipeDefinition recipe) {
        JsonObject json = new JsonObject();
        json.addProperty("type", "minecraft:crafting_shaped");
        json.addProperty("category", recipe.category());
        JsonObject key = new JsonObject();
        recipe.palette().forEach((symbol, itemId) -> {
            if (recipe.pattern().stream().anyMatch(row -> row.indexOf(symbol) >= 0)) {
                JsonObject ingredient = new JsonObject();
                ingredient.addProperty("item", itemId);
                key.add(symbol.toString(), ingredient);
            }
        });
        json.add("key", key);
        JsonArray pattern = new JsonArray();
        recipe.pattern().forEach(pattern::add);
        json.add("pattern", pattern);
        JsonObject result = new JsonObject();
        result.addProperty("id", recipe.resultId());
        result.addProperty("count", recipe.resultCount());
        json.add("result", result);
        return json.toString();
    }
}
