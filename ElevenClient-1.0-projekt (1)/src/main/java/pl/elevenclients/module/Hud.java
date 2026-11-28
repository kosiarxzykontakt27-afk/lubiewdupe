package pl.elevenclients.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.font.TextRenderer;
import pl.elevenclients.config.ElevenConfig;
import pl.elevenclients.gui.Draw;

import java.util.List;

/**
 * HUD w stylu ciemnych, polprzezroczystych "pigulek": pojedyncze wiersze (left/right), pasek na srodku u gory (top)
 * oraz panele z naglowkiem i wierszami etykieta | wartosc (panelLeft/panelRight).
 */
public final class Hud {
    private static int yL = 6, yR = 6, yT = 6;
    /** Granice grup z ostatniej klatki: {x1, y1, x2, y2}, x1 > x2 = grupa pusta. Index 0 = lewa, 1 = prawa, 2 = gorny pasek. */
    public static final int[][] bounds = {{1, 1, 0, 0}, {1, 1, 0, 0}, {1, 1, 0, 0}};
    private static final int[][] building = {{1, 1, 0, 0}, {1, 1, 0, 0}, {1, 1, 0, 0}};
    private static final int H = 13, GAP = 3;
    private static final int EDGE = 0x1FFFFFFF, TEXT = 0xFFF2F2F6, DIM = 0xFFBFC0C9;

    private Hud() {}

    private static int fill() { return ((int) (ElevenConfig.hudOpacity * 255f) << 24); }

    public static void begin() {
        for (int g = 0; g < 3; g++) {
            bounds[g][0] = building[g][0]; bounds[g][1] = building[g][1]; bounds[g][2] = building[g][2]; bounds[g][3] = building[g][3];
            building[g][0] = 1; building[g][1] = 1; building[g][2] = 0; building[g][3] = 0;
        }
        yL = 6 + ElevenConfig.hudLY;
        yR = 6 + ElevenConfig.hudRY;
        yT = 6 + ElevenConfig.hudTY;
    }

    private static void grow(int g, int x1, int y1, int x2, int y2) {
        int[] b = building[g];
        if (b[0] > b[2]) { b[0] = x1; b[1] = y1; b[2] = x2; b[3] = y2; return; }
        b[0] = Math.min(b[0], x1); b[1] = Math.min(b[1], y1);
        b[2] = Math.max(b[2], x2); b[3] = Math.max(b[3], y2);
    }

    private static int accent() { return 0xFF000000 | ElevenConfig.accent; }
    private static TextRenderer tr() { return MinecraftClient.getInstance().textRenderer; }
    private static int sw() { return MinecraftClient.getInstance().getWindow().getScaledWidth(); }

    private static void pill(DrawContext c, int x1, int y1, int x2, int y2, int fill) {
        Draw.glass(c, x1, y1, x2, y2, Math.min(4, (y2 - y1) / 2), fill, EDGE);
    }

    /** Opoznienie do serwera w ms albo -1, gdy nieznane. */
    public static int ping() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.getNetworkHandler() == null) return -1;
        var e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        return e == null ? -1 : e.getLatency();
    }

    public static void left(DrawContext c, String text) {
        TextRenderer t = tr();
        int w = t.getWidth(text) + 10;
        int x1 = 6 + ElevenConfig.hudLX;
        pill(c, x1, yL, x1 + w, yL + H, fill());
        c.drawText(t, text, x1 + 5, yL + 3, TEXT, false);
        grow(0, x1, yL, x1 + w, yL + H);
        yL += H + GAP;
    }

    public static void right(DrawContext c, String text) {
        TextRenderer t = tr();
        int w = t.getWidth(text) + 10;
        int x2 = sw() - 6 + ElevenConfig.hudRX;
        pill(c, x2 - w, yR, x2, yR + H, fill());
        c.drawText(t, text, x2 - w + 5, yR + 3, TEXT, false);
        grow(1, x2 - w, yR, x2, yR + H);
        yR += H + GAP;
    }

    /** Pasek na srodku u gory: czesci rozdzielone cienka pionowa kreska (np. nazwa | 60fps | 20ms). */
    public static void top(DrawContext c, String... parts) {
        TextRenderer t = tr();
        int sep = 11, total = 12;
        for (String p : parts) total += t.getWidth(p);
        total += sep * Math.max(0, parts.length - 1);
        int x1 = sw() / 2 - total / 2 + ElevenConfig.hudTX;
        grow(2, x1, yT, x1 + total, yT + H);
        pill(c, x1, yT, x1 + total, yT + H, fill());
        int x = x1 + 6;
        for (int i = 0; i < parts.length; i++) {
            c.drawText(t, parts[i], x, yT + 3, TEXT, false);
            x += t.getWidth(parts[i]);
            if (i + 1 < parts.length) {
                c.fill(x + 5, yT + 3, x + 6, yT + H - 3, 0x55FFFFFF);
                x += sep;
            }
        }
        yT += H + GAP;
    }

    public static void panelLeft(DrawContext c, String title, List<String[]> rows) { panel(c, true, title, rows); }

    public static void panelRight(DrawContext c, String title, List<String[]> rows) { panel(c, false, title, rows); }

    /** Panel: naglowek z ikona po prawej i wiersze {etykieta, wartosc}; wartosc wyrownana do prawej. */
    private static void panel(DrawContext c, boolean left, String title, List<String[]> rows) {
        if (rows.isEmpty()) return;
        TextRenderer t = tr();
        int w = t.getWidth(title) + 28;
        for (String[] r : rows) w = Math.max(w, 18 + t.getWidth(r[0]) + (r[1].isEmpty() ? 0 : 14 + t.getWidth(r[1])) + 6);
        w = Math.max(w, 86);
        int x1 = left ? 6 + ElevenConfig.hudLX : sw() - 6 + ElevenConfig.hudRX - w;
        int y = left ? yL : yR;
        int yStart = y;
        // naglowek
        pill(c, x1, y, x1 + w, y + 14, 0x99000000);
        c.drawText(t, title, x1 + 6, y + 3, TEXT, false);
        Draw.glass(c, x1 + w - 14, y + 3, x1 + w - 5, y + 11, 3, 0x33FFFFFF, 0x55FFFFFF);
        c.fill(x1 + w - 11, y + 6, x1 + w - 8, y + 8, TEXT);
        y += 14 + 2;
        // wiersze
        for (String[] r : rows) {
            pill(c, x1, y, x1 + w, y + H, fill());
            c.fill(x1 + 5, y + 5, x1 + 8, y + 8, accent());
            c.fill(x1 + 11, y + 3, x1 + 12, y + H - 3, 0x44FFFFFF);
            c.drawText(t, r[0], x1 + 16, y + 3, TEXT, false);
            if (!r[1].isEmpty()) c.drawText(t, r[1], x1 + w - 5 - t.getWidth(r[1]), y + 3, DIM, false);
            y += H + 2;
        }
        grow(left ? 0 : 1, x1, yStart, x1 + w, y);
        y += GAP;
        if (left) yL = y; else yR = y;
    }
}
