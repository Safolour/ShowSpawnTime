package com.seosean.showspawntime.mixin;

import com.seosean.showspawntime.PlayerRenderStateAlpha;
import com.seosean.showspawntime.ShowSpawnTimeClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public abstract class PlayerEntityRendererModernMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
            at = @At("TAIL"))
    private void showspawntime$updateRenderState(Avatar player, AvatarRenderState state,
                                                   float tickProgress, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        float alpha = client.player == null ? 1.0F : ShowSpawnTimeClient.playerAlpha(
                ShowSpawnTimeClient.CONFIG.playerInvisible, player == client.player, player.isSleeping(),
                player.getMaxHealth(), client.player.distanceTo(player));
        ((PlayerRenderStateAlpha) state).showspawntime$setAlpha(alpha);
    }
}
