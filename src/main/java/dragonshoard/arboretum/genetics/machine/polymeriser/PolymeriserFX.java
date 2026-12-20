
package dragonshoard.arboretum.genetics.machine.polymeriser;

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

public class PolymeriserFX extends MachineComponent implements IRender.DisplayTick {

    public PolymeriserFX(final IMachine machine) {
        super(machine);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void onDisplayTick(
            Level level,
            BlockPos pos,
            RandomSource random
    ) {
        if (!this.getUtil().getProcess().isInProgress()) {
            return;
        }

        if (!(level instanceof ClientLevel clientLevel)) {
            return;
        }

        final long tick = level.getGameTime() % 8L;

        if (tick == 0 || tick == 3) {
            Minecraft.getInstance().particleEngine.add(
                    new PolymeriserParticle(clientLevel, pos)
            );
        }
    }

    @OnlyIn(Dist.CLIENT)
    private static class PolymeriserParticle extends TextureSheetParticle {

        private final double axisX;
        private final double axisZ;
        private double angle;

        public PolymeriserParticle(
                final ClientLevel level,
                final BlockPos pos
        ) {
            super(
                    level,
                    pos.getX() + 0.5,
                    pos.getY() + 1.8,
                    pos.getZ() + 0.5
            );

            this.axisX = this.x;
            this.axisZ = this.z;
            this.angle = 0.7
                    + (int) (level.getGameTime() % 2L) * 3.1415;

            this.xd = 0.0;
            this.yd = -0.006;
            this.zd = 0.0;

            this.lifetime = 140;
            this.gravity = 0.0F;
            this.hasPhysics = false;

            this.setColor(0.8F, 0.0F, 1.0F);

            this.tick();
        }

        @Override
        public void tick() {
            super.tick();

            this.angle += 0.1;
            this.yd = -0.006;

            double distance = 0.2;

            if (this.age > 60) {
                if (this.age > 120) {
                    distance = 0.1;
                } else {
                    distance = 0.2
                            - 0.1 * ((this.age - 60.0F) / 60.0F);
                }
            }

            this.setPos(
                    this.axisX + distance * Math.sin(this.angle),
                    this.y,
                    this.axisZ + distance * Math.cos(this.angle)
            );

            if (this.age <= 40) {
                this.setAlpha(this.age / 40.0F);
            }

            if (this.age > 80) {
                this.setColor(
                        this.rCol + (0.0F - this.rCol) / 10.0F,
                        this.gCol + (1.0F - this.gCol) / 10.0F,
                        this.bCol + (1.0F - this.bCol) / 10.0F
                );
            }
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }
    }
}
