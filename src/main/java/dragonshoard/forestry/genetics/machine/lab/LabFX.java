
package dragonshoard.forestry.genetics.machine.lab;

import com.mojang.blaze3d.vertex.PoseStack;

import dragonshoard.forestry.core.machines.IMachine;
import dragonshoard.forestry.core.machines.MachineComponent;
import dragonshoard.forestry.core.machines.component.IRender;
import dragonshoard.forestry.core.utils.EntityItemRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class LabFX extends MachineComponent implements IRender.Render {

    private final EntityItemRenderer entityItemRenderer;

    public LabFX(final IMachine machine) {
        super(machine);
        this.entityItemRenderer = new EntityItemRenderer();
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
        final ItemStack stack = this.getUtil().getStack(0);
        final Level level = this.getMachine().getWorld();
        final BlockPos pos = this.getMachine().getTileEntity().getBlockPos();

        this.entityItemRenderer.renderInWorld(
                stack,
                level,
                pos.getX() + 0.5,
                pos.getY() + 0.8,
                pos.getZ() + 0.5
        );
    }

    @Override
    public void onInventoryUpdate() {
        this.getUtil().refreshBlock();
    }
}
