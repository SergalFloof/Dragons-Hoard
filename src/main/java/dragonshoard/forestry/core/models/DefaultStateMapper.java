package dragonshoard.forestry.core.models;

import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;


public class DefaultStateMapper {
    private final ResourceLocation resourceLocation;

    public DefaultStateMapper(ResourceLocation resourceLocation) {
        this.resourceLocation = resourceLocation;
    }

    public ModelResourceLocation getModelResourceLocation(BlockState state) {
        return new ModelResourceLocation(resourceLocation, "normal");
    }
}