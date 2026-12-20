
package dragonshoard.arboretum.apiculture.entities;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public class ParticleBeeRoundTrip extends TextureSheetParticle {

    private final Vec3 origin;
    private final Vec3 destination;

    public ParticleBeeRoundTrip(
            ClientLevel level,
            double x,
            double y,
            double z,
            BlockPos destination,
            int color,
            SpriteSet sprites) {

        super(level, x, y, z, 0.0D, 0.0D, 0.0D);

        this.origin = new Vec3(x, y, z);
        this.destination = new Vec3(
                destination.getX() + 0.5D,
                destination.getY() + 0.5D,
                destination.getZ() + 0.5D
        );

        this.setSpriteFromAge(sprites);

        this.xd = (this.destination.x - this.x) * 0.02D
                + 0.1D * this.random.nextFloat();
        this.yd = (this.destination.y - this.y) * 0.015D
                + 0.1D * this.random.nextFloat();
        this.zd = (this.destination.z - this.z) * 0.02D
                + 0.1D * this.random.nextFloat();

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
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        this.move(this.xd, this.yd, this.zd);

        if (this.age == this.lifetime / 2) {
            this.xd = (this.origin.x - this.x) * 0.03D
                    + 0.1D * this.random.nextFloat();
            this.yd = (this.origin.y - this.y) * 0.03D
                    + 0.1D * this.random.nextFloat();
            this.zd = (this.origin.z - this.z) * 0.03D
                    + 0.1D * this.random.nextFloat();
        }

        if (this.age < this.lifetime * 0.25D) {
            // Venture out.
            this.xd *= 0.92D + 0.2D * this.random.nextFloat();
            this.yd = (this.yd
                    + 0.3D * (-0.5D + this.random.nextFloat())) / 2.0D;
            this.zd *= 0.92D + 0.2D * this.random.nextFloat();

        } else if (this.age < this.lifetime * 0.5D) {
            // Get to the flower destination.
            this.xd = (this.destination.x - this.x) * 0.03D;
            this.yd = (this.destination.y - this.y) * 0.1D;
            this.yd = (this.yd
                    + 0.2D * (-0.5D + this.random.nextFloat())) / 2.0D;
            this.zd = (this.destination.z - this.z) * 0.03D;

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
