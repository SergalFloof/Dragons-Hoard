
package dragonshoard.arboretum.core.utils;

import java.text.DecimalFormat;

import dragonshoard.core.util.Translator;

public final class TimeUtil {

    private TimeUtil() {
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
