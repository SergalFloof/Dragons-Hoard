
package dragonshoard.core.registry;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;

public class TagManager {

    private static final Map<String, TagEntry> idsToEntry = new HashMap<>();
    private static final Deque<List<TagEntry>> batchTasks = new ArrayDeque<>();

    public static Item getItem(String id) {
        String registryName = getTag(id, EnumTagType.REGISTRY_NAME);
        ResourceLocation location = new ResourceLocation(registryName);

        if (ForgeRegistries.ITEMS.containsKey(location)) {
            return ForgeRegistries.ITEMS.getValue(location);
        }

        return null;
    }

    public static String getTag(String id, EnumTagType type) {
        TagEntry entry = idsToEntry.get(id);

        if (entry == null) {
            throw new IllegalArgumentException("Unknown id " + id);
        }

        return entry.getSingleTag(type);
    }

    public static boolean hasTag(String id, EnumTagType type) {
        TagEntry entry = idsToEntry.get(id);

        if (entry == null) {
            throw new IllegalArgumentException("Unknown id " + id);
        }

        return entry.tags.containsKey(type);
    }

    public static String[] getMultiTag(String id, EnumTagTypeMulti type) {
        TagEntry entry = idsToEntry.get(id);

        if (entry == null) {
            throw new IllegalArgumentException("Unknown id " + id);
        }

        return entry.getMultiTag(type);
    }

    public enum EnumTagType {
        UNLOCALIZED_NAME,
        OREDICT_NAME,
        REGISTRY_NAME,
        CREATIVE_TAB,
        MODEL_LOCATION
    }

    public enum EnumTagTypeMulti {
        OLD_REGISTRY_NAME
    }

    public static class TagEntry {

        public final String id;

        private final Map<EnumTagType, String> tags =
                new EnumMap<>(EnumTagType.class);

        private final Map<EnumTagTypeMulti, List<String>> multiTags =
                new EnumMap<>(EnumTagTypeMulti.class);

        public TagEntry(String id) {
            this.id = id;
        }

        public String getSingleTag(EnumTagType type) {
            if (!tags.containsKey(type)) {
                throw new IllegalArgumentException(
                        "Unknown tag type " + type + " for the entry " + id
                );
            }

            return tags.get(type);
        }

        public boolean hasSingleTag(EnumTagType type) {
            return tags.containsKey(type);
        }

        public String[] getMultiTag(EnumTagTypeMulti type) {
            List<String> values = multiTags.get(type);

            if (values == null) {
                return new String[0];
            }

            return values.toArray(new String[0]);
        }

        public TagEntry setSingleTag(EnumTagType type, String tag) {
            tags.put(type, tag);
            return this;
        }

        public TagEntry reg(String name) {
            return setSingleTag(EnumTagType.REGISTRY_NAME, name);
        }

        public TagEntry locale(String name) {
            return setSingleTag(EnumTagType.UNLOCALIZED_NAME, name);
        }

        public TagEntry oreDict(String name) {
            return setSingleTag(EnumTagType.OREDICT_NAME, name);
        }

        public TagEntry tab(String creativeTab) {
            return setSingleTag(EnumTagType.CREATIVE_TAB, creativeTab);
        }

        public TagEntry model(String modelLocation) {
            return setSingleTag(EnumTagType.MODEL_LOCATION, modelLocation);
        }

        public TagEntry addMultiTag(EnumTagTypeMulti type, String... values) {
            List<String> tags = multiTags.computeIfAbsent(
                    type,
                    key -> new LinkedList<>()
            );

            for (String value : values) {
                tags.add(value);
            }

            return this;
        }

        public TagEntry oldReg(String... tags) {
            return addMultiTag(EnumTagTypeMulti.OLD_REGISTRY_NAME, tags);
        }
    }

    public static TagEntry getTag(String id) {
        return idsToEntry.get(id);
    }

    public static TagEntry registerTag(String id) {
        TagEntry entry = new TagEntry(id);
        idsToEntry.put(id, entry);

        for (List<TagEntry> batch : batchTasks) {
            batch.add(entry);
        }

        return entry;
    }

    public static void startBatch() {
        batchTasks.push(new ArrayList<>());
    }

    public static void endBatch(Consumer<TagEntry> consumer) {
        batchTasks.pop().forEach(consumer);
    }

    public static Consumer<TagEntry> prependTag(
            EnumTagType type,
            String prefix
    ) {
        return tag -> {
            if (tag.hasSingleTag(type)) {
                tag.setSingleTag(
                        type,
                        prefix + tag.getSingleTag(type)
                );
            }
        };
    }

    public static Consumer<TagEntry> prependTags(
            String prefix,
            EnumTagType... types
    ) {
        Consumer<TagEntry> consumer = tag -> {
        };

        for (EnumTagType type : types) {
            consumer = consumer.andThen(prependTag(type, prefix));
        }

        return consumer;
    }

    public static Consumer<TagEntry> set(
            EnumTagType type,
            String value
    ) {
        return tag -> tag.setSingleTag(type, value);
    }

    public static Consumer<TagEntry> setTab(String creativeTab) {
        return tag -> {
            if (tag.hasSingleTag(EnumTagType.REGISTRY_NAME)
                    && !tag.hasSingleTag(EnumTagType.CREATIVE_TAB)) {
                tag.tab(creativeTab);
            }
        };
    }
}
