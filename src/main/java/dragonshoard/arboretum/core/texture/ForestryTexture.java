package dragonshoard.arboretum.core.texture;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.gui.IForestryTexture;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.render.ForestryResource;
import dragonshoard.arboretum.core.render.ForestryResourceManager;
import dragonshoard.arboretum.core.render.ResourceType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public enum ForestryTexture implements IForestryTexture {

    GUI(ResourceType.GUI, "gui");

    private final String texture;
    private final ResourceType type;

    @Nullable
    private ForestryResource resource;

    ForestryTexture(
            final ResourceType type,
            final String texture
    ) {
        this.texture = texture;
        this.type = type;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public ForestryResource getTexture() {
        if (this.resource == null) {
            this.resource = ForestryResourceManager.getInstance()
                    .getPNG(
                            Constants.ASSETS,
                            this.type,
                            this.texture
                    );
        }

        return this.resource;
    }
}