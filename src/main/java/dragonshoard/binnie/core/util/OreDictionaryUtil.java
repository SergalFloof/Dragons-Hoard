package dragonshoard.binnie.core.util;

import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.List;

public final class OreDictionaryUtil {

    public static final String GRAIN_BARLEY = "seedBarley";
    public static final String GRAIN_WHEAT = "seedWheat";
    public static final String GRAIN_RYE = "seedRye";
    public static final String GRAIN_CORN = "seedCorn";
    public static final String GRAIN_ROASTED = "seedRoasted";
    public static final String HOPS = "cropHops";

    private OreDictionaryUtil() {
    }

    public static List<ItemStack> getOres(String tagName) {
        TagKey<Item> tag = getItemTag(tagName);

        if (tag == null) {
            return Collections.emptyList();
        }

        return BuiltInRegistries.ITEM.getTag(tag)
                .map(namedTag -> namedTag.stream()
                        .map(ItemStack::new)
                        .toList())
                .orElse(Collections.emptyList());
    }

    public static NonNullList<ItemStack> getOresList(String tagName) {
        NonNullList<ItemStack> result = NonNullList.create();
        result.addAll(getOres(tagName));
        return result;
    }

    public static boolean hasOreName(ItemStack itemStack, String tagName) {
        if (itemStack.isEmpty()) {
            return false;
        }

        TagKey<Item> tag = getItemTag(tagName);
        return tag != null && itemStack.is(tag);
    }

    private static TagKey<Item> getItemTag(String tagName) {
        ResourceLocation location = ResourceLocation.tryParse(tagName);

        if (location == null) {
            return null;
        }

        return TagKey.create(
                net.minecraft.core.registries.Registries.ITEM,
                location
        );
    }
}