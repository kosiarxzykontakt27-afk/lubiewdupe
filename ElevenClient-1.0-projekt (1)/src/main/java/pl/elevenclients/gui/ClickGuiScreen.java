package pl.elevenclients.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import pl.elevenclients.ElevenClients;
import pl.elevenclients.config.ElevenConfig;
import pl.elevenclients.module.Module;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Glowne GUI: Mods / Visual / Friends / Cosmetics / Settings. */
public class ClickGuiScreen extends Screen {
    private static final int WW = 680, WH = 383, NAV = 168;
    private static final String[] PAGES = {"Mods", "Visual", "Friends", "Cosmetics", "Settings"};
    private static final String[][] CHIPS = {
            {"Combat", "Player", "Movement", "World"},
            {"Mods", "Visual", "HUD"},
            {},
            {},
            {"Interfejs", "\u015awiat", "Sterowanie", "Og\u00f3lne"}
    };
    private static final int[] ACCENTS = {0x0EA5E9, 0x3B82F6, 0x8B5CF6, 0xEF4444, 0x22C55E};
    private static final String[] COS_NAMES = {"Eleven", "Midnight", "Violet", "Ice", "Ember", "Mint", "Stone", "Snow"};
    private static final int[] COS_COLORS = {0x0EA5E9, 0x0C1230, 0x8B5CF6, 0x22D3EE, 0xEF4444, 0x22C55E, 0x1B2745, 0xE8EEFF};

    private static class Hit {
        int x1, y1, x2, y2;
        Runnable click;
        Slider slider;
        int tx1, tx2;
    }

    private final Screen parent;
    private final List<Hit> hits = new ArrayList<>();
    private final int[] chip = new int[5];
    private int page = 0;
    private int cosSel = 0;
    private String boostMsg = "";

    /** Presety wydajnosci: tylko opcje, ktore realnie zwiekszaja FPS, bez psucia wygladu. */
    private void boostFps() {
        try {
            MinecraftClient mc = MinecraftClient.getInstance();
            mc.options.getViewDistance().setValue(Math.min(mc.options.getViewDistance().getValue(), 8));
            mc.options.getSimulationDistance().setValue(Math.min(mc.options.getSimulationDistance().getValue(), 6));
            mc.options.getEntityDistanceScaling().setValue(0.6);
            mc.options.getMaxFps().setValue(260);
            mc.options.getEnableVsync().setValue(false);
            mc.options.getBiomeBlendRadius().setValue(0);
            mc.options.getEntityShadows().setValue(false);
            mc.options.write();
            boostMsg = "Gotowe: zasi\u0119g 8, symulacja 6, bez VSync, bez limitu FPS.";
        } catch (Throwable t) {
            boostMsg = "Nie uda\u0142o si\u0119 zmieni\u0107 ustawie\u0144.";
        }
    }
    private Module expanded = null;
    private final Map<Module.Setting, Slider> sliderCache = new HashMap<>();
    private Slider drag;
    private Hit dragHit;
    private Float pendingScale = null;
    private float s, wx, wy;
    private long openAt = -1, lastNs = 0, contentAt = 0;
    private float navY = -1f, dtS = 0.016f;
    private final Map<Module, Float> knob = new HashMap<>(), openP = new HashMap<>();

    private static float ease(float t) {
        t = Math.max(0f, Math.min(1f, t));
        float q = 1f - t;
        return 1f - q * q * q;
    }

    private float approach(float cur, float target) {
        return cur + (target - cur) * Math.min(1f, dtS * 16f);
    }

    private final Slider scaleSlider, fovSlider, brightSlider, distSlider, fpsSlider, hatSlider, hudOpSlider;

