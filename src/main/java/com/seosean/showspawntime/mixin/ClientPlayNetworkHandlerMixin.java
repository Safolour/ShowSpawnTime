package com.seosean.showspawntime.mixin;

import com.seosean.showspawntime.ShowSpawnTimeClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPlayNetworkHandlerMixin {
    @Inject(method = "handleSoundEvent", at = @At("HEAD"))
    private void showspawntime$playSound(ClientboundSoundPacket packet, CallbackInfo ci) {
        showspawntime$handleSound(packet.getSound().value().location().toString(), packet.getPitch());
    }

    @Inject(method = "handleSoundEntityEvent", at = @At("HEAD"))
    private void showspawntime$playSoundFromEntity(ClientboundSoundEntityPacket packet, CallbackInfo ci) {
        showspawntime$handleSound(packet.getSound().value().location().toString(), packet.getPitch());
    }

    private static void showspawntime$handleSound(String sound, float pitch) {
        Minecraft.getInstance().execute(() -> ShowSpawnTimeClient.STATE.onSound(sound, pitch));
    }
}
