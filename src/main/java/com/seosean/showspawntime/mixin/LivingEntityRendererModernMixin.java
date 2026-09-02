package com.seosean.showspawntime.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.seosean.showspawntime.PlayerAlphaCommandQueues;
import com.seosean.showspawntime.PlayerRenderAlpha;
import com.seosean.showspawntime.TranslucentRenderLayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererModernMixin {
    @WrapMethod(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V")
    private void showspawntime$withPlayerAlpha(LivingEntityRenderState state, PoseStack matrices,
                                                SubmitNodeCollector queue, CameraRenderState camera,
                                                Operation<Void> original) {
        try (PlayerRenderAlpha.Scope ignored = PlayerRenderAlpha.push(PlayerRenderAlpha.fromState(state))) {
            original.call(state, matrices, queue, camera);
        }
    }

    @Inject(method = "shouldRenderLayers(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;)Z",
            at = @At("HEAD"), cancellable = true)
    private void showspawntime$hideFeatures(LivingEntityRenderState state,
                                             CallbackInfoReturnable<Boolean> cir) {
        if (PlayerRenderAlpha.fullyHidden(state)) {
            cir.setReturnValue(false);
        }
    }

    @WrapOperation(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/layers/RenderLayer;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/EntityRenderState;FF)V"))
    private void showspawntime$renderFeature(RenderLayer<?, ?> feature, PoseStack matrices,
                                              SubmitNodeCollector queue, int light,
                                              EntityRenderState state, float limbAngle, float limbDistance,
                                              Operation<Void> original) {
        float alpha = PlayerRenderAlpha.fromState(state);
        if (alpha > 0.0F) {
            original.call(feature, matrices, PlayerAlphaCommandQueues.wrap(queue, alpha),
                    light, state, limbAngle, limbDistance);
        }
    }

    @Inject(method = "getRenderType(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;ZZZ)Lnet/minecraft/client/renderer/rendertype/RenderType;",
            at = @At("RETURN"), cancellable = true)
    private void showspawntime$useTranslucentLayer(LivingEntityRenderState state, boolean showBody,
                                                     boolean translucent, boolean showOutline,
                                                     CallbackInfoReturnable<RenderType> cir) {
        float alpha = PlayerRenderAlpha.fromState(state);
        if (alpha <= 0.0F && !showOutline) {
            cir.setReturnValue(null);
        } else if (alpha < 1.0F && !showOutline && cir.getReturnValue() != null) {
            cir.setReturnValue(TranslucentRenderLayer.forTexture(
                    ((LivingEntityRenderer) (Object) this).getTextureLocation(state)));
        }
    }

    @Inject(method = "getModelTint(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;)I",
            at = @At("RETURN"), cancellable = true)
    private void showspawntime$applyAlpha(LivingEntityRenderState state,
                                            CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(PlayerRenderAlpha.multiplyArgbAlpha(
                cir.getReturnValue(), PlayerRenderAlpha.fromState(state)));
    }
}
