package pl.elevenclients.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.elevenclients.gui.Draw;

/** Wszystkie zwykle przyciski w menu przed gra: szklany styl z lobby i plynny, jasny hover. */
@Mixin(PressableWidget.class)
public abstract class PressableWidgetMixin extends ClickableWidget {
    @Unique private float elevenclients$hv;
    @Unique private long elevenclients$last;

    protected PressableWidgetMixin(int x, int y, int width, int height, Text message) {
        super(x, y, width, height, message);
    }

    @Inject(method = "renderWidget", at = @At("HEAD"), cancellable = true, require = 0)
    private void elevenclients$glass(DrawContext c, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world != null) return;

        long n = System.nanoTime();
        float dt = elevenclients$last == 0 ? 0.016f : Math.min(0.1f, (n - elevenclients$last) / 1e9f);
        elevenclients$last = n;
        boolean hov = this.isHovered() && this.active;
        elevenclients$hv += ((hov ? 1f : 0f) - elevenclients$hv) * Math.min(1f, dt * 14f);
        float k = elevenclients$hv;
        float a = this.active ? 1f : 0.45f;

        int x = this.getX(), y = this.getY(), w = this.getWidth(), h = this.getHeight();
        int r = Math.max(2, Math.min(6, h / 3));
        Draw.glass(c, x, y, x + w, y + h, r,
                Draw.fade(Draw.lerpColor(0x40000000, 0x6EF0F0F6, k), a),
                Draw.fade(Draw.lerpColor(0xA0B8B8C2, 0xFFFFFFFF, k), a));
        Draw.glass(c, x + 1, y + 1, x + w - 1, y + h - 1, Math.max(1, r - 1), 0, Draw.fade(0x55000000, a));

        TextRenderer tr = mc.textRenderer;
        int color = Draw.fade(Draw.lerpColor(0xFFD8D8DE, 0xFF111116, k), a);
        Text msg = this.getMessage();
        int tw = tr.getWidth(msg);
        int ty = y + (h - 8) / 2;
        if (tw <= w - 8) {
            c.drawText(tr, msg, x + (w - tw) / 2, ty, color, false);
        } else {
            String s = tr.trimToWidth(msg.getString(), w - 14) + "\u2026";
            c.drawText(tr, s, x + (w - tr.getWidth(s)) / 2, ty, color, false);
        }
        ci.cancel();
    }
}
