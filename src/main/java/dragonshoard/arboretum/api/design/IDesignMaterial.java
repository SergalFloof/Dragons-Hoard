package dragonshoard.arboretum.api.design;

import net.minecraft.world.item.ItemStack;

public interface IDesignMaterial {
	ItemStack getStack();

	ItemStack getStack(boolean fireproof);

	String getDesignMaterialName();

	int getColour();
}
