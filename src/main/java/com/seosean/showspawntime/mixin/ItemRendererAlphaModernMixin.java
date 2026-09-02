package com.seosean.showspawntime.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.seosean.showspawntime.PlayerRenderAlpha;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemFeatureRenderer.class)
public abstract class ItemRendererAlphaModernMixin {
    @ModifyReturnValue(method = "getLayerColorSafe([II)I", at = @At("RETURN"))
    private static int showspawntime$tintAlpha(int color, int[] colors) {
        return PlayerRenderAlpha.multiplyArgbAlpha(color, PlayerRenderAlpha.itemAlpha(colors));
    }

    @ModifyReturnValue(method = "getLayerColorSafe([ILnet/minecraft/client/resources/model/geometry/BakedQuad$MaterialInfo;)I", at = @At("RETURN"))
    private static int showspawntime$materialTintAlpha(int color, int[] colors) {
        return PlayerRenderAlpha.multiplyArgbAlpha(color, PlayerRenderAlpha.itemAlpha(colors));
    }
}
