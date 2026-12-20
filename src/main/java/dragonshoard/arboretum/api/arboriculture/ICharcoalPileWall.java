package dragonshoard.arboretum.api.arboriculture;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public interface ICharcoalPileWall {

	int getCharcoalAmount();

	boolean matches(BlockState state);

	@Deprecated
	default NonNullList<ItemStack> getDisplyItems() {
		return getDisplayItems();
	}

	NonNullList<ItemStack> getDisplayItems();
}