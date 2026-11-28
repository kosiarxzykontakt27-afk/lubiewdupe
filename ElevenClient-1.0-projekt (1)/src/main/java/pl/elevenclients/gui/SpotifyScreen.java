package pl.elevenclients.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import pl.elevenclients.config.ElevenConfig;

import java.util.ArrayList;
import java.util.List;

public class SpotifyScreen extends Screen {
    private static final int WW = 380, WH = 238;
    private static final int GREEN = 0xFF1DB954;

    private static class Hit { int x1, y1, x2, y2; Runnable run; }

    private final Screen parent;
    private final List<Hit> hits = new ArrayList<>();
    private String input = "";
    private float s, wx, wy;

    public SpotifyScreen(Screen parent) {
        super(Text.literal("Spotify"));
        this.parent = parent;
    }

    private int accent() { return 0xFF000000 | ElevenConfig.accent; }

    private void hit(int x1, int y1, int x2, int y2, Runnable r) {
        Hit h = new Hit(); h.x1 = x1; h.y1 = y1; h.x2 = x2; h.y2 = y2; h.run = r; hits.add(h);
    }

    private void layout() {
        s = Math.min(ElevenConfig.guiScale * 1.15f, Math.min((width - 20f) / WW, (height - 20f) / WH));
        wx = (width - WW * s) / 2f;
        wy = (height - WH * s) / 2f;
    }

    private void button(DrawContext c, double lmx, double lmy, int x1, int y1, int x2, int y2, String label, Runnable r) {
        boolean hov = lmx >= x1 && lmx < x2 && lmy >= y1 && lmy < y2;
        Draw.roundBorder(c, x1, y1, x2, y2, 10, hov ? 0xFF1E1E25 : 0xFF14141A, hov ? GREEN : 0xFF34343D);
        Draw.text(c, textRenderer, label, (x1 + x2) / 2f - Draw.width(textRenderer, label, 1.15f) / 2f, y1 + (y2 - y1 - 9) / 2f, 0xFFF4F4F8, 1.15f);
        hit(x1, y1, x2, y2, r);
    }

    /** Trojkat wskazujacy w prawo (right=true) lub w lewo, wysokosc h. */
    private void tri(DrawContext c, int x, int cy, int h, boolean right, int col) {
        int w = Math.max(2, Math.round(h * 0.8f));
        for (int i = 0; i < w; i++) {
            int half = Math.max(1, Math.round((h / 2f) * (1f - i / (float) w)));
            int px = right ? x + i : x + w - 1 - i;
            c.fill(px, cy - half, px + 1, cy + half, col);
        }
    }

