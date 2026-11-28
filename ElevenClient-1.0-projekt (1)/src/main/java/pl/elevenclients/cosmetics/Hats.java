package pl.elevenclients.cosmetics;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import pl.elevenclients.ElevenClients;
import pl.elevenclients.config.ElevenConfig;

/** Czapki: blok narysowany na glowie lokalnego gracza (widoczny w widoku z trzeciej osoby, F5). */
public final class Hats {
    public static final String[] NAMES = {
            "Brak", "Dynia", "Dynia \u015bwiec\u0105ca", "Zwyk\u0142a dynia", "Arbuz", "TNT",
            "Siano", "Z\u0142oty blok", "Diament", "Szmaragd", "B\u0142\u0119kitny l\u00f3d", "Obsydian"
    };
    /** Kolory podgladu w menu (RGB). */
    public static final int[] COLORS = {
            0x3A3A44, 0xE98B1B, 0xE98B1B, 0xD9801A, 0x7BAA2E, 0xC8302A,
            0xC9A227, 0xF8D44C, 0x4EE0D0, 0x2ED06E, 0x7FB6F5, 0x2A1B45
    };
    /** 1 = nakladana na cala glowe (dynie, arbuz), 0 = siedzi na czubku glowy. */
    private static final boolean[] COVER = {false, true, true, true, true, false, false, false, false, false, false, false};
    private static final Block[] BLOCKS = {
            null, Blocks.CARVED_PUMPKIN, Blocks.JACK_O_LANTERN, Blocks.PUMPKIN, Blocks.MELON, Blocks.TNT,
            Blocks.HAY_BLOCK, Blocks.GOLD_BLOCK, Blocks.DIAMOND_BLOCK, Blocks.EMERALD_BLOCK, Blocks.BLUE_ICE, Blocks.OBSIDIAN
    };

    private Hats() {}

    public static void init() {
        WorldRenderEvents.AFTER_ENTITIES.register(Hats::render);
    }

    private static void render(WorldRenderContext ctx) {
        try {
            int id = ElevenConfig.cosHat;
            if (id <= 0 || id >= BLOCKS.length) return;
            MinecraftClient mc = MinecraftClient.getInstance();
            var p = mc.player;
            if (p == null || mc.options.getPerspective().isFirstPerson()) return;
            MatrixStack ms = ctx.matrixStack();
            VertexConsumerProvider vc = ctx.consumers();
            if (ms == null || vc == null) return;

            float td = mc.getRenderTickCounter().getTickDelta(false);
            Vec3d eye = p.getCameraPosVec(td).subtract(ctx.camera().getPos());
            float yaw = MathHelper.lerpAngleDegrees(td, p.prevHeadYaw, p.headYaw);
            float pitch = MathHelper.lerp(td, p.prevPitch, p.getPitch());
            boolean cover = COVER[id];
            float size = (cover ? 0.62f : 0.42f) * ElevenConfig.hatScale;

            ms.push();
            ms.translate(eye.x, eye.y, eye.z);
            ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180f - yaw));
            ms.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-pitch));
            if (!cover) ms.translate(0, 0.25f + 0.02f, 0);
            ms.scale(size, size, size);
            ms.translate(-0.5f, cover ? -0.5f : 0f, -0.5f);
            mc.getBlockRenderManager().renderBlockAsEntity(BLOCKS[id].getDefaultState(), ms, vc,
                    LightmapTextureManager.MAX_LIGHT_COORDINATE, OverlayTexture.DEFAULT_UV);
            ms.pop();
        } catch (Throwable t) {
            ElevenClients.LOGGER.warn("Hats: {}", t.toString());
        }
    }
}
