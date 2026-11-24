
package dragonshoard.forestry.genetics.machine.inoculator;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import dragonshoard.forestry.core.machines.IMachine;
import dragonshoard.forestry.core.machines.MachineComponent;
import dragonshoard.forestry.core.machines.component.IRender;
import dragonshoard.forestry.core.machines.network.INetwork;
import dragonshoard.forestry.core.utils.EntityItemRenderer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class InoculatorFX extends MachineComponent
        implements IRender.DisplayTick, IRender.Render,
        INetwork.TilePacketSync {

    private final EntityItemRenderer entityItemRenderer;

    public InoculatorFX(final IMachine machine) {
        super(machine);
        this.entityItemRenderer = new EntityItemRenderer();
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onDisplayTick(
            final Level level,
            final BlockPos pos,
            final RandomSource random
    ) {
        if (!this.getUtil().getProcess().isInProgress()) {
            return;
        }

        if (level.getGameTime() % 3L == 0L
                && level instanceof ClientLevel clientLevel) {
            Particle particle = new InoculatorParticle(clientLevel, pos);

            Minecraft.getInstance()
                    .particleEngine
                    .add(particle);
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void renderInWorld(
            final PoseStack poseStack,
            final MultiBufferSource buffer,
            final float partialTick,
            final int packedLight,
            final int packedOverlay
    ) {
        if (!this.getUtil().getProcess().isInProgress()) {
            return;
        }

        ItemStack stack = this.getUtil().getStack(9);
        Level level = this.getMachine().getWorld();
        BlockPos pos = this.getMachine().getTileEntity().getBlockPos();

        this.entityItemRenderer.renderInWorld(
                stack,
                level,
                pos.getX() + 0.5,
                pos.getY() + 0.8,
                pos.getZ() + 0.5
        );
    }

    @Override
    public void syncToNBT(final CompoundTag nbt) {
        ItemStack stack = this.getUtil().getStack(9);

        if (!stack.isEmpty()) {
            nbt.put("item", stack.save(new CompoundTag()));
        }
    }

    @Override
    public void syncFromNBT(final CompoundTag nbt) {
        if (nbt.contains("item", CompoundTag.TAG_COMPOUND)) {
            this.getUtil().setStack(
                    9,
                    ItemStack.of(nbt.getCompound("item"))
            );
        } else {
            this.getUtil().setStack(9, ItemStack.EMPTY);
        }
    }

    @Override
    public void onInventoryUpdate() {
        if (!this.getUtil().isServer()) {
            return;
        }

        this.getUtil().refreshBlock();
    }

    @OnlyIn(Dist.CLIENT)
    private static class InoculatorParticle extends TextureSheetParticle {

        private final double axisX;
        private final double axisZ;

        private double angle;

        public InoculatorParticle(
                final ClientLevel level,
                final BlockPos pos
        ) {
            super(
                    level,
                    pos.getX() + 0.5,
                    pos.getY() + 0.92,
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

            this.angle =
                    (int) (level.getGameTime() % 4L)
                            * 0.5 * Math.PI;

            this.xd = 0.0;
            this.zd = 0.0;
            this.yd = 0.007 + this.random.nextDouble() * 0.002;

            this.lifetime = 240;
            this.gravity = 0.0F;
            this.hasPhysics = true;

            this.setColor(0.8F, 0.0F, 1.0F);
        }

        @Override
        public void tick() {
            super.tick();

            double speed = 5.0E-4;

            if (this.age > 60) {
                speed += (this.age - 60) / 4000.0F;
            }

            this.angle += speed;

            final double distance = 0.27;

            this.setPos(
                    this.axisX + distance * Math.sin(this.angle),
                    this.y,
                    this.axisZ + distance * Math.cos(this.angle)
            );

            this.setAlpha(
                    (float) Math.cos(
                            Math.PI / 2.0F
                                    * this.age / this.lifetime
                    )
            );

            if (this.age > 40) {
                this.setColor(
                        this.rCol + (1.0F - this.rCol) / 10.0F,
                        this.gCol + (0.0F - this.gCol) / 10.0F,
                        this.bCol + (0.0F - this.bCol) / 10.0F
                );
            }
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }
    }
    
    
}
