
package dragonshoard.forestry.core.utils;

import java.util.IllegalFormatException;
import java.util.Locale;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;

public final class Translator {

    private Translator() {
    }

    public static String translateToLocal(String key) {
        return Component.translatable(key).getString();
    }

    public static boolean canTranslateToLocal(String key) {
        return I18n.exists(key);
    }

    public static String translateToLocalFormatted(
            String key,
            Object... format) {
        String translated = translateToLocal(key);

        try {
            return String.format(Locale.ROOT, translated, format);
        } catch (IllegalFormatException e) {
            String errorMessage = "Format error: " + translated;
            Log.error(errorMessage, e);
            return errorMessage;
        }
    }
}
