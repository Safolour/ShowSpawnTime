package com.seosean.showspawntime;

import com.seosean.showspawntime.mixin.RenderLayerModernAccessor;
import com.seosean.showspawntime.mixin.RenderSetupModernAccessor;
import com.seosean.showspawntime.mixin.RenderTextureSpecModernAccessor;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public final class ModernPlayerAlphaRenderLayer {
    private static final Map<RenderType, RenderType> CACHE = new IdentityHashMap<>();

    private ModernPlayerAlphaRenderLayer() {
    }

    public static List<BakedQuad> translucentItemQuads(List<?> quads) {
        if (quads == null || quads.isEmpty()) {
            @SuppressWarnings("unchecked")
            List<BakedQuad> original = (List<BakedQuad>) quads;
            return original;
        }
        List<BakedQuad> mapped = new ArrayList<>(quads.size());
        for (Object entry : quads) {
            if (entry instanceof BakedQuad quad) {
                mapped.add(translucentItemQuad(quad));
            }
        }
        return mapped;
    }

    public static RenderType translucent(RenderType layer) {
        if (layer == null || layer.hasBlending() || layer.isOutline()) {
            return layer;
        }
        if (layer == Sheets.cutoutBlockItemSheet()) {
            return Sheets.translucentBlockItemSheet();
        }
        if (layer == Sheets.cutoutItemSheet()) {
            return Sheets.translucentItemSheet();
        }
        RenderType cached = CACHE.get(layer);
        if (cached != null) {
            return cached;
        }
        String name = layer.toString().toLowerCase();
        RenderType translucent = layer;
        if (!name.contains("glint")) {
            Object setup = ((RenderLayerModernAccessor) (Object) layer).showspawntime$getRenderSetup();
            Identifier texture = ((RenderSetupModernAccessor) setup).showspawntime$getTextures().values().stream()
                    .map(value -> ((RenderTextureSpecModernAccessor) value).showspawntime$getLocation())
                    .findFirst().orElse(null);
            if (texture != null) {
                if (name.contains("armor")) {
                    translucent = RenderTypes.armorTranslucent(texture);
                } else if (name.contains("item") && !name.contains("entity")) {
                    translucent = RenderTypes.itemTranslucent(texture);
                } else {
                    translucent = RenderTypes.entityTranslucent(texture);
                }
            }
        }
        CACHE.put(layer, translucent);
        return translucent;
    }

    public static RenderType fire(RenderType layer) {
        if (layer == null || layer.hasBlending()) {
            return layer;
        }
        Identifier texture = textureId(layer);
        if (texture == null) {
            texture = TextureAtlas.LOCATION_BLOCKS;
        }
        return RenderTypes.entityTranslucent(texture);
    }

    private static Identifier textureId(RenderType layer) {
        try {
            Object setup = ((RenderLayerModernAccessor) (Object) layer).showspawntime$getRenderSetup();
            return ((RenderSetupModernAccessor) setup).showspawntime$getTextures().values().stream()
                    .map(value -> ((RenderTextureSpecModernAccessor) value).showspawntime$getLocation())
                    .findFirst().orElse(null);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static BakedQuad translucentItemQuad(BakedQuad quad) {
        BakedQuad.MaterialInfo info = quad.materialInfo();
        RenderType original = info.itemRenderType();
        RenderType translucent = translucent(original);
        ChunkSectionLayer layer = info.layer() != null && info.layer().translucent()
                ? info.layer()
                : ChunkSectionLayer.TRANSLUCENT;
        if (translucent == original && layer == info.layer()) {
            return quad;
        }
        return new BakedQuad(
                quad.position0(),
                quad.position1(),
                quad.position2(),
                quad.position3(),
                quad.packedUV0(),
                quad.packedUV1(),
                quad.packedUV2(),
                quad.packedUV3(),
                quad.direction(),
                new BakedQuad.MaterialInfo(
                        info.sprite(),
                        layer,
                        translucent,
                        info.tintIndex(),
                        info.shade(),
                        info.lightEmission()));
    }
}
