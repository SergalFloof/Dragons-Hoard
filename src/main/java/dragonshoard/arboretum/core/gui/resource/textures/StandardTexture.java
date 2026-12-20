package dragonshoard.arboretum.core.gui.resource.textures;

import dragonshoard.arboretum.api.core.gui.IForestryTexture;
import dragonshoard.arboretum.core.gui.geometry.Area;
import dragonshoard.arboretum.core.gui.geometry.Border;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class StandardTexture extends Texture {

    public StandardTexture(
            final int u,
            final int v,
            final int w,
            final int h,
            final IForestryTexture textureFile
    ) {
        this(u, v, w, h, 0, textureFile);
    }

    public StandardTexture(
            final int u,
            final int v,
            final int w,
            final int h,
            final int padding,
            final IForestryTexture textureFile
    ) {
        super(
                new Area(u, v, w, h),
                Border.ZERO,
                new Border(padding),
                textureFile
        );
    }

    @OnlyIn(Dist.CLIENT)
    public ResourceLocation getTexture() {
        return this.getResourceLocation();
    }
}