    public ClickGuiScreen(Screen parent) {
        super(Text.literal("ElevenClient"));
        this.parent = parent;
        MinecraftClient mc = MinecraftClient.getInstance();
        scaleSlider = new Slider("Skala GUI", 0.5f, 1.25f, 2,
                () -> pendingScale != null ? pendingScale : ElevenConfig.guiScale,
                v -> pendingScale = Math.round(v * 20f) / 20f, "\u00d7");
        fovSlider = new Slider("FOV", 30, 110, 0, () -> (float) mc.options.getFov().getValue(),
                v -> mc.options.getFov().setValue(Math.round(v)), "");
        brightSlider = new Slider("Jasno\u015b\u0107", 0, 100, 0, () -> (float) (mc.options.getGamma().getValue() * 100.0),
                v -> mc.options.getGamma().setValue((double) (v / 100f)), "%");
        distSlider = new Slider("Dystans renderowania", 2, 32, 0, () -> (float) mc.options.getViewDistance().getValue(),
                v -> mc.options.getViewDistance().setValue(Math.round(v)), "");
        hatSlider = new Slider("Rozmiar czapki", 0.5f, 1.5f, 2, () -> ElevenConfig.hatScale,
                v -> ElevenConfig.hatScale = Math.round(v * 20f) / 20f, "\u00d7");
        hudOpSlider = new Slider("Przezroczysto\u015b\u0107 t\u0142a HUD", 0.2f, 1f, 2, () -> ElevenConfig.hudOpacity,
                v -> ElevenConfig.hudOpacity = Math.round(v * 20f) / 20f, "");
        fpsSlider = new Slider("Limit FPS", 10, 260, 0, () -> (float) mc.options.getMaxFps().getValue(),
                v -> mc.options.getMaxFps().setValue(Math.round(v)), "");
    }

    /** Otwiera GUI od wskazanej strony (0 = Mods ... 4 = Settings). */
    public ClickGuiScreen(Screen parent, int startPage) {
        this(parent);
        this.page = Math.max(0, Math.min(PAGES.length - 1, startPage));
    }

    private int accent() { return 0xFF000000 | ElevenConfig.accent; }

    private void hit(int x1, int y1, int x2, int y2, Runnable r) {
        Hit h = new Hit(); h.x1 = x1; h.y1 = y1; h.x2 = x2; h.y2 = y2; h.click = r; hits.add(h);
    }

    private void layout() {
        s = Math.min(ElevenConfig.guiScale, Math.min((width - 16f) / WW, (height - 16f) / WH));
        wx = (width - WW * s) / 2f;
        wy = (height - WH * s) / 2f;
    }

    private boolean in(double x, double y, int x1, int y1, int x2, int y2) {
        return x >= x1 && x < x2 && y >= y1 && y < y2;
    }

    /* ================= render ================= */

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        long nowNs = System.nanoTime();
        if (openAt < 0) openAt = nowNs;
        dtS = lastNs == 0 ? 0.016f : Math.min(0.1f, (nowNs - lastNs) / 1e9f);
        lastNs = nowNs;
        float a = ease((nowNs - openAt) / 260e6f);
        float cp = ease((nowNs - contentAt) / 220e6f);
        layout();
        if (a < 1f) {
            float ns = s * (0.9f + 0.1f * a);
            wx = (width - WW * ns) / 2f;
            wy = (height - WH * ns) / 2f + (1f - a) * 14f;
            s = ns;
        }
        hits.clear();
        c.fill(0, 0, width, height, Draw.argb(0.667f * a, 0, 0, 0));
        double lmx = (mx - wx) / s, lmy = (my - wy) / s;
        MatrixStack m = c.getMatrices();
        m.push();
        m.translate(wx, wy, 0);
        m.scale(s, s, 1f);

