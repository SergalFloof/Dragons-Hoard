package dragonshoard.forestry.api.farming;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * @since Forestry 5.8
 */
public interface ISoil {

	ItemStack getResource();

	BlockState getSoilState();

	boolean hasMetaData();
}