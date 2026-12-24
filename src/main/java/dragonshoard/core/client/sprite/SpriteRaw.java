
package dragonshoard.core.client.sprite;

import dragonshoard.api.core.render.ISprite;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SpriteRaw implements ISprite {

    public final ResourceLocation location;
    public final double uMin;
    public final double vMin;
    public final double width;
    public final double height;

    public SpriteRaw(
            ResourceLocation location,
            double xMin,
            double yMin,
            double width,
            double height,
            double textureSize
    ) {
        this.location = location;
        this.uMin = xMin / textureSize;
        this.vMin = yMin / textureSize;
        this.width = width / textureSize;
        this.height = height / textureSize;
    }

    public SpriteRaw(
            ResourceLocation location,
            double xMin,
            double yMin,
            double width,
            double height
    ) {
        this.location = location;
        this.uMin = xMin;
        this.vMin = yMin;
        this.width = width;
        this.height = height;
    }

    @Override
    public void bindTexture() {
        RenderSystem.setShaderTexture(0, location);
    }

    @Override
    public double getInterpU(double u) {
        return uMin + u * width;
    }

    @Override
    public double getInterpV(double v) {
        return vMin + v * height;
    }
}
