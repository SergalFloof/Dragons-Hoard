
package dragonshoard.core.client.render.laser;

import java.util.Objects;

import dragonshoard.api.core.render.ISprite;
import dragonshoard.core.client.sprite.SpriteHolderRegistry;
import net.minecraft.world.phys.Vec3;

public class LaserData_BC8 {

    public final LaserType laserType;
    public final Vec3 start;
    public final Vec3 end;
    public final double scale;
    public final boolean enableDiffuse;
    public final boolean doubleFace;
    public final int minBlockLight;

    private final int hash;

    public LaserData_BC8(LaserType laserType, Vec3 start, Vec3 end, double scale) {
        this(laserType, start, end, scale, true, false, 0);
    }

    public LaserData_BC8(
            LaserType laserType,
            Vec3 start,
            Vec3 end,
            double scale,
            boolean enableDiffuse,
            boolean doubleFace,
            int minBlockLight
    ) {
        this.laserType = laserType;
        this.start = start;
        this.end = end;
        this.scale = scale;
        this.enableDiffuse = enableDiffuse;
        this.doubleFace = doubleFace;
        this.minBlockLight = minBlockLight;

        this.hash = Objects.hash(
                laserType,
                start,
                end,
                Double.doubleToLongBits(scale),
                enableDiffuse,
                doubleFace,
                minBlockLight
        );
    }

    @Override
    public int hashCode() {
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }

        if (obj == null || obj.getClass() != getClass()) {
            return false;
        }

        LaserData_BC8 other = (LaserData_BC8) obj;

        return laserType == other.laserType
                && start.equals(other.start)
                && end.equals(other.end)
                && Double.compare(scale, other.scale) == 0
                && enableDiffuse == other.enableDiffuse
                && doubleFace == other.doubleFace
                && minBlockLight == other.minBlockLight;
    }

    public static class LaserType {

        public final LaserRow capStart;
        public final LaserRow capEnd;
        public final LaserRow start;
        public final LaserRow end;
        public final LaserRow[] variations;

        public LaserType(
                LaserRow capStart,
                LaserRow start,
                LaserRow[] middle,
                LaserRow end,
                LaserRow capEnd
        ) {
            this.capStart = capStart;
            this.start = start;
            this.variations = middle;
            this.end = end;
            this.capEnd = capEnd;
        }

        public LaserType(LaserType from, SpriteHolderRegistry.SpriteHolder replacementSprite) {
            this.capStart = new LaserRow(from.capStart, replacementSprite);
            this.capEnd = new LaserRow(from.capEnd, replacementSprite);
            this.start = new LaserRow(from.start, replacementSprite);
            this.end = new LaserRow(from.end, replacementSprite);

            this.variations = new LaserRow[from.variations.length];

            for (int i = 0; i < variations.length; i++) {
                variations[i] = new LaserRow(from.variations[i], replacementSprite);
            }
        }
    }

    public static class LaserRow {

        public final ISprite sprite;
        public final double uMin;
        public final double vMin;
        public final double uMax;
        public final double vMax;
        public final int width;
        public final int height;
        public final LaserSide[] validSides;

        public LaserRow(
                ISprite sprite,
                int uMin,
                int vMin,
                int uMax,
                int vMax,
                int textureSize,
                LaserSide... sides
        ) {
            this.sprite = sprite;
            this.uMin = (double) uMin / textureSize;
            this.vMin = (double) vMin / textureSize;
            this.uMax = (double) uMax / textureSize;
            this.vMax = (double) vMax / textureSize;

            this.width = uMax - uMin;
            this.height = vMax - vMin;

            this.validSides = sides == null || sides.length == 0
                    ? LaserSide.VALUES
                    : sides;
        }

        public LaserRow(
                ISprite sprite,
                int uMin,
                int vMin,
                int uMax,
                int vMax,
                LaserSide... sides
        ) {
            this(sprite, uMin, vMin, uMax, vMax, 16, sides);
        }

        public LaserRow(LaserRow from, ISprite sprite) {
            this.sprite = sprite;
            this.uMin = from.uMin;
            this.vMin = from.vMin;
            this.uMax = from.uMax;
            this.vMax = from.vMax;
            this.width = from.width;
            this.height = from.height;
            this.validSides = from.validSides;
        }
    }

    public enum LaserSide {
        TOP,
        BOTTOM,
        LEFT,
        RIGHT;

        public static final LaserSide[] VALUES = values();
    }
}
