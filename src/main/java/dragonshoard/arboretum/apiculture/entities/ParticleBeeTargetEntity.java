
package dragonshoard.arboretum.apiculture.entities;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class ParticleBeeTargetEntity extends TextureSheetParticle {

    private final Vec3 origin;
    private final Entity target;

    public ParticleBeeTargetEntity(
            ClientLevel level,
            double x,
            double y,
            double z,
            Entity target,
            int color,
            SpriteSet sprites) {

        super(level, x, y, z, 0.0D, 0.0D, 0.0D);

        this.origin = new Vec3(x, y, z);
        this.target = target;

        this.setSpriteFromAge(sprites);

        this.rCol = ((color >> 16) & 0xFF) / 255.0F;
        this.gCol = ((color >> 8) & 0xFF) / 255.0F;
        this.bCol = (color & 0xFF) / 255.0F;

        this.setSize(0.1F, 0.1F);
        this.quadSize *= 0.2F;

        this.lifetime = (int) (80.0D / (Math.random() * 0.8D + 0.2D));

        this.xd = (target.getX() - this.x) * 0.0135D;
        this.yd = (target.getY() + target.getBbHeight() * 0.8D - this.y) * 0.0135D;
        this.zd = (target.getZ() - this.z) * 0.0135D;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        if (!this.target.isAlive()) {
            this.remove();
            return;
        }

        if (this.age < this.lifetime * 0.5D) {
            // Fly around the target.
            this.xd = (this.target.getX() - this.x) * 0.09D;
            this.xd = (this.xd + 0.2D * (-0.5D + this.random.nextFloat())) / 2.0D;

            this.yd = (this.target.getY()
                    + this.target.getBbHeight() * 0.8D - this.y) * 0.03D;
            this.yd = (this.yd + 0.4D * (-0.5D + this.random.nextFloat())) / 4.0D;

            this.zd = (this.target.getZ() - this.z) * 0.09D;
            this.zd = (this.zd + 0.2D * (-0.5D + this.random.nextFloat())) / 2.0D;
        } else if (this.age < this.lifetime * 0.75D) {
            // Begin moving back toward the origin.
            this.xd *= 0.95D;
            this.yd = (this.origin.y - this.y) * 0.03D;
            this.yd = (this.yd + 0.2D * (-0.5D + this.random.nextFloat())) / 2.0D;
            this.zd *= 0.95D;
        } else {
            // Return to the origin.
            this.xd = (this.origin.x - this.x) * 0.03D;
            this.yd = (this.origin.y - this.y) * 0.03D;
            this.yd = (this.yd + 0.2D * (-0.5D + this.random.nextFloat())) / 2.0D;
            this.zd = (this.origin.z - this.z) * 0.03D;
        }

        this.move(this.xd, this.yd, this.zd);

        if (++this.age >= this.lifetime) {
            this.remove();
        }
    }

    @Override
    public int getLightColor(float partialTick) {
        return LightTexture.FULL_BRIGHT;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
