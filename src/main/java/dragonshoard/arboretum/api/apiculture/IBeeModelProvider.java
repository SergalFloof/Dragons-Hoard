package dragonshoard.arboretum.api.apiculture;

import dragonshoard.arboretum.api.core.IModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.Item;

public interface IBeeModelProvider {
	void registerModels(Item item, IModelManager manager);

	ModelResourceLocation getModel(EnumBeeType type);
}