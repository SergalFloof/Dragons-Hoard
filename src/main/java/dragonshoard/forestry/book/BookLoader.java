
package dragonshoard.forestry.book;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import javax.annotation.Nullable;

import java.io.BufferedReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.util.JsonUtils;

import dragonshoard.forestry.api.book.BookContent;
import dragonshoard.forestry.api.book.IBookEntryBuilder;
import dragonshoard.forestry.api.book.IBookLoader;
import dragonshoard.forestry.api.book.IBookPageFactory;
import dragonshoard.forestry.api.book.IForesterBook;
import dragonshoard.forestry.book.data.EntryData;
import dragonshoard.forestry.book.data.content.CarpenterContent;
import dragonshoard.forestry.book.data.content.CraftingContent;
import dragonshoard.forestry.book.data.content.FabricatorContent;
import dragonshoard.forestry.book.data.content.ImageContent;
import dragonshoard.forestry.book.data.content.IndexContent;
import dragonshoard.forestry.book.data.content.MutationContent;
import dragonshoard.forestry.book.data.content.StructureContent;
import dragonshoard.forestry.book.data.content.TextContent;
import dragonshoard.forestry.book.data.deserializer.BookCategoryDeserializer;
import dragonshoard.forestry.book.data.deserializer.BookContentDeserializer;
import dragonshoard.forestry.book.pages.JsonPageFactory;
import dragonshoard.forestry.core.utils.JsonUtil;
import dragonshoard.forestry.core.utils.Log;
import dragonshoard.forestry.core.utils.ResourceUtil;
import dragonshoard.forestry.modules.ModuleHelper;

/**
 * Loads and manages the Forestry guide book.
 */
@OnlyIn(Dist.CLIENT)
public class BookLoader implements ResourceManagerReloadListener, IBookLoader {

    public static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(
                    BookContent.class,
                    new BookContentDeserializer()
            )
            .registerTypeAdapter(
                    BookCategory.class,
                    new BookCategoryDeserializer()
            )
            .registerTypeAdapter(
                    ResourceLocation.class,
                    (JsonDeserializer<ResourceLocation>) (json, typeOfT, context) ->
                    new ResourceLocation(
                            json.getAsJsonObject().get("location").getAsString()
                    
                            )
            )
            .registerTypeAdapter(
                    ItemStack.class,
                    (JsonDeserializer<ItemStack>) (json, typeOfT, context) ->
                            JsonUtil.deserializeItemStack(
                                    json.getAsJsonObject(),
                                    ItemStack.EMPTY
                            )
            )
            .registerTypeAdapter(
                    Entries.class,
                    new EntriesDeserializer()
            )
            .create();

    public static final BookLoader INSTANCE = new BookLoader();

    private static final String BOOK_LOCATION = "forestry:manual/";
    private static final String BOOK_LOCATION_LANG = BOOK_LOCATION + "%s/%s";
    private static final String DEFAULT_LANG = "en_US";

    private final Map<String, Class<? extends BookContent>> contentByType =
            new HashMap<>();

    private final Map<String, IBookPageFactory> factoryByName =
            new HashMap<>();

    @Nullable
    private ForesterBook book;

    private BookLoader() {
        registerContentType("text", TextContent.class);
        registerContentType("image", ImageContent.class);
        registerContentType("crafting", CraftingContent.class);
        registerContentType("mutation", MutationContent.class);
        registerContentType("carpenter", CarpenterContent.class);
        registerContentType("structure", StructureContent.class);
        registerContentType("index", IndexContent.class);
        registerContentType("fabricator", FabricatorContent.class);

        registerPageFactory(JsonPageFactory.NAME, JsonPageFactory.INSTANCE);
    }

    @Override
    public void registerContentType(
            String name,
            Class<? extends BookContent> contentClass
    ) {
        contentByType.put(name, contentClass);
    }

    @Override
    public void registerPageFactory(
            String name,
            IBookPageFactory factory
    ) {
        factoryByName.put(name, factory);
    }

    @Override
    public IBookPageFactory getPageFactory(String name) {
        IBookPageFactory factory = factoryByName.get(name);

        if (factory == null) {
            return JsonPageFactory.INSTANCE;
        }

        return factory;
    }

    @Override
    public IForesterBook loadBook() {
        if (book != null) {
            return book;
        }

        book = new ForesterBook();

        BookCategory[] categories = fromJson(
                BOOK_LOCATION + "categories.json",
                BookCategory[].class,
                new BookCategory[0]
        );

        if (categories != null) {
            book.addCategories(categories);

            for (BookCategory category : categories) {
                loadCategory(category);
            }
        }

        return book;
    }

