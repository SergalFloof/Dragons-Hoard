
package dragonshoard.forestry.core.utils;

import java.util.Locale;
import java.util.regex.Pattern;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;

public class StringUtil {
	
	public static final String EMPTY_STRING = "";

    private static final Pattern CAMEL_CASE_TO_UNDERSCORES = Pattern.compile("(.)([A-Z])");

    public static String camelCaseToUnderscores(String uid) {
        return CAMEL_CASE_TO_UNDERSCORES.matcher(uid)
                .replaceAll("$1_$2")
                .toLowerCase(Locale.ENGLISH);
    }

    public static String append(String delim, String source, String appendix) {
        if (source.isEmpty()) {
            return appendix;
        }

        if (appendix.isEmpty()) {
            return source;
        }

        return source + delim + appendix;
    }

    public static String readableBoolean(boolean flag, String trueStr, String falseStr) {
        return flag ? trueStr : falseStr;
    }

    public static String floatAsPercent(float val) {
        return (int) (val * 100) + " %";
    }

    public static String line(int length) {
        StringBuilder line = new StringBuilder();

        for (int i = 0; i < length; i++) {
            line.append('-');
        }

        return line.toString();
    }

    public static int getLineHeight(int maxWidth, String... strings) {
        Font font = Minecraft.getInstance().font;

        int lineCount = 0;
        for (String string : strings) {
        	lineCount += font.split(Component.literal(string), maxWidth).size();
        }

        return lineCount * font.lineHeight;
    }
}
