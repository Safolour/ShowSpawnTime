package com.seosean.showspawntime.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.seosean.showspawntime.PlayerAlphaBuffers;
import com.seosean.showspawntime.PlayerRenderAlpha;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.FlameFeatureRenderer;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(FlameFeatureRenderer.class)
public abstract class FireCommandRendererAlphaModernMixin {
    @WrapMethod(method = "renderFlame")
    private void showspawntime$renderFlame(PoseStack.Pose pose, MultiBufferSource buffers,
                                           EntityRenderState state, Quaternionf rotation,
                                           AtlasManager atlases, Operation<Void> original) {
        float alpha = PlayerRenderAlpha.fireAlpha(state);
        if (alpha <= 0.0F) {
            return;
        }
        original.call(pose, PlayerAlphaBuffers.wrap(buffers, alpha), state, rotation, atlases);
    }
}
