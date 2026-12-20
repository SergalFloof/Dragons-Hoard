package dragonshoard.arboretum.core.gui.resource.textures;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.gui.IForestryTexture;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.render.ForestryResource;
import dragonshoard.arboretum.core.render.ResourceType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public enum CraftGUITextureSheet implements IForestryTexture {
    CONTROLS("controls"),
    PANEL("panels"),
    SLOTS("slots");

    private final String name;

    @Nullable
    private ForestryResource resource;

    CraftGUITextureSheet(final String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return this.name;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public ForestryResource getTexture() {
        if (this.resource == null) {
            this.resource = new ForestryResource(
                    Constants.MOD_ID,
                    ResourceType.GUI,
                    "craftgui-" + this.name + ".png"
            );
        }

        return this.resource;
    }
}