package pl.elevenclients.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import pl.elevenclients.gui.Draw;

import java.util.ArrayList;
import java.util.List;

/** Powiadomienia po lewej stronie: ikona "i", tytul "Informacja" i tresc ("Wlaczono X!"). */
public final class Notify {
    private static final class Item { String text; boolean on; long t0; }
    private static final List<Item> LIST = new ArrayList<>();
    private static final long LIFE = 2600, FADE = 300;

    private Notify() {}

    public static void push(String name, boolean on) {
        if (!pl.elevenclients.config.ElevenConfig.notifications || MinecraftClient.getInstance().player == null) return;
        Item n = new Item();
        n.text = (on ? "W\u0142\u0105czono " : "Wy\u0142\u0105czono ") + name + "!";
        n.on = on;
        n.t0 = System.currentTimeMillis();
        LIST.add(n);
        while (LIST.size() > 4) LIST.remove(0);
    }

    public static void render(DrawContext c) {
        if (LIST.isEmpty()) return;
        long now = System.currentTimeMillis();
        LIST.removeIf(n -> now - n.t0 > LIFE);
        MinecraftClient mc = MinecraftClient.getInstance();
        int sh = mc.getWindow().getScaledHeight();
        int y = sh / 2 - 12;
        for (Item n : LIST) {
            float age = now - n.t0;
            float in = Math.min(1f, age / 240f);
            in = 1f - (1f - in) * (1f - in) * (1f - in);
            float out = age > LIFE - FADE ? (LIFE - age) / FADE : 1f;
            if (out < 0.05f) continue;
            int w = Math.max(mc.textRenderer.getWidth(n.text), mc.textRenderer.getWidth("Informacja")) + 26;
            int x = 6 - Math.round((1f - in) * (w + 6));
            float a = out * in;
            Draw.glass(c, x, y, x + w, y + 24, 5, Draw.fade(0x80000000, a), Draw.fade(0x1FFFFFFF, a));
            int ring = n.on ? 0xFF22C55E : 0xFFEF4444;
            Draw.glass(c, x + 5, y + 6, x + 16, y + 17, 5, 0, Draw.fade(ring, a));
            c.fill(x + 10, y + 8, x + 11, y + 12, Draw.fade(0xFFF2F2F6, a));
            c.fill(x + 10, y + 13, x + 11, y + 15, Draw.fade(0xFFF2F2F6, a));
            c.drawText(mc.textRenderer, "Informacja", x + 21, y + 4, Draw.fade(0xFFF2F2F6, a), false);
            c.drawText(mc.textRenderer, n.text, x + 21, y + 14, Draw.fade(0xFFBFC0C9, a), false);
            y += 28;
        }
    }
}
