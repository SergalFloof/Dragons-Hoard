package dragonshoard.forestry.core.gui.resource.textures;

import dragonshoard.forestry.core.gui.geometry.Area;
import dragonshoard.forestry.core.gui.geometry.Border;
import dragonshoard.forestry.api.core.gui.IForestryTexture;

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