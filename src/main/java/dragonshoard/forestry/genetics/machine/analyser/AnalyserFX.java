
package dragonshoard.forestry.genetics.machine.analyser;

import dragonshoard.forestry.core.machines.IMachine;
import dragonshoard.forestry.core.machines.MachineComponent;
import dragonshoard.forestry.core.machines.component.IRender;
import dragonshoard.forestry.core.machines.network.INetwork;
import dragonshoard.forestry.core.utils.EntityItemRenderer;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class AnalyserFX extends MachineComponent
        implements IRender.DisplayTick, IRender.Render,
        INetwork.TilePacketSync {

    private final EntityItemRenderer entityItemRenderer;

    public AnalyserFX(final IMachine machine) {
        super(machine);
        this.entityItemRenderer = new EntityItemRenderer();
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void onDisplayTick(
            final Level level,
            final BlockPos pos,
            final net.minecraft.util.RandomSource random
    ) {
        if (this.getUtil().getProcess().isInProgress()) {
            level.addParticle(
                    ParticleTypes.WITCH,
                    pos.getX() + 0.5,
                    pos.getY() + 1.3 + random.nextDouble() * 0.2,
                    pos.getZ() + 0.5,
                    0.05 * (random.nextDouble() - 0.5),
                    0.0,
                    0.05 * (random.nextDouble() - 0.5)
            );
        }
    }

    @OnlyIn(Dist.CLIENT)
    @Override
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

        final ItemStack itemStack = this.getUtil().getStack(6);
        final Level level = this.getMachine().getWorld();
        final BlockPos pos = this.getMachine().getTileEntity().getBlockPos();

        this.entityItemRenderer.renderInWorld(
                itemStack,
                level,
                pos.getX() + 0.5,
                pos.getY() + 0.8,
                pos.getZ() + 0.5
        );
    }

    @Override
    public void syncToNBT(final CompoundTag nbt) {
        final ItemStack stack = this.getUtil().getStack(6);

        if (!stack.isEmpty()) {
            nbt.put("item", stack.save(new CompoundTag()));
        }
    }

    @Override
    public void syncFromNBT(final CompoundTag nbt) {
        if (nbt.contains("item")) {
            this.getUtil().setStack(
                    6,
                    ItemStack.of(nbt.getCompound("item"))
            );
        } else {
            this.getUtil().setStack(6, ItemStack.EMPTY);
        }
    }

    @Override
    public void onInventoryUpdate() {
        // The inventory update synchronization is not implemented yet.
    }
}
