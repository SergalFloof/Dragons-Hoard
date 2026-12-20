package dragonshoard.arboretum.api.arboriculture;

import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.ItemStack;

public interface IWoodItemMeshDefinition {

	ModelResourceLocation getDefaultModelLocation(ItemStack stack);
}