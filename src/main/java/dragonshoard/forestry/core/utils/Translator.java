
package dragonshoard.forestry.core.utils;

import java.text.NumberFormat;
import java.util.IllegalFormatException;
import java.util.Locale;

import javax.annotation.Nullable;

import dragonshoard.core.util.Log;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.locale.Language;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.DistExecutor;

/**
 * Localization and number-formatting utilities.
 */
public final class Translator {

	@Nullable
	private static NumberFormat percentFormat;

	@Nullable
	private static NumberFormat numberFormat;

	@Nullable
	private static Locale cachedLocale;

	private Translator() {
	}

	/**
	 * Returns a localized translation, or the key when unavailable.
	 */
	public static String translateToLocal(String key) {
		String translation = DistExecutor.unsafeCallWhenOn(
				Dist.CLIENT,
				() -> () -> ClientTranslator.translate(key)
				);

		return translation != null ? translation : key;
	}

	public static String translateToLocal(ResourceLocation key) {
		return translateToLocal(key.getNamespace() + "." + key.getPath());
	}

	/**
	 * Returns a localized translation without applying String.format.
	 * Use this for translation strings that contain literal placeholders
	 * such as %SPECIES or %TYPE.
	 */
	public static String translateToLocalUnformatted(String key) {
		String translation = DistExecutor.unsafeCallWhenOn(
				Dist.CLIENT,
				() -> () -> ClientTranslator.translateUnformatted(key)
				);

		return translation != null ? translation : key;
	}

	/**
	 * Returns a localized translation with formatting arguments.
	 */
	public static String translateToLocalFormatted(
			String key,
			Object... format
			) {
		String translated = translateToLocal(key);

		try {
			return String.format(Locale.ROOT, translated, format);
		} catch (IllegalFormatException e) {
			// Formatting problems are an internal localization issue. Never
			// expose the diagnostic text as an item name or GUI tooltip.
			Log.error(
					"Could not format translation '" + key
							+ "' with value '" + translated
							+ "' and arguments " + java.util.Arrays.toString(format),
					e
			);
			return translated;
		}
	}

	public static String translateToLocalFormatted(
			ResourceLocation key,
			Object... format
			) {
		return translateToLocalFormatted(
				key.getNamespace() + "." + key.getPath(),
				format
				);
	}

	/**
	 * Checks whether a translation exists on the client.
	 */
	public static boolean canTranslateToLocal(String key) {
		Boolean result = DistExecutor.unsafeCallWhenOn(
				Dist.CLIENT,
				() -> () -> ClientTranslator.hasTranslation(key)
				);

		return Boolean.TRUE.equals(result);
	}

	/**
	 * Returns the current client locale, or the system locale on a server.
	 */


	public static Locale getLocale() {
		Locale locale = DistExecutor.<Locale>unsafeCallWhenOn(
				Dist.CLIENT,
				() -> ClientTranslator::getLocale
				);

		return locale != null ? locale : Locale.getDefault();
	}



	/**
	 * Returns a percentage formatter for the current locale.
	 */
	public static synchronized NumberFormat getPercentFormat() {
		updateFormatters();

		return percentFormat;
	}

	/**
	 * Returns a number formatter for the current locale.
	 */
	public static synchronized NumberFormat getNumberFormat() {
		updateFormatters();

		return numberFormat;
	}

	/**
	 * Invalidates cached number formatters.
	 */
	public static synchronized void onResourceReload() {
		percentFormat = null;
		numberFormat = null;
		cachedLocale = null;
	}

	private static synchronized void updateFormatters() {
		Locale locale = getLocale();

		if (percentFormat == null
				|| numberFormat == null
				|| !locale.equals(cachedLocale)) {

			cachedLocale = locale;
			percentFormat = NumberFormat.getPercentInstance(locale);
			numberFormat = NumberFormat.getNumberInstance(locale);
		}
	}

	@OnlyIn(Dist.CLIENT)
	private static final class ClientTranslator {

		private static String translate(String key) {
		    return Language.getInstance()
		            .getOrDefault(key);
		}

		private static String translateUnformatted(String key) {
			return Language.getInstance().getOrDefault(key);
		}

		private static boolean hasTranslation(String key) {
			return I18n.exists(key);
		}

		private static Locale getLocale() {
			String language = Minecraft.getInstance()
					.getLanguageManager()
					.getSelected();

			return Locale.forLanguageTag(language.replace('_', '-'));
		}
	}
}
