package com.tamilquran.ift.utils;

import android.graphics.Color;

public final class ColorUtils {

    private ColorUtils() {
    }

    public static boolean isLight(int color) {
        double luminance = (0.299 * Color.red(color)
                + 0.587 * Color.green(color)
                + 0.114 * Color.blue(color)) / 255d;
        return luminance > 0.5d;
    }

    public static int blend(int colorA, int colorB, float ratioB) {
        float ratioA = 1f - ratioB;
        int r = (int) (Color.red(colorA) * ratioA + Color.red(colorB) * ratioB);
        int g = (int) (Color.green(colorA) * ratioA + Color.green(colorB) * ratioB);
        int b = (int) (Color.blue(colorA) * ratioA + Color.blue(colorB) * ratioB);
        return Color.rgb(r, g, b);
    }
}
