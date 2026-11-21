
package dragonshoard.forestry.core.texture;

import javax.annotation.Nullable;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.api.core.gui.IForestryTexture;
import dragonshoard.forestry.core.render.ForestryResource;
import dragonshoard.forestry.core.render.ResourceType;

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
                    Constants.CORE_MOD_ID,
                    type,
                    texture + ".png"
            );
        }

        return resource;
    }
}
