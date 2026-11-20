
package dragonshoard.forestry.core.utils;

import java.text.DecimalFormat;

public final class TimeUtil {

    private TimeUtil() {
    }

    /**
     * Converts Minecraft ticks into a readable duration.
     * There are 20 ticks per second.
     */
    public static String getTimeString(int time) {
        double seconds = time / 20.0;
        double minutes = seconds / 60.0;
        double hours = minutes / 60.0;

        DecimalFormat format = new DecimalFormat("#.0");

        if (hours >= 1.0) {
            return format.format(hours) + " hours";
        }

        if (minutes >= 1.0) {
            return format.format(minutes) + " min.";
        }

        return format.format(seconds) + " sec.";
    }

    /**
     * Converts Minecraft ticks into Minecraft days.
     * One Minecraft day is 24,000 ticks.
     */
    public static String getMCDayString(float time) {
        float days = time / 24000.0f;
        DecimalFormat format = new DecimalFormat("#.#");

        return Translator.translateToLocalFormatted(
                "genetics.gui.analyst.biology.mcDays",
                format.format(days)
        );
    }
}
