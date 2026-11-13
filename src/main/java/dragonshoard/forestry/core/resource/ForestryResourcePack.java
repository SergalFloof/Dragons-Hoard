package dragonshoard.forestry.core.resource;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.JarURLConnection;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Stream;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.AbstractPackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.registries.RegistryObject;

import dragonshoard.forestry.registration.BlockRegistration;
import dragonshoard.forestry.registration.ItemRegistration;

/**
 * Exposes registered Forestry assets from the dragons_hoard resource folder
 * through the forestry namespace without moving or duplicating the files.
 *
 * The initial dependency scan covers registered blockstates, item models,
 * model parents, model overrides, and texture references. Custom renderer
 * resources that are not referenced by JSON can be added to the same resource
 * set as explicit dependencies when those renderers are migrated.
 */
public final class ForestryResourcePack {
    private static final String PACK_ID = "forestry:dragons_hoard_assets";
    private static final String SOURCE_ROOT = "assets/dragons_hoard/";
    private static final String PACK_METADATA =
            "{\"pack\":{\"pack_format\":15,\"description\":\"Forestry assets from Dragons Hoard\"}}";

    private ForestryResourcePack() {
    }

    public static void addPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) {
            return;
        }

        event.addRepositorySource(consumer -> {
            Pack.ResourcesSupplier resources = packId ->
                    new BridgeResources(packId, collectResources());

            Pack pack = Pack.readMetaAndCreate(
                    PACK_ID,
                    Component.literal("Forestry asset namespace bridge"),
                    true,
                    resources,
                    PackType.CLIENT_RESOURCES,
                    Pack.Position.TOP,
                    PackSource.BUILT_IN
            );

            if (pack != null) {
                consumer.accept(pack);
            }
        });
    }

    private static Set<String> collectResources() {
        Set<String> resources = new LinkedHashSet<>();

        for (RegistryObject<?> block : BlockRegistration.BLOCKS.getEntries()) {
            ResourceLocation id = block.getId();
            if ("forestry".equals(id.getNamespace())) {
                addBlockstate(resources, id.getPath());
            }
        }

        for (RegistryObject<?> item : ItemRegistration.ITEMS.getEntries()) {
            ResourceLocation id = item.getId();
            if ("forestry".equals(id.getNamespace())) {
                addModel(resources, "forestry:item/" + id.getPath());
            }
        }

        // Alternate empty container models are selected directly by
        // ItemModelShaper and are not reachable from the registered item IDs.
        // Include them explicitly so the namespace bridge exposes the models
        // and their bottle textures to the client.
        addModel(resources, "forestry:item/liquids/can_empty");
        addModel(resources, "forestry:item/liquids/capsule_empty");
        addModel(resources, "forestry:item/liquids/refractory_empty");

        // Leaves and butterfly items select their textures from genetics at
        // runtime. Those texture IDs do not appear in model JSON, so the
        // dependency scan above cannot discover them. Expose every Forestry
        // texture to the resource manager so the block atlas can stitch them.
        addAllTextures(resources);

        // The merged language file contains both Dragons Hoard and Forestry
        // translation keys. Language loading safely ignores keys it does not use.
        addIfPresent(resources, "lang/en_us.json");
        return Collections.unmodifiableSet(resources);
    }

    private static void addAllTextures(Set<String> resources) {
        String textureRoot = SOURCE_ROOT + "textures";

        try {
            Enumeration<URL> locations = ForestryResourcePack.class
                    .getClassLoader()
                    .getResources(textureRoot);

            while (locations.hasMoreElements()) {
                URL location = locations.nextElement();

                if ("file".equals(location.getProtocol())) {
                    Path root = Paths.get(location.toURI());

                    try (Stream<Path> files = Files.walk(root)) {
                        files.filter(Files::isRegularFile).forEach(file -> {
                            String relative = root.relativize(file)
                                    .toString()
                                    .replace('\\\\', '/');
                            resources.add("textures/" + relative);
                        });
                    }
                } else if ("jar".equals(location.getProtocol())) {
                    JarURLConnection connection =
                            (JarURLConnection) location.openConnection();
                    JarFile jar = connection.getJarFile();
                    String prefix = textureRoot + "/";

                    Enumeration<JarEntry> entries = jar.entries();
                    while (entries.hasMoreElements()) {
                        String name = entries.nextElement().getName();
                        if (name.startsWith(prefix) && !name.endsWith("/")) {
                            resources.add(name.substring(SOURCE_ROOT.length()));
                        }
                    }
                }
            }
        } catch (IOException | URISyntaxException exception) {
            throw new IllegalStateException(
                    "Unable to enumerate Forestry textures for the resource bridge",
                    exception
            );
        }
    }

    private static void addBlockstate(Set<String> resources, String blockName) {
        String path = "blockstates/" + blockName + ".json";
        JsonElement json = readJson(resources, path);
        if (json != null) {
            collectBlockstateModels(resources, json);
        }
    }

    private static void collectBlockstateModels(Set<String> resources, JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return;
        }

        if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();
            for (var entry : object.entrySet()) {
                if ("model".equals(entry.getKey()) && entry.getValue().isJsonPrimitive()) {
                    addModel(resources, entry.getValue().getAsString());
                } else {
                    collectBlockstateModels(resources, entry.getValue());
                }
            }
        } else if (element.isJsonArray()) {
            element.getAsJsonArray().forEach(child ->
                    collectBlockstateModels(resources, child));
        }
    }

    private static void addModel(Set<String> resources, String modelReference) {
        ResourceLocation modelId = ResourceLocation.tryParse(modelReference);
        if (modelId == null || !"forestry".equals(modelId.getNamespace())) {
            return;
        }

        String path = "models/" + modelId.getPath() + ".json";
        JsonElement json = readJson(resources, path);
        if (json != null) {
            collectModelDependencies(resources, json);
        }
    }

    private static void collectModelDependencies(Set<String> resources, JsonElement element) {
        if (element == null || element.isJsonNull() || !element.isJsonObject()) {
            if (element != null && element.isJsonArray()) {
                element.getAsJsonArray().forEach(child ->
                        collectModelDependencies(resources, child));
            }
            return;
        }

        JsonObject object = element.getAsJsonObject();
        for (var entry : object.entrySet()) {
            String key = entry.getKey();
            JsonElement value = entry.getValue();

            if (("parent".equals(key) || "model".equals(key))
                    && value.isJsonPrimitive()) {
                addModel(resources, value.getAsString());
            } else if ("textures".equals(key) && value.isJsonObject()) {
                for (var texture : value.getAsJsonObject().entrySet()) {
                    if (texture.getValue().isJsonPrimitive()) {
                        addTexture(resources, texture.getValue().getAsString());
                    }
                }
            } else {
                collectModelDependencies(resources, value);
            }
        }
    }

    private static void addTexture(Set<String> resources, String textureReference) {
        if (textureReference == null || textureReference.isBlank()
                || textureReference.startsWith("#")) {
            return;
        }

        ResourceLocation textureId = ResourceLocation.tryParse(textureReference);
        if (textureId == null || !"forestry".equals(textureId.getNamespace())) {
            return;
        }

        String texturePath = "textures/" + textureId.getPath() + ".png";
        if (addIfPresent(resources, texturePath)) {
            addIfPresent(resources, texturePath + ".mcmeta");
        }
    }

    private static JsonElement readJson(Set<String> resources, String path) {
        // A model may reference another model that eventually points back to it.
        // Marking a file before parsing it prevents dependency cycles.
        if (resources.contains(path) || !addIfPresent(resources, path)) {
            return null;
        }

        try (InputStream input = openSourceResource(path)) {
            if (input == null) {
                return null;
            }
            return JsonParser.parseReader(
                    new java.io.InputStreamReader(input, StandardCharsets.UTF_8));
        } catch (IOException | RuntimeException exception) {
            return null;
        }
    }

    private static boolean addIfPresent(Set<String> resources, String path) {
        try (InputStream input = openSourceResource(path)) {
            if (input == null) {
                return false;
            }
            resources.add(path);
            return true;
        } catch (IOException exception) {
            return false;
        }
    }

    private static InputStream openSourceResource(String path) {
        return ForestryResourcePack.class.getClassLoader()
                .getResourceAsStream(SOURCE_ROOT + path);
    }

    private static final class BridgeResources extends AbstractPackResources {
        private final Set<String> resourcePaths;

        private BridgeResources(String packId, Set<String> resourcePaths) {
            super(packId, true);
            this.resourcePaths = resourcePaths;
        }

        @Override
        public Set<String> getNamespaces(PackType type) {
            return type == PackType.CLIENT_RESOURCES
                    ? Collections.singleton("forestry")
                    : Collections.emptySet();
        }

        @Override
        public IoSupplier<InputStream> getResource(
                PackType type, ResourceLocation location) {
            if (type != PackType.CLIENT_RESOURCES
                    || !"forestry".equals(location.getNamespace())
                    || !resourcePaths.contains(location.getPath())) {
                return null;
            }

            String sourcePath = SOURCE_ROOT + location.getPath();
            return () -> {
                InputStream input = ForestryResourcePack.class.getClassLoader()
                        .getResourceAsStream(sourcePath);
                if (input == null) {
                    throw new IOException("Missing bridged Forestry resource: " + sourcePath);
                }
                return input;
            };
        }

        @Override
        public void listResources(
                PackType type,
                String namespace,
                String path,
                PackResources.ResourceOutput output) {
            if (type != PackType.CLIENT_RESOURCES || !"forestry".equals(namespace)) {
                return;
            }

            String directoryPrefix = path.isEmpty() ? "" : path + "/";
            for (String resourcePath : resourcePaths) {
                if (!resourcePath.startsWith(directoryPrefix)) {
                    continue;
                }

                ResourceLocation location = new ResourceLocation("forestry", resourcePath);
                output.accept(location, () -> {
                    InputStream input = ForestryResourcePack.class.getClassLoader()
                            .getResourceAsStream(SOURCE_ROOT + resourcePath);
                    if (input == null) {
                        throw new IOException("Missing bridged Forestry resource: "
                                + resourcePath);
                    }
                    return input;
                });
            }
        }

        @Override
        public IoSupplier<InputStream> getRootResource(String... paths) {
            if (paths.length == 1 && "pack.mcmeta".equals(paths[0])) {
                byte[] metadata = PACK_METADATA.getBytes(StandardCharsets.UTF_8);
                return () -> new ByteArrayInputStream(metadata);
            }
            return null;
        }

        @Override
        public void close() {
            // Resources are opened on demand and do not need to be retained.
        }
    }
}
