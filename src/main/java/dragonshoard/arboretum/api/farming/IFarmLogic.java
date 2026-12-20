package dragonshoard.arboretum.api.farming;

import java.util.Collection;

import dragonshoard.arboretum.api.core.ForestryAPI;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The IFarmLogic is used by farm blocks and multiblock farms to cultivate
 * and harvest crops and plants.
 * <p>
 * Every farm block has one logic. A multiblock farm has four, one for each direction.
 */
public interface IFarmLogic {

	/**
	 * @return The amount of fertilizer that the {@link IFarmHousing} automatically
	 * removes after this logic cultivates a block or harvests a crop.
	 */
	int getFertilizerConsumption();

	/**
	 * @param hydrationModifier A modifier that depends on the weather and biome of the farm.
	 * @return The amount of water that the {@link IFarmHousing} automatically
	 * removes after this logic cultivates a block or harvests a crop.
	 */
	int getWaterConsumption(float hydrationModifier);

	/**
	 * Checks whether the given stack is a resource or soil used by this logic.
	 */
	boolean isAcceptedResource(ItemStack itemstack);

	/**
	 * Checks whether the given stack is a germling, such as a sapling or seed,
	 * for any {@link IFarmable} supported by this farm.
	 */
	boolean isAcceptedGermling(ItemStack itemstack);

	/**
	 * Collects items on the ground within the farm's
	 * {@link IFarmHousing#getArea()}.
	 *
	 * @param level       The level containing the farm.
	 * @param farmHousing The farm using this logic.
	 * @return The items that were collected.
	 */
	default NonNullList<ItemStack> collect(Level level, IFarmHousing farmHousing) {
		return NonNullList.create();
	}

	/**
	 * Tries to cultivate blocks starting at the given position.
	 *
	 * @param level       The level containing the farm.
	 * @param farmHousing The farm using this logic.
	 * @param pos         The starting position.
	 * @param direction   The direction of extension.
	 * @param extent      The number of additional blocks to cultivate.
	 * @return {@code true} if any block was cultivated.
	 */
	default boolean cultivate(Level level, IFarmHousing farmHousing, BlockPos pos,
			FarmDirection direction, int extent) {
		return false;
	}

	/**
	 * Tries to harvest blocks starting at the given position.
	 *
	 * @deprecated Use {@link #harvest(Level, IFarmHousing, BlockPos, FarmDirection, int)}.
	 */
	@Deprecated
	default Collection<ICrop> harvest(Level level, BlockPos pos, FarmDirection direction, int extent) {
		return NonNullList.create();
	}

	default Collection<ICrop> harvest(Level level, IFarmHousing farmHousing, BlockPos pos,
			FarmDirection direction, int extent) {
		return harvest(level, pos, direction, extent);
	}

	/**
	 * Returns the properties that created this logic.
	 *
	 * @return The farm properties, or a compatibility instance for older logic.
	 * @since Forestry 5.8
	 */
	default IFarmProperties getProperties() {
		return ForestryAPI.farmRegistry.createFakeInstance(this);
	}

	default boolean isManual() {
		return false;
	}

	/**
	 * @deprecated Farm logic instances now receive their manual state through
	 * their {@link IFarmProperties} configuration.
	 */
	@Deprecated
	default IFarmLogic setManual(boolean manual) {
		return this;
	}

	/**
	 * @deprecated Register soil through
	 * {@link IFarmPropertiesregisterSoil(ItemStack, BlockState, boolean)}.
	 */
	@Deprecated
	default void addSoil(ItemStack resource, BlockState soilState, boolean hasMetaData) {
		// Soil registration is handled by IFarmProperties.
	}

	default String getUnlocalizedName() {
		return "";
	}

	/**
	 * @return A localized, human-readable identifier used in the farm GUI and tooltips.
	 */
	String getName();

	/**
	 * @deprecated Modern Minecraft uses the same texture atlas for blocks and items.
	 */
	@Deprecated
	default ResourceLocation getTextureMap() {
		return TextureAtlas.LOCATION_BLOCKS;
	}

	/**
	 * @return The item stack representing this farm logic in the GUI.
	 */
	ItemStack getIconItemStack();
}