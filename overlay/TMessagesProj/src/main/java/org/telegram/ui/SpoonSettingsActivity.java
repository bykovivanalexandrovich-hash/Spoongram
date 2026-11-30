package org.telegram.utils.settings;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.LocaleController;

/** Spoongram mod settings. Stored in their own SharedPreferences file. */
public final class SpoonSettings {

    public static final String HIDE_TYPING = "hide_typing";
    public static final String HIDE_SPONSORED = "hide_sponsored";
    public static final String HIDE_PREMIUM_ROWS = "hide_premium_rows";
    public static final String HIDE_STARS_ROWS = "hide_stars_rows";

    private SpoonSettings() {}

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences("spoongram", Context.MODE_PRIVATE);
    }

    public static boolean get(String key) {
        return prefs().getBoolean(key, false);
    }

    public static void toggle(String key) {
        prefs().edit().putBoolean(key, !get(key)).apply();
    }

    public static boolean hideTyping() {
        return get(HIDE_TYPING);
    }

    public static boolean hideSponsored() {
        return get(HIDE_SPONSORED);
    }

    public static boolean hidePremiumRows() {
        return get(HIDE_PREMIUM_ROWS);
    }

    public static boolean hideStarsRows() {
        return get(HIDE_STARS_ROWS);
    }

    /** Picks the Russian text when the app language is Russian, English otherwise. */
    public static String t(String en, String ru) {
        try {
            if ("ru".equals(LocaleController.getInstance().getCurrentLocale().getLanguage())) {
                return ru;
            }
        } catch (Throwable ignore) {
        }
        return en;
    }
}
