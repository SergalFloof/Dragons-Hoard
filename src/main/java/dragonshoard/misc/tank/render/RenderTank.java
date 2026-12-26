package dragonshoard.misc.tank.render;

import java.util.HashMap;
import java.util.Map;

import com.mojang.blaze3d.vertex.VertexConsumer;

import dragonshoard.core.client.render.fluid.FluidRenderer;
import dragonshoard.core.client.render.fluid.FluidSpriteType;
import dragonshoard.core.fluid.FluidSmoother.FluidStackInterp;
import dragonshoard.misc.tank.debug.TankDebug;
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

    private static final Map<String, String> LAST_RENDER_STATE =
            new HashMap<>();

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
        if (tile.getLevel() == null) {
            return;
        }

        FluidStackInterp fluidForRender =
                tile.getFluidForRender(partialTicks);

        // The smoother can still be at zero on the first frame after a
        // server update. The client Tank mirrors the exact server contents.
        if (fluidForRender == null
                || fluidForRender.fluid == null
                || fluidForRender.fluid.isEmpty()
                || fluidForRender.amount <= 0.0D) {
            FluidStack storedFluid = tile.tank.getFluid();

            if (storedFluid.isEmpty()) {
                logRenderState(tile, "EMPTY; smoother="
                        + describe(fluidForRender)
                        + "; clientTank=empty");
                return;
            }

            fluidForRender = new FluidStackInterp(
                    storedFluid,
                    storedFluid.getAmount()
            );
        }

        FluidStack fluid = fluidForRender.fluid;
        double amount = fluidForRender.amount;
        double capacity = tile.tank.getCapacity();

        var sprite = FluidRenderer.getFluidSprite(
                FluidSpriteType.STILL,
                fluid
        );

        logRenderState(tile,
                "fluid=" + fluid.getFluid()
                        + "; amount=" + amount
                        + "; capacity=" + capacity
                        + "; sprite=" + (sprite == null ? "NULL" : "OK")
                        + "; tint=0x" + Integer.toHexString(
                                net.minecraftforge.client.extensions.common
                                        .IClientFluidTypeExtensions.of(fluid.getFluid())
                                        .getTintColor(fluid))
                        + "; smoother=" + describe(tile.getFluidForRender(partialTicks))
                        + "; clientTank=" + tile.tank.getContentsString());

        if (sprite == null) {
            return;
        }

        boolean connectedUp =
                isFullyConnected(tile, Direction.UP, partialTicks);

        boolean connectedDown =
                isFullyConnected(tile, Direction.DOWN, partialTicks);

        boolean[] sideRender = {
                !connectedDown, true, !connectedUp, true, true, true
        };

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
                fluid,
                amount,
                capacity,
                renderMin,
                renderMax,
                builder,
                sideRender
        );
    }

    private static String describe(FluidStackInterp fluid) {
        if (fluid == null || fluid.fluid == null || fluid.fluid.isEmpty()) {
            return "empty";
        }

        return fluid.fluid.getFluid() + "@" + fluid.amount;
    }

    private static void logRenderState(TileTank tile, String state) {
        String key = tile.getLevel().dimension().location()
                + "@" + tile.getBlockPos();
        String previous = LAST_RENDER_STATE.put(key, state);

        if (!state.equals(previous)) {
            TankDebug.log("WORLD RENDER " + key + ": " + state);
        }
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
            FluidStack storedFluid = otherTank.tank.getFluid();

            if (storedFluid.isEmpty()) {
                return false;
            }

            otherRender = new FluidStackInterp(
                    storedFluid,
                    storedFluid.getAmount()
            );
        }

        FluidStack otherFluid = otherRender.fluid;

        FluidStackInterp thisRender =
                thisTank.getFluidForRender(partialTicks);

        if (thisRender == null
                || thisRender.fluid == null
                || thisRender.fluid.isEmpty()
                || thisRender.amount <= 0.0D) {
            FluidStack storedFluid = thisTank.tank.getFluid();

            if (storedFluid.isEmpty()) {
                return false;
            }

            thisRender = new FluidStackInterp(
                    storedFluid,
                    storedFluid.getAmount()
            );
        }

        if (!otherFluid.isFluidEqual(thisRender.fluid)) {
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