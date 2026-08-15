package com.seosean.showspawntime.mixin;

import com.seosean.showspawntime.PowerupManager;
import com.seosean.showspawntime.ShowSpawnTimeClient;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.entity.ItemEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public abstract class ItemEntityRendererMixin {
    @Inject(
            method = "updateRenderState(Lnet/minecraft/entity/ItemEntity;Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;F)V",
            at = @At("TAIL")
    )
    private void showspawntime$updatePowerupLabel(ItemEntity entity, ItemEntityRenderState state,
                                                   float tickProgress, CallbackInfo ci) {
        Text debugKeys = ShowSpawnTimeClient.POWERUPS.debugTranslationKeys(entity);
        if (debugKeys != null) {
            state.displayName = debugKeys;
            return;
        }
        PowerupManager.ActivePowerup powerup = ShowSpawnTimeClient.POWERUPS.find(entity);
        if (powerup != null) {
            state.displayName = powerup.countdownName();
        }
    }
}
