package pl.elevenclients;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import pl.elevenclients.config.ElevenConfig;
import pl.elevenclients.gui.ModsHubScreen;
import pl.elevenclients.module.Hud;
import pl.elevenclients.module.Module;
import pl.elevenclients.module.ModuleManager;

public class ElevenClients implements ClientModInitializer {
    public static final String NAME = "ElevenClient";
    public static final String VERSION = "1.0";
    public static final Logger LOGGER = LoggerFactory.getLogger(NAME);
    public static ModuleManager modules;

    private static KeyBinding openGui, openControl;

    @Override
    public void onInitializeClient() {
        ElevenConfig.load();
        modules = new ModuleManager();
        pl.elevenclients.cosmetics.Hats.init();

        openGui = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.elevenclients.gui", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, "category.elevenclients"));

        openControl = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.elevenclients.control", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_SEMICOLON, "category.elevenclients"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            modules.pollKeys();
            while (openControl.wasPressed()) {
                client.setScreen(new pl.elevenclients.gui.PlayerControlScreen(client.currentScreen));
            }
            while (openGui.wasPressed()) {
                client.setScreen(new ModsHubScreen(client.currentScreen));
            }
            for (Module m : modules.getAll()) {
                if (m.isEnabled()) {
                    try { m.onTick(); } catch (Throwable t) { fail(m, t); }
                }
            }
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(c -> { modules.save(); ElevenConfig.save(); });

        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden) return;
            Hud.begin();
            pl.elevenclients.module.Notify.render(ctx);
            for (Module m : modules.getAll()) {
                if (m.isEnabled()) {
                    try { m.onRender(ctx); } catch (Throwable t) { fail(m, t); }
                }
            }
        });
    }

    private static final java.util.Set<String> failed = new java.util.HashSet<>();

    /** Loguje blad modulu raz i wylacza go, zeby nie spamowal ani nie psul gry. */
    private static void fail(Module m, Throwable t) {
        if (failed.add(m.name)) {
            LOGGER.error("Modul {} zglosil blad i zostal wylaczony", m.name, t);
            try {
                java.nio.file.Path f = net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("elevenclients-errors.log");
                StringBuilder sb = new StringBuilder(java.time.LocalDateTime.now() + "  " + m.name + "  " + t + "\n");
                for (StackTraceElement e : t.getStackTrace()) {
                    sb.append("    at ").append(e).append('\n');
                    if (sb.length() > 1800) break;
                }
                java.nio.file.Files.writeString(f, sb.toString(), java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
            } catch (Throwable ignored) { }
        }
        m.setEnabled(false);
    }
}
