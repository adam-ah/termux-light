package com.termux.shared.termux.theme;

import com.termux.terminal.TerminalColors;

import junit.framework.TestCase;

import java.util.Properties;

public class TermuxThemeUtilsTest extends TestCase {

    private static int color(Properties colors, String key) {
        return 0xFF000000 | Integer.parseInt(colors.getProperty(key).substring(1), 16);
    }

    public void testLightThemeTextColorsMeetMinimumContrastWithoutAdjustment() {
        Properties colors = TermuxThemeUtils.getLightTerminalThemeColors();
        int background = color(colors, "background");
        String[] textKeys = {"foreground", "cursor", "color0", "color1", "color2", "color3", "color4", "color5",
            "color6", "color8", "color9", "color10", "color11", "color12", "color13", "color14"};
        for (String key : textKeys) {
            double ratio = TerminalColors.getContrastRatio(color(colors, key), background);
            assertTrue(key + " contrast " + ratio, ratio >= TermuxThemeUtils.MINIMUM_TEXT_CONTRAST_RATIO);
        }
    }

    public void testLightThemeWhitesAreReadableAsBackgroundsForDefaultText() {
        Properties colors = TermuxThemeUtils.getLightTerminalThemeColors();
        int foreground = color(colors, "foreground");
        for (String key : new String[]{"color7", "color15"}) {
            double ratio = TerminalColors.getContrastRatio(foreground, color(colors, key));
            assertTrue(key + " contrast " + ratio, ratio >= TermuxThemeUtils.MINIMUM_TEXT_CONTRAST_RATIO);
        }
    }

}
