package pl.elevenclients.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import net.minecraft.client.render.RenderLayer;

import pl.elevenclients.config.ElevenConfig;

import java.util.Random;

/** Tlo w stylu Aurory: migoczace gwiazdy, pionowe zaslony zorzy, mgla i faliste gory. Tylko fill/fillGradient. */
public final class AuroraBackground {
    private static final int STARS = 150, CURT = 288;
    private static final float[] sx = new float[STARS], sy = new float[STARS], sa = new float[STARS],
            ss = new float[STARS], sp = new float[STARS];
    private static final float[] cInt = new float[CURT], cPh = new float[CURT];

    static {
        Random r = new Random(5);
        for (int i = 0; i < STARS; i++) {
            sx[i] = r.nextFloat();
            float ry = r.nextFloat();
            sy[i] = ry * ry * 0.5f + ry * 0.22f;   // gesciej u gory, rzadziej nisko
            // ok. 1/4 gwiazd jasnych, reszta przygaszona (jak w Aurorze)
            sa[i] = r.nextFloat() < 0.25f ? 0.80f + r.nextFloat() * 0.20f : 0.22f + r.nextFloat() * 0.30f;
            ss[i] = 0.5f + r.nextFloat() * 1.2f;
            sp[i] = r.nextFloat() * 6.28f;
        }
        for (int i = 0; i < CURT; i++) {
            cInt[i] = 0.35f + r.nextFloat() * 0.65f;
            cPh[i] = r.nextFloat() * 6.28f;
        }
    }

    /** Warianty nieba: 0 = Mono, 1 = Glacier, 2 = Dusk. */
    public static final String[] SKY_NAMES = {"Bia\u0142a", "Glacier", "Dusk"};
    public static int sky = Math.max(0, Math.min(2, ElevenConfig.sky));
    private static final int[] CURTAIN = {0xF2F5FF, 0x5CE0C8, 0xA878E8};
    /** Jasny, bialy rdzen wstegi zorzy (waga per niebo). */
    private static final float[] CORE = {1f, 0.2f, 0.2f};
    private static final float[] BOOST = {1.0f, 1.5f, 1.5f};
    private static final int[][] GRAD = {
            {0xFF020307, 0xFF05070D, 0xFF05060C, 0xFF010206},
            {0xFF03080C, 0xFF061018, 0xFF0A1820, 0xFF04090C},
            {0xFF08040C, 0xFF0E0618, 0xFF150A20, 0xFF07040B}
    };

    private AuroraBackground() {}

    public static void cycleSky() {
        sky = (sky + 1) % SKY_NAMES.length;
        ElevenConfig.sky = sky;
        ElevenConfig.save();
    }

    /* Aktualny (plynnie przechodzacy do docelowego) stan kolorow nieba. */
    private static final float[] cc = {205, 205, 220};
    private static final float[][] cg4 = new float[4][3];
    private static float cBoost = 1.0f, cCore = 1f;
    private static boolean skyInit;
    private static long lastSkyNs;

    private static void stepSky() {
        long n = System.nanoTime();
        float dt = lastSkyNs == 0 ? 0.016f : Math.min(0.1f, (n - lastSkyNs) / 1e9f);
        lastSkyNs = n;
        float k = skyInit ? Math.min(1f, dt * 2.6f) : 1f;
        skyInit = true;
        int tc = CURTAIN[sky];
        cc[0] += (((tc >> 16) & 255) - cc[0]) * k;
        cc[1] += (((tc >> 8) & 255) - cc[1]) * k;
        cc[2] += ((tc & 255) - cc[2]) * k;
        cBoost += (BOOST[sky] - cBoost) * k;
        cCore += (CORE[sky] - cCore) * k;
        for (int q = 0; q < 4; q++) {
            int g = GRAD[sky][q];
            cg4[q][0] += (((g >> 16) & 255) - cg4[q][0]) * k;
            cg4[q][1] += (((g >> 8) & 255) - cg4[q][1]) * k;
            cg4[q][2] += ((g & 255) - cg4[q][2]) * k;
        }
    }

    /* Adaptacyjna jakosc: gdy klatki trwaja dlugo, tlo rysuje mniej elementow (0 = pelna, 1 = srednia, 2 = niska). */
    private static int quality;
    private static float avgDt = 0.016f, fastFor;
    private static long lastDrawNs;

