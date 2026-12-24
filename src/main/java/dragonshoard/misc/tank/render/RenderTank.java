
package dragonshoard.misc.tank.render;

import com.mojang.blaze3d.vertex.VertexConsumer;

import dragonshoard.core.client.render.fluid.FluidRenderer;
import dragonshoard.core.client.render.fluid.FluidSpriteType;
import dragonshoard.core.fluid.FluidSmoother.FluidStackInterp;
import dragonshoard.misc.tank.tile.TileTank;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.fluids.FluidStack;

public class RenderTank implements BlockEntityRenderer<TileTank> {

    private static final Vec3 MIN =
            new Vec3(0.13D, 0.01D, 0.13D);

    private static final Vec3 MAX =
            new Vec3(0.86D, 0.99D, 0.86D);

    private static final Vec3 MIN_CONNECTED =
            new Vec3(0.13D, 0.0D, 0.13D);

    private static final Vec3 MAX_CONNECTED =
            new Vec3(0.86D, 1.0D - 1.0E-5D, 0.86D);

    public RenderTank(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(
            TileTank tile,
            float partialTicks,
            com.mojang.blaze3d.vertex.PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        FluidStackInterp fluidForRender =
                tile.getFluidForRender(partialTicks);

        if (fluidForRender == null
                || fluidForRender.fluid == null
                || fluidForRender.fluid.isEmpty()
                || fluidForRender.amount <= 0.0D
                || tile.getLevel() == null) {
            return;
        }

        Direction[] directions = Direction.values();

        boolean[] sideRender = {
                true, true, true, true, true, true
        };

        boolean connectedUp =
                isFullyConnected(tile, Direction.UP, partialTicks);

        boolean connectedDown =
                isFullyConnected(tile, Direction.DOWN, partialTicks);

        sideRender[Direction.DOWN.ordinal()] = !connectedDown;
        sideRender[Direction.UP.ordinal()] = !connectedUp;

        Vec3 min = connectedDown ? MIN_CONNECTED : MIN;
        Vec3 max = connectedUp ? MAX_CONNECTED : MAX;

        Minecraft minecraft = Minecraft.getInstance();
        Vec3 cameraPosition =
                minecraft.gameRenderer.getMainCamera().getPosition();

        BlockPos blockPos = tile.getBlockPos();

        double offsetX = blockPos.getX() - cameraPosition.x;
        double offsetY = blockPos.getY() - cameraPosition.y;
        double offsetZ = blockPos.getZ() - cameraPosition.z;

        Vec3 renderMin = min.add(offsetX, offsetY, offsetZ);
        Vec3 renderMax = max.add(offsetX, offsetY, offsetZ);

        VertexConsumer builder =
                bufferSource.getBuffer(RenderType.translucent());

        FluidRenderer.renderFluid(
                FluidSpriteType.STILL,
                fluidForRender.fluid,
                fluidForRender.amount,
                tile.tank.getCapacity(),
                renderMin,
                renderMax,
                builder,
                sideRender
        );
    }

    private static boolean isFullyConnected(
            TileTank thisTank,
            Direction direction,
            float partialTicks
    ) {
        BlockPos neighbourPos =
                thisTank.getBlockPos().relative(direction);

        BlockEntity neighbour =
                thisTank.getLevel().getBlockEntity(neighbourPos);

        if (!(neighbour instanceof TileTank otherTank)) {
            return false;
        }

        if (!TileTank.canTanksConnect(
                thisTank,
                otherTank,
                direction
        )) {
            return false;
        }

        FluidStackInterp otherRender =
                otherTank.getFluidForRender(partialTicks);

        if (otherRender == null
                || otherRender.fluid == null
                || otherRender.fluid.isEmpty()
                || otherRender.amount <= 0.0D) {
            return false;
        }

        FluidStack otherFluid = otherRender.fluid;

        FluidStackInterp thisRender =
                thisTank.getFluidForRender(partialTicks);

        if (thisRender == null
                || thisRender.fluid == null
                || thisRender.fluid.isEmpty()
                || !otherFluid.isFluidEqual(thisRender.fluid)) {
            return false;
        }

        if (otherFluid.getFluid()
                .getFluidType()
                .isLighterThanAir()) {
            direction = direction.getOpposite();
        }

        return otherRender.amount >= otherTank.tank.getCapacity()
                || direction == Direction.UP;
    }
}
