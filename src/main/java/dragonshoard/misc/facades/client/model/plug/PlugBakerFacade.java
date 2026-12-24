
package dragonshoard.misc.facades.client.model.plug;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

import dragonshoard.api.BCModules;
import dragonshoard.core.client.model.MutableQuad;
import dragonshoard.core.client.model.MutableVertex;
import dragonshoard.core.util.VecUtil;
import buildcraft.transport.BCTransportModels;
import dragonshoard.misc.facades.client.model.key.KeyPlugFacade;
import dragonshoard.misc.facades.plug.PluggableFacade;
import dragonshoard.misc.pipes.client.model.key.KeyPlugBlocker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

public enum PlugBakerFacade {
    INSTANCE;

    private int getVertexIndex(
        List<Vec3> positions,
        Direction.Axis axis,
        boolean minOrMax1,
        boolean minOrMax2
    ) {
        Direction.Axis axis1;
        Direction.Axis axis2;

        switch (axis) {
            case X:
                axis1 = Direction.Axis.Y;
                axis2 = Direction.Axis.Z;
                break;
            case Y:
                axis1 = Direction.Axis.X;
                axis2 = Direction.Axis.Z;
                break;
            case Z:
                axis1 = Direction.Axis.X;
                axis2 = Direction.Axis.Y;
                break;
            default:
                throw new IllegalArgumentException();
        }

        double min1 = positions.stream()
            .mapToDouble(pos -> VecUtil.getValue(pos, axis1))
            .min().orElse(0);

        double min2 = positions.stream()
            .mapToDouble(pos -> VecUtil.getValue(pos, axis2))
            .min().orElse(0);

        double max1 = positions.stream()
            .mapToDouble(pos -> VecUtil.getValue(pos, axis1))
            .max().orElse(0);

        double max2 = positions.stream()
            .mapToDouble(pos -> VecUtil.getValue(pos, axis2))
            .max().orElse(0);

        double center1 = (min1 + max1) / 2;
        double center2 = (min2 + max2) / 2;

        Vec3 selected = positions.stream()
            .filter(pos ->
                (minOrMax1
                    ? VecUtil.getValue(pos, axis1) < center1
                    : VecUtil.getValue(pos, axis1) > center1)
                &&
                (minOrMax2
                    ? VecUtil.getValue(pos, axis2) < center2
                    : VecUtil.getValue(pos, axis2) > center2)
            )
            .findFirst()
            .orElse(positions.get(0));

        return positions.indexOf(selected);
    }

