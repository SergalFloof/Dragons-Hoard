
package dragonshoard.arboretum.core.render;

import dragonshoard.arboretum.core.config.Constants;
import net.minecraft.resources.ResourceLocation;

public class ForestryResource extends ResourceLocation {

    public ForestryResource(String path) {
        super(Constants.ASSETS, path);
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
