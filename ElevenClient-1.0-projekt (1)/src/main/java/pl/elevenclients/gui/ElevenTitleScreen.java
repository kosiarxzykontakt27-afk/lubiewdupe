package pl.elevenclients.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;
import pl.elevenclients.ElevenClients;
import pl.elevenclients.config.ElevenConfig;

/**
 * Menu glowne. Caly uklad jest narysowany w przestrzeni referencyjnej 1195 x 663 (proporcje wzorca)
 * i skalowany rownomiernie do okna, wiec wyglada tak samo przy kazdej rozdzielczosci.
 */
public class ElevenTitleScreen extends Screen {
    private static final float RW = 1195f, RH = 663f;
    private static final int BH = 24, R = 7;

    private final String[] labels = {
            "Tryb jednoosobowy", "Tryb wieloosobowy", "ElevenClient", "Konto",
            "Ustawienia...", "Wyjd\u017a z gry"
    };
    private final int[] bx1 = {472, 472, 472, 472, 472, 608};
    private final int[] bx2 = {734, 734, 734, 734, 598, 734};
    private final int[] by1 = {264, 294, 324, 354, 398, 398};

    private static final String[] NEWS = {
            "Co nowego",
            "",
            "Nowe",
            "\u2022 Menu mod\u00f3w: karuzela kategorii",
            "  PvP, HUD, Visuals, Player, Misc",
            "\u2022 Wyszukiwarka modu\u0142\u00f3w",
            "\u2022 Nowe niebo: bia\u0142a zorza",
            "  oraz Glacier i Dusk",
            "\u2022 Nowe lobby i animacje",
            "\u2022 Ten sam styl w menu gry"
    };

    private static boolean introPlayed;
    private static final float INTRO_START = 0.6f, INTRO_END = 2.2f;
    private final boolean intro;
    private float openT = -1f;
    private float curA = 1f;

    private final float[] hv = new float[6];
    private float hvSky, hvWard, hvStep = 0.2f;
    private long lastHvNs;
    private final float[] hvWin = new float[3];

    public ElevenTitleScreen() {
        super(Text.literal("ElevenClient"));
        this.intro = !introPlayed;
        introPlayed = true;
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }

    private int f(int color) { return Draw.fade(color, curA); }

    private float sc() {
        return Math.max(0.2f, Math.min(width / RW, height / RH) * (ElevenConfig.guiScale / 0.65f));
    }
    private float ox() { return (width - RW * sc()) / 2f; }
    private float oy() { return (height - RH * sc()) / 2f; }
    private double rx(double mx) { return (mx - ox()) / sc(); }
    private double ry(double my) { return (my - oy()) / sc(); }

    private boolean over(double x, double y, int x1, int y1, int x2, int y2) {
        return x >= x1 && x < x2 && y >= y1 && y < y2;
    }

    private float ease(float tt, float delay) {
        float p = Math.max(0f, Math.min(1f, (tt - delay) / 0.7f));
        float q = 1f - p;
        return 1f - q * q * q;
    }

    private void tickHover() {
        long n = System.nanoTime();
        float dt = lastHvNs == 0 ? 0.016f : Math.min(0.1f, (n - lastHvNs) / 1e9f);
        lastHvNs = n;
        hvStep = Math.min(1f, dt * 14f);
    }

    private float ap(float cur, boolean on) { return cur + ((on ? 1f : 0f) - cur) * hvStep; }

    /* ---------- geometria elementow (przestrzen referencyjna) ---------- */

    private int skyW() {
        return Math.max(104, Math.round(textRenderer.getWidth("Niebo: " + AuroraBackground.SKY_NAMES[AuroraBackground.sky]) * 1.2f) + 30);
    }
    private int skyX1() { return 1189 - skyW(); }
    private static final int SKY_Y1 = 8, SKY_Y2 = 32;
    private static final int WARD_X1 = 920, WARD_X2 = 1069, WARD_Y1 = 477, WARD_Y2 = 513;
    private static final int[] WIN_X = {10, 42, 74};