    private List<MutableQuad> getTransformedQuads(
        net.minecraft.world.level.block.state.BlockState state,
        BakedModel model,
        Direction side,
        Vec3 pos0,
        Vec3 pos1,
        Vec3 pos2,
        Vec3 pos3
    ) {
        return model.getQuads(
            state,
            side,
            RandomSource.create()
        ).stream().map(quad -> {
            MutableQuad mutableQuad =
                new MutableQuad().fromBakedBlock(quad);

            boolean positive =
                side.getAxisDirection() == Direction.AxisDirection.POSITIVE;

            Function<Vec3, Vec3> transformPosition = pos -> {
                switch (side.getAxis()) {
                    case X:
                        return new Vec3(
                            positive ? 1 - pos.z : pos.z,
                            pos.y,
                            pos.x
                        );
                    case Y:
                        return new Vec3(
                            pos.x,
                            positive ? 1 - pos.z : pos.z,
                            pos.y
                        );
                    case Z:
                        return new Vec3(
                            pos.y,
                            pos.x,
                            positive ? 1 - pos.z : pos.z
                        );
                    default:
                        throw new IllegalArgumentException();
                }
            };

            List<Vec3> poses = Arrays.asList(
                transformPosition.apply(pos0),
                transformPosition.apply(pos1),
                transformPosition.apply(pos2),
                transformPosition.apply(pos3)
            );

            List<MutableVertex> vertices = Arrays.asList(
                mutableQuad.vertex_0,
                mutableQuad.vertex_1,
                mutableQuad.vertex_2,
                mutableQuad.vertex_3
            );

            List<Vec3> vertexPositions = vertices.stream()
                .map(vertex -> new Vec3(
                    vertex.position_x,
                    vertex.position_y,
                    vertex.position_z
                ))
                .toList();

            double minU = vertices.stream()
                .mapToDouble(vertex -> vertex.tex_u)
                .min().orElse(0);

            double minV = vertices.stream()
                .mapToDouble(vertex -> vertex.tex_v)
                .min().orElse(0);

            double maxU = vertices.stream()
                .mapToDouble(vertex -> vertex.tex_u)
                .max().orElse(0);

            double maxV = vertices.stream()
                .mapToDouble(vertex -> vertex.tex_v)
                .max().orElse(0);

            boolean[][] corners = {
                { false, false },
                { false, true },
                { true, true },
                { true, false }
            };

            for (boolean[] corner : corners) {
                boolean minOrMax1 = corner[0];
                boolean minOrMax2 = corner[1];

                Vec3 newPos = poses.get(
                    getVertexIndex(
                        poses,
                        side.getAxis(),
                        minOrMax1,
                        minOrMax2
                    )
                );

                MutableVertex vertex = vertices.get(
                    getVertexIndex(
                        vertexPositions,
                        side.getAxis(),
                        minOrMax1,
                        minOrMax2
                    )
                );

                vertex.positiond(newPos.x, newPos.y, newPos.z);

                switch (side.getAxis()) {
                    case X:
                        vertex.texf(
                            (float) (
                                minU + (maxU - minU)
                                * (positive ? 1 - newPos.z : newPos.z)
                            ),
                            (float) (
                                minV + (maxV - minV)
                                * (1 - newPos.y)
                            )
                        );
                        break;

                    case Y:
                        vertex.texf(
                            (float) (
                                minU + (maxU - minU) * newPos.x
                            ),
                            (float) (
                                minV + (maxV - minV)
                                * (positive ? newPos.z : 1 - newPos.z)
                            )
                        );
                        break;

                    case Z:
                        vertex.texf(
                            (float) (
                                minU + (maxU - minU)
                                * (positive ? newPos.x : 1 - newPos.x)
                            ),
                            (float) (
                                minV + (maxV - minV)
                                * (1 - newPos.y)
                            )
                        );
                        break;
                }
            }

            return mutableQuad;
        }).toList();
    }

    private Vec3 rotate(Vec3 vec, net.minecraft.world.level.block.Rotation rotation) {
        switch (rotation) {
            case NONE:
                return new Vec3(vec.x, vec.y, vec.z);
            case CLOCKWISE_90:
                return new Vec3(1 - vec.y, 1 - vec.x, vec.z);
            case CLOCKWISE_180:
                return new Vec3(1 - vec.x, 1 - vec.y, vec.z);
            case COUNTERCLOCKWISE_90:
                return new Vec3(vec.y, vec.x, vec.z);
            default:
                throw new IllegalArgumentException();
        }
    }

    private void addRotatedQuads(
        List<MutableQuad> quads,
        net.minecraft.world.level.block.state.BlockState state,
        BakedModel model,
        Direction side,
        net.minecraft.world.level.block.Rotation rotation,
        Vec3 pos0,
        Vec3 pos1,
        Vec3 pos2,
        Vec3 pos3
    ) {
        quads.addAll(getTransformedQuads(
            state,
            model,
            side,
            rotate(pos0, rotation),
            rotate(pos1, rotation),
            rotate(pos2, rotation),
            rotate(pos3, rotation)
        ));
    }

