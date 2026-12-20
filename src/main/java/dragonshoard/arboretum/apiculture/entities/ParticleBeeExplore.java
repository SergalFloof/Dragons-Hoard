
package dragonshoard.arboretum.apiculture.entities;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public class ParticleBeeExplore extends TextureSheetParticle {

    private final Vec3 origin;

    public ParticleBeeExplore(
            ClientLevel level,
            double x,
            double y,
            double z,
            BlockPos destination,
            int color,
            SpriteSet sprites) {

        super(level, x, y, z, 0.0D, 0.0D, 0.0D);

        this.origin = new Vec3(x, y, z);

        this.setSpriteFromAge(sprites);

        this.xd = (destination.getX() + 0.5D - this.x) * 0.015D;
        this.yd = (destination.getY() + 0.5D - this.y) * 0.015D;
        this.zd = (destination.getZ() + 0.5D - this.z) * 0.015D;

        this.rCol = ((color >> 16) & 255) / 255.0F;
        this.gCol = ((color >> 8) & 255) / 255.0F;
        this.bCol = (color & 255) / 255.0F;

        this.setSize(0.1F, 0.1F);
        this.quadSize *= 0.2F;

        this.lifetime = (int) (80.0D
                / (Math.random() * 0.8D + 0.2D));

        this.xd *= 0.9D;
        this.yd *= 0.015D;
        this.zd *= 0.9D;

        // The original particle bypassed collision calculations.
        this.hasPhysics = false;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        this.move(this.xd, this.yd, this.zd);

        if (this.age == this.lifetime / 2) {
            this.xd = (this.origin.x - this.x) * 0.03D;
            this.yd = (this.origin.y - this.y) * 0.03D;
            this.zd = (this.origin.z - this.z) * 0.03D;
        }

        if (this.age < this.lifetime * 0.25D) {
            // Venture outward.
            this.xd *= 0.92D + 0.3D * this.random.nextFloat();
            this.yd = (this.yd
                    + 0.3D * (-0.5D + this.random.nextFloat())) / 2.0D;
            this.zd *= 0.92D + 0.3D * this.random.nextFloat();

        } else if (this.age < this.lifetime * 0.5D) {
            // Slow down.
            this.xd *= 0.75D + 0.3D * this.random.nextFloat();
            this.yd = (this.yd
                    + 0.3D * (-0.5D + this.random.nextFloat())) / 2.0D;
            this.zd *= 0.75D + 0.3D * this.random.nextFloat();

        } else if (this.age < this.lifetime * 0.75D) {
            // Venture back.
            this.xd *= 0.95D;
            this.yd = (this.origin.y - this.y) * 0.03D;
            this.yd = (this.yd
                    + 0.2D * (-0.5D + this.random.nextFloat())) / 2.0D;
            this.zd *= 0.95D;

        } else {
            // Return to the origin.
            this.xd = (this.origin.x - this.x) * 0.03D;
            this.yd = (this.origin.y - this.y) * 0.03D;
            this.yd = (this.yd
                    + 0.2D * (-0.5D + this.random.nextFloat())) / 2.0D;
            this.zd = (this.origin.z - this.z) * 0.03D;
        }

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
