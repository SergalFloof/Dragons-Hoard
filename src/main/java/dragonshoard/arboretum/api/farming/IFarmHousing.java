package dragonshoard.arboretum.api.farming;

import dragonshoard.arboretum.api.core.IErrorLogicSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;

public interface IFarmHousing extends IErrorLogicSource, IExtentCache {

	BlockPos getCoords();

	Vec3i getArea();

	Vec3i getOffset();

	/**
	 * @return {@code true} if any work was done, {@code false} otherwise.
	 */
	boolean doWork();

	boolean hasLiquid(FluidStack liquid);

	void removeLiquid(FluidStack liquid);

	/**
	 * Callback for {@link IFarmLogic}s to plant a sapling, seed, germling, or stem.
	 * Removes the appropriate germling from the farm's inventory.
	 *
	 * @deprecated Use {@link #plantGermling(IFarmable, Level, BlockPos, FarmDirection)} instead.
	 */
	@Deprecated
	boolean plantGermling(IFarmable farmable, Level level, BlockPos pos);

	/**
	 * Callback for {@link IFarmLogic}s to plant a sapling, seed, germling, or stem.
	 * Removes the appropriate germling from the farm's inventory.
	 */
	default boolean plantGermling(IFarmable farmable, Level level, BlockPos pos, FarmDirection direction) {
		return plantGermling(farmable, level, pos);
	}

	default boolean isValidPlatform(Level level, BlockPos pos) {
		return false;
	}

	default boolean isSquare() {
		return false;
	}

	default boolean canPlantSoil(boolean manual) {
		return !manual;
	}

	/* INTERACTION WITH HATCHES */
	IFarmInventory getFarmInventory();

	/* LOGIC */
	void setFarmLogic(FarmDirection direction, IFarmLogic logic);

	void resetFarmLogic(FarmDirection direction);

	IFarmLogic getFarmLogic(FarmDirection direction);

	/* GUI */
	int getStoredFertilizerScaled(int scale);

	default void addPendingProduce(ItemStack stack) {
	}

	default BlockPos getFarmCorner(FarmDirection direction) {
		return getCoords();
	}
}