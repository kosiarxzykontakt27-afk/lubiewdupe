package pl.elevenclients.mixin;

import net.minecraft.client.network.ClientCommonNetworkHandler;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.elevenclients.module.PacketGate;

/** Przechwytuje pakiety ruchu dla AirStuck / Blink / FakeLag (sendPacket jest w klasie nadrzednej od 1.20.2). */
@Mixin(ClientCommonNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin {
    @Inject(method = "sendPacket", at = @At("HEAD"), cancellable = true, require = 0)
    private void elevenclients$gate(Packet<?> packet, CallbackInfo ci) {
        if (PacketGate.flushing || !(packet instanceof PlayerMoveC2SPacket)) return;
        if (PacketGate.drop) {
            // AirStuck: blokujemy tylko pakiety zmieniajace pozycje; obrot i reszta (bicie, stawianie blokow) leci normalnie
            if (((PlayerMoveC2SPacket) packet).changesPosition()) ci.cancel();
        } else if (PacketGate.hold) {
            PacketGate.queue.add(packet);
            ci.cancel();
        }
    }
}
