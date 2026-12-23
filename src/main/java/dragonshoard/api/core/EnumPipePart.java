package dragonshoard.api.core;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import net.minecraft.core.Direction;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.StringTag;
import net.minecraft.util.StringRepresentable;

public enum EnumPipePart implements StringRepresentable {

    DOWN(Direction.DOWN),
    UP(Direction.UP),
    NORTH(Direction.NORTH),
    SOUTH(Direction.SOUTH),
    WEST(Direction.WEST),
    EAST(Direction.EAST),
    CENTER(null);

    public static final EnumPipePart[] VALUES = values();
    public static final EnumPipePart[] FACES;
    public static final EnumPipePart[] HORIZONTALS;

    private static final Map<Direction, EnumPipePart> FACING_MAP = new HashMap<>();
    private static final Map<String, EnumPipePart> NAME_MAP = new HashMap<>();

    private static final int MAX_VALUES = VALUES.length;

    public final Direction face;

    static {
        for (EnumPipePart part : VALUES) {
            NAME_MAP.put(part.name(), part);

            if (part.face != null) {
                FACING_MAP.put(part.face, part);
            }
        }

        FACES = fromFacingArray(Direction.values());
        HORIZONTALS = fromFacingArray(
                Direction.Plane.HORIZONTAL.stream().toArray(Direction[]::new)
        );
    }

    private static EnumPipePart[] fromFacingArray(Direction... directions) {
        EnumPipePart[] parts = new EnumPipePart[directions.length];

        for (int i = 0; i < directions.length; i++) {
            parts[i] = fromFacing(directions[i]);
        }

        return parts;
    }

    public static int ordinal(Direction face) {
        return face == null ? 6 : face.ordinal();
    }

    public static EnumPipePart fromFacing(Direction face) {
        if (face == null) {
            return CENTER;
        }

        return FACING_MAP.get(face);
    }

    public static EnumPipePart[] validFaces() {
        return FACES;
    }

    public static EnumPipePart fromMeta(int meta) {
        if (meta < 0 || meta >= MAX_VALUES) {
            return CENTER;
        }

        return VALUES[meta];
    }

    EnumPipePart(Direction face) {
        this.face = face;
    }

    public int getIndex() {
        return face == null ? 6 : face.ordinal();
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    @Deprecated
    public String func_176610_l() {
        return getSerializedName();
    }

    public EnumPipePart next() {
        return switch (this) {
            case DOWN -> EAST;
            case EAST -> NORTH;
            case NORTH -> SOUTH;
            case SOUTH -> UP;
            case UP -> WEST;
            case WEST, CENTER -> DOWN;
        };
    }

    public EnumPipePart opposite() {
        if (this == CENTER) {
            return CENTER;
        }

        return fromFacing(face.getOpposite());
    }

    public static EnumPipePart readFromNBT(Tag tag) {
        if (tag == null) {
            return CENTER;
        }

        if (tag instanceof StringTag stringTag) {
            return NAME_MAP.getOrDefault(stringTag.getAsString(), CENTER);
        }

        if (tag instanceof NumericTag numericTag) {
            int ordinal = numericTag.getAsInt();

            if (ordinal < 0 || ordinal > 6) {
                return CENTER;
            }

            return VALUES[ordinal];
        }

        return CENTER;
    }

    public Tag writeToNBT() {
        return StringTag.valueOf(name());
    }
}