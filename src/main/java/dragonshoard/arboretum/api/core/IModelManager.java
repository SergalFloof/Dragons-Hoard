package dragonshoard.arboretum.api.core;

import net.minecraft.client.renderer.ItemModelShaper;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.Item;

/**
 * @deprecated Not needed in the API.
 */
@Deprecated
public interface IModelManager {

	void registerItemModel(Item item, int meta, String modifier, String identifier);

	void registerItemModel(Item item, int meta, String identifier);

	void registerItemModel(Item item, int meta);

	ModelResourceLocation getModelLocation(Item item);

	ModelResourceLocation getModelLocation(String identifier);

	ModelResourceLocation getModelLocation(String modID, String identifier);

	void registerItemModel(Item item, ItemModelShaper definition);

}