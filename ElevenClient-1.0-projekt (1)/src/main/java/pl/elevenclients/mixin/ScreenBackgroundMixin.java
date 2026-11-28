package pl.elevenclients.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.elevenclients.gui.AuroraBackground;

/** Menu przed wejsciem do gry (wieloosobowy, jednoosobowy, opcje...) dostaja to samo tlo z zorza co lobby. */
@Mixin(Screen.class)
public abstract class ScreenBackgroundMixin {
    @Unique private static Screen elevenclients$last;
    @Unique private static long elevenclients$since;

    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true, require = 0)
    private void elevenclients$aurora(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (MinecraftClient.getInstance().world != null) return;
        Screen self = (Screen) (Object) this;
        long now = System.nanoTime();
        if (self != elevenclients$last) {
            elevenclients$last = self;
            elevenclients$since = now;
        }
        float p = Math.min(1f, (now - elevenclients$since) / 280e6f);
        float fade = 1f - (1f - p) * (1f - p);
        AuroraBackground.draw(context, self.width, self.height, Util.getMeasuringTimeMs() / 1000f, fade);
        ci.cancel();
    }
}
