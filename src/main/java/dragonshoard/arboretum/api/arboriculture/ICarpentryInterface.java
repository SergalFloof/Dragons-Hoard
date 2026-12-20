package dragonshoard.arboretum.api.arboriculture;

import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.design.IDesignMaterial;

public interface ICarpentryInterface {
	boolean registerCarpentryWood(final int index, final IDesignMaterial material);

	int getCarpentryWoodIndex(final IDesignMaterial material);

	IDesignMaterial getWoodMaterial(final int p0);


	@Nullable
	IDesignMaterial getWoodMaterial(final ItemStack stack);


}
