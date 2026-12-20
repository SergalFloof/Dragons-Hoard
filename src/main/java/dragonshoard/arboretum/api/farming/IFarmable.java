package dragonshoard.arboretum.api.farming;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * IFarmable describes a crop or other harvestable object and can be used
 * to inspect item stacks and blocks for matches.
 */
public interface IFarmable {

	/**
	 * @return {@code true} if the block at the given location is an immature,
	 * non-harvestable sapling for this type.
	 * @deprecated Use {@link #isSaplingAt(Level, BlockPos, BlockState)} instead.
	 */
	@Deprecated
	default boolean isSaplingAt(Level level, BlockPos pos) {
		return false;
	}

	/**
	 * @return {@code true} if the block at the given location is an immature,
	 * non-harvestable sapling for this type.
	 */
	default boolean isSaplingAt(Level level, BlockPos pos, BlockState blockState) {
		return isSaplingAt(level, pos);
	}

	/**
	 * @return The {@link ICrop} if the block at the given location is a mature,
	 * harvestable crop, or {@code null} otherwise.
	 */
	@Nullable
	ICrop getCropAt(Level level, BlockPos pos, BlockState blockState);

	/**
	 * @return {@code true} if the item is a valid germling, such as a plantable
	 * sapling or seed, for this type.
	 */
	boolean isGermling(ItemStack itemstack);

	default void addInformation(IFarmableInfo info) {
	}

	/**
	 * @return {@code true} if the item can drop from this type without being
	 * harvested as a crop, such as an apple or sapling from decaying leaves.
	 */
	default boolean isWindfall(ItemStack itemstack) {
		return false;
	}

	/**
	 * Plants a sapling by modifying the level. The {@link IFarmLogic} should
	 * have verified that the location is valid. Called by the
	 * {@link IFarmHousing}, which handles resources.
	 *
	 * @return {@code true} on success, {@code false} otherwise.
	 */
	boolean plantSaplingAt(Player player, ItemStack germling, Level level, BlockPos pos);
}