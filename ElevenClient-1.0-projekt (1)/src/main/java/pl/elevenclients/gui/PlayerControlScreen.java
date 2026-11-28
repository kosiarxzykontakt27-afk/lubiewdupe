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

/**
 * Kontrola graczy (klawisz ;). Wpisujesz nick i wybierasz akcje - mod wysyla zwykle komendy serwera
 * (effect / kick / tp / kill), wiec dziala tam, gdzie masz uprawnienia OP: singiel z cheatami, wlasny serwer, LAN.
 */
public class PlayerControlScreen extends Screen {
    private static final int WW = 360, WH = 250;

    private static class Hit { int x1, y1, x2, y2; Runnable run; }

    private final Screen parent;
    private final List<Hit> hits = new ArrayList<>();
    private static String nick = "";
    private String status = "";
    private float s, wx, wy;

    public PlayerControlScreen(Screen parent) {
        super(Text.literal("Kontrola graczy"));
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

    private boolean validNick() { return nick.matches("[A-Za-z0-9_]{1,16}"); }

    /** Wysyla komendy (z podstawionym nickiem). Nick jest zwalidowany, wiec nie da sie wstrzyknac dodatkowych polecen. */
    private void run(String okMsg, String... commands) {
        if (!validNick()) { status = "Wpisz poprawny nick (litery, cyfry, _ ; maks. 16 znak\u00f3w)"; return; }
        var h = MinecraftClient.getInstance().getNetworkHandler();
        if (h == null) { status = "Brak po\u0142\u0105czenia ze \u015bwiatem"; return; }
        for (String cmd : commands) h.sendChatCommand(cmd.replace("%n", nick));
        status = okMsg + " - odpowied\u017a serwera zobaczysz na czacie";
    }

    private void action(DrawContext c, double lmx, double lmy, int x1, int y1, int x2, int y2, String label, int edge, Runnable r) {
        boolean hov = lmx >= x1 && lmx < x2 && lmy >= y1 && lmy < y2;
        Draw.roundBorder(c, x1, y1, x2, y2, 9, hov ? 0xFF1E1E25 : 0xFF14141A, hov ? edge : 0xFF34343D);
        Draw.textC(c, textRenderer, label, (x1 + x2) / 2f, y1 + (y2 - y1 - 9) / 2f, 0xFFF4F4F8, 1.05f);
        hit(x1, y1, x2, y2, r);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        layout();
        hits.clear();
        c.fill(0, 0, width, height, 0xAA000000);
        double lmx = (mx - wx) / s, lmy = (my - wy) / s;
        MatrixStack m = c.getMatrices();
        m.push();
        m.translate(wx, wy, 0);
        m.scale(s, s, 1f);
        Draw.roundBorder(c, 0, 0, WW, WH, 14, 0xF20A0A0E, 0xFF26262D);
        Draw.text(c, textRenderer, "Kontrola graczy", 16, 12, 0xFFF4F4F8, 1.7f);
        Draw.text(c, textRenderer, "Dzia\u0142a z uprawnieniami OP (singiel z cheatami, w\u0142asny serwer, LAN).", 16, 33, 0xFF8E8E9A, 0.8f);

        // pole nicku
        Draw.text(c, textRenderer, "Nick gracza:", 16, 48, 0xFFA2A2AE, 0.9f);
        Draw.roundBorder(c, 14, 60, WW - 14, 86, 8, 0xFF14141A, nick.isEmpty() || validNick() ? 0xFF34343D : 0xFFB04040);
        boolean blink = (Util.getMeasuringTimeMs() / 500) % 2 == 0;
        String shown = nick.isEmpty() ? "wpisz nick..." : nick + (blink ? "|" : "");
        Draw.text(c, textRenderer, shown, 22, 69, nick.isEmpty() ? 0xFF62626E : 0xFFF4F4F8, 1.1f);

        // gracze w poblizu (klik = wstaw nick)
        Draw.text(c, textRenderer, "W pobli\u017cu:", 16, 94, 0xFF8E8E9A, 0.8f);
        var mc = MinecraftClient.getInstance();
        int cx = 14, cy = 106, shownCount = 0;
        if (mc.world != null && mc.player != null) {
            for (var pl : mc.world.getPlayers()) {
                if (pl == mc.player || shownCount >= 12) continue;
                String n = pl.getName().getString();
                int w = (int) Draw.width(textRenderer, n, 0.9f) + 14;
                if (cx + w > WW - 14) { cx = 14; cy += 20; if (cy > 126) break; }
                boolean hv = lmx >= cx && lmx < cx + w && lmy >= cy && lmy < cy + 16;
                boolean sel = n.equals(nick);
                Draw.roundBorder(c, cx, cy, cx + w, cy + 16, 8, hv ? 0xFF1E1E25 : 0xFF14141A, sel ? accent() : (hv ? 0xFF62626E : 0xFF34343D));
                Draw.text(c, textRenderer, n, cx + 7, cy + 4, 0xFFF4F4F8, 0.9f);
                final String nn = n;
                hit(cx, cy, cx + w, cy + 16, () -> nick = nn);
                cx += w + 5;
                shownCount++;
            }
        }
        if (shownCount == 0) Draw.text(c, textRenderer, "nikogo w zasi\u0119gu renderowania - wpisz nick r\u0119cznie", 62, 94, 0xFF62626E, 0.8f);

        // akcje (3 x 2)
        int bw = (WW - 28 - 16) / 3, bh = 32;
        int[] colX = {14, 14 + bw + 8, 14 + 2 * (bw + 8)};
        int y1 = 150, y2 = 150 + bh + 8;
        action(c, lmx, lmy, colX[0], y1, colX[0] + bw, y1 + bh, "STOP", 0xFFE05555, () -> run("Zatrzymano " + nick,
                "effect give %n minecraft:slowness infinite 255 true", "effect give %n minecraft:jump_boost infinite 128 true"));
        action(c, lmx, lmy, colX[1], y1, colX[1] + bw, y1 + bh, "Odmro\u017a", 0xFF55C080, () -> run("Odmro\u017cono " + nick,
                "effect clear %n minecraft:slowness", "effect clear %n minecraft:jump_boost"));
        action(c, lmx, lmy, colX[2], y1, colX[2] + bw, y1 + bh, "Kick", 0xFFE0A040, () -> run("Wyrzucono " + nick, "kick %n"));
        action(c, lmx, lmy, colX[0], y2, colX[0] + bw, y2 + bh, "TP do niego", accent(), () -> run("Teleport do " + nick, "tp @s %n"));
        action(c, lmx, lmy, colX[1], y2, colX[1] + bw, y2 + bh, "Przyci\u0105gnij", accent(), () -> run("Przyci\u0105gni\u0119to " + nick, "tp %n @s"));
        action(c, lmx, lmy, colX[2], y2, colX[2] + bw, y2 + bh, "Zabij", 0xFFE05555, () -> run("Zabito " + nick, "kill %n"));

        Draw.text(c, textRenderer, status.isEmpty() ? "STOP: spowalnia gracza do zera i blokuje skoki. Odmro\u017a zdejmuje efekty." : status, 16, WH - 14, status.isEmpty() ? 0xFF62626E : 0xFFA2A2AE, 0.8f);
        m.pop();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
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
        if (nick.length() < 16 && (Character.isLetterOrDigit(chr) && chr < 128 || chr == '_')) { nick += chr; return true; }
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 259 && !nick.isEmpty()) { nick = nick.substring(0, nick.length() - 1); return true; }
        if (keyCode == 86 && (modifiers & 2) != 0) { // Ctrl+V
            String clip = MinecraftClient.getInstance().keyboard.getClipboard();
            if (clip != null) {
                String f = clip.replaceAll("[^A-Za-z0-9_]", "");
                nick = f.length() > 16 ? f.substring(0, 16) : f;
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() { MinecraftClient.getInstance().setScreen(parent); }

    @Override
    public boolean shouldPause() { return false; }
}
