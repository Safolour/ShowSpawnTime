package com.seosean.showspawntime;

import com.seosean.showspawntime.mixin.RenderLayerMultiPhaseAccessor;
import com.seosean.showspawntime.mixin.RenderLayerParametersAccessor;
import com.seosean.showspawntime.mixin.RenderPhaseTextureAccessor;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderPhase;
import net.minecraft.client.texture.SpriteAtlasTexture;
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
        if (!name.contains("glint")) {
            Identifier id = textureId(layer);
            if (id != null) {
                translucent = remap(name, id);
            }
        }
        CACHE.put(layer, translucent);
        return translucent;
    }

    public static RenderLayer fire(RenderLayer layer) {
        if (layer == null || layer.isTranslucent()) {
            return layer;
        }
        Identifier id = textureId(layer);
        if (id == null) {
            id = SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE;
        }
        return RenderLayer.getEntityTranslucent(id);
    }

    private static RenderLayer remap(String name, Identifier id) {
        if (name.contains("armor")) {
            return RenderLayer.createArmorTranslucent(id);
        }
        if (name.contains("item_entity")) {
            return RenderLayer.getItemEntityTranslucentCull(id);
        }
        return RenderLayer.getEntityTranslucent(id);
    }

    private static Identifier textureId(RenderLayer layer) {
        if (!(layer instanceof RenderLayer.MultiPhase multiPhase)) {
            return null;
        }
        try {
            RenderPhase.TextureBase texture = ((RenderLayerParametersAccessor) (Object)
                    ((RenderLayerMultiPhaseAccessor) (Object) multiPhase).showspawntime$getPhases())
                    .showspawntime$getTexture();
            return ((RenderPhaseTextureAccessor) texture).showspawntime$getId().orElse(null);
        } catch (RuntimeException ignored) {
            return null;
        }
    }
}
