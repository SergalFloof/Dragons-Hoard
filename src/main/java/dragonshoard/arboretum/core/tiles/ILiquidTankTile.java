package dragonshoard.arboretum.core.tiles;

import dragonshoard.arboretum.api.core.ILocatable;
import dragonshoard.arboretum.core.fluids.ITankManager;
import net.minecraft.world.level.block.entity.BlockEntity;

public interface ILiquidTankTile extends ILocatable {
	ITankManager getTankManager();

	/**
	 * Marks the block entity data containing this tank as changed.
	 * Multiblock controllers override this to dirty their constituent tiles.
	 */
	default void onTankContentsChanged() {
		if (this instanceof BlockEntity blockEntity) {
			blockEntity.setChanged();
		}
	}
}
