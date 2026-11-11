
package dragonshoard.forestry.core.config;

import java.util.Arrays;
import java.util.List;

import net.minecraftforge.common.ForgeConfigSpec;

import dragonshoard.forestry.core.utils.Translator;

/**
 * Helpers for defining localized Forge 1.20.1 configuration values.
 *
 * ForgeConfigSpec values must be declared while building the spec.
 * Unlike the legacy Configuration API, values cannot be created
 * dynamically by calling getBoolean(category, name, defaultValue).
 */
public final class LocalizedConfiguration {

    private LocalizedConfiguration() {
    }

    public static String languageKey(String category, String name) {
        return "for.config." + category + "." + name;
    }

    public static String localizedComment(
            String category,
            String name,
            Object... args) {

        String key = languageKey(category, name) + ".comment";

        if (Translator.canTranslateToLocal(key)) {
            return Translator.translateToLocalFormatted(key, args);
        }

        return "";
    }

    public static ForgeConfigSpec.BooleanValue defineBoolean(
            ForgeConfigSpec.Builder builder,
            String category,
            String name,
            boolean defaultValue,
            Object... args) {

        return builder
                .comment(localizedComment(category, name, args)
                        + " [default: " + defaultValue + "]")
                .translation(languageKey(category, name))
                .define(name, defaultValue);
    }

    public static ForgeConfigSpec.IntValue defineInt(
            ForgeConfigSpec.Builder builder,
            String category,
            String name,
            int defaultValue,
            int minValue,
            int maxValue,
            Object... args) {

        return builder
                .comment(localizedComment(category, name, args)
                        + " [default: " + defaultValue + "]")
                .translation(languageKey(category, name))
                .defineInRange(name, defaultValue, minValue, maxValue);
    }

    public static ForgeConfigSpec.DoubleValue defineDouble(
            ForgeConfigSpec.Builder builder,
            String category,
            String name,
            double defaultValue,
            double minValue,
            double maxValue,
            Object... args) {

        return builder
                .comment(localizedComment(category, name, args)
                        + " [default: " + defaultValue + "]")
                .translation(languageKey(category, name))
                .defineInRange(name, defaultValue, minValue, maxValue);
    }

    public static ForgeConfigSpec.ConfigValue<String> defineString(
            ForgeConfigSpec.Builder builder,
            String category,
            String name,
            String defaultValue,
            String... validValues) {

        List<String> allowedValues = Arrays.asList(validValues);
        String comment = localizedComment(category, name)
                + " [default: " + defaultValue + "]";

        if (!allowedValues.isEmpty()) {
            comment += " [valid: " + allowedValues + "]";
        }

        return builder
                .comment(comment)
                .translation(languageKey(category, name))
                .define(name, defaultValue,
                        value -> allowedValues.isEmpty()
                                || allowedValues.contains(value));
    }

    public static ForgeConfigSpec.ConfigValue<List<? extends String>> defineStringList(
            ForgeConfigSpec.Builder builder,
            String category,
            String name,
            List<String> defaultValue,
            String... validValues) {

        List<String> allowedValues = Arrays.asList(validValues);
        String comment = localizedComment(category, name)
                + " [default: " + defaultValue + "]";

        if (!allowedValues.isEmpty()) {
            comment += " [valid: " + allowedValues + "]";
        }

        return builder
                .comment(comment)
                .translation(languageKey(category, name))
                .defineList(
                        name,
                        defaultValue,
                        value -> value instanceof String stringValue
                                && (allowedValues.isEmpty()
                                || allowedValues.contains(stringValue))
                );
    }

    public static ForgeConfigSpec.EnumValue<EnergyDisplayMode> defineEnergyDisplayMode(
            ForgeConfigSpec.Builder builder,
            String category,
            String name,
            EnergyDisplayMode defaultValue) {

        return builder
                .comment(localizedComment(category, name)
                        + " [default: " + defaultValue.name() + "]")
                .translation(languageKey(category, name))
                .defineEnum(name, defaultValue);
    }
}
