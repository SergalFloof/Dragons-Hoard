
package dragonshoard.forestry.api.core.gui;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.core.render.ForestryResource;

public interface ITextureResource {

    @OnlyIn(Dist.CLIENT)
    ForestryResource getTexture();
}
