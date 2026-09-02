package com.seosean.showspawntime;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public final class SstConfigScreen extends Screen {
    private final Screen parent;

    public SstConfigScreen(Screen parent) {
        super(SstI18n.text("screen.showspawntime.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int y = 42;
        addCategory(x, y, "screen.showspawntime.category.sst", SstCategoryConfigScreen.Category.SST);
        addCategory(x, y += 24, "screen.showspawntime.category.record", SstCategoryConfigScreen.Category.RECORD);
        addCategory(x, y += 24, "screen.showspawntime.category.powerup", SstCategoryConfigScreen.Category.POWERUP);
        addCategory(x, y += 24, "screen.showspawntime.category.qol", SstCategoryConfigScreen.Category.QOL);
        addRenderableWidget(Button.builder(SstI18n.text("screen.showspawntime.config.hud_positions"), button -> {
            if (minecraft != null) SstClientScreens.setScreen(minecraft, new SstHudEditorScreen(this));
        }).bounds(x, y += 32, 200, 20).build());
        addRenderableWidget(Button.builder(SstI18n.text("gui.done"), button -> onClose())
                .bounds(x, height - 30, 200, 20).build());
    }

    private void addCategory(int x, int y, String titleKey, SstCategoryConfigScreen.Category category) {
        addRenderableWidget(Button.builder(SstI18n.text(titleKey), button -> {
            if (minecraft != null) SstClientScreens.setScreen(minecraft, new SstCategoryConfigScreen(this, category, titleKey));
        }).bounds(x, y, 200, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float deltaTicks) {
        super.extractRenderState(context, mouseX, mouseY, deltaTicks);
        context.centeredText(font, title, width / 2, 18, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        ShowSpawnTimeClient.CONFIG.save();
        if (minecraft != null) SstClientScreens.setScreen(minecraft, parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
