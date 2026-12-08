
package dragonshoard.binnie.extratrees.core;
/*
import dragonshoard.binnie.extratrees.ExtraTrees;
import dragonshoard.forestry.api.core.gui.IForestryTexture;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.render.ForestryResource;
import dragonshoard.forestry.core.render.ForestryResourceManager;
import dragonshoard.forestry.core.render.ResourceType;

import javax.annotation.Nullable;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public enum ExtraTreeTexture implements IForestryTexture {

    GUI(ResourceType.GUI, "gui");

    private final String texture;
    private final ResourceType type;

    @Nullable
    private ForestryResource resource;

    ExtraTreeTexture(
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
                    		Constants.EXTRA_TREES_MOD_ID,
                            this.type,
                            this.texture
                    );
        }

        return this.resource;
    }
}*/
