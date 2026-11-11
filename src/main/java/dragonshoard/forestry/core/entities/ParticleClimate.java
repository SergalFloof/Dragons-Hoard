
package dragonshoard.forestry.core.entities;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;

import dragonshoard.forestry.core.utils.ColourUtil;

public class ParticleClimate extends TextureSheetParticle {

    public ParticleClimate(
            ClientLevel level,
            double x,
            double y,
            double z,
            SpriteSet sprites) {
        this(level, x, y, z, 0x37485a, sprites);
    }

    public ParticleClimate(
            ClientLevel level,
            double x,
            double y,
            double z,
            int color,
            SpriteSet sprites) {

        super(level, x, y, z, 0.0D, 0.0D, 0.0D);

        this.setSpriteFromAge(sprites);

        this.rCol = ColourUtil.getRedAsFloat(color);
        this.gCol = ColourUtil.getGreenAsFloat(color);
        this.bCol = ColourUtil.getBlueAsFloat(color);

        this.quadSize = 0.1F;
        this.lifetime = 20;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }
}
