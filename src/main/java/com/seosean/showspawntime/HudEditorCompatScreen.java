package com.seosean.showspawntime;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public abstract class HudEditorCompatScreen extends Screen {
    protected HudEditorCompatScreen(Component title) {
        super(title);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        return onMouseClicked(click.x(), click.y(), click.button()) || super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent click, double deltaX, double deltaY) {
        return onMouseDragged(click.x(), click.y(), click.button()) || super.mouseDragged(click, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent click) {
        return onMouseReleased(click.x(), click.y(), click.button()) || super.mouseReleased(click);
    }

    protected abstract boolean onMouseClicked(double mouseX, double mouseY, int button);
    protected abstract boolean onMouseDragged(double mouseX, double mouseY, int button);
    protected abstract boolean onMouseReleased(double mouseX, double mouseY, int button);
}
