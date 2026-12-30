package skibidi;

import net.minecraft.client.gui.DrawContext;

public final class Glass {
    public static int argb(int alpha, int rgb) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (rgb & 0xFFFFFF);
    }

    public static int accent(int alpha) {
        return argb(alpha, Config.ACCENTS[Config.accent]);
    }

    public static void round(DrawContext c, int x, int y, int w, int h, int r, int color) {
        r = Math.min(r, Math.min(w, h) / 2);
        for (int i = 0; i < r; i++) {
            double d = r - i - 0.5;
            int in = r - (int) Math.round(Math.sqrt(r * r - d * d));
            c.fill(x + in, y + i, x + w - in, y + i + 1, color);
            c.fill(x + in, y + h - i - 1, x + w - in, y + h - i, color);
        }
        c.fill(x, y + r, x + w, y + h - r, color);
    }

    /** Frosted pane: soft white tint, top sheen and a bright edge. */
    public static void pane(DrawContext c, int x, int y, int w, int h, float glow) {
        round(c, x, y, w, h, 6, argb(28 + (int) (30 * glow), 0xFFFFFF));
        c.fill(x + 6, y, x + w - 6, y + 1, argb(110, 0xFFFFFF));
        c.fillGradient(x + 2, y + 2, x + w - 2, y + h / 2, argb(24, 0xFFFFFF), argb(0, 0xFFFFFF));
        if (glow > 0.01f) c.fill(x + 6, y + h - 1, x + w - 6, y + h, accent((int) (220 * glow)));
    }
}
