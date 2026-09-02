package com.seosean.showspawntime.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.seosean.showspawntime.PlayerRenderAlpha;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderManagerFireModernMixin {
    @WrapOperation(method = "submit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitFlame(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lorg/joml/Quaternionf;)V"))
    private void showspawntime$submitFire(SubmitNodeCollector queue, PoseStack matrices,
                                           EntityRenderState state, Quaternionf rotation,
                                           Operation<Void> original) {
        float alpha = PlayerRenderAlpha.fromState(state);
        if (alpha > 0.0F) {
            PlayerRenderAlpha.captureFireAlpha(state, alpha);
            original.call(queue, matrices, state, rotation);
        }
    }
}
