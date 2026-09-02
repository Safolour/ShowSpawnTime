package com.seosean.showspawntime.mixin;

import com.seosean.showspawntime.ShowSpawnTimeClient;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.Objective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Hud.class)
public abstract class SidebarBlockingPlayerNameMixin {
    @ModifyArg(
            method = "displayScoreboardSidebar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/scores/Objective;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V",
                    ordinal = 1
            ),
            index = 1,
            require = 1
    )
    private Component showspawntime$colorBlockingPlayerName(Component name) {
        return ShowSpawnTimeClient.OVERLAY.colorBlockingPlayerName(name);
    }
}
