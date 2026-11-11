package forestry.api.apiculture;

import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.Item;

import forestry.api.core.IModelManager;

public interface IBeeModelProvider {
	void registerModels(Item item, IModelManager manager);

	ModelResourceLocation getModel(EnumBeeType type);
}