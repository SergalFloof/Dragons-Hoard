package dragonshoard.arboretum.api.core.genetics;

import net.minecraft.world.item.ItemStack;

public interface IItemAnalysable {
	boolean isAnalysed(ItemStack stack);

	ItemStack analyse(ItemStack stack);

	@Deprecated
	float getAnalyseTimeMult(ItemStack stack);
}
