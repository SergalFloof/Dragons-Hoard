package dragonshoard.forestry.api.core.gui;

import dragonshoard.forestry.core.render.ForestryResource;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface IForestryTexture {

    @OnlyIn(Dist.CLIENT)
    ForestryResource getTexture();
}