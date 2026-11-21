package dragonshoard.binnie.core.texture;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.binnie.core.BinnieCore;
import dragonshoard.forestry.core.render.ForestryResource;
import dragonshoard.binnie.core.resource.IForestryTexture;
import dragonshoard.binnie.core.resource.ResourceType;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

public enum ForestryCoreTexture implements IForestryTexture {

    GUI_BREEDING(ResourceType.GUI, "breeding"),
    GUI_ANALYST(ResourceType.GUI, "guianalyst"),
    GUI_PUNNETT(ResourceType.GUI, "punnett");

    private final String texture;
    private final ResourceType type;

    @OnlyIn(Dist.CLIENT)
    @Nullable
    private BinnieResource resource;

    ForestryCoreTexture(final ResourceType base, final String texture) {
        this.texture = texture;
        this.type = base;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public BinnieResource getTexture() {
        if (resource == null) {
            resource = Binnie.RESOURCE.getPNG(
                BinnieCore.getInstance(),
                this.type,
                this.texture
            );
        }

        return resource;
    }
}