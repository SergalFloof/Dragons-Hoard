package dragonshoard.arboretum.core.machines.render;

import com.mojang.blaze3d.vertex.PoseStack;

import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.TileEntityMachine;
import dragonshoard.arboretum.core.machines.component.IRender;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RenderTESRMachine
implements BlockEntityRenderer<TileEntityMachine> {

    public RenderTESRMachine(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(
    		TileEntityMachine te,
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