package pl.elevenclients.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import pl.elevenclients.config.ElevenConfig;
import pl.elevenclients.module.Hud;

/**
 * Edycja ukladu HUD: przeciagnij mysza lewa kolumne, prawa kolumne albo gorny pasek.
 * R = reset pozycji, Esc = zapisz i zamknij.
 */
public class HudEditScreen extends Screen {
    private static final String[] NAMES = {"Lewa strona", "Prawa strona", "G\u00f3rny pasek"};
    private final Screen parent;
    private int grabbed = -1;

    public HudEditScreen(Screen parent) {
        super(Text.literal("HUD"));
        this.parent = parent;
    }

    /** Prostokat grupy: z ostatniej klatki HUD albo zastepczy, gdy grupa jest pusta. */
    private int[] rect(int g) {
        int[] b = Hud.bounds[g];
        if (b[0] <= b[2]) return new int[]{b[0], b[1], b[2], b[3]};
        int w = 90, h = 13;
        return switch (g) {
            case 0 -> new int[]{6 + ElevenConfig.hudLX, 6 + ElevenConfig.hudLY, 6 + ElevenConfig.hudLX + w, 6 + ElevenConfig.hudLY + h};
            case 1 -> new int[]{width - 6 + ElevenConfig.hudRX - w, 6 + ElevenConfig.hudRY, width - 6 + ElevenConfig.hudRX, 6 + ElevenConfig.hudRY + h};
            default -> new int[]{width / 2 - w / 2 + ElevenConfig.hudTX, 6 + ElevenConfig.hudTY, width / 2 + w / 2 + ElevenConfig.hudTX, 6 + ElevenConfig.hudTY + h};
        };
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x66000000);
        for (int g = 0; g < 3; g++) {
            int[] r = rect(g);
            boolean hov = mx >= r[0] - 3 && mx <= r[2] + 3 && my >= r[1] - 3 && my <= r[3] + 3;
            int col = g == grabbed ? 0xFF38BDF8 : (hov ? 0xFFFFFFFF : 0x99FFFFFF);
            int x1 = r[0] - 3, y1 = r[1] - 3, x2 = r[2] + 3, y2 = r[3] + 3;
            c.fill(x1, y1, x2, y1 + 1, col);
            c.fill(x1, y2 - 1, x2, y2, col);
            c.fill(x1, y1, x1 + 1, y2, col);
            c.fill(x2 - 1, y1, x2, y2, col);
            c.drawText(textRenderer, NAMES[g], x1, Math.max(2, y1 - 11), col, false);
        }
        c.drawCenteredTextWithShadow(textRenderer, Text.literal("Przeci\u0105gnij HUD mysz\u0105  |  R = reset  |  Esc = zapisz"), width / 2, height - 20, 0xFFEEF3FF);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
            for (int g = 2; g >= 0; g--) {
                int[] r = rect(g);
                if (mx >= r[0] - 3 && mx <= r[2] + 3 && my >= r[1] - 3 && my <= r[3] + 3) { grabbed = g; return true; }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (grabbed < 0 || button != 0) return super.mouseDragged(mx, my, button, dx, dy);
        int[] r = rect(grabbed);
        int ddx = (int) Math.round(dx), ddy = (int) Math.round(dy);
        // nie wypuszczaj grupy poza ekran
        ddx = Math.max(-r[0], Math.min(width - r[2], ddx));
        ddy = Math.max(-r[1], Math.min(height - r[3], ddy));
        switch (grabbed) {
            case 0 -> { ElevenConfig.hudLX += ddx; ElevenConfig.hudLY += ddy; }
            case 1 -> { ElevenConfig.hudRX += ddx; ElevenConfig.hudRY += ddy; }
            default -> { ElevenConfig.hudTX += ddx; ElevenConfig.hudTY += ddy; }
        }
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (grabbed >= 0) { grabbed = -1; ElevenConfig.save(); return true; }
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 82) { // R
            ElevenConfig.hudLX = ElevenConfig.hudLY = ElevenConfig.hudRX = ElevenConfig.hudRY = ElevenConfig.hudTX = ElevenConfig.hudTY = 0;
            ElevenConfig.save();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        ElevenConfig.save();
        MinecraftClient.getInstance().setScreen(parent);
    }

    @Override
    public boolean shouldPause() { return false; }
}
