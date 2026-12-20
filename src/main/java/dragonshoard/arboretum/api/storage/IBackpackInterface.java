package dragonshoard.arboretum.api.storage;

import java.util.function.Predicate;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The Backpack Interface allows you to add items to Forestry backpacks
 * or create your own backpacks.
 *
 * <p>To create your own backpack, create an {@link IBackpackDefinition}.
 * Backpack definitions have a filter, which you can create with
 * {@link #createBackpackFilter()} or
 * {@link #createNaturalistBackpackFilter(String)}, or implement yourself.
 *
 * <p>After registering your backpack definition, create the backpack item
 * with {@link #createBackpack(String, EnumBackpackType)} or
 * {@link #createNaturalistBackpack(String, ISpeciesRoot)}.
 * Register the resulting item through the mod's item registration system.
 */
public interface IBackpackInterface {

    /**
     * Add an accepted item to a Forestry backpack.
     *
     * @param backpackUid The unique ID of the Forestry backpack.
     * @param itemStack The item stack that the backpack should accept.
     */
    void addItemToForestryBackpack(String backpackUid, ItemStack itemStack);

    /**
     * Register a backpack definition with a given UID.
     */
    void registerBackpackDefinition(String backpackUid, IBackpackDefinition definition);

    /**
     * Get a backpack definition with a given UID.
     */
    @Nullable
    IBackpackDefinition getBackpackDefinition(String backpackUid);

    /**
     * Creates a backpack with the given UID and type.
     * The backpack's definition must first be registered.
     *
     * @param backpackUid The unique ID of the backpack.
     * @param type Type of backpack.
     * @return The created backpack item.
     */
    Item createBackpack(String backpackUid, EnumBackpackType type);

    /**
     * Creates a backpack that accepts items from a specific species root.
     * The backpack's definition must first be registered.
     *
     * @param backpackUid The unique ID of the backpack.
     * @param speciesRoot The species root.
     * @return The created backpack item.
     */
    Item createNaturalistBackpack(String backpackUid, ISpeciesRoot speciesRoot);

    /**
     * Makes a new configurable backpack filter.
     */
    IBackpackFilterConfigurable createBackpackFilter();

    /**
     * Makes a new naturalist backpack filter that accepts items from a
     * specific species root.
     *
     * @param speciesRootUid The species root's unique ID.
     * @return A new filter for the specified species root.
     */
    Predicate<ItemStack> createNaturalistBackpackFilter(String speciesRootUid);
}
