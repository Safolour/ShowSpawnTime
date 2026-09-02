package com.seosean.showspawntime.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.seosean.showspawntime.PlayerAlphaRenderLayer;
import com.seosean.showspawntime.PlayerAlphaVertexConsumers;
import com.seosean.showspawntime.PlayerRenderAlpha;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.Inject;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @WrapMethod(method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V")
    private void showspawntime$withPlayerAlpha(LivingEntityRenderState state, MatrixStack matrices,
                                               VertexConsumerProvider vertexConsumers, int light,
                                               Operation<Void> original) {
        try (PlayerRenderAlpha.Scope ignored = PlayerRenderAlpha.push(PlayerRenderAlpha.fromState(state))) {
            original.call(state, matrices, vertexConsumers, light);
        }
    }

    @Inject(method = "shouldRenderFeatures(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;)Z",
            at = @At("HEAD"), cancellable = true)
    private void showspawntime$hideFeatures(LivingEntityRenderState state,
                                            CallbackInfoReturnable<Boolean> cir) {
        if (PlayerRenderAlpha.fullyHidden(state)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "getRenderLayer(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;ZZZ)Lnet/minecraft/client/render/RenderLayer;",
            at = @At("RETURN"), cancellable = true)
    private void showspawntime$hideFullyHiddenBody(LivingEntityRenderState state, boolean showBody,
                                                   boolean translucent, boolean showOutline,
                                                   CallbackInfoReturnable<RenderLayer> cir) {
        if (PlayerRenderAlpha.fullyHidden(state) && !showOutline) {
            cir.setReturnValue(null);
        }
    }

    @WrapOperation(
            method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/feature/FeatureRenderer;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/client/render/entity/state/EntityRenderState;FF)V")
    )
    private void showspawntime$renderFeature(FeatureRenderer<?, ?> feature, MatrixStack matrices,
                                             VertexConsumerProvider vertexConsumers, int light,
                                             EntityRenderState state, float limbAngle, float limbDistance,
                                             Operation<Void> original) {
        float alpha = PlayerRenderAlpha.fromState(state);
        if (alpha <= 0.0F) {
            return;
        }
        original.call(feature, matrices, PlayerAlphaVertexConsumers.wrap(vertexConsumers, alpha,
                        PlayerAlphaRenderLayer::translucent),
                light, state, limbAngle, limbDistance);
    }

    @WrapOperation(
            method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/VertexConsumerProvider;getBuffer(Lnet/minecraft/client/render/RenderLayer;)Lnet/minecraft/client/render/VertexConsumer;")
    )
    private net.minecraft.client.render.VertexConsumer showspawntime$useTranslucentBody(
            VertexConsumerProvider provider, RenderLayer layer,
            Operation<net.minecraft.client.render.VertexConsumer> original) {
        return original.call(provider, PlayerRenderAlpha.active()
                ? PlayerAlphaRenderLayer.translucent(layer) : layer);
    }

    @ModifyArg(
            method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/model/EntityModel;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;III)V"),
            index = 4
    )
    private int showspawntime$applyBodyAlpha(int color) {
        return PlayerRenderAlpha.multiplyArgbAlpha(color, PlayerRenderAlpha.current());
    }
}
