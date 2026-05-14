package com.example.linklink.game;

import android.graphics.Color;

public final class AnimalIcons {
    private static final int[] CODE_POINTS = {
            0x1F431, 0x1F436, 0x1F42D, 0x1F439, 0x1F430,
            0x1F98A, 0x1F43B, 0x1F43C, 0x1F428, 0x1F42F,
            0x1F981, 0x1F42E, 0x1F437, 0x1F438, 0x1F435,
            0x1F414, 0x1F427, 0x1F426, 0x1F424, 0x1F986,
            0x1F989, 0x1F987, 0x1F43A, 0x1F417, 0x1F40C
    };

    private static final int[] TILE_COLORS = {
            Color.rgb(254, 226, 226), Color.rgb(255, 237, 213), Color.rgb(254, 249, 195),
            Color.rgb(220, 252, 231), Color.rgb(204, 251, 241), Color.rgb(207, 250, 254),
            Color.rgb(219, 234, 254), Color.rgb(224, 231, 255), Color.rgb(237, 233, 254),
            Color.rgb(252, 231, 243), Color.rgb(240, 253, 244), Color.rgb(236, 254, 255),
            Color.rgb(239, 246, 255), Color.rgb(250, 245, 255), Color.rgb(255, 241, 242),
            Color.rgb(245, 245, 244), Color.rgb(234, 179, 8), Color.rgb(45, 212, 191),
            Color.rgb(125, 211, 252), Color.rgb(196, 181, 253), Color.rgb(251, 207, 232),
            Color.rgb(187, 247, 208), Color.rgb(191, 219, 254), Color.rgb(253, 186, 116),
            Color.rgb(216, 180, 254)
    };

    private AnimalIcons() {
    }

    public static String iconFor(int id) {
        int index = Math.max(0, (id - 1) % CODE_POINTS.length);
        return new String(Character.toChars(CODE_POINTS[index]));
    }

    public static int colorFor(int id) {
        int index = Math.max(0, (id - 1) % TILE_COLORS.length);
        return TILE_COLORS[index];
    }
}