    public List<MutableQuad> bakeForKey(KeyPlugFacade key) {
        BakedModel model = Minecraft.getInstance()
            .getBlockRenderer()
            .getBlockModelShaper()
            .getBlockModel(key.state);

        List<MutableQuad> quads = new ArrayList<>();

        int pS = PluggableFacade.SIZE;
        int nS = 16 - pS;

        if (!key.isHollow) {
            quads.addAll(getTransformedQuads(
                key.state,
                model,
                key.side,
                new Vec3(0, 1, 0),
                new Vec3(1, 1, 0),
                new Vec3(1, 0, 0),
                new Vec3(0, 0, 0)
            ));

            quads.addAll(getTransformedQuads(
                key.state,
                model,
                key.side.getOpposite(),
                new Vec3(pS / 16D, nS / 16D, nS / 16D),
                new Vec3(nS / 16D, nS / 16D, nS / 16D),
                new Vec3(nS / 16D, pS / 16D, nS / 16D),
                new Vec3(pS / 16D, pS / 16D, nS / 16D)
            ));
        }

        for (net.minecraft.world.level.block.Rotation rotation
            : net.minecraft.world.level.block.Rotation.values()) {

            if (key.isHollow) {
                addRotatedQuads(
                    quads, key.state, model, key.side, rotation,
                    new Vec3(0, rotation.ordinal() % 2 == 0 ? 4 / 16D : 0, 0),
                    new Vec3(4 / 16D, rotation.ordinal() % 2 == 0 ? 4 / 16D : 0, 0),
                    new Vec3(4 / 16D, rotation.ordinal() % 2 == 0 ? 1 : 12 / 16D, 0),
                    new Vec3(0, rotation.ordinal() % 2 == 0 ? 1 : 12 / 16D, 0)
                );
            }

            addRotatedQuads(
                quads, key.state, model, key.side.getOpposite(), rotation,
                new Vec3(0, 1, 1),
                new Vec3(pS / 16D, nS / 16D, nS / 16D),
                new Vec3(pS / 16D, pS / 16D, nS / 16D),
                new Vec3(0, 0, 1)
            );

            if (key.isHollow) {
                addRotatedQuads(
                    quads, key.state, model, key.side.getOpposite(), rotation,
                    new Vec3(pS / 16D, rotation.ordinal() % 2 == 0 ? nS / 16D : 12 / 16D, nS / 16D),
                    new Vec3(4 / 16D, rotation.ordinal() % 2 == 0 ? nS / 16D : 12 / 16D, nS / 16D),
                    new Vec3(4 / 16D, rotation.ordinal() % 2 == 0 ? 4 / 16D : pS / 16D, nS / 16D),
                    new Vec3(pS / 16D, rotation.ordinal() % 2 == 0 ? 4 / 16D : pS / 16D, nS / 16D)
                );
            }
        }

        if (key.isHollow) {
            for (Direction facing : Direction.values()) {
                if (facing.getAxis() == key.side.getAxis()) {
                    continue;
                }

                boolean positive =
                    key.side.getAxisDirection() == Direction.AxisDirection.POSITIVE;

                if (
                    key.side.getAxis() == Direction.Axis.Z
                    && facing.getAxis() == Direction.Axis.X
                    ||
                    key.side.getAxis() == Direction.Axis.X
                    && facing.getAxis() == Direction.Axis.Y
                    ||
                    key.side.getAxis() == Direction.Axis.Y
                    && facing.getAxis() == Direction.Axis.Z
                ) {
                    quads.addAll(getTransformedQuads(
                        key.state, model, facing,
                        new Vec3(positive ? 1 : pS / 16D, 4 / 16D, 12.003 / 16D),
                        new Vec3(positive ? 1 : pS / 16D, 12 / 16D, 12.003 / 16D),
                        new Vec3(positive ? nS / 16D : 0, 12 / 16D, 12.003 / 16D),
                        new Vec3(positive ? nS / 16D : 0, 4 / 16D, 12.003 / 16D)
                    ));
                } else {
                    quads.addAll(getTransformedQuads(
                        key.state, model, facing,
                        new Vec3(4 / 16D, positive ? 1 : pS / 16D, 12.003 / 16D),
                        new Vec3(4 / 16D, positive ? nS / 16D : 0, 12.003 / 16D),
                        new Vec3(12 / 16D, positive ? nS / 16D : 0, 12.003 / 16D),
                        new Vec3(12 / 16D, positive ? 1 : pS / 16D, 12.003 / 16D)
                    ));
                }
            }
        }

        for (MutableQuad quad : quads) {
            int tint = quad.getTint();

            if (tint != -1) {
                quad.setTint(tint * Direction.values().length + key.side.ordinal());
            }
        }

        return quads;
    }

    public List<BakedQuad> bake(KeyPlugFacade key) {
        List<BakedQuad> baked = new ArrayList<>();

        for (MutableQuad quad : bakeForKey(key)) {
            baked.add(quad.toBakedBlock());
        }

        if (
            BCModules.TRANSPORT.isLoaded()
            && key.state.isSolid()
            && !key.isHollow
        ) {
            baked.addAll(TransportCompat.bakeBlocker(key.side));
        }

        return baked;
    }

    static final class TransportCompat {
        static List<BakedQuad> bakeBlocker(Direction side) {
            return BCTransportModels.BAKER_PLUG_BLOCKER.bake(
                new KeyPlugBlocker(side)
            );
        }
    }
}
