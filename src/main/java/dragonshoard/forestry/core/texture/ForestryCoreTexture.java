package dragonshoard.forestry.core.texture;

import javax.annotation.Nullable;

import dragonshoard.forestry.api.core.gui.ITextureResource;
import dragonshoard.forestry.core.render.ForestryResource;
import dragonshoard.forestry.core.render.ResourceType;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Texture resources shared by the Forestry and migrated Binnie systems.
 */
public enum ForestryCoreTexture implements ITextureResource {

    GUI_BREEDING(ResourceType.GUI, "breeding"),
    GUI_ANALYST(ResourceType.GUI, "guianalyst"),
    GUI_PUNNETT(ResourceType.GUI, "punnett");

    private static final String RESOURCE_MOD_ID = "binniecore";

    private final ResourceType type;
    private final String texture;

    @Nullable
    private ForestryResource resource;

    ForestryCoreTexture(final ResourceType type, final String texture) {
        this.type = type;
        this.texture = texture;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public ForestryResource getTexture() {
        if (this.resource == null) {
            this.resource = new ForestryResource(
                    RESOURCE_MOD_ID,
                    this.type,
                    this.texture + ".png"
            );
        }

        return this.resource;
    }
}
