package pl.elevenclients.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.Packet;

import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Bramka pakietow ruchu klienta. hold = wstrzymaj w kolejce (Blink/FakeLag), drop = odrzucaj (AirStuck).
 * Sterowana z modulow, a pakiety przechwytuje ClientPlayNetworkHandlerMixin.
 */
public final class PacketGate {
    public static volatile boolean hold, drop, flushing;
    public static final ConcurrentLinkedQueue<Packet<?>> queue = new ConcurrentLinkedQueue<>();

    private PacketGate() {}

    /** Wysyla zatrzymane pakiety do serwera (w kolejnosci). */
    public static void flush() {
        var h = MinecraftClient.getInstance().getNetworkHandler();
        flushing = true;
        try {
            Packet<?> p;
            while ((p = queue.poll()) != null) {
                if (h != null) h.sendPacket(p);
            }
        } finally {
            flushing = false;
        }
    }

    /** Czysci stan (np. po wyjsciu ze swiata) bez wysylania czegokolwiek. */
    public static void reset() {
        hold = false;
        drop = false;
        queue.clear();
    }
}
