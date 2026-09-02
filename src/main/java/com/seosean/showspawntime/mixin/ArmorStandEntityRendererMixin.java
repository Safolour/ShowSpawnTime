package com.seosean.showspawntime.mixin;

import com.seosean.showspawntime.PowerupManager;
import com.seosean.showspawntime.ShowSpawnTimeClient;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.world.entity.decoration.ArmorStand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ArmorStandRenderer.class)
public abstract class ArmorStandEntityRendererMixin {
    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/decoration/ArmorStand;Lnet/minecraft/client/renderer/entity/state/ArmorStandRenderState;F)V",
            at = @At("TAIL")
    )
    private void showspawntime$updatePowerupLabel(ArmorStand entity, ArmorStandRenderState state,
                                                   float tickProgress, CallbackInfo ci) {
        PowerupManager.ActivePowerup powerup = ShowSpawnTimeClient.POWERUPS.find(entity);
        if (powerup != null) {
            state.nameTag = powerup.countdownName();
        }
    }
}
