package dragonshoard.arboretum.api.arboriculture;

import dragonshoard.arboretum.api.core.IModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.Item;

/**
 * Provides icons for saplings, pollen, etc.
 * You must implement this yourself to use TreeManager.treeFactory.createSpecies().
 * There is no default implementation because every sapling has a unique icon.
 */
public interface IGermlingModelProvider {
	void registerModels(Item item, IModelManager manager, EnumGermlingType type);

	ModelResourceLocation getModel(EnumGermlingType type);

	/**
	 * Provides color for sapling. See {@link ILeafSpriteProvider} for pollen color.
	 *
	 * @param type       the germling type to render
	 * @param renderPass render pass of rendering
	 * @return sapling color for render pass
	 */
	int getSpriteColor(EnumGermlingType type, int renderPass);
}