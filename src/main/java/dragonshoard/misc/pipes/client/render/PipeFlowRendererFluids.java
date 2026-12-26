
package dragonshoard.misc.pipes.client.render;

import java.util.Arrays;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import dragonshoard.api.core.EnumPipePart;
import dragonshoard.api.pipes.core.IPipeFlowRenderer;
import dragonshoard.core.client.render.fluid.FluidRenderer;
import dragonshoard.core.client.render.fluid.FluidSpriteType;
import dragonshoard.core.util.VecUtil;
import dragonshoard.misc.pipes.core.Pipe;
import dragonshoard.misc.pipes.core.flow.PipeFlowFluids;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fluids.FluidStack;

@OnlyIn(Dist.CLIENT)
public enum PipeFlowRendererFluids
        implements IPipeFlowRenderer<PipeFlowFluids> {

    INSTANCE;

    @Override
    public void render(
            PipeFlowFluids flow,
            double x,
            double y,
            double z,
            float partialTicks,
            PoseStack poseStack,
            VertexConsumer vertexConsumer
    ) {
        FluidStack fluid = flow.getFluidStackForRender();

        if (fluid == null || fluid.isEmpty()) {
            return;
        }

        boolean[] sides = new boolean[6];
        Arrays.fill(sides, true);

        double[] amounts = flow.getAmountsForRender(partialTicks);
        Vec3[] offsets = flow.getOffsetsForRender(partialTicks);

        Pipe pipe = (Pipe) flow.pipe;

        boolean gas = fluid.getFluid()
                .getFluidType()
                .isLighterThanAir();

        boolean horizontal = false;
        boolean vertical = pipe.isConnected(
                gas ? Direction.DOWN : Direction.UP
        );

        for (Direction face : Direction.values()) {
            double size = pipe.getConnectedDist(face);
            double amount = amounts[
                    EnumPipePart.fromFacing(face).getIndex()
            ];

            if (face.getAxis() != Direction.Axis.Y) {
                horizontal |= pipe.isConnected(face) && amount > 0;
            }

            Vec3 center = VecUtil.offset(
                    VecUtil.VEC_HALF,
                    face,
                    0.245D + size / 2.0D
            );

            Vec3 radius = new Vec3(0.24D, 0.24D, 0.24D);

            radius = VecUtil.replaceValue(
                    radius,
                    face.getAxis(),
                    0.005D + size / 2.0D
            );

            if (face.getAxis() == Direction.Axis.Y) {
                double percentage = amount / flow.capacity;
                percentage = Math.sqrt(percentage);

                radius = new Vec3(
                        percentage * 0.24D,
                        radius.y,
                        percentage * 0.24D
                );
            }

            Vec3 offset = offsets[
                    EnumPipePart.fromFacing(face).getIndex()
            ];

            if (offset == null) {
                offset = Vec3.ZERO;
            }

            center = center.add(offset);

            Vec3 min = center.subtract(radius);
            Vec3 max = center.add(radius);

            /*
             * The side section represents the whole pipe arm, not only the
             * short connector at its end. Extend horizontal fluid from the
             * centre chamber to the pipe opening so the liquid remains
             * visible along the complete pipe length while it moves.
             */
            if (face.getAxis() != Direction.Axis.Y) {
                switch (face) {
                    case EAST -> min = VecUtil.replaceValue(
                            min, Direction.Axis.X, 0.74D
                    );
                    case WEST -> max = VecUtil.replaceValue(
                            max, Direction.Axis.X, 0.26D
                    );
                    case SOUTH -> min = VecUtil.replaceValue(
                            min, Direction.Axis.Z, 0.74D
                    );
                    case NORTH -> max = VecUtil.replaceValue(
                            max, Direction.Axis.Z, 0.26D
                    );
                    case UP -> min = VecUtil.replaceValue(
                            min, Direction.Axis.Y, 0.26D
                    );
                    case DOWN -> max = VecUtil.replaceValue(
                            max, Direction.Axis.Y, 0.74D
                    );
                    default -> {
                    }
                }
            }

            Vec3 renderOrigin = new Vec3(
                    x - offset.x,
                    y - offset.y,
                    z - offset.z
            );

            min = min.add(renderOrigin);
            max = max.add(renderOrigin);

            if (face.getAxis() == Direction.Axis.Y) {
                FluidRenderer.renderFluid(
                        FluidSpriteType.FROZEN,
                        fluid,
                        1.0D,
                        1.0D,
                        min,
                        max,
                        vertexConsumer,
                        sides,
                        poseStack.last()
            );
            } else {
                FluidRenderer.renderFluid(
                        FluidSpriteType.FROZEN,
                        fluid,
                        amount,
                        flow.capacity,
                        min,
                        max,
                        vertexConsumer,
                        sides,
                        poseStack.last()
            );
            }
        }

        double centerAmount = amounts[
                EnumPipePart.CENTER.getIndex()
        ];

        double horizontalPosition = 0.26D;

        Vec3 centerOffset = offsets[
                EnumPipePart.CENTER.getIndex()
        ];

        if (centerOffset == null) {
            centerOffset = Vec3.ZERO;
        }

        Vec3 centerOrigin = new Vec3(
                x - centerOffset.x,
                y - centerOffset.y,
                z - centerOffset.z
        );

        if (horizontal || !vertical) {
            Vec3 min = new Vec3(0.26D, 0.26D, 0.26D)
                    .add(centerOffset)
                    .add(centerOrigin);

            Vec3 max = new Vec3(0.74D, 0.74D, 0.74D)
                    .add(centerOffset)
                    .add(centerOrigin);

            FluidRenderer.renderFluid(
                    FluidSpriteType.FROZEN,
                    fluid,
                    centerAmount,
                    flow.capacity,
                    min,
                    max,
                    vertexConsumer,
                    sides,
                    poseStack.last()
            );

            horizontalPosition +=
                    (0.74D - 0.26D) * centerAmount / flow.capacity;
        }

        if (vertical && horizontalPosition < 0.74D) {
            double percentage = centerAmount / flow.capacity;
            percentage = Math.sqrt(percentage);

            double minXZ = 0.5D - 0.24D * percentage;
            double maxXZ = 0.5D + 0.24D * percentage;

            double minY = gas ? 0.26D : horizontalPosition;
            double maxY = gas ? 1.0D - horizontalPosition : 0.74D;

            Vec3 min = new Vec3(minXZ, minY, minXZ)
                    .add(centerOffset)
                    .add(centerOrigin);

            Vec3 max = new Vec3(maxXZ, maxY, maxXZ)
                    .add(centerOffset)
                    .add(centerOrigin);

            FluidRenderer.renderFluid(
                    FluidSpriteType.FROZEN,
                    fluid,
                    1.0D,
                    1.0D,
                    min,
                    max,
                    vertexConsumer,
                    sides,
                    poseStack.last()
            );
        }
    }
}
