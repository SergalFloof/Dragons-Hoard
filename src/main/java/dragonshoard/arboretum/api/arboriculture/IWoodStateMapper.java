package dragonshoard.arboretum.api.arboriculture;

import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

public interface IWoodStateMapper {

	ModelResourceLocation getModelLocation(BlockState state);

	ModelResourceLocation getDefaultModelResourceLocation(BlockState state);
}