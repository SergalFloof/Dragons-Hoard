
package dragonshoard.forestry.storage;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import dragonshoard.core.util.CoreItemStackUtil;
import dragonshoard.forestry.api.storage.IBackpackFilterConfigurable;
import dragonshoard.forestry.core.utils.ItemStackUtil;
import dragonshoard.forestry.core.utils.LegacyOreTagUtil;

public class BackpackFilter implements IBackpackFilterConfigurable {

    private final Set<String> acceptedItemStacks = new HashSet<>();
    private final Set<String> rejectedItemStacks = new HashSet<>();
    private final Set<ResourceLocation> validTags = new HashSet<>();

    @Override
    public void acceptItem(ItemStack validItem) {
        String itemStackString = ItemStackUtil.getStringForItemStack(validItem);

        if (itemStackString != null) {
            acceptedItemStacks.add(itemStackString);
        }
    }

    @Override
    public void acceptTag(String tagId) {
        ResourceLocation location = parseTagId(tagId);

        if (location != null) {
            validTags.add(location);
        }
    }

    @Override
    public void rejectTag(String tagId) {
        ResourceLocation location = parseTagId(tagId);

        if (location != null) {
            validTags.remove(location);
        }
    }

    @Override
    public void rejectItem(ItemStack invalidItem) {
        String itemStackString = ItemStackUtil.getStringForItemStack(invalidItem);

        if (itemStackString != null) {
            rejectedItemStacks.add(itemStackString);
        }
    }

    @Override
    public void clear() {
        acceptedItemStacks.clear();
        rejectedItemStacks.clear();
        validTags.clear();
    }

    @Override
    public boolean test(ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return false;
        }

        Item item = itemStack.getItem();
        String itemName = ItemStackUtil.getItemNameFromRegistryAsString(item);

        if (itemName == null) {
            return false;
        }

        // A rejected item always takes precedence over accepted tags or items.
        if (rejectedItemStacks.contains(itemName)) {
            return false;
        }

        int damage = itemStack.getDamageValue();

        if (damage != CoreItemStackUtil.WILDCARD_VALUE) {
            String specificItem = itemName + ':' + damage;

            if (rejectedItemStacks.contains(specificItem)) {
                return false;
            }

            if (acceptedItemStacks.contains(specificItem)) {
                return true;
            }
        }

        if (acceptedItemStacks.contains(itemName)) {
            return true;
        }

        for (ResourceLocation tagLocation : validTags) {
            TagKey<Item> tag = TagKey.create(Registries.ITEM, tagLocation);

            if (itemStack.is(tag)) {
                return true;
            }
        }

        return false;
    }

    private static ResourceLocation parseTagId(String tagId) {
        if (tagId == null || tagId.isBlank()) {
            return null;
        }

        ResourceLocation location = ResourceLocation.tryParse(tagId);

        // Support legacy OreDictionary names where a modern tag mapping exists.
        if (location == null && !tagId.contains(":")) {
            location = LegacyOreTagUtil.getLegacyOreTag(tagId);
        }

        return location;
    }

    public Set<ResourceLocation> getValidTags() {
        return validTags;
    }

    public Set<String> getAcceptedItemStacks() {
        return acceptedItemStacks;
    }

    public Set<String> getRejectedItemStacks() {
        return rejectedItemStacks;
    }
}
