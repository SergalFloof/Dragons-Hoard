package forestry.core.render;

import net.minecraft.resources.ResourceLocation;

import forestry.core.config.Constants;

public class ForestryResource extends ResourceLocation {

	public ForestryResource(String path) {
		super(Constants.MOD_ID, path);
	}

}
