
package dragonshoard.arboretum.core.entities;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;

public class ParticleHoneydust extends TextureSheetParticle {

    public ParticleHoneydust(
            ClientLevel level,
            double x,
            double y,
            double z,
            double velocityX,
            double velocityY,
            double velocityZ) {

        super(level, x, y, z, velocityX, velocityY, velocityZ);

        this.rCol = 0.9F + this.random.nextFloat() * 0.1F;
        this.gCol = 0.75F + this.random.nextFloat() * 0.2F;
        this.bCol = this.random.nextFloat() * 0.2F;

        this.quadSize = 0.1F;
        this.lifetime = 20;
    }

    public ParticleHoneydust(
            ClientLevel level,
            double x,
            double y,
            double z,
            double velocityX,
            double velocityY,
            double velocityZ,
            SpriteSet sprites) {

        this(level, x, y, z, velocityX, velocityY, velocityZ);
        this.setSpriteFromAge(sprites);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }
}
