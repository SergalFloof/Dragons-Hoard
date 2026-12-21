package dragonshoard.music;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class DiscCatalog {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static final Path PRIMARY_DIR = FMLPaths.GAMEDIR.get().resolve("dhd");
    public static final Path MODS_SUBDIR = FMLPaths.GAMEDIR.get().resolve("mods").resolve("dhd");

    public record DropRule(String entityId, int chancePercent) {}

    public record CraftingSpec(List<String> pattern, Map<String, String> key) {}

    public record DiscEntry(
            String registrySlug,
            String displayName,
            Path audioFile,
            Path iconFile,
            int durationTicks,
            int comparatorOutput,
            List<DropRule> drops,
            CraftingSpec recipe
    ) {}

    private DiscCatalog() {}

    public static List<DiscEntry> scanAll() throws IOException {
        Files.createDirectories(PRIMARY_DIR);
        Files.createDirectories(MODS_SUBDIR);

        Map<String, DiscEntry> entries = new LinkedHashMap<>();
        scanFolder(PRIMARY_DIR, entries);
        scanFolder(MODS_SUBDIR, entries);

        LOGGER.info("[DragonsHoard] Loaded {} custom music disc(s).", entries.size());
        return List.copyOf(entries.values());
    }

    private static void scanFolder(Path folder, Map<String, DiscEntry> entries) throws IOException {
        File[] files = folder.toFile().listFiles();
        if (files == null) {
            return;
        }

        Arrays.sort(files, Comparator.comparing(File::getName, String.CASE_INSENSITIVE_ORDER));

        for (File file : files) {
            if (!file.isFile() || !file.getName().toLowerCase(Locale.ROOT).endsWith(".ogg")) {
                continue;
            }

            String baseName = file.getName().substring(0, file.getName().length() - 4);
            String slug = toRegistrySlug(baseName);

            if (entries.containsKey(slug)) {
                LOGGER.warn("[DragonsHoard] Skipping duplicate disc '{}' in {}.", baseName, folder);
                continue;
            }

            Path jsonPath = folder.resolve(baseName + ".json");
            Path pngPath = folder.resolve(baseName + ".png");
            Path validIcon = Files.isRegularFile(pngPath) ? pngPath : null;

            entries.put(slug, parseEntry(slug, baseName, file.toPath(), validIcon, jsonPath));
        }
    }

    private static DiscEntry parseEntry(
            String slug,
            String fallbackName,
            Path audioPath,
            Path iconPath,
            Path jsonPath) {

        String displayName = fallbackName;
        int durationTicks = 20 * 180;
        int comparator = Math.floorMod(slug.hashCode(), 15) + 1;
        List<DropRule> drops = new ArrayList<>();
        CraftingSpec recipe = null;

        if (!Files.exists(jsonPath)) {
            writeDefaultJson(jsonPath, fallbackName, comparator);
        }

        if (Files.isRegularFile(jsonPath)) {
            try (Reader reader = Files.newBufferedReader(jsonPath, StandardCharsets.UTF_8)) {
                JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();

                if (root.has("display_name")) {
                    displayName = root.get("display_name").getAsString();
                }
                if (root.has("duration_seconds")) {
                    durationTicks = Math.max(20, root.get("duration_seconds").getAsInt() * 20);
                }
                if (root.has("comparator_output")) {
                    comparator = Math.max(1, Math.min(15, root.get("comparator_output").getAsInt()));
                }
                if (root.has("drops") && root.get("drops").isJsonArray()) {
                    for (JsonElement el : root.getAsJsonArray("drops")) {
                        JsonObject obj = el.getAsJsonObject();
                        String entity = obj.get("entity").getAsString().trim();
                        int chance = obj.get("chance").getAsInt();
                        drops.add(new DropRule(entity, chance));
                    }
                }
                if (root.has("recipe") && root.get("recipe").isJsonObject()) {
                    JsonObject recObj = root.getAsJsonObject("recipe");
                    List<String> pattern = new ArrayList<>();
                    for (JsonElement row : recObj.getAsJsonArray("pattern")) {
                        pattern.add(row.getAsString());
                    }
                    Map<String, String> key = new LinkedHashMap<>();
                    JsonObject keyObj = recObj.getAsJsonObject("key");
                    for (var entry : keyObj.entrySet()) {
                        key.put(entry.getKey(), entry.getValue().getAsString().trim());
                    }
                    if (!pattern.isEmpty() && !key.isEmpty()) {
                        recipe = new CraftingSpec(List.copyOf(pattern), Map.copyOf(key));
                    }
                }
            } catch (Exception ex) {
                LOGGER.error("[DragonsHoard] Failed to parse disc JSON {}: {}", jsonPath, ex.getMessage());
            }
        }

        return new DiscEntry(slug, displayName, audioPath, iconPath, durationTicks, comparator, List.copyOf(drops), recipe);
    }

    private static void writeDefaultJson(Path jsonPath, String displayName, int comparatorOutput) {
        Map<String, Object> template = new LinkedHashMap<>();
        template.put("display_name", displayName);
        template.put("duration_seconds", 180);
        template.put("comparator_output", comparatorOutput);
        template.put("drops", List.of());

        try {
            Files.writeString(jsonPath, GSON.toJson(template), StandardCharsets.UTF_8);
            LOGGER.info("[DragonsHoard] Generated default disc JSON: {}", jsonPath.getFileName());
        } catch (IOException ex) {
            LOGGER.warn("[DragonsHoard] Could not write default disc JSON {}: {}", jsonPath, ex.getMessage());
        }
    }

    public static String toRegistrySlug(String rawName) {
        String cleaned = rawName.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
        return cleaned.isEmpty() ? "disc_unnamed" : "disc_" + cleaned;
    }

    public static String pickDefaultIcon(String slug) {
        String[] vanillaDiscs = {
                "minecraft:item/music_disc_13",
                "minecraft:item/music_disc_cat",
                "minecraft:item/music_disc_blocks",
                "minecraft:item/music_disc_chirp",
                "minecraft:item/music_disc_far",
                "minecraft:item/music_disc_mall",
                "minecraft:item/music_disc_mellohi",
                "minecraft:item/music_disc_stal",
                "minecraft:item/music_disc_strad",
                "minecraft:item/music_disc_ward",
                "minecraft:item/music_disc_wait"
        };
        return vanillaDiscs[Math.floorMod(slug.hashCode(), vanillaDiscs.length)];
    }

    public static String toJson(Object obj) {
        return GSON.toJson(obj);
    }
}
