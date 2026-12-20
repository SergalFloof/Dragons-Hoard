package dragonshoard.arboretum.api.genetics;

import net.minecraft.world.item.ItemStack;

public interface IGeneticAnalyzerProvider {

	ItemStack getSpecimen(int index);

	boolean onUpdateSelected();

	void onSelection(int index, boolean changed);

	int getSelectedSlot(int index);

	int getSlotCount();

	int getFirstSlot();
}
