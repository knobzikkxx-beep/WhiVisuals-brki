package com.whivisuals;

public class WhiConfig {
    public static boolean watermark = true;
    public static boolean targetHud = true;
    public static boolean keystrokes = true;
    public static boolean armorHud = true;
    public static boolean fpsBoost = true;
    public static int themeIndex = 0;

    public static int getAccentColor() {
        return switch (themeIndex) {
            case 1 -> 0xFFB84DFF;
            case 2 -> 0xFFFF3B5C;
            case 3 -> 0xFF00D4FF;
            default -> 0xFF00FF88;
        };
    }

    public static String getThemeName() {
        return switch (themeIndex) {
            case 1 -> "Cyber Purple";
            case 2 -> "Crimson Red";
            case 3 -> "Ice Cyan";
            default -> "Neon Green";
        };
    }
}
