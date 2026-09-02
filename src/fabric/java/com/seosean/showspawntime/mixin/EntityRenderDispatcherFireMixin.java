package com.seosean.showspawntime.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.seosean.showspawntime.PlayerAlphaRenderLayer;
import com.seosean.showspawntime.PlayerAlphaVertexConsumers;
import com.seosean.showspawntime.PlayerRenderAlpha;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherFireMixin {
    @WrapMethod(method = "renderFire(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/client/render/entity/state/EntityRenderState;Lorg/joml/Quaternionf;)V")
    private void showspawntime$renderFire(MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                                          EntityRenderState state, Quaternionf rotation,
                                          Operation<Void> original) {
        float alpha = PlayerRenderAlpha.fromState(state);
        if (alpha <= 0.0F) {
            return;
        }
        original.call(matrices, PlayerAlphaVertexConsumers.wrap(vertexConsumers, alpha,
                PlayerAlphaRenderLayer::fire), state, rotation);
    }
}
