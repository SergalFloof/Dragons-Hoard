package com.jiraiyah.morePistons.utility;

import net.minecraft.network.chat.Component;
import net.minecraft.client.resources.language.I18n;

public final class Lang {

    public static final String PREFIX = "morepistons.";

    private Lang() {
    }

    public static String localize(String key) {
        return localize(key, true);
    }

    public static String localize(String key, boolean appendPrefix) {
        String translationKey = appendPrefix ? PREFIX + key : key;
        return I18n.get(translationKey);
    }

    public static String[] localizeList(String key) {
        return localize(key).split("\\|");
    }

    public static Component component(String key) {
        return Component.translatable(PREFIX + key);
    }
}