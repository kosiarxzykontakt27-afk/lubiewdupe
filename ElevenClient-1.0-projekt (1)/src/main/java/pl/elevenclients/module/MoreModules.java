package pl.elevenclients.module;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import pl.elevenclients.ElevenClients;
import pl.elevenclients.gui.Draw;

import java.util.Locale;

/** Druga paczka modulow: ruch (AirStuck, Hover, Blink, FakeLag...), HUD i male narzedzia. */
public final class MoreModules {
    private MoreModules() {}

    /* ======================= RUCH ======================= */

    /** Zamraza w powietrzu: zero predkosci, stala pozycja, a pakiety ruchu nie leca do serwera. */
    public static class AirStuck extends Module {
        private double x, y, z;
        private boolean armed;
        public AirStuck() {
            super("mods", "Movement", "AirStuck", "Zamra\u017ca w powietrzu (serwer nie dostaje ruchu)");
            this.temp = true;
        }
        @Override public void onEnable() { armed = false; }
        @Override public void onDisable() { armed = false; PacketGate.drop = false; }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null) { armed = false; PacketGate.drop = false; return; }
            if (!armed) { x = p.getX(); y = p.getY(); z = p.getZ(); armed = true; PacketGate.drop = true; }
            p.setVelocity(0, 0, 0);
            p.setPosition(x, y, z);
            p.fallDistance = 0;
        }
    }

    /** Lewitowanie: wisisz w miejscu; Spacja w gore, Shift w dol. */
    public static class Hover extends Module {
        public Hover() {
            super("mods", "Movement", "Hover", "Lewitowanie w miejscu (Spacja w g\u00f3r\u0119, Shift w d\u00f3\u0142)");
            slider("Pr\u0119dko\u015b\u0107", 0.05f, 1f, 0.25f, "");
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null) return;
            Vec3d v = p.getVelocity();
            double vy = 0;
            if (mc.options.jumpKey.isPressed()) vy = val(0);
            else if (mc.options.sneakKey.isPressed()) vy = -val(0);
            p.setVelocity(v.x, vy, v.z);
            p.fallDistance = 0;
        }
    }

    public static class Jetpack extends Module {
        public Jetpack() {
            super("mods", "Movement", "Jetpack", "Trzymaj Spacj\u0119, \u017ceby przyspiesza\u0107 w g\u00f3r\u0119");
            slider("Moc", 0.02f, 0.3f, 0.08f, "");
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null || !mc.options.jumpKey.isPressed()) return;
            Vec3d v = p.getVelocity();
            p.setVelocity(v.x, Math.min(v.y + val(0), 0.9), v.z);
            p.fallDistance = 0;
        }
    }

    public static class Glide extends Module {
        public Glide() {
            super("mods", "Movement", "Glide", "Powolne opadanie (szybowanie)");
            slider("Opadanie", 0.01f, 0.2f, 0.05f, "");
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null || p.isOnGround() || p.isTouchingWater()) return;
            Vec3d v = p.getVelocity();
            if (v.y < -val(0)) p.setVelocity(v.x, -val(0), v.z);
            p.fallDistance = 0;
        }
    }

    public static class Spider extends Module {
        public Spider() {
            super("mods", "Movement", "Spider", "Wspinanie si\u0119 po \u015bcianach");
            slider("Pr\u0119dko\u015b\u0107", 0.1f, 0.5f, 0.2f, "");
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null || !p.horizontalCollision || p.isSneaking()) return;
            Vec3d v = p.getVelocity();
            p.setVelocity(v.x, val(0), v.z);
        }
    }

    public static class LongJump extends Module {
        private boolean wasGround;
        public LongJump() {
            super("mods", "Movement", "LongJump", "D\u0142ugi skok do przodu");
            slider("Si\u0142a", 0.2f, 1.5f, 0.6f, "");
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null) return;
            boolean g = p.isOnGround();
            Vec3d v = p.getVelocity();
            if (wasGround && !g && v.y > 0 && mc.options.forwardKey.isPressed()) {
                double rad = Math.toRadians(p.getYaw());
                p.setVelocity(-Math.sin(rad) * val(0), v.y, Math.cos(rad) * val(0));
            }
            wasGround = g;
        }
    }

    public static class BunnyHop extends Module {
        public BunnyHop() {
            super("mods", "Movement", "BunnyHop", "Automatyczne skakanie podczas biegu");
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null || !p.isOnGround() || p.isSneaking() || p.isTouchingWater()) return;
            boolean moving = mc.options.forwardKey.isPressed() || mc.options.backKey.isPressed()
                    || mc.options.leftKey.isPressed() || mc.options.rightKey.isPressed();
            if (!moving) return;
            Vec3d v = p.getVelocity();
            p.setVelocity(v.x, 0.42, v.z);
        }
    }

    public static class FastFall extends Module {
        public FastFall() {
            super("mods", "Movement", "FastFall", "Szybsze spadanie");
            slider("Przyspieszenie", 0.02f, 0.5f, 0.12f, "");
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null || p.isOnGround() || p.isTouchingWater()) return;
            Vec3d v = p.getVelocity();
            if (v.y < 0) p.setVelocity(v.x, Math.max(v.y - val(0), -3.0), v.z);
        }
    }

    public static class AirJump extends Module {
        private boolean wasJump;
        public AirJump() {
            super("mods", "Movement", "AirJump", "Skok w powietrzu (nieskonczone skoki)");
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null) return;
            boolean j = mc.options.jumpKey.isPressed();
            if (j && !wasJump && !p.isOnGround() && !p.isTouchingWater()) {
                Vec3d v = p.getVelocity();
                p.setVelocity(v.x, 0.42, v.z);
            }
            wasJump = j;
        }
    }

    public static class WaterSpeed extends Module {
        public WaterSpeed() {
            super("mods", "Movement", "WaterSpeed", "Szybsze p\u0142ywanie");
            slider("Mno\u017cnik", 1f, 1.6f, 1.2f, "x");
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null || !p.isTouchingWater()) return;
            Vec3d v = p.getVelocity();
            p.setVelocity(v.x * val(0), v.y, v.z * val(0));
        }
    }

    /** Blink: wstrzymuje pakiety ruchu; po wylaczeniu serwer widzi "skok" na nowe miejsce. */
    public static class Blink extends Module {
        public Blink() {
            super("mods", "Movement", "Blink", "Wstrzymuje ruch (serwer zobaczy skok po wy\u0142\u0105czeniu)");
            slider("Limit pakiet\u00f3w", 20f, 300f, 120f, "");
            this.temp = true;
        }
        @Override public void onEnable() { PacketGate.hold = true; }
        @Override public void onDisable() { PacketGate.hold = false; PacketGate.flush(); }
        @Override public void onTick() {
            if (mc.player == null) { PacketGate.reset(); return; }
            PacketGate.hold = true;
            if (PacketGate.queue.size() >= val(0)) PacketGate.flush();
        }
    }

    /** FakeLag: pakiety ruchu lec\u0105 w paczkach co ustalony czas (udawane lagi). */
    public static class FakeLag extends Module {
        private long last;
        public FakeLag() {
            super("mods", "Movement", "FakeLag", "Udawane lagi: ruch wysy\u0142any w paczkach");
            slider("Op\u00f3\u017anienie", 50f, 1500f, 300f, "ms");
            this.temp = true;
        }
        @Override public void onEnable() { last = System.currentTimeMillis(); PacketGate.hold = true; }
        @Override public void onDisable() { PacketGate.hold = false; PacketGate.flush(); }
        @Override public void onTick() {
            if (mc.player == null) { PacketGate.reset(); return; }
            PacketGate.hold = true;
            long now = System.currentTimeMillis();
            if (now - last >= val(0)) { PacketGate.flush(); last = now; }
        }
    }

    /* ======================= POZOSTALE ======================= */

    public static class Spin extends Module {
        public Spin() {
            super("mods", "Player", "Spin", "Obracanie si\u0119 wok\u00f3\u0142 w\u0142asnej osi");
            slider("Pr\u0119dko\u015b\u0107", 5f, 90f, 30f, "\u00b0");
            this.temp = true;
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p != null) p.setYaw(p.getYaw() + val(0));
        }
    }

    public static class Twerk extends Module {
        private int t;
        public Twerk() {
            super("mods", "Player", "Twerk", "Szybkie kucanie w k\u00f3\u0142ko");
            this.temp = true;
        }
        @Override public void onTick() {
            if (mc.player == null) return;
            t++;
            mc.options.sneakKey.setPressed(t % 4 < 2);
        }
        @Override public void onDisable() { mc.options.sneakKey.setPressed(false); }
    }

    /** Panic: natychmiast wylacza wszystkie pozostale moduly. */
    public static class Panic extends Module {
        public Panic() {
            super("mods", "Player", "Panic", "Wy\u0142\u0105cza wszystkie inne modu\u0142y");
            this.temp = true;
        }
        @Override public void onTick() {
            for (Module m : ElevenClients.modules.getAll()) {
                if (m != this && m.isEnabled()) m.setEnabled(false);
            }
            PacketGate.reset();
            setEnabled(false);
        }
    }

    /* ======================= HUD ======================= */

    /** Pigulka pod celownikiem: awatar, nick, HP i cienki pasek zdrowia najblizszego gracza. */
    public static class TargetInfo extends Module {
        public TargetInfo() { super("visual", "HUD", "Target Info", "Najbli\u017cszy gracz: nick, zdrowie, dystans"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null || mc.world == null) return;
            PlayerEntity best = null;
            float bd = 1e9f;
            for (Entity e : mc.world.getEntities()) {
                if (e instanceof PlayerEntity pe && pe != p) {
                    float d = p.distanceTo(pe);
                    if (d < bd) { bd = d; best = pe; }
                }
            }
            if (best == null || bd > 40f) return;
            String name = best.getName().getString();
            String hp = String.format(Locale.ROOT, "%.0f HP", best.getHealth());
            int tw = mc.textRenderer.getWidth(name), hw = mc.textRenderer.getWidth(hp);
            int w = 30 + tw + 12 + hw;
            int x1 = mc.getWindow().getScaledWidth() / 2 - w / 2, y1 = mc.getWindow().getScaledHeight() / 2 + 34;
            Draw.glass(c, x1, y1, x1 + w, y1 + 24, 5, 0x80000000, 0x1FFFFFFF);
            int col = 0xFF000000 | (0x404040 + (name.hashCode() & 0x9F9F9F));
            Draw.round(c, x1 + 5, y1 + 5, x1 + 19, y1 + 19, 3, col);
            c.drawText(mc.textRenderer, name, x1 + 24, y1 + 4, 0xFFF2F2F6, false);
            c.drawText(mc.textRenderer, hp, x1 + w - 6 - hw, y1 + 4, 0xFFBFC0C9, false);
            float frac = Math.max(0f, Math.min(1f, best.getHealth() / Math.max(1f, best.getMaxHealth())));
            c.fill(x1 + 24, y1 + 16, x1 + w - 6, y1 + 18, 0x40FFFFFF);
            c.fill(x1 + 24, y1 + 16, x1 + 24 + Math.round((w - 30) * frac), y1 + 18, 0xFFF2F2F6);
        }
    }

    /** Panel "Modules": lista wlaczonych modulow (bez wskaznikow HUD). */
    public static class ModuleList extends Module {
        public ModuleList() { super("visual", "HUD", "Module List", "Panel z list\u0105 w\u0142\u0105czonych modu\u0142\u00f3w"); }
        @Override public void onRender(DrawContext c) {
            java.util.List<String[]> rows = new java.util.ArrayList<>();
            for (Module m : ElevenClients.modules.getAll()) {
                if (m != this && m.isEnabled() && !"HUD".equals(m.group)) rows.add(new String[]{m.name, ""});
            }
            rows.sort((x, y) -> Integer.compare(y[0].length(), x[0].length()));
            Hud.panelLeft(c, "Modules", rows);
        }
    }

    public static class HealthHud extends Module {
        public HealthHud() { super("visual", "HUD", "Health", "Twoje zdrowie"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            Hud.left(c, String.format(Locale.ROOT, "HP: %.1f / %.0f", p.getHealth(), p.getMaxHealth()));
        }
    }

    public static class HungerHud extends Module {
        public HungerHud() { super("visual", "HUD", "Hunger", "Poziom g\u0142odu"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            Hud.left(c, "G\u0142\u00f3d: " + p.getHungerManager().getFoodLevel() + " / 20");
        }
    }

    public static class SessionTimer extends Module {
        private long start = System.currentTimeMillis();
        public SessionTimer() { super("visual", "HUD", "Session Timer", "Czas sesji gry"); }
        @Override public void onEnable() { start = System.currentTimeMillis(); }
        @Override public void onRender(DrawContext c) {
            long s = (System.currentTimeMillis() - start) / 1000;
            Hud.right(c, String.format(Locale.ROOT, "Sesja: %02d:%02d:%02d", s / 3600, (s / 60) % 60, s % 60));
        }
    }

    public static class PlayerCount extends Module {
        public PlayerCount() { super("visual", "HUD", "Player Count", "Liczba graczy na serwerze"); }
        @Override public void onRender(DrawContext c) {
            var h = mc.getNetworkHandler();
            if (h == null) return;
            Hud.right(c, "Gracze: " + h.getPlayerList().size());
        }
    }

    public static class ChunkCoords extends Module {
        public ChunkCoords() { super("visual", "HUD", "Chunk Coords", "Wsp\u00f3\u0142rz\u0119dne chunka"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            BlockPos b = p.getBlockPos();
            Hud.left(c, "Chunk: " + (b.getX() >> 4) + " / " + (b.getZ() >> 4));
        }
    }

    public static class NetherCoords extends Module {
        public NetherCoords() { super("visual", "HUD", "Nether Coords", "Wsp\u00f3\u0142rz\u0119dne w Netherze (x/8)"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            Hud.left(c, String.format(Locale.ROOT, "Nether: %.0f / %.0f", p.getX() / 8.0, p.getZ() / 8.0));
        }
    }

    public static class LightLevel extends Module {
        public LightLevel() { super("visual", "HUD", "Light Level", "Poziom \u015bwiat\u0142a w Twoim miejscu"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null || mc.world == null) return;
            Hud.left(c, "\u015awiat\u0142o: " + mc.world.getLightLevel(p.getBlockPos()));
        }
    }

    public static class HeldItem extends Module {
        public HeldItem() { super("visual", "HUD", "Held Item", "Przedmiot w r\u0119ce"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            ItemStack s = p.getMainHandStack();
            if (s.isEmpty()) return;
            Hud.right(c, s.getName().getString() + " x" + s.getCount());
        }
    }

    public static class LookingAt extends Module {
        public LookingAt() { super("visual", "HUD", "Looking At", "Blok, na kt\u00f3ry patrzysz"); }
        @Override public void onRender(DrawContext c) {
            if (mc.world == null) return;
            if (mc.crosshairTarget instanceof BlockHitResult bhr && bhr.getType() == HitResult.Type.BLOCK) {
                Hud.right(c, mc.world.getBlockState(bhr.getBlockPos()).getBlock().getName().getString());
            }
        }
    }

    public static class YawPitch extends Module {
        public YawPitch() { super("visual", "HUD", "Yaw/Pitch", "K\u0105ty patrzenia"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            Hud.left(c, String.format(Locale.ROOT, "Yaw: %.0f  Pitch: %.0f", p.getYaw(), p.getPitch()));
        }
    }

    public static class EntityCount extends Module {
        public EntityCount() { super("visual", "HUD", "Entity Count", "Liczba obiekt\u00f3w w \u015bwiecie"); }
        @Override public void onRender(DrawContext c) {
            if (mc.world == null) return;
            int n = 0;
            for (Entity e : mc.world.getEntities()) n++;
            Hud.right(c, "Obiekty: " + n);
        }
    }

    /* ======================= FAZA 1 (cz. 2) ======================= */

    /** Kontrola ruchu w powietrzu: sterujesz kierunkiem WSAD, nawet gdy skaczesz. */
    public static class Strafe extends Module {
        public Strafe() {
            super("mods", "Movement", "Strafe", "Kontrola ruchu w powietrzu");
            slider("Pr\u0119dko\u015b\u0107", 0.05f, 0.6f, 0.25f, "");
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null || p.isOnGround()) return;
            float f = (mc.options.forwardKey.isPressed() ? 1f : 0f) - (mc.options.backKey.isPressed() ? 1f : 0f);
            float s = (mc.options.leftKey.isPressed() ? 1f : 0f) - (mc.options.rightKey.isPressed() ? 1f : 0f);
            if (f == 0f && s == 0f) return;
            double rad = Math.toRadians(p.getYaw());
            double vx = -Math.sin(rad) * f + Math.cos(rad) * s;
            double vz = Math.cos(rad) * f + Math.sin(rad) * s;
            double len = Math.sqrt(vx * vx + vz * vz);
            if (len < 1e-4) return;
            Vec3d v = p.getVelocity();
            p.setVelocity(vx / len * val(0), v.y, vz / len * val(0));
        }
    }

    /** Odbijanie sie od ziemi po upadku z wysoka. */
    public static class Bounce extends Module {
        private double prevVy;
        public Bounce() {
            super("mods", "Movement", "Bounce", "Odbijasz si\u0119 od ziemi po upadku");
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null) return;
            Vec3d v = p.getVelocity();
            if (p.isOnGround() && prevVy < -0.6) {
                p.setVelocity(v.x, Math.min(-prevVy * 0.8, 1.0), v.z);
                p.fallDistance = 0;
            }
            prevVy = p.isOnGround() ? 0 : v.y;
        }
    }

    public static class LowHop extends Module {
        private boolean wasGround;
        public LowHop() {
            super("mods", "Movement", "LowHop", "Niski skok (szybsze bieganie ze skokami)");
            slider("Wysoko\u015b\u0107", 0.1f, 0.42f, 0.28f, "");
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null) return;
            boolean g = p.isOnGround();
            Vec3d v = p.getVelocity();
            if (wasGround && !g && v.y > val(0)) p.setVelocity(v.x, val(0), v.z);
            wasGround = g;
        }
    }

    public static class Sink extends Module {
        public Sink() {
            super("mods", "Movement", "Sink", "Szybkie zanurzanie z Shiftem w wodzie");
            slider("Pr\u0119dko\u015b\u0107", 0.05f, 0.5f, 0.2f, "");
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null || !p.isTouchingWater() || !mc.options.sneakKey.isPressed()) return;
            Vec3d v = p.getVelocity();
            p.setVelocity(v.x, -val(0), v.z);
        }
    }

    public static class AutoStrafe extends Module {
        private int t;
        public AutoStrafe() {
            super("mods", "Movement", "AutoStrafe", "Chodzenie na boki w t\u0119 i z powrotem");
            slider("Zmiana co", 5f, 60f, 20f, " tick");
            this.temp = true;
        }
        @Override public void onTick() {
            if (mc.player == null) return;
            t++;
            boolean left = ((int) (t / Math.max(1f, val(0)))) % 2 == 0;
            mc.options.leftKey.setPressed(left);
            mc.options.rightKey.setPressed(!left);
        }
        @Override public void onDisable() {
            mc.options.leftKey.setPressed(false);
            mc.options.rightKey.setPressed(false);
        }
    }

    public static class AutoRun extends Module {
        public AutoRun() {
            super("mods", "Movement", "AutoRun", "Ci\u0105g\u0142y bieg do przodu");
            this.temp = true;
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null) return;
            mc.options.forwardKey.setPressed(true);
            p.setSprinting(true);
        }
        @Override public void onDisable() { mc.options.forwardKey.setPressed(false); }
    }

    public static class HoldAttack extends Module {
        public HoldAttack() {
            super("mods", "Player", "HoldAttack", "Trzyma przycisk ataku / kopania");
            this.temp = true;
        }
        @Override public void onTick() { if (mc.player != null && mc.currentScreen == null) mc.options.attackKey.setPressed(true); }
        @Override public void onDisable() { mc.options.attackKey.setPressed(false); }
    }

    public static class HoldUse extends Module {
        public HoldUse() {
            super("mods", "Player", "HoldUse", "Trzyma przycisk u\u017cycia (jedzenie, \u0142uk, tarcza)");
            this.temp = true;
        }
        @Override public void onTick() { if (mc.player != null && mc.currentScreen == null) mc.options.useKey.setPressed(true); }
        @Override public void onDisable() { mc.options.useKey.setPressed(false); }
    }

    public static class Derp extends Module {
        public Derp() {
            super("mods", "Player", "Derp", "Losowo kr\u0119cisz g\u0142ow\u0105");
            this.temp = true;
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null) return;
            p.setYaw((float) (Math.random() * 360.0));
            p.setPitch((float) (Math.random() * 180.0 - 90.0));
        }
    }

    public static class HeadBang extends Module {
        private int t;
        public HeadBang() {
            super("mods", "Player", "HeadBang", "Kiwanie g\u0142ow\u0105 g\u00f3ra-d\u00f3\u0142");
            slider("Amplituda", 10f, 90f, 60f, "\u00b0");
            this.temp = true;
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null) return;
            t++;
            p.setPitch((float) (Math.sin(t * 0.3) * val(0)));
        }
    }

    public static class PitchLock extends Module {
        public PitchLock() {
            super("mods", "Player", "PitchLock", "Blokuje k\u0105t patrzenia g\u00f3ra-d\u00f3\u0142");
            slider("Pitch", -90f, 90f, 0f, "\u00b0");
        }
        @Override public void onTick() { if (mc.player != null) mc.player.setPitch(val(0)); }
    }

    public static class YawSnap extends Module {
        public YawSnap() { super("mods", "Player", "YawSnap", "Wyr\u00f3wnuje obr\u00f3t do 45\u00b0 (proste mostki)"); }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null) return;
            p.setYaw(Math.round(p.getYaw() / 45f) * 45f);
        }
    }

    /* --- HUD (cz. 2) --- */

    public static class Altitude extends Module {
        public Altitude() { super("visual", "HUD", "Altitude", "Wysoko\u015b\u0107 (Y)"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            Hud.left(c, String.format(Locale.ROOT, "Wysoko\u015b\u0107: %.1f", p.getY()));
        }
    }

    public static class VerticalSpeed extends Module {
        public VerticalSpeed() { super("visual", "HUD", "Vertical Speed", "Pr\u0119dko\u015b\u0107 pionowa (bloki/s)"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            Hud.left(c, String.format(Locale.ROOT, "V: %.1f m/s", p.getVelocity().y * 20.0));
        }
    }

    public static class FallDistance extends Module {
        public FallDistance() { super("visual", "HUD", "Fall Distance", "Dystans spadania"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null || p.fallDistance < 0.5) return;
            Hud.left(c, String.format(Locale.ROOT, "Spadek: %.1f", (double) p.fallDistance));
        }
    }

    public static class SprintStatus extends Module {
        public SprintStatus() { super("visual", "HUD", "Sprint Status", "Czy sprintujesz"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            Hud.right(c, "Sprint: " + (p.isSprinting() ? "TAK" : "NIE"));
        }
    }

    public static class OnGround extends Module {
        public OnGround() { super("visual", "HUD", "On Ground", "Czy stoisz na ziemi"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            Hud.right(c, "Ziemia: " + (p.isOnGround() ? "TAK" : "NIE"));
        }
    }

    public static class DateHud extends Module {
        public DateHud() { super("visual", "HUD", "Date", "Dzisiejsza data"); }
        @Override public void onRender(DrawContext c) {
            Hud.right(c, java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy")));
        }
    }

    public static class WeatherHud extends Module {
        public WeatherHud() { super("visual", "HUD", "Weather", "Aktualna pogoda"); }
        @Override public void onRender(DrawContext c) {
            if (mc.world == null) return;
            String w = mc.world.isThundering() ? "burza" : (mc.world.isRaining() ? "deszcz" : "czysto");
            Hud.right(c, "Pogoda: " + w);
        }
    }

    public static class WorldTime extends Module {
        public WorldTime() { super("visual", "HUD", "World Time", "Godzina w \u015bwiecie gry"); }
        @Override public void onRender(DrawContext c) {
            if (mc.world == null) return;
            long t = mc.world.getTimeOfDay() % 24000L;
            int h = (int) ((t / 1000L + 6L) % 24L);
            int m = (int) ((t % 1000L) * 60L / 1000L);
            Hud.right(c, String.format(Locale.ROOT, "\u015awiat: %02d:%02d", h, m));
        }
    }

    public static class XpLevel extends Module {
        public XpLevel() { super("visual", "HUD", "XP Level", "Poziom do\u015bwiadczenia"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            Hud.left(c, "XP: " + p.experienceLevel);
        }
    }

    public static class AirHud extends Module {
        public AirHud() { super("visual", "HUD", "Air", "Powietrze pod wod\u0105"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null || p.getAir() >= p.getMaxAir()) return;
            Hud.left(c, "Powietrze: " + p.getAir() / 20 + "s");
        }
    }

    public static class BlockPosHud extends Module {
        public BlockPosHud() { super("visual", "HUD", "Block Pos", "Pozycja bloku (liczby ca\u0142kowite)"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            BlockPos b = p.getBlockPos();
            Hud.left(c, "Blok: " + b.getX() + " " + b.getY() + " " + b.getZ());
        }
    }

    /**
     * Self Test: po wlaczeniu w swiecie wywoluje (kilka na klatke) onTick i onRender wszystkich modulow HUD,
     * lapie bledy i pokazuje wynik w panelu oraz w pliku config/elevenclients-selftest.txt.
     * Moduly ruchu i walki NIE sa uruchamiane (maja skutki uboczne) - te sprawdza sie recznie.
     */
    public static class SelfTest extends Module {
        private int idx, tested;
        private boolean done;
        private final java.util.List<String> errors = new java.util.ArrayList<>();
        public SelfTest() {
            super("mods", "Misc", "Self Test", "Sprawdza modu\u0142y HUD pod k\u0105tem b\u0142\u0119d\u00f3w");
            this.temp = true;
        }
        @Override public void onEnable() { idx = 0; tested = 0; done = false; errors.clear(); }
        @Override public void onRender(DrawContext c) {
            if (mc.player == null) return;
            java.util.List<Module> all = ElevenClients.modules.getAll();
            for (int k = 0; k < 6 && !done; k++) {
                if (idx >= all.size()) { done = true; writeReport(); break; }
                Module m = all.get(idx++);
                if (m == this || !"HUD".equals(m.group) || "Spotify".equals(m.name)) continue;
                tested++;
                try { m.onTick(); m.onRender(c); }
                catch (Throwable t) { errors.add(m.name + ": " + t.getClass().getSimpleName()); }
            }
            java.util.List<String[]> rows = new java.util.ArrayList<>();
            rows.add(new String[]{"Przetestowano", String.valueOf(tested)});
            rows.add(new String[]{"B\u0142\u0119dy", String.valueOf(errors.size())});
            rows.add(new String[]{done ? "Gotowe" : "W toku...", ""});
            for (int i = 0; i < Math.min(6, errors.size()); i++) rows.add(new String[]{errors.get(i), ""});
            Hud.panelLeft(c, "Self Test", rows);
        }
        private void writeReport() {
            try {
                java.nio.file.Path f = net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("elevenclients-selftest.txt");
                StringBuilder sb = new StringBuilder("Self Test " + java.time.LocalDateTime.now() + "\n");
                sb.append("Przetestowano modu\u0142\u00f3w HUD: ").append(tested).append(", b\u0142\u0119d\u00f3w: ").append(errors.size()).append("\n");
                for (String e : errors) sb.append("  ").append(e).append("\n");
                java.nio.file.Files.writeString(f, sb.toString(), java.nio.charset.StandardCharsets.UTF_8);
            } catch (Throwable ignored) { }
        }
    }
}
