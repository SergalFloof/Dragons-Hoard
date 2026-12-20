
package dragonshoard.arboretum.core.entities;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public class ParticleColoredDripParticle extends TextureSheetParticle {

    /**
     * The height of the current bob.
     */
    private int bobTimer;

    private final SpriteSet sprites;

    public ParticleColoredDripParticle(
            ClientLevel level,
            double x,
            double y,
            double z,
            float red,
            float green,
            float blue,
            SpriteSet sprites) {

        super(level, x, y, z, 0.0D, 0.0D, 0.0D);

        this.sprites = sprites;

        this.xd = 0.0D;
        this.yd = 0.0D;
        this.zd = 0.0D;

        this.rCol = red;
        this.gCol = green;
        this.bCol = blue;

        this.setSprite(sprites.get(1, 3));
        this.setSize(0.01F, 0.01F);

        this.gravity = 0.06F;
        this.bobTimer = 40;
        this.lifetime = (int) (64.0D / (Math.random() * 0.8D + 0.2D));
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        this.yd -= this.gravity;

        if (this.bobTimer-- > 0) {
            this.xd *= 0.02D;
            this.yd *= 0.02D;
            this.zd *= 0.02D;

            this.setSprite(sprites.get(1, 3));
        } else {
            this.setSprite(sprites.get(0, 3));
        }

        this.move(this.xd, this.yd, this.zd);

        this.xd *= 0.9800000190734863D;
        this.yd *= 0.9800000190734863D;
        this.zd *= 0.9800000190734863D;

        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }

        if (this.onGround) {
            this.setSprite(sprites.get(2, 3));

            this.xd *= 0.699999988079071D;
            this.zd *= 0.699999988079071D;
        }

        BlockPos blockPos = BlockPos.containing(this.x, this.y, this.z);
        BlockState blockState = this.level.getBlockState(blockPos);

        FluidState fluidState = blockState.getFluidState();

        if (blockState.blocksMotion()) {
            this.remove();
            return;
        }

        if (!fluidState.isEmpty()) {
            double fluidSurface = blockPos.getY()
                    + fluidState.getHeight(this.level, blockPos);

            if (this.y < fluidSurface) {
                this.remove();
            }
        }
    }

    @Override
    public net.minecraft.client.particle.ParticleRenderType getRenderType() {
        return net.minecraft.client.particle.ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }
}
