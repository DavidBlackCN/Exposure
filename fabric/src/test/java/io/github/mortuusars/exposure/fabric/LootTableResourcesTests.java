package io.github.mortuusars.exposure.fabric;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LootTableResourcesTests {
    private static final Path LOOT_TABLES = Path.of(System.getProperty("exposure.test.resources"),
            "data", "exposure", "loot_table");

    @Test
    void structureLootKeepsItsDropChancesAndImageComponents() throws IOException {
        for (String table : List.of("abandoned_mineshaft", "shipwreck_map", "simple_dungeon",
                "stronghold_crossing", "village_plains_house")) {
            JsonObject loot = readTable("chests/" + table);
            for (JsonElement element : loot.getAsJsonArray("pools")) {
                JsonObject pool = element.getAsJsonObject();
                JsonObject condition = pool.getAsJsonObject("condition");
                assertEquals("minecraft:random_chance", condition.get("type").getAsString(), table);
                float chance = condition.get("chance").getAsFloat();
                assertTrue(chance > 0 && chance < 1, table);
                for (JsonElement entry : pool.getAsJsonArray("entries")) {
                    JsonObject item = entry.getAsJsonObject();
                    String component = switch (item.get("name").getAsString()) {
                        case "exposure:photograph", "exposure:aged_photograph" -> "exposure:photograph_frame";
                        case "exposure:black_and_white_film" -> "exposure:film_frames";
                        default -> null;
                    };
                    if (component != null) {
                        assertTrue(item.getAsJsonArray("modifier").asList().stream()
                                .map(JsonElement::getAsJsonObject)
                                .anyMatch(modifier -> modifier.get("type").getAsString().equals("minecraft:set_components")
                                        && modifier.getAsJsonObject("components").has(component)), table + ": " + component);
                    }
                }
            }
        }
    }

    @Test
    void lightroomDropChecksExplosionSurvival() throws IOException {
        JsonObject pool = readTable("blocks/lightroom").getAsJsonArray("pools").get(0).getAsJsonObject();
        assertEquals("minecraft:survives_explosion", pool.getAsJsonObject("condition").get("type").getAsString());
    }

    private static JsonObject readTable(String name) throws IOException {
        return JsonParser.parseString(Files.readString(LOOT_TABLES.resolve(name + ".json"))).getAsJsonObject();
    }
}
