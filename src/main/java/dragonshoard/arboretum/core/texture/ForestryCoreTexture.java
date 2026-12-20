
package dragonshoard.arboretum.core.texture;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.gui.IForestryTexture;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.render.ForestryResource;
import dragonshoard.arboretum.core.render.ResourceType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Texture resources shared by Forestry and the migrated Binnie systems.
 */
public enum ForestryCoreTexture implements IForestryTexture {

    GUI_BREEDING(ResourceType.GUI, "breeding"),
    GUI_ANALYST(ResourceType.GUI, "guianalyst"),
    GUI_PUNNETT(ResourceType.GUI, "punnett");

    private final ResourceType type;
    private final String texture;

    @Nullable
    private ForestryResource resource;

    ForestryCoreTexture(ResourceType type, String texture) {
        this.type = type;
        this.texture = texture;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public ForestryResource getTexture() {
        if (resource == null) {
            resource = new ForestryResource(
                    Constants.ASSETS,
                    type,
                    texture + ".png"
            );
        }

        return resource;
    }
}
