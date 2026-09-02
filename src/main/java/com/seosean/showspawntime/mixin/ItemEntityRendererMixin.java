package com.seosean.showspawntime.mixin;

import com.seosean.showspawntime.PowerupManager;
import com.seosean.showspawntime.ShowSpawnTimeClient;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public abstract class ItemEntityRendererMixin {
    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/item/ItemEntity;Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;F)V",
            at = @At("TAIL")
    )
    private void showspawntime$updatePowerupLabel(ItemEntity entity, ItemEntityRenderState state,
                                                   float tickProgress, CallbackInfo ci) {
        Component debugKeys = ShowSpawnTimeClient.POWERUPS.debugTranslationKeys(entity);
        if (debugKeys != null) {
            state.nameTag = debugKeys;
            return;
        }
        PowerupManager.ActivePowerup powerup = ShowSpawnTimeClient.POWERUPS.find(entity);
        if (powerup != null) {
            state.nameTag = powerup.countdownName();
        }
    }
}
