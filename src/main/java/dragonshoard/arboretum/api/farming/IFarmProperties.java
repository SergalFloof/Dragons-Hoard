package dragonshoard.arboretum.api.farming;

import java.util.Collection;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * @since Forestry 5.8
 */
public interface IFarmProperties {

	/**
	 * Can be used to register a {@link BlockState} as valid soil.
	 */
	default void registerSoil(ItemStack resource, BlockState soilState) {
		registerSoil(resource, soilState, false);
	}

	/**
	 * Can be used to register a {@link BlockState} as valid soil.
	 */
	void registerSoil(ItemStack resource, BlockState soilState, boolean hasMetaData);

	void addGermlings(ItemStack... germlings);

	void addGermlings(Collection<ItemStack> germlings);

	void addProducts(ItemStack... products);

	void addProducts(Collection<ItemStack> products);

	/**
	 * Adds the {@link IFarmable}s registered with the given identifier.
	 */
	void registerFarmables(String identifier);

	/**
	 * @return {@code true} if the given block state is valid soil.
	 */
	boolean isAcceptedSoil(BlockState blockState);

	/**
	 * @return {@code true} if the given stack is an accepted soil resource.
	 */
	boolean isAcceptedResource(ItemStack itemStack);

	Collection<ISoil> getSoils();

	Collection<IFarmable> getFarmables();

	Collection<IFarmableInfo> getFarmableInfo();

	/**
	 * Returns the manual or managed instance of {@link IFarmLogic}.
	 */
	IFarmLogic getLogic(boolean manual);
}