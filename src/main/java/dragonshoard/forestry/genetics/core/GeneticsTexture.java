
package dragonshoard.forestry.genetics.core;

import dragonshoard.forestry.api.core.gui.IForestryTexture;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.render.ForestryResource;
import dragonshoard.forestry.core.render.ForestryResourceManager;
import dragonshoard.forestry.core.render.ForestrySprite;
import dragonshoard.forestry.core.render.ResourceType;
import dragonshoard.forestry.genetics.Genetics;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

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
                    .getPNG(Constants.GENETICS_MOD_ID, type, texture);
        }

        return resource;
    }
}
