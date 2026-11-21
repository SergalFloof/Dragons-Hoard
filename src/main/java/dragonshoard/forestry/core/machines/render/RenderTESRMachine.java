package dragonshoard.forestry.core.machines.render;

import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.TileEntityTESRMachine;
import dragonshoard.forestry.core.machines.component.IRender;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RenderTESRMachine implements BlockEntityRenderer<TileEntityTESRMachine> {

    public RenderTESRMachine(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(
            TileEntityTESRMachine te,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        Machine machine = te.getMachine();

        if (machine != null) {
            for (IRender.Render renderer :
                    machine.getInterfaces(IRender.Render.class)) {

                renderer.renderInWorld(
                        poseStack,
                        bufferSource,
                        partialTick,
                        packedLight,
                        packedOverlay
                );
            }
        }
    }
}