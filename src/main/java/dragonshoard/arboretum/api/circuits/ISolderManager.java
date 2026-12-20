package dragonshoard.arboretum.api.circuits;

import net.minecraft.world.item.ItemStack;

public interface ISolderManager {

	void addRecipe(ICircuitLayout layout, ItemStack resource, ICircuit circuit);

}
