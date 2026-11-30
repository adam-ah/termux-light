package com.termux.terminal;

import junit.framework.TestCase;

public class TerminalColorsContrastTest extends TestCase {

    public void testContrastRatioExtremes() {
        assertEquals(21.0, TerminalColors.getContrastRatio(0xFF000000, 0xFFFFFFFF), 0.01);
        assertEquals(1.0, TerminalColors.getContrastRatio(0xFF808080, 0xFF808080), 0.0001);
    }

    public void testEnoughContrastIsUnchanged() {
        assertEquals(0xFF1F2328, TerminalColors.ensureMinimumContrast(0xFF1F2328, 0xFFFAFAFA, 4.5));
        assertEquals(0xFFFFFFFF, TerminalColors.ensureMinimumContrast(0xFFFFFFFF, 0xFF000000, 4.5));
    }

    public void testFaintTextIsDarkenedOnLightBackground() {
        int background = 0xFFFAFAFA;
        for (int foreground : new int[]{0xFFFFFFFF, 0xFFFFFF00, 0xFF00FFFF, 0xFFE5E5E5, 0xFFD7D7FF}) {
            int adjusted = TerminalColors.ensureMinimumContrast(foreground, background, 4.5);
            assertTrue(TerminalColors.getContrastRatio(adjusted, background) >= 4.5);
            assertTrue(TerminalColors.getRelativeLuminance(adjusted) < TerminalColors.getRelativeLuminance(background));
            assertTrue("Should not overshoot to black", TerminalColors.getContrastRatio(adjusted, background) < 5);
        }
    }

    public void testFaintTextIsLightenedOnDarkBackground() {
        int adjusted = TerminalColors.ensureMinimumContrast(0xFF202020, 0xFF000000, 4.5);
        assertTrue(TerminalColors.getContrastRatio(adjusted, 0xFF000000) >= 4.5);
    }

    public void testTextFlipsSideWhenItsOwnSideCannotReachRatio() {
        int midRed = 0xFFC4231F;
        int adjusted = TerminalColors.ensureMinimumContrast(0xFF1F2328, midRed, 4.5);
        assertTrue(TerminalColors.getContrastRatio(adjusted, midRed) >= 4.5);
        assertTrue(TerminalColors.getRelativeLuminance(adjusted) > TerminalColors.getRelativeLuminance(midRed));
    }

    public void testUnreachableRatioReturnsBestExtreme() {
        assertEquals(0xFF000000, TerminalColors.ensureMinimumContrast(0xFF777777, 0xFF777777, 21));
        assertEquals(0xFFFFFFFF, TerminalColors.ensureMinimumContrast(0xFF555555, 0xFF555555, 21));
    }

    public void testMixColors() {
        assertEquals(0xFF808080, TerminalColors.mixColors(0xFF000000, 0xFFFFFFFF, 128 / 255.0));
        assertEquals(0xFF123456, TerminalColors.mixColors(0xFF123456, 0xFFFFFFFF, 0));
        assertEquals(0xFFFFFFFF, TerminalColors.mixColors(0xFF123456, 0xFFFFFFFF, 1));
    }

    public void testSchemeResetClearsMinimumContrast() {
        TerminalColorScheme scheme = new TerminalColorScheme();
        scheme.setMinimumContrastRatio(4.5);
        assertEquals(4.5, scheme.getMinimumContrastRatio());
        scheme.updateWith(new java.util.Properties());
        assertEquals(1.0, scheme.getMinimumContrastRatio());
    }

}