    private void iconButton(DrawContext c, double lmx, double lmy, int x1, int y1, int x2, int y2, int kind, boolean big, Runnable r) {
        boolean hov = lmx >= x1 && lmx < x2 && lmy >= y1 && lmy < y2;
        int border = hov ? GREEN : 0xFF34343D;
        Draw.roundBorder(c, x1, y1, x2, y2, big ? 14 : 12, big ? (hov ? 0xFF1DB954 : 0xFF189A47) : (hov ? 0xFF1E1E25 : 0xFF14141A), big ? 0xFF1DB954 : border);
        int cx = (x1 + x2) / 2, cy = (y1 + y2) / 2;
        int ic = big ? 0xFF04140A : 0xFFF4F4F8;
        switch (kind) {
            case 0 -> { c.fill(cx - 9, cy - 6, cx - 7, cy + 6, ic); tri(c, cx - 6, cy, 12, false, ic); }          // poprzedni
            case 1 -> { tri(c, cx - 9, cy, 14, true, ic); c.fill(cx + 4, cy - 6, cx + 6, cy + 6, ic); c.fill(cx + 8, cy - 6, cx + 10, cy + 6, ic); } // play/pauza
            default -> { tri(c, cx - 6, cy, 12, true, ic); c.fill(cx + 7, cy - 6, cx + 9, cy + 6, ic); }         // nastepny
        }
        hit(x1, y1, x2, y2, r);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        layout();
        hits.clear();
        SpotifyControl.poll();
        c.fill(0, 0, width, height, 0xAA000000);
        double lmx = (mx - wx) / s, lmy = (my - wy) / s;
        MatrixStack m = c.getMatrices();
        m.push();
        m.translate(wx, wy, 0);
        m.scale(s, s, 1f);
        Draw.roundBorder(c, 0, 0, WW, WH, 14, 0xF20A0A0E, 0xFF26262D);
        Draw.text(c, textRenderer, "Spotify", 16, 12, GREEN, 1.7f);

        // status polaczenia
        boolean ok = SpotifyControl.running;
        String st = !SpotifyControl.supported() ? "Tylko Windows" : (ok ? "Po\u0142\u0105czono" : "Spotify nie jest uruchomiony");
        Draw.round(c, WW - 14 - 8 - (int) Draw.width(textRenderer, st, 0.85f) - 6, 18, WW - 14 - (int) Draw.width(textRenderer, st, 0.85f) - 6, 26, 4, ok ? GREEN : 0xFF8E8E9A);
        Draw.text(c, textRenderer, st, WW - 14 - Draw.width(textRenderer, st, 0.85f), 18, ok ? 0xFFA2F0C0 : 0xFF8E8E9A, 0.85f);
        if (!ok && SpotifyControl.supported()) {
            int bx1 = WW - 14 - 96, by1 = 30;
            boolean hv = lmx >= bx1 && lmx < WW - 14 && lmy >= by1 && lmy < by1 + 16;
            Draw.roundBorder(c, bx1, by1, WW - 14, by1 + 16, 8, hv ? 0xFF1E1E25 : 0xFF14141A, hv ? GREEN : 0xFF34343D);
            Draw.textC(c, textRenderer, "Uruchom Spotify", (bx1 + WW - 14) / 2f, by1 + 4, 0xFFF4F4F8, 0.8f);
            hit(bx1, by1, WW - 14, by1 + 16, SpotifyControl::openApp);
        }

        // karta "teraz gra"
        Draw.roundBorder(c, 14, 52, WW - 14, 106, 12, 0xFF14141A, 0xFF26262D);
        String np = SpotifyControl.nowPlaying;
        String title, artist;
        if (np.isEmpty()) {
            title = ok ? "Nic nie gra" : "Brak odtwarzania";
            artist = ok ? "Wci\u015bnij Play albo wyszukaj utw\u00f3r poni\u017cej" : "W\u0142\u0105cz aplikacj\u0119 Spotify na komputerze";
        } else {
            int sep = np.indexOf(" - ");
            artist = sep > 0 ? np.substring(0, sep) : "";
            title = sep > 0 ? np.substring(sep + 3) : np;
        }
        if (title.length() > 40) title = title.substring(0, 39) + "...";
        if (artist.length() > 56) artist = artist.substring(0, 55) + "...";
        Draw.round(c, 24, 62, 24 + 34, 62 + 34, 8, 0xFF1DB954);
        tri(c, 24 + 12, 62 + 17, 16, true, 0xFF04140A);
        Draw.text(c, textRenderer, title, 68, 64, 0xFFF4F4F8, 1.3f);
        Draw.text(c, textRenderer, artist, 68, 82, 0xFFA2A2AE, 0.9f);

        // sterowanie
        iconButton(c, lmx, lmy, 14, 114, 14 + 70, 144, 0, false, SpotifyControl::previous);
        iconButton(c, lmx, lmy, 14 + 78, 114, WW - 14 - 78, 144, 1, true, SpotifyControl::playPause);
        iconButton(c, lmx, lmy, WW - 14 - 70, 114, WW - 14, 144, 2, false, SpotifyControl::next);

        // wyszukiwarka
        Draw.text(c, textRenderer, "Wyszukaj utw\u00f3r / wykonawc\u0119 albo wklej link:", 16, 154, 0xFFA2A2AE, 0.9f);
        Draw.roundBorder(c, 14, 168, WW - 104, 194, 8, 0xFF14141A, 0xFF34343D);
        boolean blink = (Util.getMeasuringTimeMs() / 500) % 2 == 0;
        String shown = input.isEmpty() ? "np. Dawid Podsiad\u0142o  albo  link ze Spotify" : input;
        float maxW = WW - 104 - 14 - 16;
        while (Draw.width(textRenderer, shown, 1.0f) > maxW && shown.length() > 3) shown = shown.substring(1);
        if (!input.isEmpty() && blink) shown += "|";
        Draw.text(c, textRenderer, shown, 22, 177, input.isEmpty() ? 0xFF62626E : 0xFFF4F4F8, 1.0f);
        button(c, lmx, lmy, WW - 96, 168, WW - 14, 194, "Szukaj", this::playInput);

        String foot = SpotifyControl.status.isEmpty() ? "Wynik otworzy si\u0119 w aplikacji Spotify - kliknij utw\u00f3r, aby go odpali\u0107." : SpotifyControl.status;
        Draw.text(c, textRenderer, foot, 16, 202, 0xFFA2A2AE, 0.85f);
        Draw.text(c, textRenderer, "Klawisze: Num5 = play/pauza, Num6 = nast\u0119pny, Num4 = poprzedni, O = to okno", 16, 218, 0xFF62626E, 0.8f);
        m.pop();
    }

    private void playInput() {
        SpotifyControl.playLink(input);
        if (SpotifyControl.status.startsWith("Wysy") || SpotifyControl.status.startsWith("Szukam")) input = "";
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
            SpotifyControl.status = "";
            double lmx = (mx - wx) / s, lmy = (my - wy) / s;
            for (int i = hits.size() - 1; i >= 0; i--) {
                Hit h = hits.get(i);
                if (lmx >= h.x1 && lmx < h.x2 && lmy >= h.y1 && lmy < h.y2) { h.run.run(); return true; }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (input.length() < 200 && chr >= 32 && chr != 127) { input += chr; return true; }
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 259 && !input.isEmpty()) { input = input.substring(0, input.length() - 1); return true; }
        if (keyCode == 257 || keyCode == 335) { playInput(); return true; }
        if (keyCode == 86 && (modifiers & 2) != 0) { // Ctrl+V
            String clip = MinecraftClient.getInstance().keyboard.getClipboard();
            if (clip != null) input = clip.trim().replaceAll("[\\p{Cntrl}]", "");
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() { MinecraftClient.getInstance().setScreen(parent); }

    @Override
    public boolean shouldPause() { return false; }
}
