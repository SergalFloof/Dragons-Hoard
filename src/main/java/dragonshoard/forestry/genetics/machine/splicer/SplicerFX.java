
package dragonshoard.forestry.genetics.machine.splicer;

import com.mojang.blaze3d.vertex.PoseStack;

import dragonshoard.forestry.core.machines.IMachine;
import dragonshoard.forestry.core.machines.MachineComponent;
import dragonshoard.forestry.core.machines.component.IRender;
import dragonshoard.forestry.core.machines.network.INetwork;
import dragonshoard.forestry.core.utils.EntityItemRenderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class SplicerFX extends MachineComponent
        implements IRender.DisplayTick, IRender.Render, INetwork.TilePacketSync {

    private final EntityItemRenderer entityItemRenderer;

    public SplicerFX(final IMachine machine) {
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
        if (!this.getUtil().getProcess().isInProgress()
                || !(level instanceof ClientLevel clientLevel)) {
            return;
        }

        final long tick = level.getGameTime() % 3L;

        if (tick == 0) {
            Minecraft.getInstance().particleEngine.add(
                    new SplicerParticle(clientLevel, pos)
            );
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

        final ItemStack stack = this.getUtil().getStack(9);
        final Level level = this.getMachine().getWorld();
        final BlockPos pos = this.getMachine()
                .getTileEntity()
                .getBlockPos();

        this.entityItemRenderer.renderInWorld(
                stack,
                level,
                pos.getX() + 0.5,
                pos.getY() + 1.0,
                pos.getZ() + 0.5
        );
    }

    @Override
    public void syncToNBT(final CompoundTag nbt) {
        final ItemStack stack = this.getUtil().getStack(9);

        if (!stack.isEmpty()) {
            nbt.put("item", stack.save(new CompoundTag()));
        }
    }

    @Override
    public void syncFromNBT(final CompoundTag nbt) {
        if (nbt.contains("item")) {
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
    private static class SplicerParticle extends TextureSheetParticle {

        private final double axisX;
        private final double axisZ;

        private double angle;

        public SplicerParticle(
        		final ClientLevel level,
                final BlockPos pos
        ) {
            super(
                    level,
                    pos.getX() + 0.5,
                    pos.getY() + 1.5,
                    pos.getZ() + 0.5,
                    0.0,
                    0.0,
                    0.0
            );

            this.axisX = this.x;
            this.axisZ = this.z;

            this.angle =
                    (int) (level.getGameTime() % 4L) * 0.5 * 3.1415;

            this.xd = 0.0;
            this.zd = 0.0;
            this.yd = (this.random.nextDouble() - 0.5) * 0.02;

            this.lifetime = 240;
            this.gravity = 0.0F;
            this.hasPhysics = true;

            this.setColor(
                    0.3F + this.random.nextFloat() * 0.5F,
                    0.3F + this.random.nextFloat() * 0.5F,
                    0.0F
            );

            final TextureAtlasSprite sprite =
            		Minecraft.getInstance()
                    .getTextureAtlas(TextureAtlas.LOCATION_PARTICLES)
                            .apply(new ResourceLocation(
                                    "minecraft",
                                    "happy_villager"
                            ));

            this.setSprite(sprite);

            this.tick();
        }

        @Override
        public void tick() {
            super.tick();

            final double speed = 0.04;
            this.angle -= speed;

            final double distance =
                    0.25 + 0.2 * Math.sin(this.age / 50.0F);

            this.setPos(
                    this.axisX + distance * Math.sin(this.angle),
                    this.y,
                    this.axisZ + distance * Math.cos(this.angle)
            );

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
}
