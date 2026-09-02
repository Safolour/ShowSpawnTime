package com.seosean.showspawntime.mixin;

import com.seosean.showspawntime.PlayerRenderStateAlpha;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
public abstract class PlayerEntityRenderStateMixin implements PlayerRenderStateAlpha {
    @Unique
    private float showspawntime$alpha = 1.0F;

    @Override
    public float showspawntime$getAlpha() {
        return showspawntime$alpha;
    }

    @Override
    public void showspawntime$setAlpha(float alpha) {
        showspawntime$alpha = Float.isNaN(alpha) ? 1.0F : Math.clamp(alpha, 0.0F, 1.0F);
    }
}
