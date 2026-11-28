package pl.elevenclients.gui;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Sterowanie aplikacja Spotify (Windows) bez kluczy API.
 * Jeden staly proces PowerShell (zamiast nowego co kilka sekund) obsluguje:
 * - odczyt tytulu okna Spotify ("Wykonawca - Utwor"),
 * - prawdziwe klawisze multimedialne (play/pauza/nastepny/poprzedni) przez keybd_event,
 * - otwieranie wyszukiwania i linkow (schemat spotify:).
 */
public final class SpotifyControl {
    public static volatile String nowPlaying = "";
    public static volatile String status = "";
    /** Czy proces Spotify jest uruchomiony (z ostatniego odczytu). */
    public static volatile boolean running;
    private static long last;
    private static final boolean WIN = System.getProperty("os.name", "").toLowerCase().contains("win");

    private static Process worker;
    private static BufferedWriter in;
    private static boolean hook;

    private SpotifyControl() {}

    public static boolean supported() { return WIN; }

    private static synchronized boolean ensureWorker() {
        if (!WIN) return false;
        if (worker != null && worker.isAlive()) return true;
        try {
            final Process w = new ProcessBuilder("powershell", "-NoProfile", "-NoLogo", "-NonInteractive", "-Command", "-")
                    .redirectErrorStream(true).start();
            worker = w;
            in = new BufferedWriter(new OutputStreamWriter(w.getOutputStream(), StandardCharsets.UTF_8));
            Thread rd = new Thread(() -> {
                try (BufferedReader br = new BufferedReader(new InputStreamReader(w.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        if (!line.startsWith("NP|")) continue;
                        String[] p = line.split("\\|", 3);
                        if (p.length < 3) continue;
                        running = !p[1].trim().equals("0");
                        String t = p[2].trim();
                        nowPlaying = (t.contains(" - ") && !t.startsWith("Spotify")) ? t : "";
                    }
                } catch (Throwable ignored) { }
            }, "ElevenClient-Spotify-reader");
            rd.setDaemon(true);
            rd.start();
            if (!hook) {
                hook = true;
                Runtime.getRuntime().addShutdownHook(new Thread(() -> { try { if (worker != null) worker.destroy(); } catch (Throwable ignored) { } }));
            }
            // inicjalizacja: UTF-8 i definicja klawisza multimedialnego
            writeRaw("[Console]::OutputEncoding=[Text.Encoding]::UTF8");
            writeRaw("Add-Type -TypeDefinition 'using System;using System.Runtime.InteropServices;public class K{[DllImport(\"user32.dll\")]public static extern void keybd_event(byte b,byte s,uint f,UIntPtr e);}'");
            return true;
        } catch (Throwable t) {
            worker = null;
            return false;
        }
    }

    private static void writeRaw(String line) throws Exception {
        in.write(line);
        in.write("\r\n");
        in.flush();
    }

    private static synchronized void send(String line) {
        if (!ensureWorker()) { status = "Nie uda\u0142o si\u0119 uruchomi\u0107 PowerShell"; return; }
        try {
            writeRaw(line);
        } catch (Throwable t) {
            try { worker.destroy(); } catch (Throwable ignored) { }
            worker = null;
        }
    }

    /** Odswieza "co gra" (maks. co 4 s; zapytanie idzie do stalego procesu, wiec nic nie laguje). */
    public static void poll() {
        long now = System.currentTimeMillis();
        if (!WIN || now - last < 4000) return;
        last = now;
        send("$p=@(Get-Process Spotify -ErrorAction SilentlyContinue);"
                + "$t=($p|Where-Object{$_.MainWindowTitle}|Select-Object -First 1 -ExpandProperty MainWindowTitle);"
                + "Write-Output ('NP|'+$p.Count+'|'+$t)");
    }

    private static void mediaKey(int vk) {
        if (!WIN) { status = "Sterowanie dzia\u0142a na Windows"; return; }
        send("[K]::keybd_event(" + vk + ",0,0,[UIntPtr]::Zero);[K]::keybd_event(" + vk + ",0,2,[UIntPtr]::Zero)");
        last = 0; // szybciej odswiez tytul
    }

    public static void playPause() { mediaKey(179); }
    public static void next() { mediaKey(176); }
    public static void previous() { mediaKey(177); }

    private static void run(String... cmd) {
        Thread t = new Thread(() -> {
            try { new ProcessBuilder(cmd).start(); } catch (Throwable ignored) { }
        }, "ElevenClient-Spotify-cmd");
        t.setDaemon(true);
        t.start();
    }

    private static void openUri(String uri) {
        String os = System.getProperty("os.name", "").toLowerCase();
        if (WIN) run("rundll32", "url.dll,FileProtocolHandler", uri);
        else if (os.contains("mac")) run("open", uri);
        else run("xdg-open", uri);
    }

    /** Uruchamia aplikacje Spotify. */
    public static void openApp() {
        openUri("spotify:");
        status = "Uruchamiam Spotify...";
    }

    /** Otwiera wyszukiwanie w aplikacji Spotify - wynik wybierasz i odpalasz juz w Spotify. */
    public static void search(String query) {
        String q = query == null ? "" : query.trim();
        if (q.isEmpty()) { status = "Wpisz nazw\u0119 utworu lub wykonawcy"; return; }
        String enc = java.net.URLEncoder.encode(q, StandardCharsets.UTF_8).replace("+", "%20");
        openUri("spotify:search:" + enc);
        status = "Szukam w Spotify: " + q;
    }

    /** Odtwarza link ze Spotify (utwor, album, playlista...); zwykly tekst traktuje jako wyszukiwanie. */
    public static void playLink(String raw) {
        String s = raw == null ? "" : raw.trim();
        if (!s.isEmpty() && !s.startsWith("spotify:") && !s.contains("open.spotify.com/")) { search(s); return; }
        String uri = null;
        Matcher m = Pattern.compile("open\\.spotify\\.com/(?:intl-[a-z]+/)?(track|album|playlist|artist|episode|show)/([A-Za-z0-9]+)").matcher(s);
        if (m.find()) uri = "spotify:" + m.group(1) + ":" + m.group(2);
        else if (s.startsWith("spotify:")) uri = s;
        if (uri == null) { status = "To nie jest link ze Spotify"; return; }
        if (!uri.endsWith(":play")) uri += ":play";
        openUri(uri);
        status = "Wysy\u0142am do Spotify...";
    }
}
