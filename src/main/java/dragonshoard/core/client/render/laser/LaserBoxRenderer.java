package buildcraft.lib.client.render.laser;

import java.util.ArrayList;
import java.util.List;

import buildcraft.lib.misc.data.Box;
import com.mojang.blaze3d.vertex.BufferBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LaserBoxRenderer {

    private static final double RENDER_SCALE = 0.06230529595015576D;

    public static void renderLaserBoxStatic(Box box, LaserData_BC8.LaserType type, boolean center) {
        if (box == null || box.min() == null || box.max() == null) {
            return;
        }

        makeLaserBox(box, type, center);

        for (LaserData_BC8 data : box.laserData) {
            LaserRenderer_BC8.renderLaserStatic(data);
        }
    }

    public static void renderLaserBoxDynamic(
            Box box,
            LaserData_BC8.LaserType type,
            BufferBuilder buffer,
            boolean center
    ) {
        if (box == null || box.min() == null || box.max() == null) {
            return;
        }

        makeLaserBox(box, type, center);

        for (LaserData_BC8 data : box.laserData) {
            LaserRenderer_BC8.renderLaserDynamic(data, buffer);
        }
    }

    private static void makeLaserBox(Box box, LaserData_BC8.LaserType type, boolean center) {
        if (box.min().equals(box.lastMin)
                && box.max().equals(box.lastMax)
                && box.lastType == type
                && box.laserData != null) {
            return;
        }

        boolean renderX = !center || box.size().getX() > 1;
        boolean renderY = !center || box.size().getY() > 1;
        boolean renderZ = !center || box.size().getZ() > 1;

        Vec3 min = Vec3.atLowerCornerOf(box.min()).add(
                center ? 0.5D : 0.0D,
                center ? 0.5D : 0.0D,
                center ? 0.5D : 0.0D
        );

        Vec3 max = Vec3.atLowerCornerOf(box.max()).add(
                center ? 0.5D : 1.0D,
                center ? 0.5D : 1.0D,
                center ? 0.5D : 1.0D
        );

        List<LaserData_BC8> datas = new ArrayList<>();

        Vec3[][][] vecs = new Vec3[2][2][2];

        vecs[0][0][0] = new Vec3(min.x, min.y, min.z);
        vecs[1][0][0] = new Vec3(max.x, min.y, min.z);
        vecs[0][1][0] = new Vec3(min.x, max.y, min.z);
        vecs[1][1][0] = new Vec3(max.x, max.y, min.z);
        vecs[0][0][1] = new Vec3(min.x, min.y, max.z);
        vecs[1][0][1] = new Vec3(max.x, min.y, max.z);
        vecs[0][1][1] = new Vec3(min.x, max.y, max.z);
        vecs[1][1][1] = new Vec3(max.x, max.y, max.z);

        if (renderX) {
            datas.add(makeLaser(type, vecs[0][0][0], vecs[1][0][0], Direction.Axis.X));

            if (renderY) {
                datas.add(makeLaser(type, vecs[0][1][0], vecs[1][1][0], Direction.Axis.X));

                if (renderZ) {
                    datas.add(makeLaser(type, vecs[0][1][1], vecs[1][1][1], Direction.Axis.X));
                }
            }

            if (renderZ) {
                datas.add(makeLaser(type, vecs[0][0][1], vecs[1][0][1], Direction.Axis.X));
            }
        }

        if (renderY) {
            datas.add(makeLaser(type, vecs[0][0][0], vecs[0][1][0], Direction.Axis.Y));

            if (renderX) {
                datas.add(makeLaser(type, vecs[1][0][0], vecs[1][1][0], Direction.Axis.Y));

                if (renderZ) {
                    datas.add(makeLaser(type, vecs[1][0][1], vecs[1][1][1], Direction.Axis.Y));
                }
            }

            if (renderZ) {
                datas.add(makeLaser(type, vecs[0][0][1], vecs[0][1][1], Direction.Axis.Y));
            }
        }

        if (renderZ) {
            datas.add(makeLaser(type, vecs[0][0][0], vecs[0][0][1], Direction.Axis.Z));

            if (renderX) {
                datas.add(makeLaser(type, vecs[1][0][0], vecs[1][0][1], Direction.Axis.Z));

                if (renderY) {
                    datas.add(makeLaser(type, vecs[1][1][0], vecs[1][1][1], Direction.Axis.Z));
                }
            }

            if (renderY) {
                datas.add(makeLaser(type, vecs[0][1][0], vecs[0][1][1], Direction.Axis.Z));
            }
        }

        box.laserData = datas.toArray(new LaserData_BC8[0]);
        box.lastMin = box.min();
        box.lastMax = box.max();
        box.lastType = type;
    }

    private static LaserData_BC8 makeLaser(
            LaserData_BC8.LaserType type,
            Vec3 min,
            Vec3 max,
            Direction.Axis axis
    ) {
        Direction faceForMin = Direction.getFacingFromAxis(Direction.AxisDirection.POSITIVE, axis);
        Direction faceForMax = Direction.getFacingFromAxis(Direction.AxisDirection.NEGATIVE, axis);

        Vec3 one = min.add(
                faceForMin.getStepX() * 0.0625D,
                faceForMin.getStepY() * 0.0625D,
                faceForMin.getStepZ() * 0.0625D
        );

        Vec3 two = max.add(
                faceForMax.getStepX() * 0.0625D,
                faceForMax.getStepY() * 0.0625D,
                faceForMax.getStepZ() * 0.0625D
        );

        return new LaserData_BC8(type, one, two, RENDER_SCALE);
    }
}