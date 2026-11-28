package pl.elevenclients.config;

import net.fabricmc.loader.api.FabricLoader;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class ElevenConfig {
    /** Skala calego GUI klienta (menu glowne, ekran modow itd.). 1.0 = normalna. */
    public static float guiScale = 0.65f;
    /** Kolor akcentu 0xRRGGBB. */
    public static int accent = 0x0EA5E9;
    /** Wybrane niebo tla menu: 0 = biala zorza, 1 = Glacier, 2 = Dusk. */
    public static int sky = 0;
    /** Przesuniecie grup HUD (lewa, prawa, gorny pasek) w pikselach. */
    /** Przezroczystosc tla HUD 0.2..1. */
    public static float hudOpacity = 0.5f;
    /** Powiadomienia "Wlaczono X!". */
    public static boolean notifications = true;
    /** Wybrana czapka (0 = brak) i jej rozmiar. */
    public static int cosHat = 0;
    public static float hatScale = 1.0f;
    public static int hudLX = 0, hudLY = 0, hudRX = 0, hudRY = 0, hudTX = 0, hudTY = 0;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("elevenclients.properties");
    }

    public static void load() {
        try {
            Path p = file();
            if (!Files.exists(p)) { save(); return; }
            Properties pr = new Properties();
            try (InputStream in = Files.newInputStream(p)) { pr.load(in); }
            guiScale = Float.parseFloat(pr.getProperty("guiScale", "0.65"));
            accent = Integer.parseInt(pr.getProperty("accent", "0EA5E9"), 16);
            sky = Math.max(0, Math.min(2, Integer.parseInt(pr.getProperty("sky", "0"))));
            hudOpacity = Math.max(0.2f, Math.min(1f, Float.parseFloat(pr.getProperty("hudOpacity", "0.5"))));
            notifications = Boolean.parseBoolean(pr.getProperty("notifications", "true"));
            cosHat = Integer.parseInt(pr.getProperty("cosHat", "0"));
            hatScale = Math.max(0.5f, Math.min(1.5f, Float.parseFloat(pr.getProperty("hatScale", "1.0"))));
            hudLX = Integer.parseInt(pr.getProperty("hudLX", "0")); hudLY = Integer.parseInt(pr.getProperty("hudLY", "0"));
            hudRX = Integer.parseInt(pr.getProperty("hudRX", "0")); hudRY = Integer.parseInt(pr.getProperty("hudRY", "0"));
            hudTX = Integer.parseInt(pr.getProperty("hudTX", "0")); hudTY = Integer.parseInt(pr.getProperty("hudTY", "0"));
        } catch (Exception ignored) { }
    }

    public static void save() {
        try {
            Properties pr = new Properties();
            pr.setProperty("guiScale", Float.toString(guiScale));
            pr.setProperty("accent", String.format("%06X", accent));
            pr.setProperty("sky", Integer.toString(sky));
            pr.setProperty("hudOpacity", Float.toString(hudOpacity));
            pr.setProperty("notifications", Boolean.toString(notifications));
            pr.setProperty("cosHat", Integer.toString(cosHat));
            pr.setProperty("hatScale", Float.toString(hatScale));
            pr.setProperty("hudLX", Integer.toString(hudLX)); pr.setProperty("hudLY", Integer.toString(hudLY));
            pr.setProperty("hudRX", Integer.toString(hudRX)); pr.setProperty("hudRY", Integer.toString(hudRY));
            pr.setProperty("hudTX", Integer.toString(hudTX)); pr.setProperty("hudTY", Integer.toString(hudTY));
            try (OutputStream out = Files.newOutputStream(file())) { pr.store(out, "ElevenClient"); }
        } catch (Exception ignored) { }
    }
}
