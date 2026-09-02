package com.seosean.showspawntime.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.seosean.showspawntime.ModernPlayerAlphaRenderLayer;
import com.seosean.showspawntime.PlayerAlphaVertexConsumers;
import com.seosean.showspawntime.PlayerRenderAlpha;
import net.minecraft.client.renderer.feature.FlameFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FlameFeatureRenderer.class)
public abstract class FireCommandRendererAlphaModernMixin {
    @WrapOperation(
            method = "buildGroup",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/feature/FlameFeatureRenderer;getVertexBuilder(Lnet/minecraft/client/renderer/rendertype/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;"
            )
    )
    private VertexConsumer showspawntime$translucentFire(FlameFeatureRenderer instance, RenderType layer,
                                                         Operation<VertexConsumer> original) {
        return original.call(instance, ModernPlayerAlphaRenderLayer.fire(layer));
    }

    @WrapMethod(method = "prepare")
    private void showspawntime$prepare(FlameFeatureRenderer.Submit submit, VertexConsumer vertices,
                                       TextureAtlasSprite sprite0, TextureAtlasSprite sprite1,
                                       Operation<Void> original) {
        float alpha = PlayerRenderAlpha.fireAlpha(submit.entityRenderState());
        if (alpha <= 0.0F) {
            return;
        }
        original.call(submit, PlayerAlphaVertexConsumers.wrap(vertices, alpha), sprite0, sprite1);
    }
}