    private static void adapt() {
        long n = System.nanoTime();
        if (lastDrawNs != 0) {
            float dt = Math.min(0.1f, (n - lastDrawNs) / 1e9f);
            avgDt += (dt - avgDt) * 0.03f;
            if (avgDt > 0.030f && quality < 2) {
                quality++;
                avgDt = 0.020f;
                fastFor = 0f;
            } else if (quality > 0 && avgDt < 0.0185f) {
                fastFor += dt;
                if (fastFor > 20f) { quality--; fastFor = 0f; avgDt = 0.016f; }
            } else {
                fastFor = 0f;
            }
        }
        lastDrawNs = n;
    }

    private static int gcol(int q) {
        return 0xFF000000 | (Math.round(cg4[q][0]) << 16) | (Math.round(cg4[q][1]) << 8) | Math.round(cg4[q][2]);
    }

    private static int col(float a, int r, int g, int b) {
        return Draw.argb(Math.max(0f, Math.min(1f, a)), r, g, b);
    }

    /** t = czas w sekundach, k = przezroczystosc calosci (0..1). */
    public static void draw(DrawContext c, int w, int h, float t, float k) {
        stepSky();
        adapt();
        final int qStep = 1 << quality, mStep = 2 + quality;
        int cr = Math.round(cc[0]), cg = Math.round(cc[1]), cb = Math.round(cc[2]);
        float boost = cBoost;
        c.fillGradient(0, 0, w, (int) (h * 0.45f), gcol(0), gcol(1));
        c.fillGradient(0, (int) (h * 0.45f), w, (int) (h * 0.7f), gcol(1), gcol(2));
        c.fillGradient(0, (int) (h * 0.7f), w, h, gcol(2), gcol(3));

        int dot = Math.max(1, Math.round(w / 480f));   // kropka ma stala wzgledna wielkosc (ok. 0,2% szerokosci)
        int starN = quality >= 2 ? STARS / 2 : STARS;
        for (int i = 0; i < starN; i++) {
            float al = sa[i] * (0.78f + 0.22f * (float) Math.sin(t * ss[i] + sp[i])) * k;
            int x = Math.round(sx[i] * w), y = Math.round(sy[i] * h);
            c.fill(x, y, x + dot, y + dot, col(al, 235, 238, 250));
        }

        // Zorza jako wysokie, miekkie promienie wyrastajace z falujacej linii; jasnosc i wysokosc
        // promieni plynie wolno, a dwa szerokie "garby" (lewy i prawy) dryfuja na boki.
        c.fillGradient(0, (int) (h * 0.16f), w, (int) (h * 0.48f), col(0f, cr, cg, cb), col(0.03f * boost * k, cr, cg, cb));
        c.fillGradient(0, (int) (h * 0.48f), w, (int) (h * 0.62f), col(0.03f * boost * k, cr, cg, cb), col(0f, cr, cg, cb));
        float sw = w / (float) CURT;
        float c1 = 0.22f + 0.06f * (float) Math.sin(t * 0.11f);
        float c2 = 0.75f + 0.06f * (float) Math.sin(t * 0.09f + 1.7f);
        float breath = 0.90f + 0.10f * (float) Math.sin(t * 0.35f);
        for (int i = 0; i < CURT; i += qStep) {
            float u = (i + qStep * 0.5f) / CURT;
            float env = 0.30f + 0.70f * Math.max(gauss(u, c1, 0.20f), 0.75f * gauss(u, c2, 0.17f));
            float n1 = 0.50f * (float) Math.sin(u * 27f + t * 0.35f)
                    + 0.30f * (float) Math.sin(u * 15f - t * 0.27f + 1.1f)
                    + 0.20f * (float) Math.sin(u * 39f + t * 0.52f + 2.3f);
            float ray = Math.max(0f, Math.min(1f, 0.5f + 0.5f * n1));
            float rr = ray * (float) Math.sqrt(ray);
            float n2 = Math.max(0f, Math.min(1f, 0.5f + 0.5f * (float) Math.sin(u * 17f - t * 0.21f + 0.7f)
                    * (float) Math.cos(u * 7f + t * 0.13f)));
            float hFrac = 0.20f + 0.14f * n2 + 0.06f * rr;
            float yBase = h * (0.46f + 0.035f * (float) Math.sin(u * 4.6f + t * 0.22f)
                    + 0.022f * (float) Math.sin(u * 10.5f - t * 0.31f + 0.9f));
            float al = 0.19f * env * (0.40f + 0.60f * rr) * boost * breath * k;
            int yb = Math.round(yBase), yt = Math.max(0, Math.round(yBase - hFrac * h));
            int ymid = Math.round(yBase * 0.45f + yt * 0.55f), yEnd = yb + Math.round(h * 0.09f);
            int x1 = Math.round(i * sw), x2 = Math.round((i + qStep) * sw);
            c.fillGradient(x1, yt, x2, ymid, col(0f, cr, cg, cb), col(al * 0.70f, cr, cg, cb));
            c.fillGradient(x1, ymid, x2, yb, col(al * 0.70f, cr, cg, cb), col(al, cr, cg, cb));
            c.fillGradient(x1, yb, x2, yEnd, col(al, cr, cg, cb), col(0f, cr, cg, cb));
            if (cCore > 0.02f) {
                float ca = al * cCore * 0.35f;
                c.fillGradient(x1, yb - Math.round(h * 0.06f), x2, yb, col(0f, 255, 255, 255), col(ca, 255, 255, 255));
                c.fillGradient(x1, yb, x2, yb + Math.round(h * 0.05f), col(ca, 255, 255, 255), col(0f, 255, 255, 255));
            }
        }

        float fog = 0.012f + 0.03f * (float) Math.sin(t * 0.2f);
        c.fillGradient(0, (int) (h * 0.52f), w, (int) (h * 0.76f), col(0f, cr, cg, cb), col(fog * k, cr, cg, cb));

        // Trzy warstwy gor z pionowym gradientem (dalsza jasniejsza od mgly, najblizsza prawie czarna)
        mountain(c, w, h, t, 0.69f, 0.055f, 0.012f, 0.75f, 0xFF0E1014, 0xFF14171C, k, mStep);
        mountain(c, w, h, t, 0.78f, 0.045f, 0.016f, 1.1f, 0xFF12151A, 0xFF191C21, k, mStep);
        mountain(c, w, h, t, 0.85f, 0.028f, 0.020f, 1.7f, 0xFF07090B, 0xFF040608, k, mStep);

        // winieta: przyciemnienie gory, dolu i bokow dla glebi
        c.fillGradient(0, 0, w, (int) (h * 0.30f), col(0.45f * k, 0, 0, 0), col(0f, 0, 0, 0));
        c.fillGradient(0, (int) (h * 0.72f), w, h, col(0f, 0, 0, 0), col(0.35f * k, 0, 0, 0));
        int vw = Math.max(2, Math.round(w * 0.012f));
        for (int i = 0; i < 12; i++) {
            float f = 1f - i / 12f;
            int va = col(0.28f * f * f * k, 0, 0, 0);
            c.fill(i * vw, 0, (i + 1) * vw, h, va);
            c.fill(w - (i + 1) * vw, 0, w - i * vw, h, va);
        }
    }