        Draw.glass(c, 0, 0, WW, WH, 14, 0xE60A0A0E, 0x66FFFFFF);
        drawNav(c, lmx, lmy);
        if (CHIPS[page].length > 0) drawChips(c, lmx, lmy);
        m.push();
        m.translate(0, (1f - cp) * 10f, 0);
        switch (page) {
            case 0 -> drawModules(c, lmx, lmy, "mods");
            case 1 -> drawModules(c, lmx, lmy, "visual");
            case 2 -> drawFriends(c);
            case 3 -> drawCosmetics(c, lmx, lmy);
            default -> drawSettings(c, lmx, lmy);
        }
        m.pop();
        m.pop();
    }

    private void drawNav(DrawContext c, double lmx, double lmy) {
        Draw.round(c, 1, 1, NAV, WH - 1, 13, 0xFF0E0E12);
        c.fill(100, 1, NAV, WH - 1, 0xFF0E0E12);
        c.fill(NAV, 1, NAV + 1, WH - 1, 0xFF26262D);
        AuroraBackground.mark(c, 14, 14, 1.0f, 1f);
        Draw.text(c, textRenderer, "ElevenClient", 50, 22, 0xFFF4F4F8, 1.05f);
        float navTarget = 60 + page * 36;
        navY = navY < 0 ? navTarget : approach(navY, navTarget);
        int ny = Math.round(navY);
        Draw.roundBorder(c, 10, ny, NAV - 10, ny + 32, 10, 0xFF1A1A20, accent());
        for (int i = 0; i < PAGES.length; i++) {
            int y = 60 + i * 36;
            boolean act = i == page, hov = in(lmx, lmy, 10, y, NAV - 10, y + 32);
            if (!act && hov) Draw.round(c, 10, y, NAV - 10, y + 32, 10, 0xFF17171C);
            Draw.text(c, textRenderer, PAGES[i], 26, y + 11, act ? 0xFFF4F4F8 : (hov ? 0xFFD0D0D8 : 0xFF8E8E9A), 1.2f);
            final int idx = i;
            hit(10, y, NAV - 10, y + 32, () -> { page = idx; expanded = null; contentAt = System.nanoTime(); });
        }
        // konto
        String nick = MinecraftClient.getInstance().getSession().getUsername();
        Draw.roundBorder(c, 10, WH - 46, NAV - 10, WH - 12, 10, 0xFF1A1A20, 0xFF26262D);
        Draw.head(c, SkinUtil.skin(nick), 16, WH - 40, 22);
        Draw.text(c, textRenderer, nick, 44, WH - 40, 0xFFF4F4F8, 1.0f);
        Draw.text(c, textRenderer, "v" + ElevenClients.VERSION, 44, WH - 28, 0xFF8E8E9A, 0.8f);
    }

    private void drawChips(DrawContext c, double lmx, double lmy) {
        int x = NAV + 18;
        String[] names = CHIPS[page];
        for (int i = 0; i < names.length; i++) {
            int w = (int) (Draw.width(textRenderer, names[i], 1.1f) + 32);
            boolean act = chip[page] == i, hov = in(lmx, lmy, x, 16, x + w, 40);
            Draw.round(c, x, 16, x + w, 40, 12, act ? accent() : (hov ? 0xFF26262D : 0xFF1A1A20));
            Draw.text(c, textRenderer, names[i], x + 16, 24, act ? 0xFFFFFFFF : 0xFF9A9AA8, 1.1f);
            final int idx = i;
            hit(x, 16, x + w, 40, () -> { chip[page] = idx; expanded = null; contentAt = System.nanoTime(); });
            x += w + 8;
        }
    }

    /* ---------- Mods / Visual ---------- */

    private Slider sliderFor(Module.Setting st) {
        return sliderCache.computeIfAbsent(st, k -> new Slider(k.label, k.min, k.max, k.max - k.min > 10 ? 0 : 1,
                () -> k.value, v -> k.value = v, k.unit));
    }

    private void drawModules(DrawContext c, double lmx, double lmy, String pageKey) {
        String group = CHIPS[page][chip[page]];
        List<Module> list = ElevenClients.modules.get(pageKey, group);
        int x0 = NAV + 18, colW = 234;
        int[] colY = {56, 56};
        for (int i = 0; i < list.size(); i++) {
            Module mod = list.get(i);
            int col = i % 2, x = x0 + col * (colW + 8), y = colY[col];
            boolean open = mod == expanded;
            float op = approach(openP.getOrDefault(mod, 0f), open ? 1f : 0f);
            openP.put(mod, op);
            int h = 40 + Math.round(op * (mod.settings.size() * 24 + 6));
            boolean on = mod.isEnabled();
            float kn = approach(knob.getOrDefault(mod, on ? 1f : 0f), on ? 1f : 0f);
            knob.put(mod, kn);
            Draw.roundBorder(c, x, y, x + colW, y + h, 12, Draw.lerpColor(0xFF0E0E12, 0xFF1A1A20, kn), Draw.lerpColor(0xFF0E0E12, accent(), kn));
            Draw.round(c, x + 10, y + 8, x + 34, y + 32, 7, 0xFF26262D);
            String letter = mod.name.substring(0, 1);
            Draw.text(c, textRenderer, letter, x + 22 - Draw.width(textRenderer, letter, 1.2f) / 2f, y + 16, on ? accent() : 0xFF8E8E9A, 1.2f);
            Draw.text(c, textRenderer, mod.name, x + 42, y + 8, on ? 0xFFF4F4F8 : 0xFFD0D0D8, 1.1f);
            Draw.text(c, textRenderer, mod.desc, x + 42, y + 22, 0xFF8E8E9A, 0.8f);
            if (!mod.settings.isEmpty()) {
                boolean gh = in(lmx, lmy, x + colW - 86, y, x + colW - 52, y + 40);
                Draw.text(c, textRenderer, open ? "^" : "v", x + colW - 74, y + 14, gh || open ? accent() : 0xFF8E8E9A, 1.3f);
                hit(x + colW - 86, y, x + colW - 52, y + 40, () -> expanded = (expanded == mod ? null : mod));
            }
            // przelacznik
            int sx = x + colW - 46, sy = y + 10;
            Draw.round(c, sx, sy, sx + 36, sy + 20, 10, Draw.lerpColor(0xFF2C2C34, accent(), kn));
            int kx = sx + 3 + Math.round(16 * kn);
            Draw.round(c, kx, sy + 3, kx + 14, sy + 17, 7, Draw.lerpColor(0xFF8E8E9A, 0xFFFFFFFF, kn));
            hit(x + colW - 50, y, x + colW, y + 40, mod::toggle);
            if (open && op > 0.97f) {
                for (int k = 0; k < mod.settings.size(); k++) {
                    drawSlider(c, sliderFor(mod.settings.get(k)), x + 42, y + 44 + k * 24, x + 130, x + colW - 66, x + colW - 12);
                }
            }
            colY[col] += h + 6;
        }
        if (list.isEmpty()) Draw.text(c, textRenderer, "Brak modu\u0142\u00f3w.", x0, 60, 0xFF8E8E9A, 1.1f);
    }

    /** Rysuje suwak: etykieta z lewej, tor, wartosc z prawej. */
    private void drawSlider(DrawContext c, Slider sl, int labelX, int y, int tx1, int tx2, int valRight) {
        Draw.text(c, textRenderer, sl.label, labelX, y + 4, 0xFFA2A2AE, 0.95f);
        Draw.round(c, tx1, y + 7, tx2, y + 10, 1, 0xFF2C2C34);
        int fx = tx1 + Math.round((tx2 - tx1) * sl.fraction());
        if (fx > tx1) Draw.round(c, tx1, y + 7, fx, y + 10, 1, accent());
        Draw.round(c, fx - 4, y + 4, fx + 4, y + 13, 4, 0xFFFFFFFF);
        String v = sl.text();
        Draw.text(c, textRenderer, v, valRight - Draw.width(textRenderer, v, 0.95f), y + 4, 0xFFF4F4F8, 0.95f);
        Hit h = new Hit();
        h.x1 = tx1 - 5; h.x2 = tx2 + 5; h.y1 = y; h.y2 = y + 17; h.slider = sl; h.tx1 = tx1; h.tx2 = tx2;
        hits.add(h);
    }

    /* ---------- Friends ---------- */

    private void drawFriends(DrawContext c) {
        int x = NAV + 18;
        Draw.text(c, textRenderer, "Friends", x, 18, 0xFFF4F4F8, 1.7f);
        Draw.roundBorder(c, x, 56, WW - 18, 150, 12, 0xFF0E0E12, 0xFF26262D);
        Draw.text(c, textRenderer, "Lista znajomych i szybkie do\u0142\u0105czanie", x + 16, 72, 0xFFF4F4F8, 1.15f);
        Draw.text(c, textRenderer, "Ta zak\u0142adka potrzebuje serwera ElevenClients,", x + 16, 94, 0xFF8E8E9A, 0.95f);
        Draw.text(c, textRenderer, "wi\u0119c na razie jest pusta. Pojawi si\u0119 tu: lista online,", x + 16, 108, 0xFF8E8E9A, 0.95f);
        Draw.text(c, textRenderer, "zaproszenia i przycisk \u201eDo\u0142\u0105cz\u201d.", x + 16, 122, 0xFF8E8E9A, 0.95f);
    }

    /* ---------- Cosmetics ---------- */

    private void drawCosmetics(DrawContext c, double lmx, double lmy) {
        int x0 = NAV + 18, w = WW - 18 - x0;
        Draw.text(c, textRenderer, "Cosmetics", x0, 18, 0xFFF4F4F8, 1.7f);
        Draw.text(c, textRenderer, "Czapki widoczne u Ciebie w grze (widok z trzeciej osoby - F5)", x0, 40, 0xFF8E8E9A, 0.9f);
        for (int i = 0; i < pl.elevenclients.cosmetics.Hats.NAMES.length; i++) {
            int x = x0 + (i % 4) * 121, y = 60 + (i / 4) * 88;
            boolean sel = i == ElevenConfig.cosHat, hov = in(lmx, lmy, x, y, x + 113, y + 80);
            Draw.roundBorder(c, x, y, x + 113, y + 80, 12, hov ? 0xFF1A1A20 : 0xFF0E0E12, sel ? accent() : (hov ? 0xFF34343D : 0xFF26262D));
            int col = 0xFF000000 | pl.elevenclients.cosmetics.Hats.COLORS[i];
            if (i == 0) {
                Draw.text(c, textRenderer, "Brak", x + 56 - Draw.width(textRenderer, "Brak", 1.1f) / 2f, y + 26, 0xFF62626E, 1.1f);
            } else {
                Draw.round(c, x + 36, y + 10, x + 76, y + 50, 6, col);
                Draw.round(c, x + 36, y + 10, x + 76, y + 18, 4, Draw.lerpColor(col, 0xFFFFFFFF, 0.28f));
                if (i <= 2) {
                    int face = i == 2 ? 0xFFFFD34D : 0xFF3A2208;
                    c.fill(x + 44, y + 24, x + 50, y + 30, face);
                    c.fill(x + 62, y + 24, x + 68, y + 30, face);
                    c.fill(x + 46, y + 38, x + 66, y + 43, face);
                }
            }
            String nm = pl.elevenclients.cosmetics.Hats.NAMES[i];
            Draw.text(c, textRenderer, nm, x + 56 - Draw.width(textRenderer, nm, 0.95f) / 2f, y + 62, sel ? 0xFFF4F4F8 : 0xFFA2A2AE, 0.95f);
            final int idx = i;
            hit(x, y, x + 113, y + 80, () -> { ElevenConfig.cosHat = idx; ElevenConfig.save(); });
        }
        drawSlider(c, hatSlider, x0, 330, x0 + 120, x0 + w - 70, x0 + w);
    }

    /* ---------- Settings ---------- */

    private void drawSettings(DrawContext c, double lmx, double lmy) {
        int x0 = NAV + 18, w = WW - 18 - x0;
        switch (chip[4]) {
            case 0 -> {
                Draw.roundBorder(c, x0, 56, x0 + w, 96, 12, 0xFF0E0E12, 0xFF26262D);
                Draw.text(c, textRenderer, "Kolor akcentu", x0 + 14, 70, 0xFFF4F4F8, 1.1f);
                for (int i = 0; i < ACCENTS.length; i++) {
                    int sx = x0 + w - 14 - (ACCENTS.length - i) * 28 + 6;
                    boolean sel = ACCENTS[i] == ElevenConfig.accent;
                    Draw.round(c, sx - 2, 66, sx + 22, 90 - 6 + 0, 7, sel ? 0xFFFFFFFF : 0x00000000);
                    Draw.round(c, sx, 68, sx + 20, 88 - 4 + 0, 6, 0xFF000000 | ACCENTS[i]);
                    final int col = ACCENTS[i];
                    hit(sx - 2, 62, sx + 22, 92, () -> { ElevenConfig.accent = col; ElevenConfig.save(); });
                }
                Draw.roundBorder(c, x0, 104, x0 + w, 146, 12, 0xFF0E0E12, 0xFF26262D);
                drawSlider(c, scaleSlider, x0 + 14, 116, x0 + 150, x0 + w - 60, x0 + w - 14);
                Draw.text(c, textRenderer, "Skala zmienia si\u0119 po puszczeniu suwaka.", x0, 154, 0xFF8E8E9A, 0.85f);
                // HUD
                Draw.roundBorder(c, x0, 170, x0 + w, 210, 12, 0xFF0E0E12, 0xFF26262D);
                drawSlider(c, hudOpSlider, x0 + 14, 182, x0 + 170, x0 + w - 60, x0 + w - 14);
                Draw.roundBorder(c, x0, 218, x0 + w, 258, 12, 0xFF0E0E12, 0xFF26262D);
                Draw.text(c, textRenderer, "Powiadomienia (\u201eW\u0142\u0105czono X!\u201d)", x0 + 14, 234, 0xFFF4F4F8, 1.1f);
                boolean nOn = ElevenConfig.notifications;
                int tx = x0 + w - 14 - 36;
                Draw.round(c, tx, 228, tx + 36, 248, 10, nOn ? accent() : 0xFF2C2C34);
                int tk = tx + 3 + (nOn ? 16 : 0);
                Draw.round(c, tk, 231, tk + 14, 245, 7, nOn ? 0xFFFFFFFF : 0xFF8E8E9A);
                hit(tx - 6, 222, tx + 42, 254, () -> { ElevenConfig.notifications = !ElevenConfig.notifications; ElevenConfig.save(); });
                boolean h1 = in(lmx, lmy, x0, 268, x0 + 190, 300), h2 = in(lmx, lmy, x0 + 200, 268, x0 + 390, 300);
                Draw.roundBorder(c, x0, 268, x0 + 190, 300, 10, h1 ? 0xFF1E1E25 : 0xFF0E0E12, h1 ? accent() : 0xFF34343D);
                Draw.text(c, textRenderer, "Edytuj uk\u0142ad HUD", x0 + 95 - Draw.width(textRenderer, "Edytuj uk\u0142ad HUD", 1.1f) / 2f, 280, 0xFFF4F4F8, 1.1f);
                hit(x0, 268, x0 + 190, 300, () -> MinecraftClient.getInstance().setScreen(new HudEditScreen(this)));
                Draw.roundBorder(c, x0 + 200, 268, x0 + 390, 300, 10, h2 ? 0xFF1E1E25 : 0xFF0E0E12, h2 ? accent() : 0xFF34343D);
                Draw.text(c, textRenderer, "Reset uk\u0142adu HUD", x0 + 295 - Draw.width(textRenderer, "Reset uk\u0142adu HUD", 1.1f) / 2f, 280, 0xFFF4F4F8, 1.1f);
                hit(x0 + 200, 268, x0 + 390, 300, () -> {
                    ElevenConfig.hudLX = ElevenConfig.hudLY = ElevenConfig.hudRX = ElevenConfig.hudRY = ElevenConfig.hudTX = ElevenConfig.hudTY = 0;
                    ElevenConfig.save();
                });
            }
            case 1 -> {
                Draw.roundBorder(c, x0, 56, x0 + w, 56 + 4 * 30 + 16, 12, 0xFF0E0E12, 0xFF26262D);
                Slider[] arr = {fovSlider, brightSlider, distSlider, fpsSlider};
                for (int i = 0; i < arr.length; i++) drawSlider(c, arr[i], x0 + 14, 66 + i * 30, x0 + 170, x0 + w - 64, x0 + w - 14);
                Draw.text(c, textRenderer, "To s\u0105 prawdziwe ustawienia gry (zapisuj\u0105 si\u0119 przy zamkni\u0119ciu).", x0, 202, 0xFF8E8E9A, 0.85f);
            }
            case 2 -> {
                String[][] keys = {{"Otw\u00f3rz menu w grze", "Right Shift"}, {"Zoom", "C"}, {"Freelook", "Left Alt"}, {"Toggle Sprint", "Brak"}, {"Kontrola graczy", ";"}};
                for (int i = 0; i < keys.length; i++) {
                    int y = 56 + i * 36;
                    Draw.roundBorder(c, x0, y, x0 + w, y + 30, 10, 0xFF0E0E12, 0xFF26262D);
                    Draw.text(c, textRenderer, keys[i][0], x0 + 14, y + 10, 0xFFF4F4F8, 1.05f);
                    float kw = Draw.width(textRenderer, keys[i][1], 1.0f) + 20;
                    Draw.round(c, (int) (x0 + w - 12 - kw), y + 5, x0 + w - 12, y + 25, 7, 0xFF26262D);
                    Draw.text(c, textRenderer, keys[i][1], x0 + w - 12 - kw + 10, y + 10, 0xFFF4F4F8, 1.0f);
                }
            }
            default -> {
                boolean hov = in(lmx, lmy, x0, 56, x0 + 190, 88);
                Draw.roundBorder(c, x0, 56, x0 + 190, 88, 10, hov ? 0xFF1E1E25 : 0xFF0E0E12, hov ? accent() : 0xFF34343D);
                Draw.text(c, textRenderer, "Przywr\u00f3\u0107 domy\u015blne", x0 + 95 - Draw.width(textRenderer, "Przywr\u00f3\u0107 domy\u015blne", 1.1f) / 2f, 68, 0xFFF4F4F8, 1.1f);
                hit(x0, 56, x0 + 190, 88, () -> { ElevenConfig.guiScale = 0.65f; ElevenConfig.accent = 0x0EA5E9; ElevenConfig.save(); });
                Draw.text(c, textRenderer, "Skala GUI 0,65\u00d7 i kolor b\u0142\u0119kitny.", x0, 98, 0xFF8E8E9A, 0.85f);
                boolean hb = in(lmx, lmy, x0, 118, x0 + 190, 150);
                Draw.roundBorder(c, x0, 118, x0 + 190, 150, 10, hb ? 0xFF1E1E25 : 0xFF0E0E12, hb ? accent() : 0xFF34343D);
                Draw.text(c, textRenderer, "Boost FPS", x0 + 95 - Draw.width(textRenderer, "Boost FPS", 1.1f) / 2f, 130, 0xFFF4F4F8, 1.1f);
                hit(x0, 118, x0 + 190, 150, this::boostFps);
                Draw.text(c, textRenderer, boostMsg.isEmpty() ? "Obni\u017ca zasi\u0119g renderowania i wy\u0142\u0105cza VSync, cienie i mieszanie bioment\u00f3w." : boostMsg, x0, 160, 0xFF8E8E9A, 0.85f);
                Draw.text(c, textRenderer, "Na 300+ FPS najbardziej pomagaj\u0105 mody Sodium, Lithium i FerriteCore (Fabric).", x0, 174, 0xFF62626E, 0.8f);
            }
        }
    }

    /* ================= wejscie ================= */

    private void updateDrag(double lmx) {
        if (drag == null || dragHit == null) return;
        float f = (float) Math.max(0, Math.min(1, (lmx - dragHit.tx1) / (double) (dragHit.tx2 - dragHit.tx1)));
        float v = drag.min + f * (drag.max - drag.min);
        if (drag.decimals == 0) v = Math.round(v);
        drag.set.accept(v);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
            double lmx = (mx - wx) / s, lmy = (my - wy) / s;
            for (int i = hits.size() - 1; i >= 0; i--) {
                Hit h = hits.get(i);
                if (in(lmx, lmy, h.x1, h.y1, h.x2, h.y2)) {
                    if (h.slider != null) { drag = h.slider; dragHit = h; updateDrag(lmx); }
                    else if (h.click != null) h.click.run();
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (drag != null) { updateDrag((mx - wx) / s); return true; }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (drag != null) {
            drag = null;
            dragHit = null;
            if (pendingScale != null) {
                ElevenConfig.guiScale = Math.max(0.5f, Math.min(1.25f, pendingScale));
                pendingScale = null;
                ElevenConfig.save();
            }
            MinecraftClient.getInstance().options.write();
            return true;
        }
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public void close() {
        ElevenConfig.save();
        ElevenClients.modules.save();
        MinecraftClient mc = MinecraftClient.getInstance();
        mc.options.write();
        mc.setScreen(parent);
    }

    @Override
    public boolean shouldPause() { return false; }
}
