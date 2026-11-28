package pl.elevenclients.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LightType;

import java.util.Locale;

/** Faza 3: liczniki przedmiotow, alerty, ESP, dodatkowy ruch i wskazniki. */
public final class MoreModules3 {
    private MoreModules3() {}

    /* ---------- pomocnicze ---------- */

    private static int count(Item item) {
        var p = MinecraftClient.getInstance().player;
        if (p == null) return 0;
        int n = 0;
        var inv = p.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack st = inv.getStack(i);
            if (st.isOf(item)) n += st.getCount();
        }
        return n;
    }

    private static String bar(double frac, int len) {
        int f = (int) Math.round(Math.max(0.0, Math.min(1.0, frac)) * len);
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < len; i++) sb.append(i < f ? '|' : '.');
        return sb.append(']').toString();
    }

    private static boolean airAhead(PlayerEntity p) {
        var w = MinecraftClient.getInstance().world;
        if (w == null || !p.isOnGround()) return false;
        Vec3d v = p.getVelocity();
        if (Math.hypot(v.x, v.z) < 0.03) return false;
        BlockPos ahead = BlockPos.ofFloored(p.getX() + v.x * 4.0, p.getY() - 0.5, p.getZ() + v.z * 4.0);
        return w.getBlockState(ahead).isAir();
    }

    /* ======================= LICZNIKI PRZEDMIOTOW ======================= */

    abstract static class CountHud extends Module {
        private final Item item;
        private final String label;
        CountHud(String name, String desc, Item item, String label) {
            super("visual", "HUD", name, desc);
            this.item = item;
            this.label = label;
        }
        @Override public void onRender(DrawContext c) {
            if (mc.player == null) return;
            Hud.right(c, label + ": " + count(item));
        }
    }

    public static class GappleCount extends CountHud {
        public GappleCount() { super("Gapple Count", "Z\u0142ote jab\u0142ka w ekwipunku", Items.GOLDEN_APPLE, "Gapple"); }
    }
    public static class PearlCount extends CountHud {
        public PearlCount() { super("Pearl Count", "Per\u0142y kresu w ekwipunku", Items.ENDER_PEARL, "Per\u0142y"); }
    }
    public static class ArrowCount extends CountHud {
        public ArrowCount() { super("Arrow Count", "Strza\u0142y w ekwipunku", Items.ARROW, "Strza\u0142y"); }
    }
    public static class XpBottleCount extends CountHud {
        public XpBottleCount() { super("XP Bottle Count", "Butelki do\u015bwiadczenia", Items.EXPERIENCE_BOTTLE, "Butelki XP"); }
    }
    public static class CrystalCount extends CountHud {
        public CrystalCount() { super("Crystal Count", "Kryszta\u0142y kresu", Items.END_CRYSTAL, "Kryszta\u0142y"); }
    }
    public static class ObsidianCount extends CountHud {
        public ObsidianCount() { super("Obsidian Count", "Obsydian w ekwipunku", Items.OBSIDIAN, "Obsydian"); }
    }
    public static class FireworkCount extends CountHud {
        public FireworkCount() { super("Firework Count", "Rakiety (do elytr)", Items.FIREWORK_ROCKET, "Rakiety"); }
    }

    public static class Valuables extends Module {
        public Valuables() { super("visual", "HUD", "Valuables", "Diamenty, netheryt i szmaragdy"); }
        @Override public void onRender(DrawContext c) {
            if (mc.player == null) return;
            Hud.right(c, "Diamenty: " + count(Items.DIAMOND));
            Hud.right(c, "Netheryt: " + count(Items.NETHERITE_INGOT));
            Hud.right(c, "Szmaragdy: " + count(Items.EMERALD));
        }
    }

    /* ======================= WSKAZNIKI I ALERTY ======================= */

    public static class SkyLight extends Module {
        public SkyLight() { super("visual", "HUD", "Sky Light", "\u015awiat\u0142o nieba w Twoim miejscu"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null || mc.world == null) return;
            Hud.left(c, "\u015awiat\u0142o nieba: " + mc.world.getLightLevel(LightType.SKY, p.getBlockPos()));
        }
    }

    public static class BlockLight extends Module {
        public BlockLight() { super("visual", "HUD", "Block Light", "\u015awiat\u0142o z blok\u00f3w w Twoim miejscu"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null || mc.world == null) return;
            Hud.left(c, "\u015awiat\u0142o blok\u00f3w: " + mc.world.getLightLevel(LightType.BLOCK, p.getBlockPos()));
        }
    }

    public static class TripDistance extends Module {
        private double sx, sz;
        private boolean has;
        public TripDistance() { super("visual", "HUD", "Trip Distance", "Odleg\u0142o\u015b\u0107 w linii prostej od miejsca w\u0142\u0105czenia"); }
        @Override public void onEnable() { has = false; }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null) { has = false; return; }
            if (!has) { sx = p.getX(); sz = p.getZ(); has = true; }
        }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null || !has) return;
            Hud.left(c, String.format(Locale.ROOT, "Od startu: %.0f m", Math.hypot(p.getX() - sx, p.getZ() - sz)));
        }
    }

    public static class MaxHeight extends Module {
        private double top = -1e9;
        public MaxHeight() { super("visual", "HUD", "Max Height", "Najwy\u017csza osi\u0105gni\u0119ta wysoko\u015b\u0107 (Y)"); }
        @Override public void onTick() {
            var p = mc.player;
            if (p != null) top = Math.max(top, p.getY());
        }
        @Override public void onRender(DrawContext c) {
            if (top < -1e8) return;
            Hud.left(c, String.format(Locale.ROOT, "Max Y: %.1f", top));
        }
    }

    public static class Airtime extends Module {
        private int ticks;
        public Airtime() { super("visual", "HUD", "Airtime", "Jak d\u0142ugo jeste\u015b w powietrzu"); }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null) { ticks = 0; return; }
            ticks = (!p.isOnGround() && !p.isTouchingWater()) ? ticks + 1 : 0;
        }
        @Override public void onRender(DrawContext c) {
            if (ticks < 5) return;
            Hud.left(c, String.format(Locale.ROOT, "W powietrzu: %.1f s", ticks / 20.0));
        }
    }

    public static class HealthPercent extends Module {
        public HealthPercent() { super("visual", "HUD", "Health Percent", "Zdrowie w procentach"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            Hud.left(c, String.format(Locale.ROOT, "Zdrowie: %.0f%%", p.getHealth() / p.getMaxHealth() * 100.0));
        }
    }

    public static class HealthBar extends Module {
        public HealthBar() { super("visual", "HUD", "Health Bar", "Pasek zdrowia"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            Hud.left(c, "HP " + bar(p.getHealth() / p.getMaxHealth(), 20));
        }
    }

    public static class HungerBar extends Module {
        public HungerBar() { super("visual", "HUD", "Hunger Bar", "Pasek g\u0142odu"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            Hud.left(c, "G\u0141 " + bar(p.getHungerManager().getFoodLevel() / 20.0, 20));
        }
    }

    public static class ArmorBar extends Module {
        public ArmorBar() { super("visual", "HUD", "Armor Bar", "Pasek pancerza"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            Hud.left(c, "PN " + bar(p.getArmor() / 20.0, 20));
        }
    }

    public static class XpProgress extends Module {
        public XpProgress() { super("visual", "HUD", "XP Progress", "Poziom i post\u0119p do nast\u0119pnego"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            Hud.left(c, "XP " + p.experienceLevel + " " + bar(p.experienceProgress, 10));
        }
    }

    public static class TimeOfDay extends Module {
        public TimeOfDay() { super("visual", "HUD", "Time Of Day", "Pora dnia s\u0142ownie"); }
        @Override public void onRender(DrawContext c) {
            if (mc.world == null) return;
            long t = mc.world.getTimeOfDay() % 24000L;
            String s = t < 6000L ? "rano" : t < 12000L ? "dzie\u0144" : t < 13000L ? "wiecz\u00f3r" : t < 23000L ? "noc" : "\u015bwit";
            Hud.right(c, "Pora: " + s);
        }
    }

    public static class ProjectileWarning extends Module {
        public ProjectileWarning() { super("visual", "HUD", "Projectile Warning", "Ostrze\u017cenie o pociskach w pobli\u017cu"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null || mc.world == null) return;
            float best = 1e9f;
            for (Entity e : mc.world.getEntities()) if (e instanceof ProjectileEntity) best = Math.min(best, p.distanceTo(e));
            if (best <= 20f) Hud.left(c, String.format(Locale.ROOT, "!! POCISK %.0fm !!", best));
        }
    }

    public static class CreeperAlert extends Module {
        public CreeperAlert() {
            super("visual", "HUD", "Creeper Alert", "Ostrze\u017cenie o creeperze w pobli\u017cu");
            slider("Zasi\u0119g", 3f, 24f, 10f, "");
        }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null || mc.world == null) return;
            float best = 1e9f;
            for (Entity e : mc.world.getEntities()) if (e instanceof CreeperEntity) best = Math.min(best, p.distanceTo(e));
            if (best <= val(0)) Hud.left(c, String.format(Locale.ROOT, "!! CREEPER %.0fm !!", best));
        }
    }

    public static class PlayerAlert extends Module {
        public PlayerAlert() {
            super("visual", "HUD", "Player Alert", "Ostrze\u017cenie o graczu w pobli\u017cu");
            slider("Zasi\u0119g", 5f, 64f, 24f, "");
        }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null || mc.world == null) return;
            for (Entity e : mc.world.getEntities()) {
                if (e instanceof PlayerEntity pe && pe != p && p.distanceTo(pe) <= val(0)) {
                    Hud.left(c, "!! GRACZ: " + pe.getName().getString() + " !!");
                    return;
                }
            }
        }
    }

    public static class TntAlert extends Module {
        public TntAlert() { super("visual", "HUD", "TNT Alert", "Ostrze\u017cenie o aktywnym TNT"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null || mc.world == null) return;
            float best = 1e9f;
            for (Entity e : mc.world.getEntities()) if (e instanceof TntEntity) best = Math.min(best, p.distanceTo(e));
            if (best <= 16f) Hud.left(c, String.format(Locale.ROOT, "!! TNT %.0fm !!", best));
        }
    }

    public static class ArmorAlert extends Module {
        public ArmorAlert() {
            super("visual", "HUD", "Armor Alert", "Ostrze\u017cenie o zniszczonym pancerzu");
            slider("Pr\u00f3g", 1f, 50f, 15f, "%");
        }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (EquipmentSlot sl : slots) {
                ItemStack st = p.getEquippedStack(sl);
                if (st.isEmpty() || !st.isDamageable()) continue;
                int left = (st.getMaxDamage() - st.getDamage()) * 100 / Math.max(1, st.getMaxDamage());
                if (left <= val(0)) { Hud.left(c, "!! PANCERZ " + left + "% !!"); return; }
            }
        }
    }

    public static class SpeedKmh extends Module {
        public SpeedKmh() { super("visual", "HUD", "Speed KMH", "Pr\u0119dko\u015b\u0107 pozioma w km/h"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            Vec3d v = p.getVelocity();
            Hud.left(c, String.format(Locale.ROOT, "%.1f km/h", Math.hypot(v.x, v.z) * 20.0 * 3.6));
        }
    }

    public static class MaxFallSpeed extends Module {
        private double top;
        public MaxFallSpeed() { super("visual", "HUD", "Max Fall Speed", "Najszybsze spadanie w sesji (bloki/s)"); }
        @Override public void onTick() {
            var p = mc.player;
            if (p != null) top = Math.max(top, -p.getVelocity().y * 20.0);
        }
        @Override public void onRender(DrawContext c) {
            Hud.right(c, String.format(Locale.ROOT, "Max spadek: %.1f m/s", top));
        }
    }

    public static class WorldPlaytime extends Module {
        private long joined;
        public WorldPlaytime() { super("visual", "HUD", "World Playtime", "Czas w obecnym \u015bwiecie"); }
        @Override public void onTick() {
            if (mc.player == null) joined = 0;
            else if (joined == 0) joined = System.currentTimeMillis();
        }
        @Override public void onRender(DrawContext c) {
            if (joined == 0) return;
            long s = (System.currentTimeMillis() - joined) / 1000;
            Hud.right(c, String.format(Locale.ROOT, "\u015awiat: %02d:%02d:%02d", s / 3600, (s / 60) % 60, s % 60));
        }
    }

    public static class FpsAverage extends Module {
        private long sum, n;
        public FpsAverage() { super("visual", "HUD", "FPS Average", "\u015arednie FPS w sesji"); }
        @Override public void onEnable() { sum = 0; n = 0; }
        @Override public void onTick() { sum += mc.getCurrentFps(); n++; }
        @Override public void onRender(DrawContext c) {
            if (n == 0) return;
            Hud.left(c, "FPS \u015br.: " + sum / n);
        }
    }

    public static class Stopwatch extends Module {
        private long start;
        public Stopwatch() { super("visual", "HUD", "Stopwatch", "Stoper: liczy od w\u0142\u0105czenia"); }
        @Override public void onEnable() { start = System.currentTimeMillis(); }
        @Override public void onRender(DrawContext c) {
            long ms = System.currentTimeMillis() - start;
            Hud.right(c, String.format(Locale.ROOT, "Stoper: %02d:%02d.%d", ms / 60000, (ms / 1000) % 60, (ms / 100) % 10));
        }
    }

    public static class DamageTaken extends Module {
        private float last = -1f, total;
        public DamageTaken() { super("visual", "HUD", "Damage Taken", "Suma otrzymanych obra\u017ce\u0144"); }
        @Override public void onEnable() { total = 0; last = -1f; }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null) { last = -1f; return; }
            float h = p.getHealth();
            if (last >= 0f && h < last) total += last - h;
            last = h;
        }
        @Override public void onRender(DrawContext c) {
            Hud.left(c, String.format(Locale.ROOT, "Obra\u017cenia: %.1f", total));
        }
    }

    /** Zapamietuje punkt, w ktorym wlaczono modul, i pokazuje dystans oraz kierunek do niego. */
    public static class Waypoint extends Module {
        private double wx, wz;
        private boolean has;
        public Waypoint() {
            super("visual", "HUD", "Waypoint", "Punkt zapisany przy w\u0142\u0105czeniu: dystans i kierunek");
            this.temp = true;
        }
        @Override public void onEnable() { has = false; }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null) { has = false; return; }
            if (!has) { wx = p.getX(); wz = p.getZ(); has = true; }
        }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null || !has) return;
            double dx = wx - p.getX(), dz = wz - p.getZ();
            float ty = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
            float d = MathHelper.wrapDegrees(ty - p.getYaw());
            String dir = Math.abs(d) < 30f ? "przed Tob\u0105" : Math.abs(d) > 150f ? "za Tob\u0105" : d > 0f ? "w prawo" : "w lewo";
            Hud.left(c, String.format(Locale.ROOT, "Punkt: %.0f m, %s", Math.hypot(dx, dz), dir));
        }
    }

    public static class StackTotal extends Module {
        public StackTotal() { super("visual", "HUD", "Stack Total", "Ile masz sztuk przedmiotu z r\u0119ki"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            ItemStack h = p.getMainHandStack();
            if (h.isEmpty()) return;
            Hud.right(c, h.getName().getString() + ": " + count(h.getItem()));
        }
    }

    public static class EmptySlots extends Module {
        public EmptySlots() { super("visual", "HUD", "Empty Slots", "Wolne miejsca w ekwipunku"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            var inv = p.getInventory();
            int n = 0;
            for (int i = 0; i < Math.min(36, inv.size()); i++) if (inv.getStack(i).isEmpty()) n++;
            Hud.right(c, "Wolne sloty: " + n);
        }
    }

    public static class NearestMob extends Module {
        public NearestMob() { super("visual", "HUD", "Nearest Mob", "Odleg\u0142o\u015b\u0107 do najbli\u017cszego moba"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null || mc.world == null) return;
            float best = 1e9f;
            for (Entity e : mc.world.getEntities()) if (e instanceof LivingEntity && !(e instanceof PlayerEntity)) best = Math.min(best, p.distanceTo(e));
            if (best < 1e8f) Hud.right(c, String.format(Locale.ROOT, "Najbli\u017cszy mob: %.1f m", best));
        }
    }

    public static class NearestItem extends Module {
        public NearestItem() { super("visual", "HUD", "Nearest Item", "Odleg\u0142o\u015b\u0107 do najbli\u017cszego przedmiotu"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null || mc.world == null) return;
            float best = 1e9f;
            for (Entity e : mc.world.getEntities()) if (e instanceof ItemEntity) best = Math.min(best, p.distanceTo(e));
            if (best < 1e8f) Hud.right(c, String.format(Locale.ROOT, "Najbli\u017cszy przedmiot: %.1f m", best));
        }
    }

    public static class BlockBelow extends Module {
        public BlockBelow() { super("visual", "HUD", "Block Below", "Nazwa bloku pod stopami"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null || mc.world == null) return;
            Hud.right(c, "Pod nogami: " + mc.world.getBlockState(p.getBlockPos().down()).getBlock().getName().getString());
        }
    }

    /* ======================= RUCH ======================= */

    /** Sam kuca na krawedzi (jak SafeWalk, tylko po stronie klienta). */
    public static class EdgeSneak extends Module {
        private boolean ours;
        public EdgeSneak() {
            super("mods", "Movement", "EdgeSneak", "Automatyczne kucanie na kraw\u0119dzi blok\u00f3w");
            this.temp = true;
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null || mc.world == null) return;
            boolean edge = airAhead(p);
            if (edge && !ours) { mc.options.sneakKey.setPressed(true); ours = true; }
            else if (!edge && ours) { mc.options.sneakKey.setPressed(false); ours = false; }
        }
        @Override public void onDisable() { if (ours) mc.options.sneakKey.setPressed(false); ours = false; }
    }

    /** Skacze sam, gdy zaraz spadniesz z krawedzi. */
    public static class Parkour extends Module {
        public Parkour() { super("mods", "Movement", "Parkour", "Automatyczny skok na kraw\u0119dzi"); }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null || mc.world == null || !airAhead(p)) return;
            Vec3d v = p.getVelocity();
            p.setVelocity(v.x, 0.42, v.z);
        }
    }

    public static class AutoStep extends Module {
        public AutoStep() { super("mods", "Movement", "AutoStep", "Automatycznie wchodzisz na przeszkody"); }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null || !p.horizontalCollision || !p.isOnGround()) return;
            if (!(mc.options.forwardKey.isPressed() || mc.options.leftKey.isPressed() || mc.options.rightKey.isPressed() || mc.options.backKey.isPressed())) return;
            Vec3d v = p.getVelocity();
            p.setVelocity(v.x, 0.42, v.z);
        }
    }

    public static class Dolphin extends Module {
        public Dolphin() {
            super("mods", "Movement", "Dolphin", "Wyp\u0142ywanie z Spacj\u0105 w wodzie");
            slider("Si\u0142a", 0.1f, 0.5f, 0.25f, "");
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null || !p.isTouchingWater() || !mc.options.jumpKey.isPressed()) return;
            Vec3d v = p.getVelocity();
            p.setVelocity(v.x, Math.max(v.y, val(0)), v.z);
        }
    }

    public static class LavaFloat extends Module {
        public LavaFloat() {
            super("mods", "Movement", "LavaFloat", "Wyp\u0142ywanie z Spacj\u0105 w lawie");
            slider("Si\u0142a", 0.1f, 0.5f, 0.25f, "");
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null || !p.isInLava() || !mc.options.jumpKey.isPressed()) return;
            Vec3d v = p.getVelocity();
            p.setVelocity(v.x, Math.max(v.y, val(0)), v.z);
        }
    }

    public static class LookLock extends Module {
        private float yaw, pitch;
        private boolean has;
        public LookLock() {
            super("mods", "Player", "LookLock", "Blokuje obr\u00f3t kamery");
            this.temp = true;
        }
        @Override public void onEnable() { has = false; }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null) { has = false; return; }
            if (!has) { yaw = p.getYaw(); pitch = p.getPitch(); has = true; }
            p.setYaw(yaw);
            p.setPitch(pitch);
        }
    }

    public static class SpeedCap extends Module {
        public SpeedCap() {
            super("mods", "Movement", "SpeedCap", "Ogranicza maksymaln\u0105 pr\u0119dko\u015b\u0107 poziom\u0105");
            slider("Maks (bl/tick)", 0.1f, 1f, 0.3f, "");
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null) return;
            Vec3d v = p.getVelocity();
            double h = Math.hypot(v.x, v.z);
            if (h > val(0) && h > 1e-4) p.setVelocity(v.x / h * val(0), v.y, v.z / h * val(0));
        }
    }

    public static class SlowWalk extends Module {
        public SlowWalk() {
            super("mods", "Movement", "SlowWalk", "Wolniejsze chodzenie na ziemi");
            slider("Mno\u017cnik", 0.3f, 0.95f, 0.6f, "x");
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null || !p.isOnGround()) return;
            Vec3d v = p.getVelocity();
            p.setVelocity(v.x * val(0), v.y, v.z * val(0));
        }
    }

    /* ======================= ESP (podswietlanie) ======================= */

    abstract static class GlowModule extends Module {
        GlowModule(String name, String desc) { super("visual", "Visual", name, desc); }
        abstract boolean match(Entity e);
        @Override public void onTick() {
            if (mc.world == null) return;
            for (Entity e : mc.world.getEntities()) if (match(e)) e.setGlowing(true);
        }
        @Override public void onDisable() {
            if (mc.world == null) return;
            for (Entity e : mc.world.getEntities()) if (match(e)) e.setGlowing(false);
        }
    }

    public static class MobEsp extends GlowModule {
        public MobEsp() { super("Mob ESP", "Pod\u015bwietla wrogie moby"); }
        @Override boolean match(Entity e) { return e instanceof HostileEntity; }
    }
    public static class AnimalEsp extends GlowModule {
        public AnimalEsp() { super("Animal ESP", "Pod\u015bwietla zwierz\u0119ta"); }
        @Override boolean match(Entity e) { return e instanceof AnimalEntity; }
    }
    public static class VillagerEsp extends GlowModule {
        public VillagerEsp() { super("Villager ESP", "Pod\u015bwietla wie\u015bniak\u00f3w"); }
        @Override boolean match(Entity e) { return e instanceof VillagerEntity; }
    }
    public static class CreeperEsp extends GlowModule {
        public CreeperEsp() { super("Creeper ESP", "Pod\u015bwietla creepery"); }
        @Override boolean match(Entity e) { return e instanceof CreeperEntity; }
    }
    public static class ProjectileEsp extends GlowModule {
        public ProjectileEsp() { super("Projectile ESP", "Pod\u015bwietla pociski (strza\u0142y, kule)"); }
        @Override boolean match(Entity e) { return e instanceof ProjectileEntity; }
    }
    public static class TntEsp extends GlowModule {
        public TntEsp() { super("TNT ESP", "Pod\u015bwietla aktywne TNT"); }
        @Override boolean match(Entity e) { return e instanceof TntEntity; }
    }
}
