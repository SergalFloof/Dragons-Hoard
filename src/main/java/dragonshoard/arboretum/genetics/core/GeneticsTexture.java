
package dragonshoard.arboretum.genetics.core;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.gui.IForestryTexture;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.render.ForestryResource;
import dragonshoard.arboretum.core.render.ForestryResourceManager;
import dragonshoard.arboretum.core.render.ForestrySprite;
import dragonshoard.arboretum.core.render.ResourceType;

public enum GeneticsTexture implements IForestryTexture {

    GUI_PROCESS(ResourceType.GUI, "process"),
    GUI_PROCESS_2(ResourceType.GUI, "process2"),
    GUI_PROCESS_3(ResourceType.GUI, "process3");

    public static ForestrySprite dnaIcon;

    private final String texture;
    private final ResourceType type;

    @Nullable
    private ForestryResource resource;

    GeneticsTexture(ResourceType type, String texture) {
        this.texture = texture;
        this.type = type;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public ForestryResource getTexture() {
        if (resource == null) {
            resource = ForestryResourceManager.getInstance()
            		.getPNG(Constants.ASSETS, type, texture);
        }

        return resource;
    }
}
