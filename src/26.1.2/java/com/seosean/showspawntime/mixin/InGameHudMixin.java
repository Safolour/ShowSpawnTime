package com.seosean.showspawntime.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.seosean.showspawntime.ShowSpawnTimeClient;
import net.minecraft.client.gui.Gui;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.Scoreboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class InGameHudMixin {
    @Inject(method = "setTitle", at = @At("HEAD"))
    private void showspawntime$setTitle(Component title, CallbackInfo ci) {
        ShowSpawnTimeClient.STATE.onTitle(title);
    }

    @Inject(method = "setSubtitle", at = @At("HEAD"))
    private void showspawntime$setSubtitle(Component subtitle, CallbackInfo ci) {
        ShowSpawnTimeClient.STATE.onTitle(subtitle);
    }

    @ModifyExpressionValue(
            method = "lambda$displayScoreboardSidebar$1",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/scores/PlayerTeam;formatNameForTeam(Lnet/minecraft/world/scores/Team;Lnet/minecraft/network/chat/Component;)Lnet/minecraft/network/chat/MutableComponent;"
            ),
            require = 1
    )
    private MutableComponent showspawntime$enhanceSidebarName(
            MutableComponent decoratedName,
            Scoreboard scoreboard,
            NumberFormat numberFormat,
            PlayerScoreEntry entry) {
        if (decoratedName == null) {
            return Component.empty();
        }
        return ShowSpawnTimeClient.OVERLAY.enhanceSidebarLine(entry, decoratedName);
    }
}
