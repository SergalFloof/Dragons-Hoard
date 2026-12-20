package dragonshoard.arboretum.api.farming;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.world.item.ItemStack;

//TODO: Remove this class in 1.13
@Deprecated
public class Farmables {
	/**
	 * Can be used to add IFarmables to some of the vanilla farm logics.
	 * <p>
	 * Identifiers: farmArboreal farmWheat farmGourd farmInfernal farmPoales farmSucculentes farmVegetables farmShroom
	 *
	 * @deprecated Please use {@link IFarmRegistry#registerFarmables(String, IFarmable...)} and {@link IFarmRegistry#getFarmables(String)}.
	 */
	@Deprecated
	public static final Multimap<String, IFarmable> farmables = HashMultimap.create();

	/**
	 * @deprecated Please use {@link IFarmRegistryregisterFertilizer(ItemStack, int)} and {@link IFarmRegistrygetFertilizeValue(ItemStack)}.
	 */
	@Deprecated
	public static final Map<ItemStack, Integer> fertilizers = new LinkedHashMap<>();

}
