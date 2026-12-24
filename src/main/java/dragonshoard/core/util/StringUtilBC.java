
package dragonshoard.core.util;

import com.google.common.base.Splitter;
import java.text.DecimalFormat;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fluids.FluidStack;

public final class StringUtilBC {

    public static final Splitter newLineSplitter = Splitter.on("\n");

    private static final DecimalFormat displayDecimalFormat =
            new DecimalFormat("#####0.00");

    public static List<String> splitIntoLines(String string) {
        return newLineSplitter.splitToList(string);
    }

    public static String formatStringForWhite(String string) {
        return formatStringImpl(string, ColourUtil.getTextFormatForWhite);
    }

    public static String formatStringForBlack(String string) {
        return formatStringImpl(string, ColourUtil.getTextFormatForBlack);
    }

    private static String formatStringImpl(
            String string,
            Function<ChatFormatting, ChatFormatting> fn
    ) {
        StringBuilder out = new StringBuilder(string.length());

        for (int i = 0; i < string.length(); i++) {
            char c = string.charAt(i);

            if (c == '§' && i + 1 < string.length()) {
                char after = string.charAt(++i);
                ChatFormatting colour = ChatFormatting.getByCode(after);

                if (colour == null || !colour.isColor()) {
                    out.append(c).append(after);
                } else {
                    out.append(fn.apply(colour));
                }
            } else {
                out.append(c);
            }
        }

        return out.toString();
    }

    public static String blockPosToString(BlockPos pos) {
        if (pos == null) {
            return "null";
        }

        return pos.getX() + ", " + pos.getY() + ", " + pos.getZ();
    }

    public static String blockPosAsSizeToString(BlockPos pos) {
        if (pos == null) {
            return "null";
        }

        return pos.getX() + "x" + pos.getY() + "x" + pos.getZ();
    }

    public static String fluidToString(FluidStack fluid) {
        if (fluid == null) {
            return "null";
        }

        return fluid.getAmount() + "mb "
                + fluid.getFluid().getFluidType().getDescription().getString();
    }

    public static String vec3ToDispString(Vec3 vec) {
        if (vec == null) {
            return "null";
        }

        return displayDecimalFormat.format(vec.x) + ", "
                + displayDecimalFormat.format(vec.y) + ", "
                + displayDecimalFormat.format(vec.z);
    }

    public static String vec3ToDispString(Vec3i vec) {
        if (vec == null) {
            return "null";
        }

        return vec.getX() + ", " + vec.getY() + ", " + vec.getZ();
    }

    public static <T> Comparator<T> compareBasicReadable(
            Function<T, String> keyExtractor
    ) {
        return Comparator.comparing(keyExtractor, compareBasicReadable());
    }

    public static Comparator<String> compareBasicReadable() {
        return BasicReadableStringComparator.INSTANCE;
    }

    enum BasicReadableStringComparator implements Comparator<String> {
        INSTANCE;

        @Override
        public int compare(String o1, String o2) {
            String first = ColourUtil.stripAllFormatCodes(o1);
            String second = ColourUtil.stripAllFormatCodes(o2);

            return first.compareToIgnoreCase(second);
        }
    }
}
