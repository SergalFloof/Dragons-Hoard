package dragonshoard.forestry.storage;

import com.google.common.base.Preconditions;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;


import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.api.storage.EnumBackpackType;
import dragonshoard.forestry.api.storage.IBackpackDefinition;
import dragonshoard.forestry.api.storage.IBackpackFilterConfigurable;
import dragonshoard.forestry.api.storage.IBackpackInterface;
import dragonshoard.forestry.core.proxy.Proxies;
import dragonshoard.forestry.core.utils.ItemStackUtil;
import dragonshoard.forestry.storage.items.ItemBackpack;
import dragonshoard.forestry.storage.items.ItemBackpackNaturalist;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class BackpackInterface implements IBackpackInterface {

	private final Map<String, IBackpackDefinition> definitions = new HashMap<>();
	private final Map<String, List<String>> backpackAcceptedItems = new HashMap<>();

	public Map<String, List<String>> getBackpackAcceptedItems() {
		return backpackAcceptedItems;
	}

	@Override
	public void addItemToForestryBackpack(String backpackUid, ItemStack itemStack) {
		Preconditions.checkNotNull(backpackUid, "backpackUid must not be null");
		Preconditions.checkNotNull(itemStack, "itemStack must not be null");
		Preconditions.checkArgument(!itemStack.isEmpty(), "itemStack must not be empty");

		String stringForItemStack = ItemStackUtil.getStringForItemStack(itemStack);
		if (stringForItemStack != null) {
			List<String> acceptedItems = backpackAcceptedItems.computeIfAbsent(backpackUid, k -> NonNullList.create());
			acceptedItems.add(stringForItemStack);
		}
	}

	@Override
	public void registerBackpackDefinition(String backpackUid, IBackpackDefinition definition) {
		Preconditions.checkNotNull(backpackUid, "backpackUid must not be null");
		Preconditions.checkNotNull(definition, "definition must not be null");

		definitions.put(backpackUid, definition);
	}

	@Nullable
	@Override
	public IBackpackDefinition getBackpackDefinition(String backpackUid) {
		Preconditions.checkNotNull(backpackUid, "backpackUid must not be null");

		return definitions.get(backpackUid);
	}

	@Override
	public Item createBackpack(String backpackUid, EnumBackpackType type) {
		Preconditions.checkNotNull(backpackUid, "backpackUid must not be null");
		Preconditions.checkNotNull(type, "type must not be null");
		Preconditions.checkArgument(type != EnumBackpackType.NATURALIST, "type must not be NATURALIST. Use createNaturalistBackpack instead.");

		IBackpackDefinition definition = definitions.get(backpackUid);
		if (definition == null) {
			throw new IllegalArgumentException("No backpack definition was registered for UID: " + backpackUid);
		}
		ItemBackpack backpack = new ItemBackpack(definition, type);
		Proxies.common.registerItem(backpack);
		return backpack;
	}

	@Override
	public Item createNaturalistBackpack(String backpackUid, ISpeciesRoot speciesRoot) {
		Preconditions.checkNotNull(backpackUid, "backpackUid must not be null");
		Preconditions.checkNotNull(speciesRoot, "speciesRoot must not be null");

		IBackpackDefinition definition = definitions.get(backpackUid);
		if (definition == null) {
			throw new IllegalArgumentException("No backpack definition was registered for UID: " + backpackUid);
		}
		ItemBackpack backpack = new ItemBackpackNaturalist(speciesRoot, definition);
		Proxies.common.registerItem(backpack);
		return backpack;
	}

	@Override
	public IBackpackFilterConfigurable createBackpackFilter() {
		return new BackpackFilter();
	}

	@Override
	public Predicate<ItemStack> createNaturalistBackpackFilter(String speciesRootUid) {
		return new BackpackFilterNaturalist(speciesRootUid);
	}
}
