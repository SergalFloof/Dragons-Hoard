package dragonshoard.binnie.extratrees.api;

import dragonshoard.binnie.design.api.IDesignMaterial;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public interface ICarpentryInterface {
	boolean registerCarpentryWood(final int index, final IDesignMaterial material);

	int getCarpentryWoodIndex(final IDesignMaterial material);

	IDesignMaterial getWoodMaterial(final int p0);


	@Nullable
	IDesignMaterial getWoodMaterial(final ItemStack stack);


}
