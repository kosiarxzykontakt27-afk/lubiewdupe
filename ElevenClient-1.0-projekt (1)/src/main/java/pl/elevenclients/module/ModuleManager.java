package pl.elevenclients.module;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public ModuleManager() {
        // Mods / Combat
        add(new Builtins.Cps().on());
        add(new Builtins.Keystrokes());
        add(new Builtins.Ping());
        // Mods / Player
        add(new Builtins.ArmorStatus().on());
        add(new Builtins.PotionStatus().on());
        add(new Builtins.TotemCounter());
        // Mods / Movement
        add(new Builtins.ToggleSprint().on());
        add(new Builtins.ToggleSneak());
        add(new Builtins.Zoom().slider("Si\u0142a", 2, 10, 4, "x"));
        add(new Builtins.Speed());
        // Mods / World
        add(new Builtins.Coordinates().on());
        add(new Builtins.Direction());
        add(new Builtins.Clock());
        // Mods / Combat (cheaty)
        add(new Builtins.Hitboxes().slider("Rozmiar", 0.1f, 1.5f, 0.4f, ""));
        add(new Builtins.TriggerBot());
        add(new Builtins.KillAura().slider("Zasi\u0119g", 2, 6, 4, ""));
        add(new Builtins.Velocity().slider("Odrzut", 0, 100, 0, "%"));
        // Mods / Player
        add(new Builtins.AutoRespawn());
        add(new Builtins.AutoTotem());
        add(new Builtins.Scaffold());
        add(new Builtins.Nuker().slider("Zasi\u0119g", 1, 5, 3, ""));
        // Mods / Movement
        add(new Builtins.Fly().slider("Pr\u0119dko\u015b\u0107", 1, 10, 2, ""));
        add(new Builtins.SpeedBoost().slider("Pr\u0119dko\u015b\u0107", 1, 10, 3, ""));
        add(new Builtins.HighJump().slider("Wysoko\u015b\u0107", 1, 4, 1.5f, "x"));
        add(new Builtins.Jesus());
        add(new Builtins.AutoWalk());
        add(new Builtins.AntiAfk());
        add(new Builtins.InvMove());
        add(new Builtins.AutoJump());
        // Mods / World
        add(new Builtins.BiomeHud());
        // Visual / HUD
        add(new Builtins.Spotify().on());
        add(new Builtins.DayCounter());
        add(new Builtins.MemoryHud());
        // Visual / Visual
        add(new Builtins.Esp());
        add(new Builtins.ItemEsp());
        add(new Builtins.HitboxRender());
        add(new Builtins.NoBob());
        // Visual / Mods
        add(new Builtins.TimeChanger().slider("Godzina", 0, 24, 12, "h"));
        add(new Builtins.WeatherChanger());
        // Visual / Visual
        add(new Builtins.Fullbright());
        add(new Builtins.Crosshair().slider("Rozmiar", 2, 20, 8, "px").slider("Przerwa", 0, 10, 3, "px"));
        add(new Builtins.HurtCam());
        add(new Builtins.FireOverlay());
        // Visual / HUD
        add(new Builtins.Watermark().on());
        add(new Builtins.Fps().on());
        // Paczka 2 (ruch, HUD, narzedzia)
        add(new MoreModules.AirStuck());
        add(new MoreModules.Hover());
        add(new MoreModules.Jetpack());
        add(new MoreModules.Glide());
        add(new MoreModules.Spider());
        add(new MoreModules.LongJump());
        add(new MoreModules.BunnyHop());
        add(new MoreModules.FastFall());
        add(new MoreModules.AirJump());
        add(new MoreModules.WaterSpeed());
        add(new MoreModules.Blink());
        add(new MoreModules.FakeLag());
        add(new MoreModules.Spin());
        add(new MoreModules.Twerk());
        add(new MoreModules.Panic());
        add(new MoreModules.TargetInfo());
        add(new MoreModules.HealthHud());
        add(new MoreModules.HungerHud());
        add(new MoreModules.SessionTimer());
        add(new MoreModules.PlayerCount());
        add(new MoreModules.ChunkCoords());
        add(new MoreModules.NetherCoords());
        add(new MoreModules.LightLevel());
        add(new MoreModules.HeldItem());
        add(new MoreModules.LookingAt());
        add(new MoreModules.YawPitch());
        add(new MoreModules.EntityCount());
        add(new MoreModules.ModuleList());
        add(new MoreModules.SelfTest());
        add(new MoreModules.Strafe());
        add(new MoreModules.Bounce());
        add(new MoreModules.LowHop());
        add(new MoreModules.Sink());
        add(new MoreModules.AutoStrafe());
        add(new MoreModules.AutoRun());
        add(new MoreModules.HoldAttack());
        add(new MoreModules.HoldUse());
        add(new MoreModules.Derp());
        add(new MoreModules.HeadBang());
        add(new MoreModules.PitchLock());
        add(new MoreModules.YawSnap());
        add(new MoreModules.Altitude());
        add(new MoreModules.VerticalSpeed());
        add(new MoreModules.FallDistance());
        add(new MoreModules.SprintStatus());
        add(new MoreModules.OnGround());
        add(new MoreModules.DateHud());
        add(new MoreModules.WeatherHud());
        add(new MoreModules.WorldTime());
        add(new MoreModules.XpLevel());
        add(new MoreModules.AirHud());
        add(new MoreModules.BlockPosHud());
        // Faza 2 (PvP, ruch, narzedzia, HUD)
        add(new MoreModules2.AimAssist());
        add(new MoreModules2.MobAura());
        add(new MoreModules2.SwingSpam());
        add(new MoreModules2.AntiVoid());
        add(new MoreModules2.ElytraBoost());
        add(new MoreModules2.AutoSwim());
        add(new MoreModules2.HoldJump());
        add(new MoreModules2.FastLadder());
        add(new MoreModules2.VehicleSpeed());
        add(new MoreModules2.AirBrake());
        add(new MoreModules2.MoonJump());
        add(new MoreModules2.CircleWalk());
        add(new MoreModules2.Wiggle());
        add(new MoreModules2.AutoBack());
        add(new MoreModules2.AutoEatHold());
        add(new MoreModules2.RenderDistance());
        add(new MoreModules2.FpsUnlock());
        add(new MoreModules2.NearbyPlayers());
        add(new MoreModules2.PlayersInRange());
        add(new MoreModules2.MobCount());
        add(new MoreModules2.ItemCount());
        add(new MoreModules2.ToolDurability());
        add(new MoreModules2.OffhandItem());
        add(new MoreModules2.CpuInfo());
        add(new MoreModules2.JavaVersion());
        add(new MoreModules2.Resolution());
        add(new MoreModules2.GuiScale());
        add(new MoreModules2.ViewDistanceHud());
        add(new MoreModules2.FovHud());
        add(new MoreModules2.DimensionHud());
        add(new MoreModules2.TargetedEntity());
        add(new MoreModules2.FlySpeedHud());
        add(new MoreModules2.LowHpWarning());
        add(new MoreModules2.HungerWarning());
        add(new MoreModules2.InventoryFull());
        add(new MoreModules2.AfkTimer());
        add(new MoreModules2.DistanceTraveled());
        add(new MoreModules2.JumpCounter());
        add(new MoreModules2.TopSpeed());
        add(new MoreModules2.OriginDistance());
        add(new MoreModules2.ArmorPoints());
        add(new MoreModules2.Absorption());
        add(new MoreModules2.Saturation());
        add(new MoreModules2.FireStatus());
        add(new MoreModules2.Heading());
        add(new MoreModules2.SpawnWarning());
        add(new MoreModules2.NightTimer());
        add(new MoreModules2.WorldTicks());
        add(new MoreModules2.DayProgress());
        add(new MoreModules2.SneakStatus());
        // Faza 3 (liczniki, alerty, ESP, ruch)
        add(new MoreModules3.GappleCount());
        add(new MoreModules3.PearlCount());
        add(new MoreModules3.ArrowCount());
        add(new MoreModules3.XpBottleCount());
        add(new MoreModules3.CrystalCount());
        add(new MoreModules3.ObsidianCount());
        add(new MoreModules3.FireworkCount());
        add(new MoreModules3.Valuables());
        add(new MoreModules3.SkyLight());
        add(new MoreModules3.BlockLight());
        add(new MoreModules3.TripDistance());
        add(new MoreModules3.MaxHeight());
        add(new MoreModules3.Airtime());
        add(new MoreModules3.HealthPercent());
        add(new MoreModules3.HealthBar());
        add(new MoreModules3.HungerBar());
        add(new MoreModules3.ArmorBar());
        add(new MoreModules3.XpProgress());
        add(new MoreModules3.TimeOfDay());
        add(new MoreModules3.ProjectileWarning());
        add(new MoreModules3.CreeperAlert());
        add(new MoreModules3.PlayerAlert());
        add(new MoreModules3.TntAlert());
        add(new MoreModules3.ArmorAlert());
        add(new MoreModules3.SpeedKmh());
        add(new MoreModules3.MaxFallSpeed());
        add(new MoreModules3.WorldPlaytime());
        add(new MoreModules3.FpsAverage());
        add(new MoreModules3.Stopwatch());
        add(new MoreModules3.DamageTaken());
        add(new MoreModules3.Waypoint());
        add(new MoreModules3.StackTotal());
        add(new MoreModules3.EmptySlots());
        add(new MoreModules3.NearestMob());
        add(new MoreModules3.NearestItem());
        add(new MoreModules3.BlockBelow());
        add(new MoreModules3.EdgeSneak());
        add(new MoreModules3.Parkour());
        add(new MoreModules3.AutoStep());
        add(new MoreModules3.Dolphin());
        add(new MoreModules3.LavaFloat());
        add(new MoreModules3.LookLock());
        add(new MoreModules3.SpeedCap());
        add(new MoreModules3.SlowWalk());
        add(new MoreModules3.MobEsp());
        add(new MoreModules3.AnimalEsp());
        add(new MoreModules3.VillagerEsp());
        add(new MoreModules3.CreeperEsp());
        add(new MoreModules3.ProjectileEsp());
        add(new MoreModules3.TntEsp());
        // Faza 4 (skanery, ESP, ruch, wskazniki, liczniki)
        add(new MoreModules4.DiamondFinder());
        add(new MoreModules4.GoldFinder());
        add(new MoreModules4.IronFinder());
        add(new MoreModules4.RedstoneFinder());
        add(new MoreModules4.DebrisFinder());
        add(new MoreModules4.EmeraldFinder());
        add(new MoreModules4.LavaScanner());
        add(new MoreModules4.SpawnerDetector());
        add(new MoreModules4.ChestFinder());
        add(new MoreModules4.PortalFinder());
        add(new MoreModules4.OreScanner());
        add(new MoreModules4.ArmorStandEsp());
        add(new MoreModules4.MinecartEsp());
        add(new MoreModules4.EndermanEsp());
        add(new MoreModules4.ZombieEsp());
        add(new MoreModules4.SkeletonEsp());
        add(new MoreModules4.SpiderEsp());
        add(new MoreModules4.SlimeEsp());
        add(new MoreModules4.XpOrbEsp());
        add(new MoreModules4.CrystalEsp());
        add(new MoreModules4.ItemFrameEsp());
        add(new MoreModules4.SpeedBurst());
        add(new MoreModules4.DrunkWalk());
        add(new MoreModules4.Jitter());
        add(new MoreModules4.HoldSprint());
        add(new MoreModules4.HoldSneak());
        add(new MoreModules4.FallDamage());
        add(new MoreModules4.ServerIp());
        add(new MoreModules4.Username());
        add(new MoreModules4.Clock12h());
        add(new MoreModules4.GameUptime());
        add(new MoreModules4.Threads());
        add(new MoreModules4.AvgSpeed());
        add(new MoreModules4.ElytraDurability());
        add(new MoreModules4.OffhandTotem());
        add(new MoreModules4.BlockingHud());
        add(new MoreModules4.SwimmingHud());
        add(new MoreModules4.FlyingHud());
        add(new MoreModules4.CookedBeefCount());
        add(new MoreModules4.BreadCount());
        add(new MoreModules4.WaterBucketCount());
        add(new MoreModules4.LavaBucketCount());
        add(new MoreModules4.TorchCount());
        add(new MoreModules4.CobbleCount());
        add(new MoreModules4.IronCount());
        add(new MoreModules4.GoldCount());
        add(new MoreModules4.CoalCount());
        add(new MoreModules4.RedstoneCount());
        add(new MoreModules4.EnderEyeCount());
        add(new MoreModules4.BoneMealCount());
        load();
    }

    private void add(Module m) { modules.add(m); }

    public List<Module> getAll() { return modules; }

    public List<Module> get(String page, String group) {
        List<Module> out = new ArrayList<>();
        for (Module m : modules) if (m.page.equals(page) && m.group.equals(group)) out.add(m);
        return out;
    }

    public float value(String name, int idx) {
        for (Module m : modules) if (m.name.equals(name) && m.settings.size() > idx) return m.settings.get(idx).value;
        return 0f;
    }

    public boolean isOn(String name) {
        for (Module m : modules) if (m.name.equals(name)) return m.isEnabled();
        return false;
    }

    /* ---------- zapis stanu modulow ---------- */

    private Path file() { return FabricLoader.getInstance().getConfigDir().resolve("elevenclients-modules.properties"); }

    /** Sprawdza przypisane klawisze (co tick): nacisniecie przelacza modul. Ignorowane przy otwartym ekranie. */
    public void pollKeys() {
        MinecraftClient mc = MinecraftClient.getInstance();
        boolean active = mc.getWindow() != null && mc.world != null && mc.currentScreen == null;
        for (Module m : modules) {
            if (m.key < 0) continue;
            boolean down = active && GLFW.glfwGetKey(mc.getWindow().getHandle(), m.key) == GLFW.GLFW_PRESS;
            if (down && !m.keyDown) m.toggle();
            m.keyDown = down;
        }
    }

    private void load() {
        try {
            Path p = file();
            if (!Files.exists(p)) return;
            Properties pr = new Properties();
            try (InputStream in = Files.newInputStream(p)) { pr.load(in); }
            for (Module m : modules) {
                String en = pr.getProperty(m.name);
                if (en != null) m.setEnabled(Boolean.parseBoolean(en));
                for (Module.Setting s : m.settings) {
                    String v = pr.getProperty(m.name + "." + s.label);
                    if (v != null) s.value = Float.parseFloat(v);
                }
                String kv = pr.getProperty(m.name + ".key");
                if (kv != null) m.key = Integer.parseInt(kv);
            }
        } catch (Exception ignored) { }
    }

    public void save() {
        try {
            Properties pr = new Properties();
            for (Module m : modules) {
                pr.setProperty(m.name, Boolean.toString(m.isEnabled() && !m.temp));
                for (Module.Setting s : m.settings) pr.setProperty(m.name + "." + s.label, Float.toString(s.value));
                if (m.key >= 0) pr.setProperty(m.name + ".key", Integer.toString(m.key));
            }
            try (OutputStream out = Files.newOutputStream(file())) { pr.store(out, "ElevenClients modules"); }
        } catch (Exception ignored) { }
    }
}
