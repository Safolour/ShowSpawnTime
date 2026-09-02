package com.seosean.showspawntime;

import net.minecraft.client.renderer.MultiBufferSource;

public final class PlayerAlphaBuffers {
    private PlayerAlphaBuffers() {
    }

    public static MultiBufferSource wrap(MultiBufferSource delegate, float alpha) {
        float clampedAlpha = PlayerRenderAlpha.clamp(alpha);
        return clampedAlpha >= 1.0F ? delegate
                : renderType -> PlayerAlphaVertexConsumers.wrap(
                        delegate.getBuffer(ModernPlayerAlphaRenderLayer.fire(renderType)), clampedAlpha);
    }
}
