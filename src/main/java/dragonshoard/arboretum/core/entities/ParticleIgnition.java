
package dragonshoard.arboretum.core.entities;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;

public class ParticleIgnition extends TextureSheetParticle {

    private final float ignitionParticleScale;

    public ParticleIgnition(
            ClientLevel level,
            double x,
            double y,
            double z,
            SpriteSet sprites) {

        super(level, x, y, z, 0.0D, 0.0D, 0.0D);

        this.xd *= 0.8D;
        this.yd *= 0.8D;
        this.zd *= 0.8D;
        this.yd = this.random.nextFloat() * 0.4F + 0.05F;

        this.rCol = 1.0F;
        this.gCol = 1.0F;
        this.bCol = 1.0F;

        this.quadSize *= this.random.nextFloat() / 2.0F + 0.3F;
        this.ignitionParticleScale = this.quadSize;

        this.lifetime = (int) (16.0D
                / (Math.random() * 0.8D + 0.2D));

        this.setSpriteFromAge(sprites);
        this.hasPhysics = true;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }

        float ageProgress = (float) this.age / (float) this.lifetime;

        if (this.random.nextFloat() > ageProgress * 2.0F) {
            this.level.addParticle(
                    ParticleTypes.SMOKE,
                    this.x,
                    this.y,
                    this.z,
                    this.xd,
                    this.yd,
                    this.zd
            );
        }

        this.yd -= 0.03D;
        this.move(this.xd, this.yd, this.zd);

        this.xd *= 0.999D;
        this.yd *= 0.999D;
        this.zd *= 0.999D;

        if (this.onGround) {
            this.xd *= 0.7D;
            this.zd *= 0.7D;
        }
    }


@Override
public void render(
        com.mojang.blaze3d.vertex.VertexConsumer vertexConsumer,
        net.minecraft.client.Camera camera,
        float partialTick) {

    float progress = (this.age + partialTick) / this.lifetime;
    this.quadSize = this.ignitionParticleScale
            * (1.0F - progress * progress);

    super.render(vertexConsumer, camera, partialTick);
}


    @Override
    public int getLightColor(float partialTick) {
        int packedLight = super.getLightColor(partialTick);
        int skyLight = packedLight >> 16 & 255;
        return 240 | skyLight << 16;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }
}
