
package dragonshoard.arboretum.genetics.machine.isolator;

import dragonshoard.arboretum.core.machines.IMachine;
import dragonshoard.arboretum.core.machines.MachineComponent;
import dragonshoard.arboretum.core.machines.component.IRender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class IsolatorFX extends MachineComponent
        implements IRender.RandomDisplayTick, IRender.DisplayTick {

    public IsolatorFX(final IMachine machine) {
        super(machine);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRandomDisplayTick(
            Level level,
            BlockPos pos,
            RandomSource random
    ) {
        if (!this.getUtil().getProcess().isInProgress()
                || !(level instanceof ClientLevel clientLevel)) {
            return;
        }

        Particle particle =
                new IsolaterParticleRandomTick(clientLevel, pos, random);

        Minecraft.getInstance().particleEngine.add(particle);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onDisplayTick(
            Level level,
            BlockPos pos,
            RandomSource random
    ) {
        if (!this.getUtil().getProcess().isInProgress()
                || !(level instanceof ClientLevel clientLevel)) {
            return;
        }

        long tick = level.getGameTime() % 6L;

        if (tick == 0 || tick == 5) {
            Particle particle = new IsolatorParticle(clientLevel, pos);
            Minecraft.getInstance().particleEngine.add(particle);
        }
    }

    @OnlyIn(Dist.CLIENT)
    private static class IsolaterParticleRandomTick extends TextureSheetParticle {

        public IsolaterParticleRandomTick(
                ClientLevel level,
                BlockPos pos,
                RandomSource random
        ) {
            super(
                    level,
                    pos.getX() + 0.4 + 0.2 * random.nextDouble(),
                    pos.getY() + 1.6,
                    pos.getZ() + 0.4 + random.nextDouble() * 0.2,
                    0.0,
                    0.0,
                    0.0
            );
            
            this.setSprite(
                    Minecraft.getInstance()
                            .getTextureAtlas(TextureAtlas.LOCATION_PARTICLES)
                            .apply(new ResourceLocation("minecraft", "generic"))
            );

            this.xd = 0.0;
            this.zd = 0.0;
            this.yd = -0.012;
            this.lifetime = 100;
            this.gravity = 0.0f;
            this.hasPhysics = false;

            this.setColor(0.8f, 0.4f, 0.0f);
            this.setAlpha(
                    (float) Math.sin(
                            Math.PI * this.age / this.lifetime
                    )
            );
        }

        @Override
        public void tick() {
            super.tick();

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
    private static class IsolatorParticle extends TextureSheetParticle {

        private final double axisX;
        private final double axisZ;

        private double angle;

        public IsolatorParticle(ClientLevel level, BlockPos pos) {
            super(
                    level,
                    pos.getX() + 0.5,
                    pos.getY() + 1.0,
                    pos.getZ() + 0.5,
                    0.0,
                    0.0,
                    0.0
            );
            
            this.setSprite(
                    Minecraft.getInstance()
                            .getTextureAtlas(TextureAtlas.LOCATION_PARTICLES)
                            .apply(new ResourceLocation("minecraft", "generic"))
            );

            this.axisX = this.x;
            this.axisZ = this.z;

            this.angle = 0.7
                    + (int) (level.getGameTime() % 2L) * Math.PI;

            this.xd = 0.0;
            this.zd = 0.0;
            this.yd = 0.012;
            this.lifetime = 100;
            this.gravity = 0.0f;
            this.hasPhysics = false;

            this.setColor(0.8f, 0.0f, 1.0f);

            // Preserve the two initial updates from the original particle.
            this.tick();
            this.tick();
        }

        @Override
        public void tick() {
            super.tick();

            this.angle += 0.06;

            this.setPos(
                    this.axisX + 0.26 * Math.sin(this.angle),
                    this.y,
                    this.axisZ + 0.26 * Math.cos(this.angle)
            );

            this.setAlpha(
                    (float) Math.cos(
                            Math.PI / 2.0f * this.age / this.lifetime
                    )
            );
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }
    }
}
