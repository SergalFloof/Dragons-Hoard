
package dragonshoard.arboretum.api.core.gui;

import dragonshoard.arboretum.core.render.ForestryResource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface ITextureResource {

    @OnlyIn(Dist.CLIENT)
    ForestryResource getTexture();
}
