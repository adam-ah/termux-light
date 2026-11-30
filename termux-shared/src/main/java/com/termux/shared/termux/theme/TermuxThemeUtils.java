package com.termux.shared.termux.theme;

import android.content.Context;
import android.graphics.Typeface;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.res.ResourcesCompat;

import com.termux.shared.R;
import com.termux.shared.logger.Logger;
import com.termux.shared.termux.TermuxConstants;
import com.termux.shared.termux.settings.preferences.TermuxPreferenceConstants.TERMUX_APP;
import com.termux.shared.termux.settings.properties.TermuxPropertyConstants;
import com.termux.shared.termux.settings.properties.TermuxSharedProperties;
import com.termux.shared.theme.NightMode;
import com.termux.shared.theme.ThemeUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class TermuxThemeUtils {

    private static final String LOG_TAG = "TermuxThemeUtils";

    public static final double MINIMUM_TEXT_CONTRAST_RATIO = 4.5;

    /** Colors 7 and 15 stay light since apps mostly use them as backgrounds; as text, minimum contrast darkens them. */
    private static final String[][] LIGHT_TERMINAL_THEME_COLORS = {
        {"background", "#fafafa"},
        {"foreground", "#1f2328"},
        {"cursor", "#1f2328"},
        {"color0", "#1f2328"},
        {"color1", "#c4231f"},
        {"color2", "#19733a"},
        {"color3", "#875f00"},
        {"color4", "#1e5fc8"},
        {"color5", "#9b2ea8"},
        {"color6", "#0b7285"},
        {"color7", "#d8dde2"},
        {"color8", "#5f6870"},
        {"color9", "#a8191a"},
        {"color10", "#25622f"},
        {"color11", "#6f4d00"},
        {"color12", "#1a4d9e"},
        {"color13", "#7d2290"},
        {"color14", "#0a5c6b"},
        {"color15", "#eef0f2"},
    };

    /** Get the {@link TermuxPropertyConstants#KEY_NIGHT_MODE} value from the properties file on disk
     * and set it to app wide night mode value. */
    public static void setAppNightMode(@NonNull Context context) {
        NightMode.setAppNightMode(TermuxSharedProperties.getNightMode(context));
    }

    /** Set name as app wide night mode value. */
    public static void setAppNightMode(@Nullable String name) {
        NightMode.setAppNightMode(name);
    }

    /** Pass the activity context, since auto follows its local night mode set from the night-mode property. */
    public static boolean shouldUseLightTerminalTheme(@NonNull Context context, @Nullable String terminalTheme) {
        if (TERMUX_APP.VALUE_TERMINAL_THEME_LIGHT.equals(terminalTheme)) return true;
        if (TERMUX_APP.VALUE_TERMINAL_THEME_DARK.equals(terminalTheme)) return false;
        return !ThemeUtils.isNightModeEnabled(context);
    }

    @NonNull
    public static Properties getLightTerminalThemeColors() {
        Properties properties = new Properties();
        for (String[] color : LIGHT_TERMINAL_THEME_COLORS)
            properties.setProperty(color[0], color[1]);
        return properties;
    }

    /** Termux:Styling writes only a comment for its "Default" choice, so empty properties mean the theme setting applies. */
    @NonNull
    public static Properties getTerminalColorProperties() throws IOException {
        Properties properties = new Properties();
        File colorsFile = TermuxConstants.TERMUX_COLOR_PROPERTIES_FILE;
        if (colorsFile.isFile()) {
            try (InputStream in = new FileInputStream(colorsFile)) {
                properties.load(in);
            }
        }
        return properties;
    }

    public static boolean hasCustomTerminalColors() {
        try {
            return !getTerminalColorProperties().isEmpty();
        } catch (IOException e) {
            Logger.logStackTraceWithMessage(LOG_TAG, "Failed to read " + TermuxConstants.TERMUX_COLOR_PROPERTIES_FILE_PATH, e);
            return false;
        }
    }

    @NonNull
    public static Typeface getDefaultTerminalTypeface(@NonNull Context context) {
        try {
            Typeface typeface = ResourcesCompat.getFont(context, R.font.jetbrains_mono_nl_regular);
            if (typeface != null) return typeface;
        } catch (Exception e) {
            Logger.logStackTraceWithMessage(LOG_TAG, "Failed to load the bundled terminal font", e);
        }
        return Typeface.MONOSPACE;
    }

}