    /* ---------- render ---------- */

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        float now = Util.getMeasuringTimeMs() / 1000f;
        if (openT < 0) openT = now;
        float tt = now - openT - (intro ? INTRO_START : 0f);
        tickHover();

        AuroraBackground.draw(ctx, width, height, now, ease(tt, 0f));

        double lx = rx(mx), ly = ry(my);
        MatrixStack m = ctx.getMatrices();
        m.push();
        m.translate(ox(), oy(), 0);
        m.scale(sc(), sc(), 1f);

        drawLogo(ctx, ease(tt, 0.10f));
        drawButtons(ctx, lx, ly, tt);
        drawSkin(ctx, lx, ly, now, ease(tt, 0.35f));
        drawNews(ctx, ease(tt, 0.60f));
        drawWindowButtons(ctx, lx, ly, ease(tt, 0.20f));
        drawSkyButton(ctx, lx, ly, ease(tt, 0.30f));
        drawVersions(ctx, ease(tt, 0.80f));

        m.pop();
        if (introActive(now)) drawIntro(ctx, now - openT);
    }

    private boolean introActive(float now) {
        return intro && (openT < 0 || now - openT < INTRO_END);
    }

    private void drawIntro(DrawContext c, float e) {
        float veil = e < 0.45f ? 1f : Math.max(0f, 1f - (e - 0.45f) / 1.0f);
        if (veil > 0f) c.fill(0, 0, width, height, Draw.argb(veil, 0, 0, 0));
        float in = Math.min(1f, e / 0.4f);
        float out = e < 1.5f ? 0f : Math.min(1f, (e - 1.5f) / 0.6f);
        float ta = in * (1f - out);
        if (ta <= 0.02f) return;
        MatrixStack m = c.getMatrices();
        m.push();
        m.translate(width / 2f, height * 0.80f + out * out * 22f * sc() * 2f, 0);
        m.scale(sc() * 3f, sc() * 3f, 1f);
        c.drawCenteredTextWithShadow(textRenderer, Text.literal("Przedstawiamy..."), 0, 0, Draw.fade(0xFFFFFFFF, ta));
        m.pop();
    }

    /** Przycisk jak we wzorcu: gruba jasna ramka, k = 0..1 plynne przejscie do szarego wypelnienia z ciemnym tekstem. */
    private void btn(DrawContext c, int x1, int y1, int x2, int y2, float k, String label, float ts) {
        Draw.frame(c, x1, y1, x2, y2, R,
                f(Draw.lerpColor(0x40000000, 0x6EF0F0F6, k)),
                f(Draw.lerpColor(0xA0B8B8C2, 0xFFFFFFFF, k)));
        Draw.textC(c, textRenderer, label, (x1 + x2) / 2f, y1 + (y2 - y1 - 8 * ts) / 2f + 0.5f,
                f(Draw.lerpColor(0xFFD8D8DE, 0xFF111116, k)), ts);
    }

    private void drawLogo(DrawContext c, float p) {
        if (p < 0.05f) return;
        curA = p;
        String name = "ElevenClient";
        float ts = 4.6f;
        int tw = Math.round(textRenderer.getWidth(name) * ts);
        int markW = 48, gap = 14;
        int total = markW + gap + tw;
        int x = 603 - total / 2;
        float yOff = -(1 - p) * 26f;
        AuroraBackground.mark(c, x, Math.round(112 + yOff), 2.0f, p);
        float tx = x + markW + gap, ty = 121 + yOff;
        for (int dx = -1; dx <= 1; dx += 2) {
            for (int dy = -1; dy <= 1; dy += 2) {
                Draw.text(c, textRenderer, name, tx + dx * 3f, ty + dy * 3f, f(0x16FFFFFF), ts);
            }
        }
        Draw.text(c, textRenderer, name, tx + 3, ty + 3, f(0xFF3A3A42), ts);
        Draw.text(c, textRenderer, name, tx, ty, f(0xFFF4F4F8), ts);
    }

    private void drawButtons(DrawContext c, double lx, double ly, float tt) {
        for (int i = 0; i < labels.length; i++) {
            float p = ease(tt, 0.25f + 0.07f * i);
            if (p < 0.05f) continue;
            curA = p;
            int off = Math.round((1 - p) * 16f);
            int y1 = by1[i] + off;
            boolean hov = p > 0.9f && over(lx, ly, bx1[i], by1[i], bx2[i], by1[i] + BH);
            hv[i] = ap(hv[i], hov);
            btn(c, bx1[i], y1, bx2[i], y1 + BH, hv[i], labels[i], 0.95f);
        }
        if (!IasBridge.status.isEmpty()) {
            curA = 1f;
            Draw.textC(c, textRenderer, IasBridge.status, 603, 496, f(0xFFEF4444), 1.2f);
        }
    }

    private void drawSkin(DrawContext c, double lx, double ly, float t, float p) {
        if (p < 0.05f) return;
        curA = p;
        MinecraftClient mc = MinecraftClient.getInstance();
        float slide = (1 - p) * 30f;
        MatrixStack m = c.getMatrices();
        m.push();
        m.translate(slide, 0, 0);

        String nick = mc.getSession().getUsername();
        int pw = Math.max(148, Math.round(textRenderer.getWidth(nick) * 1.25f) + 44);
        int px1 = 995 - pw / 2, px2 = px1 + pw;
        Draw.frame(c, px1, 203, px2, 226, 11, f(0x40000000), f(0xA0B8B8C2));
        c.fill(px1 + 11, 212, px1 + 16, 217, f(0xFF22C55E));
        Draw.text(c, textRenderer, nick, px1 + 24, 209.5f, f(0xFFE8E8EE), 1.25f);

        try {
            Identifier tex = SkinUtil.skin(nick);
            int bob = (int) Math.round(Math.sin(t * 2f) * 2);
            m.push();
            m.translate(995, 243 + bob, 0);
            m.scale(1.34f, 1.34f, 1f);
            part(c, tex, -20, 0, 8, 8, 8, 8);
            part(c, tex, -20, 40, 20, 20, 8, 12);
            part(c, tex, -40, 40, 44, 20, 4, 12);
            part(c, tex, 20, 40, 36, 52, 4, 12);
            part(c, tex, -20, 100, 4, 20, 4, 12);
            part(c, tex, 0, 100, 20, 52, 4, 12);
            part(c, tex, -20, 0, 40, 8, 8, 8);
            part(c, tex, -20, 40, 20, 36, 8, 12);
            part(c, tex, -40, 40, 44, 36, 4, 12);
            part(c, tex, 20, 40, 52, 52, 4, 12);
            part(c, tex, -20, 100, 4, 36, 4, 12);
            part(c, tex, 0, 100, 4, 52, 4, 12);
            m.pop();
        } catch (Throwable ignored) { }

        boolean hov = over(lx - slide, ly, WARD_X1, WARD_Y1, WARD_X2, WARD_Y2);
        hvWard = ap(hvWard, hov);
        btn(c, WARD_X1, WARD_Y1, WARD_X2, WARD_Y2, hvWard, "Garderoba", 1.2f);
        m.pop();
    }

    private void part(DrawContext c, Identifier tex, int x, int y, int u, int v, int w, int h) {
        final int k = 5;
        c.drawTexture(RenderLayer::getGuiTextured, tex, x, y, (float) u, (float) v, w * k, h * k, w, h, 64, 64);
    }

    private void drawWindowButtons(DrawContext c, double lx, double ly, float p) {
        if (p < 0.05f) return;
        curA = p;
        String[] icons = {"\u2013", "\u25A1", "\u00D7"};
        for (int i = 0; i < 3; i++) {
            int x1 = WIN_X[i] - Math.round((1 - p) * 20f), x2 = x1 + 26;
            boolean hov = over(lx, ly, WIN_X[i], SKY_Y1, WIN_X[i] + 26, SKY_Y2);
            hvWin[i] = ap(hvWin[i], hov);
            float k = hvWin[i];
            int hot = i == 2 ? 0xFFEF4444 : 0xFFFFFFFF;
            Draw.frame(c, x1, SKY_Y1, x2, SKY_Y2, 9,
                    f(Draw.lerpColor(0x40000000, 0x6EF0F0F6, k)), f(Draw.lerpColor(0xA0B8B8C2, hot, k)));
            Draw.textC(c, textRenderer, icons[i], (x1 + x2) / 2f, SKY_Y1 + 8f, f(Draw.lerpColor(0xFFD8D8DE, 0xFF111116, k)), 1.2f);
        }
    }

    private void drawNews(DrawContext c, float p) {
        if (p < 0.05f) return;
        curA = p;
        float x = 110 - (1 - p) * 20f;
        for (int i = 0; i < NEWS.length; i++) {
            String line = i == 1 ? "Beta " + ElevenClients.VERSION : NEWS[i];
            int col = i == 0 || i == 1 ? 0xFFE8E8EE : (i == 2 ? 0xFF9A9AA6 : 0xFFD0D0D8);
            Draw.text(c, textRenderer, line, x, 250 + i * 15, f(col), 1.15f);
        }
    }

    private void drawSkyButton(DrawContext c, double lx, double ly, float p) {
        if (p < 0.05f) return;
        curA = p;
        String label = "Niebo: " + AuroraBackground.SKY_NAMES[AuroraBackground.sky];
        int x1 = skyX1() + Math.round((1 - p) * 30f);
        boolean hov = over(lx, ly, skyX1(), SKY_Y1, 1189, SKY_Y2);
        hvSky = ap(hvSky, hov);
        btn(c, x1, SKY_Y1, x1 + skyW(), SKY_Y2, hvSky, label, 1.2f);
    }

    private void drawVersions(DrawContext c, float p) {
        if (p < 0.05f) return;
        curA = p;
        // jedna linia po lewej, tej samej wielkosci i w tym samym miejscu co w Aurorze
        Draw.text(c, textRenderer, ElevenClients.NAME + " Beta " + ElevenClients.VERSION + "  Minecraft 1.21.4",
                12, 649, f(0xFFC4C4CC), 1.15f);
    }

    /* ---------- klikniecia ---------- */

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (introActive(Util.getMeasuringTimeMs() / 1000f)) return true;
        if (button != 0) return super.mouseClicked(mx, my, button);
        MinecraftClient mc = MinecraftClient.getInstance();
        double lx = rx(mx), ly = ry(my);

        if (over(lx, ly, skyX1(), SKY_Y1, 1189, SKY_Y2)) {
            AuroraBackground.cycleSky();
            return true;
        }
        if (over(lx, ly, WARD_X1, WARD_Y1, WARD_X2, WARD_Y2)) {
            mc.setScreen(new ClickGuiScreen(this, 3));
            return true;
        }
        for (int i = 0; i < labels.length; i++) {
            if (over(lx, ly, bx1[i], by1[i], bx2[i], by1[i] + BH)) {
                switch (i) {
                    case 0 -> mc.setScreen(new SelectWorldScreen(this));
                    case 1 -> mc.setScreen(new MultiplayerScreen(this));
                    case 2 -> mc.setScreen(new ModsHubScreen(this));
                    case 3 -> IasBridge.open(this);
                    case 4 -> mc.setScreen(new OptionsScreen(this, mc.options));
                    case 5 -> mc.scheduleStop();
                }
                return true;
            }
        }
        for (int i = 0; i < 3; i++) {
            if (over(lx, ly, WIN_X[i], SKY_Y1, WIN_X[i] + 26, SKY_Y2)) {
                long h = mc.getWindow().getHandle();
                if (i == 0) GLFW.glfwIconifyWindow(h);
                else if (i == 1) {
                    if (GLFW.glfwGetWindowAttrib(h, GLFW.GLFW_MAXIMIZED) == GLFW.GLFW_TRUE) GLFW.glfwRestoreWindow(h);
                    else GLFW.glfwMaximizeWindow(h);
                } else mc.scheduleStop();
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }
}
