package dragonshoard.forestry.core.models;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ModelEntry {

    public final ModelResourceLocation modelLocation;
    public final BakedModel model;

    public ModelEntry(ModelResourceLocation modelLocation, BakedModel model) {
        this.modelLocation = modelLocation;
        this.model = model;
    }
}
