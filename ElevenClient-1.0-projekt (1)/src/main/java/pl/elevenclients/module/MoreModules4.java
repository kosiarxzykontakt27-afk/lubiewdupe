package pl.elevenclients.module;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.mob.SkeletonEntity;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Faza 4: skanery blokow, ESP, ruch, wskazniki i liczniki. */
public final class MoreModules4 {
    private MoreModules4() {}

    /* ======================= SKANERY BLOKOW ======================= */

    /** Co sekunde przeszukuje okolice gracza; pokazuje liczbe i odleglosc do najblizszego trafienia. */
    abstract static class ScanHud extends Module {
        private final String label;
        private final int radius;
        private int timer, count;
        private double nearest = -1;
        ScanHud(String name, String desc, String label, int radius) {
            super("visual", "Visual", name, desc);
            this.label = label;
            this.radius = radius;
        }
        abstract boolean match(BlockState s);
        @Override public void onTick() {
            var p = mc.player;
            if (p == null || mc.world == null) { count = 0; nearest = -1; return; }
            if (--timer > 0) return;
            timer = 20;
            BlockPos c = p.getBlockPos();
            int n = 0;
            double best = 1e9;
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dy = -radius; dy <= radius; dy++) {
                    for (int dz = -radius; dz <= radius; dz++) {
                        BlockPos bp = new BlockPos(c.getX() + dx, c.getY() + dy, c.getZ() + dz);
                        if (match(mc.world.getBlockState(bp))) {
                            n++;
                            double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
                            if (d < best) best = d;
                        }
                    }
                }
            }
            count = n;
            nearest = n > 0 ? best : -1;
        }
        @Override public void onEnable() { timer = 0; }
        @Override public void onRender(DrawContext c) {
            if (mc.player == null) return;
            if (count > 0) Hud.right(c, String.format(Locale.ROOT, "%s: %d (%.0f m)", label, count, nearest));
            else Hud.right(c, label + ": brak");
        }
    }

    private static boolean any(BlockState s, Block... bs) {
        for (Block b : bs) if (s.isOf(b)) return true;
        return false;
    }

    public static class DiamondFinder extends ScanHud {
        public DiamondFinder() { super("Diamond Finder", "Diamentowa ruda w pobli\u017cu (12 blok\u00f3w)", "Diament", 12); }
        @Override boolean match(BlockState s) { return any(s, Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE); }
    }
    public static class GoldFinder extends ScanHud {
        public GoldFinder() { super("Gold Finder", "Z\u0142ota ruda w pobli\u017cu (12 blok\u00f3w)", "Z\u0142oto", 12); }
        @Override boolean match(BlockState s) { return any(s, Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE, Blocks.NETHER_GOLD_ORE); }
    }
    public static class IronFinder extends ScanHud {
        public IronFinder() { super("Iron Finder", "\u017belazna ruda w pobli\u017cu (12 blok\u00f3w)", "\u017belazo", 12); }
        @Override boolean match(BlockState s) { return any(s, Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE); }
    }
    public static class RedstoneFinder extends ScanHud {
        public RedstoneFinder() { super("Redstone Finder", "Ruda redstone w pobli\u017cu (12 blok\u00f3w)", "Redstone", 12); }
        @Override boolean match(BlockState s) { return any(s, Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_REDSTONE_ORE); }
    }
    public static class DebrisFinder extends ScanHud {
        public DebrisFinder() { super("Debris Finder", "Staro\u017cytne zgliszcza w pobli\u017cu (12 blok\u00f3w)", "Zgliszcza", 12); }
        @Override boolean match(BlockState s) { return s.isOf(Blocks.ANCIENT_DEBRIS); }
    }
    public static class EmeraldFinder extends ScanHud {
        public EmeraldFinder() { super("Emerald Finder", "Szmaragdowa ruda w pobli\u017cu (12 blok\u00f3w)", "Szmaragd", 12); }
        @Override boolean match(BlockState s) { return any(s, Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE); }
    }
    public static class LavaScanner extends ScanHud {
        public LavaScanner() { super("Lava Scanner", "Lawa w pobli\u017cu (8 blok\u00f3w)", "Lawa", 8); }
        @Override boolean match(BlockState s) { return s.isOf(Blocks.LAVA); }
    }
    public static class SpawnerDetector extends ScanHud {
        public SpawnerDetector() { super("Spawner Detector", "Spawner w pobli\u017cu (16 blok\u00f3w)", "Spawner", 16); }
        @Override boolean match(BlockState s) { return s.isOf(Blocks.SPAWNER); }
    }
    public static class ChestFinder extends ScanHud {
        public ChestFinder() { super("Chest Finder", "Skrzynie i beczki w pobli\u017cu (16 blok\u00f3w)", "Skrzynie", 16); }
        @Override boolean match(BlockState s) { return any(s, Blocks.CHEST, Blocks.TRAPPED_CHEST, Blocks.BARREL, Blocks.ENDER_CHEST); }
    }
    public static class PortalFinder extends ScanHud {
        public PortalFinder() { super("Portal Finder", "Portal do Nethera w pobli\u017cu (16 blok\u00f3w)", "Portal", 16); }
        @Override boolean match(BlockState s) { return s.isOf(Blocks.NETHER_PORTAL); }
    }

    /** Skaner rud: liczba kazdej rudy w promieniu 8 blokow (panel). */
    public static class OreScanner extends Module {
        private int timer;
        private final int[] counts = new int[7];
        private static final String[] NAMES = {"Diament", "\u017belazo", "Z\u0142oto", "W\u0119giel", "Redstone", "Lapis", "Szmaragd"};
        public OreScanner() { super("visual", "Visual", "Ore Scanner", "Panel z liczb\u0105 rud w promieniu 8 blok\u00f3w"); }
        @Override public void onEnable() { timer = 0; }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null || mc.world == null) return;
            if (--timer > 0) return;
            timer = 20;
            java.util.Arrays.fill(counts, 0);
            BlockPos c = p.getBlockPos();
            for (int dx = -8; dx <= 8; dx++) for (int dy = -8; dy <= 8; dy++) for (int dz = -8; dz <= 8; dz++) {
                BlockState s = mc.world.getBlockState(new BlockPos(c.getX() + dx, c.getY() + dy, c.getZ() + dz));
                if (any(s, Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE)) counts[0]++;
                else if (any(s, Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE)) counts[1]++;
                else if (any(s, Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE)) counts[2]++;
                else if (any(s, Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE)) counts[3]++;
                else if (any(s, Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_REDSTONE_ORE)) counts[4]++;
                else if (any(s, Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE)) counts[5]++;
                else if (any(s, Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE)) counts[6]++;
            }
        }
        @Override public void onRender(DrawContext c) {
            if (mc.player == null) return;
            List<String[]> rows = new ArrayList<>();
            for (int i = 0; i < counts.length; i++) if (counts[i] > 0) rows.add(new String[]{NAMES[i], String.valueOf(counts[i])});
            if (rows.isEmpty()) rows.add(new String[]{"Brak rud w pobli\u017cu", ""});
            Hud.panelRight(c, "Ore Scanner", rows);
        }
    }

    /* ======================= ESP ======================= */

    public static class ArmorStandEsp extends MoreModules3.GlowModule {
        public ArmorStandEsp() { super("Armor Stand ESP", "Pod\u015bwietla stojaki na zbroj\u0119"); }
        @Override boolean match(Entity e) { return e instanceof ArmorStandEntity; }
    }
    public static class MinecartEsp extends MoreModules3.GlowModule {
        public MinecartEsp() { super("Minecart ESP", "Pod\u015bwietla wagoniki"); }
        @Override boolean match(Entity e) { return e instanceof AbstractMinecartEntity; }
    }
    public static class EndermanEsp extends MoreModules3.GlowModule {
        public EndermanEsp() { super("Enderman ESP", "Pod\u015bwietla endermany"); }
        @Override boolean match(Entity e) { return e instanceof EndermanEntity; }
    }
    public static class ZombieEsp extends MoreModules3.GlowModule {
        public ZombieEsp() { super("Zombie ESP", "Pod\u015bwietla zombie"); }
        @Override boolean match(Entity e) { return e instanceof ZombieEntity; }
    }
    public static class SkeletonEsp extends MoreModules3.GlowModule {
        public SkeletonEsp() { super("Skeleton ESP", "Pod\u015bwietla szkielety"); }
        @Override boolean match(Entity e) { return e instanceof SkeletonEntity; }
    }
    public static class SpiderEsp extends MoreModules3.GlowModule {
        public SpiderEsp() { super("Spider ESP", "Pod\u015bwietla paj\u0105ki"); }
        @Override boolean match(Entity e) { return e instanceof SpiderEntity; }
    }
    public static class SlimeEsp extends MoreModules3.GlowModule {
        public SlimeEsp() { super("Slime ESP", "Pod\u015bwietla szlamy"); }
        @Override boolean match(Entity e) { return e instanceof SlimeEntity; }
    }
    public static class XpOrbEsp extends MoreModules3.GlowModule {
        public XpOrbEsp() { super("XP Orb ESP", "Pod\u015bwietla kule do\u015bwiadczenia"); }
        @Override boolean match(Entity e) { return e instanceof ExperienceOrbEntity; }
    }
    public static class CrystalEsp extends MoreModules3.GlowModule {
        public CrystalEsp() { super("End Crystal ESP", "Pod\u015bwietla kryszta\u0142y kresu"); }
        @Override boolean match(Entity e) { return e instanceof EndCrystalEntity; }
    }
    public static class ItemFrameEsp extends MoreModules3.GlowModule {
        public ItemFrameEsp() { super("Item Frame ESP", "Pod\u015bwietla ramki na przedmioty"); }
        @Override boolean match(Entity e) { return e instanceof ItemFrameEntity; }
    }

    /* ======================= RUCH ======================= */

    public static class SpeedBurst extends Module {
        private int t;
        public SpeedBurst() {
            super("mods", "Movement", "SpeedBurst", "Co jaki\u015b czas kr\u00f3tki zryw pr\u0119dko\u015bci");
            slider("Co ile tick\u00f3w", 20f, 200f, 60f, "");
            slider("Mno\u017cnik", 1.2f, 3f, 1.8f, "x");
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null) return;
            if (++t < val(0)) return;
            t = 0;
            if (!p.isOnGround()) return;
            Vec3d v = p.getVelocity();
            p.setVelocity(v.x * val(1), v.y, v.z * val(1));
        }
    }

    public static class DrunkWalk extends Module {
        private int t;
        public DrunkWalk() {
            super("mods", "Movement", "DrunkWalk", "Chodzenie jak po alkoholu: losowe skr\u0119ty");
            this.temp = true;
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null) return;
            mc.options.forwardKey.setPressed(true);
            if (++t % 8 == 0) {
                int r = (int) (Math.random() * 3);
                mc.options.leftKey.setPressed(r == 0);
                mc.options.rightKey.setPressed(r == 1);
            }
        }
        @Override public void onDisable() {
            mc.options.forwardKey.setPressed(false);
            mc.options.leftKey.setPressed(false);
            mc.options.rightKey.setPressed(false);
        }
    }

    public static class Jitter extends Module {
        public Jitter() {
            super("mods", "Player", "Jitter", "Dr\u017cenie kamery");
            slider("Si\u0142a", 0.2f, 5f, 1.5f, "\u00b0");
            this.temp = true;
        }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null) return;
            p.setYaw(p.getYaw() + (float) ((Math.random() - 0.5) * 2.0 * val(0)));
            p.setPitch(Math.max(-90f, Math.min(90f, p.getPitch() + (float) ((Math.random() - 0.5) * val(0)))));
        }
    }

    public static class HoldSprint extends Module {
        public HoldSprint() {
            super("mods", "Movement", "HoldSprint", "Trzyma klawisz sprintu");
            this.temp = true;
        }
        @Override public void onTick() { if (mc.player != null) mc.options.sprintKey.setPressed(true); }
        @Override public void onDisable() { mc.options.sprintKey.setPressed(false); }
    }

    public static class HoldSneak extends Module {
        public HoldSneak() {
            super("mods", "Movement", "HoldSneak", "Trzyma klawisz kucania");
            this.temp = true;
        }
        @Override public void onTick() { if (mc.player != null) mc.options.sneakKey.setPressed(true); }
        @Override public void onDisable() { mc.options.sneakKey.setPressed(false); }
    }

    /* ======================= HUD ======================= */

    public static class FallDamage extends Module {
        public FallDamage() { super("visual", "HUD", "Fall Damage", "Przewidywane obra\u017cenia z upadku"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            double d = (double) p.fallDistance - 3.0;
            if (d > 0.5) Hud.left(c, String.format(Locale.ROOT, "Upadek: -%.1f HP", d));
        }
    }

    public static class ServerIp extends Module {
        public ServerIp() { super("visual", "HUD", "Server IP", "Adres serwera"); }
        @Override public void onRender(DrawContext c) {
            var s = mc.getCurrentServerEntry();
            Hud.left(c, s != null ? "IP: " + s.address : "Gra jednoosobowa");
        }
    }

    public static class Username extends Module {
        public Username() { super("visual", "HUD", "Username", "Tw\u00f3j nick"); }
        @Override public void onRender(DrawContext c) { Hud.left(c, "Gracz: " + mc.getSession().getUsername()); }
    }

    public static class Clock12h extends Module {
        public Clock12h() { super("visual", "HUD", "Clock 12h", "Zegar 12-godzinny"); }
        @Override public void onRender(DrawContext c) {
            Hud.right(c, java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)));
        }
    }

    public static class GameUptime extends Module {
        public GameUptime() { super("visual", "HUD", "Game Uptime", "Jak d\u0142ugo dzia\u0142a gra"); }
        @Override public void onRender(DrawContext c) {
            long s = java.lang.management.ManagementFactory.getRuntimeMXBean().getUptime() / 1000L;
            Hud.right(c, String.format(Locale.ROOT, "Gra: %02d:%02d:%02d", s / 3600, (s / 60) % 60, s % 60));
        }
    }

    public static class Threads extends Module {
        public Threads() { super("visual", "HUD", "Threads", "Liczba aktywnych w\u0105tk\u00f3w"); }
        @Override public void onRender(DrawContext c) { Hud.left(c, "W\u0105tki: " + Thread.activeCount()); }
    }

    public static class AvgSpeed extends Module {
        private final double[] ring = new double[100];
        private int pos;
        private double lx, lz;
        private boolean init;
        public AvgSpeed() { super("visual", "HUD", "Avg Speed", "\u015arednia pr\u0119dko\u015b\u0107 z ostatnich 5 s"); }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null) { init = false; return; }
            if (init) ring[pos++ % ring.length] = Math.hypot(p.getX() - lx, p.getZ() - lz);
            lx = p.getX(); lz = p.getZ(); init = true;
        }
        @Override public void onRender(DrawContext c) {
            double sum = 0;
            for (double d : ring) sum += d;
            Hud.left(c, String.format(Locale.ROOT, "\u015ar. pr\u0119dko\u015b\u0107: %.1f m/s", sum / ring.length * 20.0));
        }
    }

    public static class ElytraDurability extends Module {
        public ElytraDurability() { super("visual", "HUD", "Elytra Durability", "Wytrzyma\u0142o\u015b\u0107 za\u0142o\u017conych elytr"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            ItemStack st = p.getEquippedStack(EquipmentSlot.CHEST);
            if (!st.isOf(Items.ELYTRA)) return;
            Hud.left(c, "Elytry: " + (st.getMaxDamage() - st.getDamage()) + "/" + st.getMaxDamage());
        }
    }

    public static class OffhandTotem extends Module {
        public OffhandTotem() { super("visual", "HUD", "Offhand Totem", "Czy masz totem w drugiej r\u0119ce"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p == null) return;
            Hud.left(c, "Totem (offhand): " + (p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING) ? "TAK" : "NIE"));
        }
    }

    public static class BlockingHud extends Module {
        public BlockingHud() { super("visual", "HUD", "Blocking", "Informacja, gdy blokujesz tarcz\u0105"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p != null && p.isBlocking()) Hud.left(c, "Blokujesz tarcz\u0105");
        }
    }

    public static class SwimmingHud extends Module {
        public SwimmingHud() { super("visual", "HUD", "Swimming", "Informacja, gdy p\u0142yniesz"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p != null && p.isSwimming()) Hud.left(c, "P\u0142ywasz");
        }
    }

    public static class FlyingHud extends Module {
        public FlyingHud() { super("visual", "HUD", "Flying", "Informacja, gdy lecisz (tryb lotu)"); }
        @Override public void onRender(DrawContext c) {
            var p = mc.player;
            if (p != null && p.getAbilities().flying) Hud.left(c, "Lecisz");
        }
    }

    /* ======================= LICZNIKI PRZEDMIOTOW ======================= */

    public static class CookedBeefCount extends MoreModules3.CountHud {
        public CookedBeefCount() { super("Cooked Beef Count", "Pieczona wo\u0142owina", Items.COOKED_BEEF, "Wo\u0142owina"); }
    }
    public static class BreadCount extends MoreModules3.CountHud {
        public BreadCount() { super("Bread Count", "Chleb", Items.BREAD, "Chleb"); }
    }
    public static class WaterBucketCount extends MoreModules3.CountHud {
        public WaterBucketCount() { super("Water Bucket Count", "Wiadra z wod\u0105", Items.WATER_BUCKET, "Woda"); }
    }
    public static class LavaBucketCount extends MoreModules3.CountHud {
        public LavaBucketCount() { super("Lava Bucket Count", "Wiadra z law\u0105", Items.LAVA_BUCKET, "Lawa"); }
    }
    public static class TorchCount extends MoreModules3.CountHud {
        public TorchCount() { super("Torch Count", "Pochodnie", Items.TORCH, "Pochodnie"); }
    }
    public static class CobbleCount extends MoreModules3.CountHud {
        public CobbleCount() { super("Cobblestone Count", "Br\u00f3\u017cowy bruk", Items.COBBLESTONE, "Bruk"); }
    }
    public static class IronCount extends MoreModules3.CountHud {
        public IronCount() { super("Iron Count", "Sztabki \u017celaza", Items.IRON_INGOT, "\u017belazo"); }
    }
    public static class GoldCount extends MoreModules3.CountHud {
        public GoldCount() { super("Gold Count", "Sztabki z\u0142ota", Items.GOLD_INGOT, "Z\u0142oto"); }
    }
    public static class CoalCount extends MoreModules3.CountHud {
        public CoalCount() { super("Coal Count", "W\u0119giel", Items.COAL, "W\u0119giel"); }
    }
    public static class RedstoneCount extends MoreModules3.CountHud {
        public RedstoneCount() { super("Redstone Count", "Py\u0142 redstone", Items.REDSTONE, "Redstone"); }
    }
    public static class EnderEyeCount extends MoreModules3.CountHud {
        public EnderEyeCount() { super("Ender Eye Count", "Oka kresu", Items.ENDER_EYE, "Oka kresu"); }
    }
    public static class BoneMealCount extends MoreModules3.CountHud {
        public BoneMealCount() { super("Bone Meal Count", "M\u0105ka kostna", Items.BONE_MEAL, "M\u0105ka kostna"); }
    }
}
