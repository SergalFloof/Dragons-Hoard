package dragonshoard.music;

import com.mojang.logging.LogUtils;
import dragonshoard.DragonsHoard;
import dragonshoard.music.DiscCatalog.DiscEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;

public final class DiscJarPackBuilder {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String PACK_MOD_ID = "dragons_hoard_discs";

    public static final Path OUTPUT_JAR =
            FMLPaths.GAMEDIR.get().resolve("mods").resolve("dragons_hoard_discs.jar");
    private static final Path TEMP_JAR =
            FMLPaths.GAMEDIR.get().resolve("mods").resolve("dragons_hoard_discs.jar.tmp");

    private DiscJarPackBuilder() {}

    public static void init(IEventBus modEventBus, List<DiscEntry> entries) {
        try {
            buildJar(entries);
        } catch (IOException ex) {
            throw new RuntimeException("Failed to build dragons_hoard_discs.jar", ex);
        }

        modEventBus.addListener(DiscJarPackBuilder::onAddPackFinders);
    }

    private static void onAddPackFinders(AddPackFindersEvent event) {
        if (!Files.isRegularFile(OUTPUT_JAR)) {
            return;
        }

        PackType type = event.getPackType();
        if (type != PackType.CLIENT_RESOURCES && type != PackType.SERVER_DATA) {
            return;
        }

        String packId = PACK_MOD_ID + "_" + type.name().toLowerCase();
        event.addRepositorySource(consumer -> {
            Pack pack = Pack.readMetaAndCreate(
                    packId,
                    Component.literal("Dragon's Hoard Custom Discs"),
                    true,
                    id -> new FilePackResources(id, OUTPUT_JAR.toFile(), false),
                    type,
                    Pack.Position.TOP,
                    PackSource.BUILT_IN
            );
            if (pack != null) {
                consumer.accept(pack);
            }
        });
    }

    public static void buildJar(List<DiscEntry> entries) throws IOException {
        Files.createDirectories(OUTPUT_JAR.getParent());
        Files.deleteIfExists(TEMP_JAR);

        Map<String, Object> soundsRoot = new LinkedHashMap<>();
        Map<String, String> langRoot = new LinkedHashMap<>();
        List<String> discTagIds = new ArrayList<>();

        langRoot.put("itemGroup.dragons_hoard.music_discs", "Dragon's Hoard Discs");

        try (JarOutputStream jar = new JarOutputStream(Files.newOutputStream(TEMP_JAR))) {
            writeText(jar, "META-INF/mods.toml", buildModsToml());
            writeText(jar, "pack.mcmeta", """
                    {
                      "pack": {
                        "pack_format": 15,
                        "description": "Dragon's Hoard Custom Music Discs"
                      }
                    }
                    """);

            for (DiscEntry entry : entries) {
                String slug = entry.registrySlug();
                String itemKey = DragonsHoard.MOD_ID + ":" + slug;
                discTagIds.add(itemKey);

                Map<String, Object> soundDef = new LinkedHashMap<>();
                soundDef.put("category", "record");
                soundDef.put("sounds", List.of(Map.of("name", itemKey, "stream", true)));
                soundsRoot.put(slug, soundDef);

                langRoot.put("item." + DragonsHoard.MOD_ID + "." + slug, entry.displayName());
                langRoot.put("item." + DragonsHoard.MOD_ID + "." + slug + ".desc", entry.displayName());

                writeFile(jar, "assets/" + DragonsHoard.MOD_ID + "/sounds/" + slug + ".ogg", entry.audioFile());

                String textureRef;
                if (entry.iconFile() != null) {
                    writeFile(jar, "assets/" + DragonsHoard.MOD_ID + "/textures/item/" + slug + ".png", entry.iconFile());
                    textureRef = DragonsHoard.MOD_ID + ":item/" + slug;
                } else {
                    textureRef = DiscCatalog.pickDefaultIcon(slug);
                }

                Map<String, Object> modelJson = Map.of(
                        "parent", "minecraft:item/generated",
                        "textures", Map.of("layer0", textureRef)
                );
                writeText(jar, "assets/" + DragonsHoard.MOD_ID + "/models/item/" + slug + ".json", DiscCatalog.toJson(modelJson));

                if (entry.recipe() != null) {
                    Map<String, Object> keyMap = new LinkedHashMap<>();
                    for (var k : entry.recipe().key().entrySet()) {
                        String val = k.getValue();
                        if (val.startsWith("#")) {
                            keyMap.put(k.getKey(), Map.of("tag", val.substring(1)));
                        } else {
                            keyMap.put(k.getKey(), Map.of("item", val));
                        }
                    }

                    Map<String, Object> recipeJson = new LinkedHashMap<>();
                    recipeJson.put("type", "minecraft:crafting_shaped");
                    recipeJson.put("pattern", entry.recipe().pattern());
                    recipeJson.put("key", keyMap);
                    recipeJson.put("result", Map.of("item", itemKey));

                    writeText(jar, "data/" + DragonsHoard.MOD_ID + "/recipes/" + slug + ".json", DiscCatalog.toJson(recipeJson));
                }
            }

            writeText(jar, "assets/" + DragonsHoard.MOD_ID + "/sounds.json", DiscCatalog.toJson(soundsRoot));
            writeText(jar, "assets/" + PACK_MOD_ID + "/lang/en_us.json", DiscCatalog.toJson(langRoot));
            writeText(jar, "data/minecraft/tags/items/music_discs.json",
                    DiscCatalog.toJson(Map.of("replace", false, "values", discTagIds)));
        } catch (IOException ex) {
            Files.deleteIfExists(TEMP_JAR);
            throw ex;
        }

        Files.move(TEMP_JAR, OUTPUT_JAR, StandardCopyOption.REPLACE_EXISTING);
        LOGGER.info("[DragonsHoard] Built {} with {} disc(s).", OUTPUT_JAR, entries.size());
    }

    private static String buildModsToml() {
        return """
                modLoader="lowcodefml"
                loaderVersion="[1,)"
                license="MIT"
                showAsResourcePack=false

                [[mods]]
                modId="dragons_hoard_discs"
                version="1.0.0"
                displayName="Dragon's Hoard Custom Discs"
                description="Generated custom music disc resources and recipes for Dragon's Hoard."

                [[dependencies.dragons_hoard_discs]]
                modId="forge"
                mandatory=true
                versionRange="[47.1.47,48)"
                ordering="NONE"
                side="BOTH"

                [[dependencies.dragons_hoard_discs]]
                modId="minecraft"
                mandatory=true
                versionRange="[1.20.1,1.20.2)"
                ordering="NONE"
                side="BOTH"
                """;
    }

    private static void writeText(JarOutputStream jar, String entryPath, String text) throws IOException {
        jar.putNextEntry(new JarEntry(entryPath));
        jar.write(text.getBytes(StandardCharsets.UTF_8));
        jar.closeEntry();
    }

    private static void writeFile(JarOutputStream jar, String entryPath, Path source) throws IOException {
        jar.putNextEntry(new JarEntry(entryPath));
        try (InputStream in = Files.newInputStream(source)) {
            in.transferTo(jar);
        }
        jar.closeEntry();
    }
}
