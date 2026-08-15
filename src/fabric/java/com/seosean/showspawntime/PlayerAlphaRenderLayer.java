package com.seosean.showspawntime;

import com.seosean.showspawntime.mixin.RenderLayerMultiPhaseAccessor;
import com.seosean.showspawntime.mixin.RenderLayerParametersAccessor;
import com.seosean.showspawntime.mixin.RenderPhaseTextureAccessor;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderPhase;
import net.minecraft.util.Identifier;

import java.util.IdentityHashMap;
import java.util.Map;

public final class PlayerAlphaRenderLayer {
    private static final Map<RenderLayer, RenderLayer> CACHE = new IdentityHashMap<>();
    private PlayerAlphaRenderLayer() {
    }

    public static RenderLayer translucent(RenderLayer layer) {
        if (layer == null || layer.isTranslucent() || layer.isOutline()) {
            return layer;
        }
        RenderLayer cached = CACHE.get(layer);
        if (cached != null) {
            return cached;
        }
        String name = layer.toString().toLowerCase();
        RenderLayer translucent = layer;
        if (!name.contains("glint") && layer instanceof RenderLayer.MultiPhase multiPhase) {
            RenderPhase.TextureBase texture = ((RenderLayerParametersAccessor) (Object)
                    ((RenderLayerMultiPhaseAccessor) (Object) multiPhase).showspawntime$getPhases())
                    .showspawntime$getTexture();
            Identifier id = ((RenderPhaseTextureAccessor) texture).showspawntime$getId().orElse(null);
            if (id != null) {
                translucent = name.contains("armor")
                        ? RenderLayer.createArmorTranslucent(id)
                        : RenderLayer.getEntityTranslucent(id);
            }
        }
        CACHE.put(layer, translucent);
        return translucent;
    }
}
