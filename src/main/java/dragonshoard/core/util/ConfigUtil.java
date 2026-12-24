
package dragonshoard.core.util;



import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import dragonshoard.api.core.BCLog;

public final class ConfigUtil {

    private ConfigUtil() {
    }

    public static String getCategoryLanguageKey(String qualifiedName) {
        return "config." + qualifiedName;
    }

    public static String getPropertyLanguageKey(
            String categoryLanguageKey,
            String propertyName
    ) {
        return categoryLanguageKey + "." + propertyName;
    }

    public static <E extends Enum<E>> String[] getEnumValues(E[] possible) {
        String[] values = new String[possible.length];

        for (int i = 0; i < possible.length; i++) {
            values[i] = possible[i].name().toLowerCase(Locale.ROOT);
        }

        return values;
    }

    public static <E extends Enum<E>> E parseEnumForConfig(
            String value,
            E defaultOption
    ) {
        return parseEnumForConfig(
                value,
                defaultOption.getDeclaringClass().getEnumConstants(),
                defaultOption
        );
    }

    public static <E extends Enum<E>> E parseEnumForConfig(
            String value,
            E[] possible,
            E defaultOption
    ) {
        if (value == null || value.isEmpty()) {
            return defaultOption;
        }

        String normalized = value.toLowerCase(Locale.ROOT);
        List<E> matches = new ArrayList<>();

        for (E option : possible) {
            String name = option.name().toLowerCase(Locale.ROOT);

            if (name.startsWith(normalized)) {
                matches.add(option);
            }
        }

        if (matches.size() == 1) {
            return getAssumingEqual(value, matches.get(0), possible);
        }

        return getAssumingEqual(value, defaultOption, possible);
    }

    private static <E extends Enum<E>> E getAssumingEqual(
            String value,
            E mode,
            E[] possible
    ) {
        if (!mode.name().equalsIgnoreCase(value)) {
            BCLog.logger.warn(
                    "[lib.config] Unknown "
                            + mode.getClass().getSimpleName()
                            + " for value '" + value
                            + "', assuming " + mode.name()
            );

            BCLog.logger.warn("[lib.config] Possible values:");

            for (E option : possible) {
                BCLog.logger.info(
                        "[lib.config]  - '" 
                                + option.name().toLowerCase(Locale.ROOT)
                                + "'"
                );
            }
        }

        return mode;
    }
}