    @Override
    public void invalidateBook() {
        book = null;
    }

    @Nullable
    public static Resource getResource(String path) {
        if (!path.contains(":")) {
            String language =
                    Minecraft.getInstance()
                            .getLanguageManager()
                            .getSelected();

            ResourceLocation location = new ResourceLocation(
                    String.format(BOOK_LOCATION_LANG, language, path)
            );

            Resource resource = ResourceUtil.getResource(location);

            if (resource != null) {
                return resource;
            }

            location = new ResourceLocation(
                    String.format(BOOK_LOCATION_LANG, DEFAULT_LANG, path)
            );

            resource = ResourceUtil.getResource(location);

            if (resource != null) {
                return resource;
            }

            location = new ResourceLocation(BOOK_LOCATION + path);

            return ResourceUtil.getResource(location);
        }

        return ResourceUtil.getResource(new ResourceLocation(path));
    }

    @Nullable
    public Class<? extends BookContent> getContentType(String name) {
        return contentByType.get(name);
    }

    private void loadCategory(BookCategory category) {
        ResourceLocation entriesLocation = new ResourceLocation(
                BOOK_LOCATION + "entries/" + category.getName() + ".json"
        );

        List<String> entryNames = new LinkedList<>();

        for (Resource entryResource : ResourceUtil.getResources(entriesLocation)) {
            try (BufferedReader reader = ResourceUtil.createReader(entryResource)) {
                Entries entries = GSON.fromJson(reader, Entries.class);

                if (entries != null) {
                    entryNames.addAll(entries.names);
                }
            } catch (IOException e) {
                Log.error(
                        "Failed to parse entries file {}.{}",
                        entriesLocation,
                        e
                );
            }
        }

        Map<String, EntryData> entries = new HashMap<>(entryNames.size());

        entryNames.forEach(entry -> loadEntries(entries, entry));
        entryNames.forEach(entry -> createEntry(entries, category, entry));
    }

    private void createEntry(
            Map<String, EntryData> entries,
            BookCategory category,
            String entry
    ) {
        EntryData data = entries.get(entry);

        if (data == null) {
            return;
        }

        IBookEntryBuilder builder = category.createEntry(entry);

        builder.setStack(data.icon);
        builder.setContent(data.content);
        builder.setTitle(data.title);
        builder.setLoader(getPageFactory(data.loader));

        for (String subEntry : data.subEntries) {
            EntryData subData = entries.get(subEntry);

            if (subData != null) {
                IBookEntryBuilder subBuilder =
                        builder.createSubEntry(subEntry, subData.icon);

                subBuilder.setContent(subData.content);
                subBuilder.setTitle(subData.title);
                subBuilder.setLoader(getPageFactory(subData.loader));
            }
        }

        builder.addToCategory();
    }

    private void loadEntries(
            Map<String, EntryData> entries,
            String entry
    ) {
        EntryData data = fromJson(
                entry + ".json",
                EntryData.class,
                null
        );

        if (data != null) {
            entries.put(entry, data);

            for (String subEntry : data.subEntries) {
                loadEntries(entries, subEntry);
            }
        }
    }

    @Nullable
    private <T> T fromJson(
            String location,
            Class<T> classOfT,
            @Nullable T fallback
    ) {
        Resource resource = getResource(location);

        if (resource == null) {
            return fallback;
        }

        try (BufferedReader reader = ResourceUtil.createReader(resource)) {
            T result = GSON.fromJson(reader, classOfT);

            return result != null ? result : fallback;
        } catch (Exception e) {
            Log.error("Failed to load resource {}: {}", location, e);
            return fallback;
        }
    }
    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        invalidateBook();
    }

    private static class Entries {
        private final List<String> names = new LinkedList<>();
    }

    private static class EntriesDeserializer
            implements JsonDeserializer<Entries> {

        @Override
        public Entries deserialize(
                JsonElement json,
                Type typeOfT,
                JsonDeserializationContext context
        ) {
            Entries entries = new Entries();

            parseElement(entries, json, context);

            return entries;
        }

        private void parseElement(
                Entries entries,
                JsonElement element,
                JsonDeserializationContext context
        ) {
            if (element.isJsonArray()) {
                String[] array = context.deserialize(
                        element,
                        String[].class
                );

                entries.names.addAll(Arrays.asList(array));
            } else {
                JsonObject object = element.getAsJsonObject();

                for (Map.Entry<String, JsonElement> member : object.entrySet()) {
                    if (ModuleHelper.isEnabled(member.getKey())) {
                        parseElement(
                                entries,
                                member.getValue(),
                                context
                        );
                    }
                }
            }
        }
    }
}
