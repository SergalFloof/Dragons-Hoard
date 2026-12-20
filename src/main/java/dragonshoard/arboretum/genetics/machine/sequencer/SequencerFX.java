
package dragonshoard.arboretum.genetics.machine.sequencer;

import dragonshoard.arboretum.core.machines.IMachine;
import dragonshoard.arboretum.core.machines.MachineComponent;
import dragonshoard.arboretum.core.machines.component.IRender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class SequencerFX extends MachineComponent
        implements IRender.RandomDisplayTick, IRender.DisplayTick {

    public SequencerFX(final IMachine machine) {
        super(machine);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void onRandomDisplayTick(
            final Level level,
            final BlockPos pos,
            final RandomSource random
    ) {
        if (!this.getUtil().getProcess().isInProgress()) {
            return;
        }

        if (!(level instanceof ClientLevel clientLevel)) {
            return;
        }

        Minecraft.getInstance().particleEngine.add(
                new SequencerParticleRandomTick(clientLevel, pos, random)
        );
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void onDisplayTick(
            final Level level,
            final BlockPos pos,
            final RandomSource random
    ) {
        if (!this.getUtil().getProcess().isInProgress()) {
            return;
        }

        if (!(level instanceof ClientLevel clientLevel)) {
            return;
        }

        if (level.getGameTime() % 16L == 0L) {
            Minecraft.getInstance().particleEngine.add(
                    new SequencerParticle(clientLevel, pos)
            );
        }
    }

    @OnlyIn(Dist.CLIENT)
    private static class SequencerParticleRandomTick
            extends TextureSheetParticle {

        private final double axisX;
        private final double axisZ;
        private double angle;

        public SequencerParticleRandomTick(
                final ClientLevel level,
                final BlockPos pos,
                final RandomSource random
        ) {
            super(
                    level,
                    pos.getX() + 0.5,
                    pos.getY() + 1.2 + random.nextDouble() * 0.2,
                    pos.getZ() + 0.5
            );

            this.axisX = this.x;
            this.axisZ = this.z;
            this.angle = random.nextDouble() * 2.0 * Math.PI;

            this.xd = 0.0;
            this.yd = 0.0;
            this.zd = 0.0;

            this.lifetime = 200;
            this.gravity = 0.0F;
            this.hasPhysics = true;

            this.setColor(
                    0.6F + random.nextFloat() * 0.2F,
                    1.0F,
                    0.8F * random.nextFloat() * 0.2F
            );

            // Use a sequencer sprite for the particle sheet.
            this.setSprite(Sequencer.fxSeqA.getSprite());

            this.tick();
        }

        @Override
        public void tick() {
            super.tick();

            this.angle += 0.03;

            this.setPos(
                    this.axisX + 0.4 * Math.sin(this.angle),
                    this.y,
                    this.axisZ + 0.4 * Math.cos(this.angle)
            );

            this.yd = 0.0;

            this.setAlpha(
                    (float) Math.sin(
                            Math.PI * this.age / this.lifetime
                    )
            );
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }
    }

    @OnlyIn(Dist.CLIENT)
    private static class SequencerParticle extends TextureSheetParticle {

        private static final dragonshoard.arboretum.core.render.ForestrySprite[] SPRITES = {
                Sequencer.fxSeqA,
                Sequencer.fxSeqG,
                Sequencer.fxSeqC,
                Sequencer.fxSeqT
        };

        public SequencerParticle(
                final ClientLevel level,
                final BlockPos pos
        ) {
            super(
                    level,
                    pos.getX() + 0.5,
                    pos.getY() + 1.0,
                    pos.getZ() + 0.5
            );

            this.xd = 0.0;
            this.zd = 0.0;
            this.yd = 0.012;

            this.lifetime = 50;
            this.gravity = 0.0F;
            this.hasPhysics = true;
            this.quadSize = 2.0F;

            this.setSprite(
                    SPRITES[this.random.nextInt(SPRITES.length)].getSprite()
            );
        }

        @Override
        public void tick() {
            super.tick();

            this.yd = 0.012;

            if (this.age > 40) {
                this.setAlpha((50.0F - this.age) / 10.0F);
            }
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }
    }
}
