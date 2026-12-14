package dragonshoard.forestry.core.machines.inventory;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.core.Direction;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

public class MachineSide {

    public static final EnumSet<Direction> TOP_AND_BOTTOM =
            EnumSet.of(Direction.UP, Direction.DOWN);

    public static final EnumSet<Direction> NONE =
            EnumSet.noneOf(Direction.class);

    public static final EnumSet<Direction> TOP =
            EnumSet.of(Direction.UP);

    public static final EnumSet<Direction> BOTTOM =
            EnumSet.of(Direction.DOWN);

    public static final EnumSet<Direction> SIDES =
            EnumSet.of(
                    Direction.NORTH,
                    Direction.SOUTH,
                    Direction.EAST,
                    Direction.WEST
            );

    private static final List<Direction> ALL = List.of(
            Direction.UP,
            Direction.DOWN,
            Direction.NORTH,
            Direction.SOUTH,
            Direction.EAST,
            Direction.WEST
    );

    public static String asString(Collection<Direction> sides) {
        if (sides.containsAll(ALL)) {
            return Translator.translateToLocal(Constants.FORESTRY_LANG_PREFIX + ".side.any");
        }

        if (sides.isEmpty()) {
            return Translator.translateToLocal(Constants.FORESTRY_LANG_PREFIX + ".side.none");
        }

        if (sides.containsAll(SIDES) && SIDES.containsAll(sides)) {
            return Translator.translateToLocal(Constants.FORESTRY_LANG_PREFIX + ".side.sides");
        }

        StringBuilder text = new StringBuilder();
        boolean firstSide = true;

        List<Direction> sortedSides = new ArrayList<>(sides);
        sortedSides.sort(Comparator.comparingInt(ALL::indexOf));

        for (Direction side : sortedSides) {
            String localized = Translator.translateToLocal(
            		Constants.FORESTRY_LANG_PREFIX +
                    ".side." + side.getName()
            );

            if (!firstSide) {
                text.append(", ");
            }

            firstSide = false;
            text.append(localized);
        }

        return text.toString();
    }
}