    private static float gauss(float u, float c, float wd) {
        float d = (u - c) / wd;
        return (float) Math.exp(-d * d);
    }

    private static void mountain(DrawContext c, int w, int h, float t, float base, float amp, float speed,
                                 float freq, int topColor, int botColor, float k, int step) {
        int tc = Draw.fade(topColor, k), bc = Draw.fade(botColor, k);
        double ph = t * speed;
        for (int x = 0; x < w; x += step) {
            double u = x / (double) w;
            double v = Math.sin(u * 5.0 * freq + ph * 3) * 0.6 + Math.sin(u * 11.0 * freq + ph * 5 + 1.7) * 0.4;
            int y = (int) (h * (base + amp * v));
            c.fillGradient(x, y, x + step, h, tc, bc);
        }
    }

    private static void row(DrawContext c, int x, int y, float u, float x1, float x2, int row, float k) {
        int color = Draw.fade(Draw.lerpColor(0xFFF4F4F8, 0xFF8A8A96, row / 28f), k);
        c.fill(x + Math.round(x1 * u), y + Math.round(row * u), x + Math.round(x2 * u), y + Math.round((row + 1) * u), color);
    }

    private static final Identifier LOGO = Identifier.of("elevenclients", "textures/gui/logo.png");

    /**
     * Logo ElevenClients (tekstura). Parametry jak dawniej: (x, y) = lewy gorny rog komorki 28x28, u = rozmiar jednostki;
     * k = 0..1 - logo pojawia sie rosnac (to rysowanie nie ma parametru przezroczystosci).
     */
    public static void mark(DrawContext c, int x, int y, float u, float k) {
        if (k < 0.05f) return;
        int side = Math.max(8, Math.round(42f * u * (0.75f + 0.25f * Math.min(1f, k))));
        int cx = x + Math.round(14f * u), cy = y + Math.round(14f * u);
        c.drawTexture(RenderLayer::getGuiTextured, LOGO, cx - side / 2, cy - side / 2, 0f, 0f, side, side, 256, 256, 256, 256);
    }
}
