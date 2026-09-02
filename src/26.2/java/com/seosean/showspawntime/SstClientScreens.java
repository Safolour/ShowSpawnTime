package com.seosean.showspawntime;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class SstClientScreens {
    private SstClientScreens() {
    }

    public static void setScreen(Minecraft client, Screen screen) {
        client.gui.setScreen(screen);
    }

    public static Screen currentScreen(Minecraft client) {
        return client.gui.screen();
    }

    public static void addClientSystemMessage(Minecraft client, Component message) {
        if (client.gui != null) {
            client.gui.hud.getChat().addClientSystemMessage(message);
        }
    }
}
