
package dragonshoard.forestry.genetics.machine.genepool;

import dragonshoard.forestry.core.machines.IMachine;
import dragonshoard.forestry.core.machines.MachineComponent;
import dragonshoard.forestry.core.machines.component.IRender;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class GenepoolFX extends MachineComponent implements IRender.DisplayTick {

    public GenepoolFX(final IMachine machine) {
        super(machine);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void onDisplayTick(Level level, BlockPos pos, RandomSource random) {
        if (!this.getUtil().getProcess().isInProgress()) {
            return;
        }

        if (level instanceof ClientLevel clientLevel) {
            Particle particle = new GenepoolParticle(clientLevel, pos, random);
            Minecraft.getInstance().particleEngine.add(particle);
        }
    }

    @OnlyIn(Dist.CLIENT)
    private static class GenepoolParticle extends Particle {

        public GenepoolParticle(ClientLevel level, BlockPos pos, RandomSource random) {
            super(
                    level,
                    pos.getX() + 0.3 + random.nextDouble() * 0.4,
                    pos.getY() + 1,
                    pos.getZ() + 0.3 + random.nextDouble() * 0.4,
                    0.0,
                    0.0,
                    0.0
            );

            this.xd = 0.0;
            this.zd = 0.0;
            this.yd = this.random.nextFloat() * 0.01;

            this.lifetime = 25;
            this.gravity = 0.0F;
            this.hasPhysics = true;

            this.setColor(
                    0.4F + 0.6F * this.random.nextFloat(),
                    0.6F * this.random.nextFloat(),
                    0.6F + 0.4F * this.random.nextFloat()
            );
        }

        @Override
        public void tick() {
            super.tick();

            this.setAlpha((float) Math.cos(
                    1.57 * this.age / this.lifetime
            ));
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
        }
    }
}
