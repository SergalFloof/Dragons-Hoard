package dragonshoard.arboretum.api.storage;

import java.util.function.Predicate;

import net.minecraft.world.item.ItemStack;

/**
 * A configurable backpack filter. Useful for implementers of
 * {@link IBackpackDefinition}.
 *
 * <p>Get a new instance from {@link IBackpackInterface#createBackpackFilter()}.
 */
public interface IBackpackFilterConfigurable extends Predicate<ItemStack> {

    /**
     * Adds an item as valid for this backpack to pick up.
     */
    void acceptItem(ItemStack validItem);

    /**
     * Adds an item as invalid for this backpack, allowing exceptions to
     * tag-based matches.
     */
    void rejectItem(ItemStack invalidItem);

    /**
     * Adds an item tag as valid for this backpack.
     * The backpack will pick up items belonging to the specified tag.
     *
     * @param tagId Registry ID of the item tag, such as {@code "forge:ores/copper"}.
     */
    void acceptTag(String tagId);

    /**
     * Removes an item tag as valid for this backpack.
     * The backpack will not pick up items belonging to the specified tag.
     *
     * @param tagId Registry ID of the item tag.
     */
    void rejectTag(String tagId);

    /**
     * Clear all the rules from this filter.
     */
    void clear();
}