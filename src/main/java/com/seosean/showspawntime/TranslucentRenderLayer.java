package com.seosean.showspawntime;

import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public final class TranslucentRenderLayer {
    private TranslucentRenderLayer() {
    }

    public static RenderType forTexture(Identifier texture) {
        return RenderTypes.entityTranslucent(texture);
    }
}
