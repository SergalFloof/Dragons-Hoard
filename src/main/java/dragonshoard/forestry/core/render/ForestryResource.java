
package dragonshoard.forestry.core.render;

import net.minecraft.resources.ResourceLocation;

import dragonshoard.forestry.core.config.Constants;

public class ForestryResource extends ResourceLocation {

    public ForestryResource(String path) {
        super(Constants.MOD_ID, path);
    }

    public ForestryResource(String modId, ResourceType type, String path) {
        super(modId, getPath(type, path));
    }

    private static String getPath(ResourceType type, String path) {
        if (path.endsWith(".png")) {
            return "textures/" + type + "/" + path;
        }

        return type + "/" + path;
    }

    public ResourceLocation getResourceLocation() {
        return this;
    }
}
