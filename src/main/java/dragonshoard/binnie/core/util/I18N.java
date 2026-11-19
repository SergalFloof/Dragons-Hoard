package dragonshoard.binnie.core.util;

import dragonshoard.binnie.core.ModId;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.DistExecutor;

import javax.annotation.Nullable;
import java.text.NumberFormat;
import java.util.Locale;

public final class I18N {

    @Nullable
    private static NumberFormat percentFormat;

    @Nullable
    private static NumberFormat numberFormat;

    private I18N() {
    }

    public static void onResourceReload() {
        percentFormat = null;
        numberFormat = null;
    }

    public static NumberFormat getPercentFormat() {
        if (percentFormat == null) {
            percentFormat = NumberFormat.getPercentInstance(getLocale());
        }

        return percentFormat;
    }

    public static NumberFormat getNumberFormat() {
        if (numberFormat == null) {
            numberFormat = NumberFormat.getNumberInstance(getLocale());
        }

        return numberFormat;
    }

    public static String localiseOrBlank(String key) {
        String translation = localise(key);
        return translation.equals(key) ? "" : translation;
    }

    public static String localise(String key) {
        String translation = DistExecutor.unsafeCallWhenOn(
                Dist.CLIENT,
                () -> () -> I18NClient.localise(key)
        );

        return translation != null ? translation : key;
    }

    public static String localise(ModId modId, String path, Object... format) {
        return localise(modId.getDomain() + "." + path, format);
    }

    public static String localise(ResourceLocation key) {
        return localise(key.getNamespace() + "." + key.getPath());
    }

    public static boolean canLocalise(String key) {
        Boolean result = DistExecutor.unsafeCallWhenOn(
                Dist.CLIENT,
                () -> () -> I18NClient.canLocalise(key)
        );

        return Boolean.TRUE.equals(result);
    }

    public static String localise(String key, Object... format) {
        String translation = DistExecutor.unsafeCallWhenOn(
                Dist.CLIENT,
                () -> () -> I18NClient.localise(key, format)
        );

        if (translation != null) {
            return translation;
        }

        return format.length == 0 ? key : String.format(Locale.getDefault(), key, format);
    }

    public static String localise(ResourceLocation key, Object... format) {
        return localise(key.getNamespace() + "." + key.getPath(), format);
    }

    public static Locale getLocale() {
        Locale locale = DistExecutor.unsafeCallWhenOn(
                Dist.CLIENT,
                () -> () -> I18NClient.getLocale()
        );

        return locale != null ? locale : Locale.getDefault();
    }

    private static final class I18NClient {

        @OnlyIn(Dist.CLIENT)
        private static String localise(String key) {
            return net.minecraft.client.resources.language.I18n.get(key);
        }

        @OnlyIn(Dist.CLIENT)
        private static String localise(String key, Object... format) {
            return net.minecraft.client.resources.language.I18n.get(key, format);
        }

        @OnlyIn(Dist.CLIENT)
        private static boolean canLocalise(String key) {
            return net.minecraft.client.resources.language.I18n.exists(key);
        }

        @OnlyIn(Dist.CLIENT)
        private static Locale getLocale() {
            String language = net.minecraft.client.Minecraft.getInstance()
                    .getLanguageManager()
                    .getSelected();

            return Locale.forLanguageTag(language.replace('_', '-'));
        }
    }
}