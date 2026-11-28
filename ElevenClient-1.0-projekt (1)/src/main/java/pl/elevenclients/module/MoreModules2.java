package pl.elevenclients.module;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.Locale;

/** Faza 2: PvP, ruch i narzedzia oraz kolejne wskazniki HUD. */
public final class MoreModules2 {
    private MoreModules2() {}

    /* ======================= PvP ======================= */

    /** Plynnie naprowadza celownik na najblizszego gracza w zasiegu. */
    public static class AimAssist extends Module {
        public AimAssist() {
            super("mods", "Combat", "AimAssist", "P\u0142ynne naprowadzanie na najbli\u017cszego gracza");
            slider("Zasi\u0119g", 3f, 12f, 6f, "");
            slider("P\u0142ynno\u015b\u0107", 0.05f, 1f, 0.25f, "");
            this.temp = true;
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null || mc.world == null || mc.currentScreen != null) return;
            PlayerEntity best = null;
            double bd = val(0) + 1;
            for (Entity e : mc.world.getEntities()) {
                if (e instanceof PlayerEntity pe && pe != p && !pe.isSpectator()) {
                    double d = p.distanceTo(pe);
                    if (d <= val(0) && d < bd) { best = pe; bd = d; }
                }
            }
            if (best == null) return;
            Vec3d eye = p.getEyePos();
            double dx = best.getX() - eye.x;
            double dy = best.getY() + best.getHeight() * 0.85 - eye.y;
            double dz = best.getZ() - eye.z;
            float ty = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
            float tp = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
            float s = val(1);
            p.setYaw(p.getYaw() + MathHelper.wrapDegrees(ty - p.getYaw()) * s);
            p.setPitch(MathHelper.clamp(p.getPitch() + (tp - p.getPitch()) * s, -90f, 90f));
        }
    }

    /** Auto-atak tylko wrogich mobow (graczy nie rusza). */
    public static class MobAura extends Module {
        public MobAura() {
            super("mods", "Combat", "MobAura", "Auto-atak wrogich mob\u00f3w");
            slider("Zasi\u0119g", 2f, 6f, 3.5f, "");
            this.temp = true;
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null || mc.world == null || mc.interactionManager == null || mc.currentScreen != null) return;
            if (p.getAttackCooldownProgress(0.5f) < 0.95f) return;
            Entity best = null;
            double bd = val(0) + 1;
            for (Entity e : mc.world.getEntities()) {
                if (!(e instanceof HostileEntity) || !((LivingEntity) e).isAlive()) continue;
                double d = p.distanceTo(e);
                if (d <= val(0) && d < bd) { best = e; bd = d; }
            }
            if (best != null) {
                mc.interactionManager.attackEntity(p, best);
                p.swingHand(Hand.MAIN_HAND);
            }
        }
    }

    public static class SwingSpam extends Module {
        private int t;
        public SwingSpam() {
            super("mods", "Combat", "SwingSpam", "Ci\u0105g\u0142e wymachiwanie r\u0119k\u0105");
            slider("Co ile tick\u00f3w", 2f, 20f, 6f, "");
            this.temp = true;
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null) return;
            if (++t >= val(0)) { t = 0; p.swingHand(Hand.MAIN_HAND); }
        }
    }

    /* ======================= RUCH I NARZEDZIA ======================= */

    /** Podbija do gory, gdy spadasz w pustke (tylko po stronie klienta). */
    public static class AntiVoid extends Module {
        public AntiVoid() {
            super("mods", "Movement", "AntiVoid", "Odbija Ci\u0119 do g\u00f3ry nad pustk\u0105");
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null || mc.world == null) return;
            Vec3d v = p.getVelocity();
            if (p.getY() < mc.world.getBottomY() + 2 && v.y < 0) {
                p.setVelocity(v.x, 1.0, v.z);
                p.fallDistance = 0;
            }
        }
    }

    public static class ElytraBoost extends Module {
        public ElytraBoost() {
            super("mods", "Movement", "ElytraBoost", "Przyspieszenie elytr\u0105 (przytrzymaj sprint)");
            slider("Moc", 0.01f, 0.2f, 0.05f, "");
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null || !p.isGliding() || !mc.options.sprintKey.isPressed()) return;
            Vec3d v = p.getVelocity();
            Vec3d look = p.getRotationVector();
            p.setVelocity(v.x + look.x * val(0), v.y + look.y * val(0), v.z + look.z * val(0));
        }
    }

    public static class AutoSwim extends Module {
        public AutoSwim() { super("mods", "Movement", "AutoSwim", "Automatyczny sprint w wodzie"); }
        @Override public void onTick() {
            var p = mc.player;
            if (p != null && p.isTouchingWater() && mc.options.forwardKey.isPressed()) p.setSprinting(true);
        }
    }

    public static class HoldJump extends Module {
        public HoldJump() {
            super("mods", "Movement", "HoldJump", "Trzyma Spacj\u0119 (ci\u0105g\u0142e skakanie)");
            this.temp = true;
        }
        @Override public void onTick() { if (mc.player != null && mc.currentScreen == null) mc.options.jumpKey.setPressed(true); }
        @Override public void onDisable() { mc.options.jumpKey.setPressed(false); }
    }

    public static class FastLadder extends Module {
        public FastLadder() {
            super("mods", "Movement", "FastLadder", "Szybsze wspinanie po drabinie");
            slider("Pr\u0119dko\u015b\u0107", 0.1f, 0.6f, 0.3f, "");
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null || !p.isClimbing() || !mc.options.forwardKey.isPressed()) return;
            Vec3d v = p.getVelocity();
            p.setVelocity(v.x, val(0), v.z);
        }
    }

    /** Szybsza lodka / wierzchowiec, na ktorym siedzisz. */
    public static class VehicleSpeed extends Module {
        public VehicleSpeed() {
            super("mods", "Movement", "VehicleSpeed", "Szybsza \u0142\u00f3dka i wierzchowiec");
            slider("Mno\u017cnik", 1f, 2f, 1.2f, "x");
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null) return;
            Entity ve = p.getVehicle();
            if (ve == null) return;
            Vec3d v = ve.getVelocity();
            ve.setVelocity(v.x * val(0), v.y, v.z * val(0));
        }
    }

    /** Hamuje poziomo w powietrzu, gdy nie naciskasz klawiszy ruchu. */
    public static class AirBrake extends Module {
        public AirBrake() { super("mods", "Movement", "AirBrake", "Zatrzymanie w powietrzu bez klawiszy ruchu"); }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null || p.isOnGround()) return;
            boolean moving = mc.options.forwardKey.isPressed() || mc.options.backKey.isPressed()
                    || mc.options.leftKey.isPressed() || mc.options.rightKey.isPressed();
            if (moving) return;
            Vec3d v = p.getVelocity();
            p.setVelocity(0, v.y, 0);
        }
    }

    public static class MoonJump extends Module {
        public MoonJump() {
            super("mods", "Movement", "MoonJump", "Ksi\u0119\u017cycowa grawitacja: wolniejsze opadanie");
            slider("Opadanie", 0.8f, 0.99f, 0.92f, "x");
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null || p.isOnGround() || p.isTouchingWater()) return;
            Vec3d v = p.getVelocity();
            if (v.y < 0) p.setVelocity(v.x, v.y * val(0), v.z);
        }
    }

    public static class CircleWalk extends Module {
        public CircleWalk() {
            super("mods", "Movement", "CircleWalk", "Chodzenie w k\u00f3\u0142ko");
            slider("Skr\u0119t", 1f, 20f, 5f, "\u00b0");
            this.temp = true;
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null) return;
            mc.options.forwardKey.setPressed(true);
            p.setYaw(p.getYaw() + val(0));
        }
        @Override public void onDisable() { mc.options.forwardKey.setPressed(false); }
    }

    public static class Wiggle extends Module {
        private int t;
        public Wiggle() {
            super("mods", "Movement", "Wiggle", "Kiwanie kamer\u0105 na boki");
            slider("Amplituda", 1f, 30f, 8f, "\u00b0");
            this.temp = true;
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null) return;
            t++;
            p.setYaw(p.getYaw() + (float) (Math.sin(t * 0.4) * val(0)));
        }
    }

    public static class AutoBack extends Module {
        public AutoBack() {
            super("mods", "Movement", "AutoBack", "Ci\u0105g\u0142e chodzenie do ty\u0142u");
            this.temp = true;
        }
        @Override public void onTick() { if (mc.player != null) mc.options.backKey.setPressed(true); }
        @Override public void onDisable() { mc.options.backKey.setPressed(false); }
    }

    /** Gdy glod spadnie ponizej progu, trzyma przycisk uzycia (trzymaj jedzenie w rece). */
    public static class AutoEatHold extends Module {
        public AutoEatHold() {
            super("mods", "Player", "AutoEatHold", "Je trzymane jedzenie, gdy g\u0142\u00f3d jest niski");
            slider("G\u0142\u00f3d \u2264", 1f, 19f, 14f, "");
            this.temp = true;
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null || mc.currentScreen != null) return;
            mc.options.useKey.setPressed(p.getHungerManager().getFoodLevel() <= val(0));
        }
        @Override public void onDisable() { mc.options.useKey.setPressed(false); }
    }

    /** Ustawia dystans renderowania na wybrana wartosc (po wylaczeniu przywraca poprzednia). */
    public static class RenderDistance extends Module {
        private int old = -1;
        public RenderDistance() {
            super("mods", "World", "Render Distance", "Zmienia dystans renderowania");
            slider("Chunki", 2f, 32f, 16f, "");
            this.temp = true;
        }
        @Override public void onEnable() {
            if (mc.options == null) return;
            old = mc.options.getViewDistance().getValue();
            mc.options.getViewDistance().setValue((int) val(0));
        }
        @Override public void onDisable() {
            if (mc.options != null && old > 0) mc.options.getViewDistance().setValue(old);
            old = -1;
        }
    }

    public static class FpsUnlock extends Module {
        private int old = -1;
        public FpsUnlock() {
            super("mods", "World", "FPS Unlock", "Odblokowuje limit FPS");
            this.temp = true;
        }
        @Override public void onEnable() {
            if (mc.options == null) return;
            old = mc.options.getMaxFps().getValue();
            mc.options.getMaxFps().setValue(260);
        }
        @Override public void onDisable() {
            if (mc.options != null && old > 0) mc.options.getMaxFps().setValue(old);
            old = -1;
        }
    }

    /* ======================= HUD ======================= */

    public static class NearbyPlayers extends Module {
        public NearbyPlayers() { super("visual", "HUD", "Nearby Players", "Lista pobliskich graczy"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null || mc.world == null) return;
            int shown = 0;
            for (Entity e : mc.world.getEntities()) {
                if (e instanceof PlayerEntity pe && pe != p) {
                    float d = p.distanceTo(pe);
                    if (d > 64f) continue;
                    Hud.right(c, String.format(Locale.ROOT, "%s  %.0fm", pe.getName().getString(), d));
                    if (++shown >= 5) break;
                }
            }
        }
    }

    public static class PlayersInRange extends Module {
        public PlayersInRange() { super("visual", "HUD", "Players In Range", "Liczba graczy w promieniu 32 blok\u00f3w"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null || mc.world == null) return;
            int n = 0;
            for (Entity e : mc.world.getEntities()) if (e instanceof PlayerEntity pe && pe != p && p.distanceTo(pe) <= 32f) n++;
            Hud.right(c, "Gracze w pobli\u017cu: " + n);
        }
    }

    public static class MobCount extends Module {
        public MobCount() { super("visual", "HUD", "Mob Count", "Liczba mob\u00f3w w \u015bwiecie"); }
        @Override public void onRender(DrawContext c) {
            if (mc.world == null) return;
            int n = 0;
            for (Entity e : mc.world.getEntities()) if (e instanceof LivingEntity && !(e instanceof PlayerEntity)) n++;
            Hud.right(c, "Moby: " + n);
        }
    }

    public static class ItemCount extends Module {
        public ItemCount() { super("visual", "HUD", "Item Count", "Liczba przedmiot\u00f3w le\u017c\u0105cych na ziemi"); }
        @Override public void onRender(DrawContext c) {
            if (mc.world == null) return;
            int n = 0;
            for (Entity e : mc.world.getEntities()) if (e instanceof ItemEntity) n++;
            Hud.right(c, "Przedmioty: " + n);
        }
    }

    public static class ToolDurability extends Module {
        public ToolDurability() { super("visual", "HUD", "Tool Durability", "Wytrzyma\u0142o\u015b\u0107 przedmiotu w r\u0119ce"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            ItemStack s = p.getMainHandStack();
            if (s.isEmpty() || !s.isDamageable()) return;
            Hud.right(c, "Wytrzyma\u0142o\u015b\u0107: " + (s.getMaxDamage() - s.getDamage()) + "/" + s.getMaxDamage());
        }
    }

    public static class OffhandItem extends Module {
        public OffhandItem() { super("visual", "HUD", "Offhand Item", "Przedmiot w drugiej r\u0119ce"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            ItemStack s = p.getOffHandStack();
            if (s.isEmpty()) return;
            Hud.right(c, "Offhand: " + s.getName().getString() + " x" + s.getCount());
        }
    }

    public static class CpuInfo extends Module {
        public CpuInfo() { super("visual", "HUD", "CPU Info", "Liczba rdzeni procesora"); }
        @Override public void onRender(DrawContext c) {
            Hud.left(c, "CPU: " + Runtime.getRuntime().availableProcessors() + " rdzeni");
        }
    }

    public static class JavaVersion extends Module {
        public JavaVersion() { super("visual", "HUD", "Java Version", "Wersja Javy"); }
        @Override public void onRender(DrawContext c) {
            Hud.left(c, "Java " + System.getProperty("java.version"));
        }
    }

    public static class Resolution extends Module {
        public Resolution() { super("visual", "HUD", "Resolution", "Rozdzielczo\u015b\u0107 okna"); }
        @Override public void onRender(DrawContext c) {
            Hud.left(c, mc.getWindow().getWidth() + " x " + mc.getWindow().getHeight());
        }
    }

    public static class GuiScale extends Module {
        public GuiScale() { super("visual", "HUD", "GUI Scale", "Skala interfejsu gry"); }
        @Override public void onRender(DrawContext c) {
            Hud.left(c, "GUI: x" + (int) mc.getWindow().getScaleFactor());
        }
    }

    public static class ViewDistanceHud extends Module {
        public ViewDistanceHud() { super("visual", "HUD", "View Distance", "Dystans renderowania"); }
        @Override public void onRender(DrawContext c) {
            Hud.left(c, "Render: " + mc.options.getViewDistance().getValue() + " chunk\u00f3w");
        }
    }

    public static class FovHud extends Module {
        public FovHud() { super("visual", "HUD", "FOV", "Aktualne pole widzenia"); }
        @Override public void onRender(DrawContext c) {
            Hud.left(c, "FOV: " + mc.options.getFov().getValue());
        }
    }

    public static class DimensionHud extends Module {
        public DimensionHud() { super("visual", "HUD", "Dimension", "Aktualny wymiar"); }
        @Override public void onRender(DrawContext c) {
            if (mc.world == null) return;
            Hud.left(c, "Wymiar: " + mc.world.getRegistryKey().getValue().getPath());
        }
    }

    public static class TargetedEntity extends Module {
        public TargetedEntity() { super("visual", "HUD", "Targeted Entity", "Obiekt, na kt\u00f3ry patrzysz"); }
        @Override public void onRender(DrawContext c) {
            if (mc.crosshairTarget instanceof EntityHitResult ehr) {
                Hud.right(c, ehr.getEntity().getName().getString());
            }
        }
    }

    public static class FlySpeedHud extends Module {
        public FlySpeedHud() { super("visual", "HUD", "Fly Speed", "Pr\u0119dko\u015b\u0107 lotu"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            Hud.left(c, String.format(Locale.ROOT, "Lot: %.2f", p.getAbilities().getFlySpeed() * 20f));
        }
    }

    public static class LowHpWarning extends Module {
        public LowHpWarning() {
            super("visual", "HUD", "Low HP Warning", "Ostrze\u017cenie o niskim zdrowiu");
            slider("Pr\u00f3g HP", 1f, 19f, 6f, "");
        }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null || p.getHealth() > val(0)) return;
            Hud.left(c, "!! NISKIE ZDROWIE !!");
        }
    }

    public static class HungerWarning extends Module {
        public HungerWarning() {
            super("visual", "HUD", "Hunger Warning", "Ostrze\u017cenie o g\u0142odzie");
            slider("Pr\u00f3g g\u0142odu", 1f, 19f, 6f, "");
        }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null || p.getHungerManager().getFoodLevel() > val(0)) return;
            Hud.left(c, "!! G\u0141\u00d3D !!");
        }
    }

    public static class InventoryFull extends Module {
        public InventoryFull() { super("visual", "HUD", "Inventory Full", "Ostrze\u017cenie o pe\u0142nym ekwipunku"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null || p.getInventory().getEmptySlot() != -1) return;
            Hud.left(c, "!! EKWIPUNEK PE\u0141NY !!");
        }
    }

    public static class AfkTimer extends Module {
        private double lx, ly, lz;
        private long since = System.currentTimeMillis();
        public AfkTimer() { super("visual", "HUD", "AFK Timer", "Czas bez ruchu"); }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null) return;
            if (Math.abs(p.getX() - lx) > 0.01 || Math.abs(p.getY() - ly) > 0.01 || Math.abs(p.getZ() - lz) > 0.01) {
                since = System.currentTimeMillis();
                lx = p.getX(); ly = p.getY(); lz = p.getZ();
            }
        }
        @Override public void onRender(DrawContext c) {
            long s = (System.currentTimeMillis() - since) / 1000;
            if (s < 5) return;
            Hud.left(c, String.format(Locale.ROOT, "AFK: %02d:%02d", s / 60, s % 60));
        }
    }

    public static class DistanceTraveled extends Module {
        private double lx, lz, total;
        private boolean init;
        public DistanceTraveled() { super("visual", "HUD", "Distance Traveled", "Przebyty dystans w tej sesji"); }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null) { init = false; return; }
            if (init) total += Math.hypot(p.getX() - lx, p.getZ() - lz);
            lx = p.getX(); lz = p.getZ(); init = true;
        }
        @Override public void onRender(DrawContext c) {
            Hud.left(c, String.format(Locale.ROOT, "Dystans: %.0f m", total));
        }
    }

    public static class JumpCounter extends Module {
        private int jumps;
        private boolean wasGround = true;
        public JumpCounter() { super("visual", "HUD", "Jump Counter", "Licznik skok\u00f3w"); }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null) return;
            boolean g = p.isOnGround();
            if (wasGround && !g && p.getVelocity().y > 0.1) jumps++;
            wasGround = g;
        }
        @Override public void onRender(DrawContext c) { Hud.right(c, "Skoki: " + jumps); }
    }

    public static class TopSpeed extends Module {
        private double lx, lz, top;
        private boolean init;
        public TopSpeed() { super("visual", "HUD", "Top Speed", "Najwi\u0119ksza pr\u0119dko\u015b\u0107 w sesji (bloki/s)"); }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null) { init = false; return; }
            if (init) top = Math.max(top, Math.hypot(p.getX() - lx, p.getZ() - lz) * 20.0);
            lx = p.getX(); lz = p.getZ(); init = true;
        }
        @Override public void onRender(DrawContext c) {
            Hud.right(c, String.format(Locale.ROOT, "Rekord: %.1f m/s", top));
        }
    }

    public static class OriginDistance extends Module {
        public OriginDistance() { super("visual", "HUD", "Origin Distance", "Odleg\u0142o\u015b\u0107 od punktu 0,0"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            Hud.left(c, String.format(Locale.ROOT, "Od 0,0: %.0f m", Math.hypot(p.getX(), p.getZ())));
        }
    }

    public static class ArmorPoints extends Module {
        public ArmorPoints() { super("visual", "HUD", "Armor Points", "Punkty pancerza"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            Hud.left(c, "Pancerz: " + p.getArmor());
        }
    }

    public static class Absorption extends Module {
        public Absorption() { super("visual", "HUD", "Absorption", "\u017b\u00f3\u0142te serca (poch\u0142anianie)"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null || p.getAbsorptionAmount() <= 0f) return;
            Hud.left(c, String.format(Locale.ROOT, "Absorpcja: %.1f", p.getAbsorptionAmount()));
        }
    }

    public static class Saturation extends Module {
        public Saturation() { super("visual", "HUD", "Saturation", "Nasycenie g\u0142odu"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            Hud.left(c, String.format(Locale.ROOT, "Nasycenie: %.1f", p.getHungerManager().getSaturationLevel()));
        }
    }

    public static class FireStatus extends Module {
        public FireStatus() { super("visual", "HUD", "Fire Status", "Informacja, gdy si\u0119 palisz"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null || !p.isOnFire()) return;
            Hud.left(c, "!! PALISZ SI\u0118 !!");
        }
    }

    public static class Heading extends Module {
        public Heading() { super("visual", "HUD", "Heading", "Kierunek w stopniach (0-360)"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            Hud.left(c, String.format(Locale.ROOT, "Kierunek: %.0f\u00b0", ((p.getYaw() % 360f) + 360f) % 360f));
        }
    }

    public static class SpawnWarning extends Module {
        public SpawnWarning() { super("visual", "HUD", "Spawn Warning", "Ostrze\u017cenie: ciemno = mo\u017cliwy spawn mob\u00f3w"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null || mc.world == null || !p.isOnGround()) return;
            if (mc.world.getLightLevel(p.getBlockPos()) <= 7) Hud.left(c, "UWAGA: ciemno (spawn mob\u00f3w)");
        }
    }

    public static class NightTimer extends Module {
        public NightTimer() { super("visual", "HUD", "Night Timer", "Czas do nocy / do \u015bwitu"); }
        @Override public void onRender(DrawContext c) {
            if (mc.world == null) return;
            long t = mc.world.getTimeOfDay() % 24000L;
            if (t >= 13000L) Hud.right(c, "\u015awit za: " + (24000L - t) / 20L + " s");
            else Hud.right(c, "Noc za: " + (13000L - t) / 20L + " s");
        }
    }

    public static class WorldTicks extends Module {
        public WorldTicks() { super("visual", "HUD", "World Ticks", "Liczba tick\u00f3w \u015bwiata"); }
        @Override public void onRender(DrawContext c) {
            if (mc.world == null) return;
            Hud.right(c, "Ticki: " + mc.world.getTime());
        }
    }

    public static class DayProgress extends Module {
        public DayProgress() { super("visual", "HUD", "Day Progress", "Post\u0119p dnia (%)"); }
        @Override public void onRender(DrawContext c) {
            if (mc.world == null) return;
            Hud.right(c, String.format(Locale.ROOT, "Dzie\u0144: %.0f%%", (mc.world.getTimeOfDay() % 24000L) / 240.0));
        }
    }

    public static class SneakStatus extends Module {
        public SneakStatus() { super("visual", "HUD", "Sneak Status", "Czy kucasz"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            Hud.right(c, "Kucanie: " + (p.isSneaking() ? "TAK" : "NIE"));
        }
    }
}
