package dragonshoard.arboretum.core.gui.resource.stylesheet;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.gui.IForestryTexture;
import dragonshoard.arboretum.core.render.ForestryResource;
import dragonshoard.arboretum.core.render.ResourceType;

class ParsedTextureSheet implements IForestryTexture {
    private final String modid;
    private final String path;

    @Nullable
    private ForestryResource resource;

    public ParsedTextureSheet(final String modid, final String path) {
        this.modid = modid;
        this.path = path;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public ForestryResource getTexture() {
        if (resource == null) {
            resource = new ForestryResource(
                    this.modid,
                    ResourceType.GUI,
                    this.path
            );
        }

        return resource;
    }
}