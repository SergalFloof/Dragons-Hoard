
package dragonshoard.arboretum.core.entities;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;

public class ParticleSnow extends TextureSheetParticle {

    public ParticleSnow(
            ClientLevel level,
            double x,
            double y,
            double z,
            SpriteSet sprites) {

        super(level, x, y, z, 0.0D, 0.0D, 0.0D);

        this.setSprite(sprites.get(level.random));

        this.quadSize *= 0.5F;
        this.lifetime = (int) (40.0D / (Math.random() * 0.8D + 0.2D));

        this.xd *= 0.01D;
        this.yd *= -0.4D;
        this.zd *= 0.01D;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public void render(
            com.mojang.blaze3d.vertex.VertexConsumer buffer,
            net.minecraft.client.Camera camera,
            float partialTicks) {

        for (int i = 0; i < 5; i++) {
            super.render(buffer, camera, partialTicks);
        }
    }
}
