package com.seosean.showspawntime;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

public final class SstAutoSplitsScreen extends Screen {
    private final Screen parent;
    private EditBox hostField;
    private EditBox portField;

    public SstAutoSplitsScreen(Screen parent) {
        super(SstI18n.text("screen.showspawntime.autosplits.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        addRenderableWidget(Button.builder(enabledText(), button -> {
            ShowSpawnTimeClient.AUTO_SPLITS.toggle();
            button.setMessage(enabledText());
        }).bounds(x, 45, 200, 20).build());
        addRenderableWidget(Button.builder(modeText(), button -> {
            ShowSpawnTimeClient.CONFIG.autoSplitsMode = ShowSpawnTimeClient.CONFIG.autoSplitsMode.next();
            ShowSpawnTimeClient.CONFIG.save();
            button.setMessage(modeText());
        }).bounds(x, 70, 200, 20).build());

        hostField = new EditBox(font, x, 112, 200, 20, SstI18n.text("option.showspawntime.livesplit_host"));
        hostField.setValue(ShowSpawnTimeClient.CONFIG.autoSplitsHost);
        hostField.setMaxLength(255);
        addRenderableWidget(hostField);

        portField = new EditBox(font, x, 154, 200, 20, SstI18n.text("option.showspawntime.livesplit_port"));
        portField.setValue(Integer.toString(ShowSpawnTimeClient.CONFIG.autoSplitsPort));
        portField.setMaxLength(5);
        addRenderableWidget(portField);

        addRenderableWidget(Button.builder(SstI18n.text("gui.done"), button -> onClose())
                .bounds(x, height - 30, 200, 20).build());
    }

    private static Component enabledText() {
        return SstI18n.text("option.showspawntime.format", Component.literal("AutoSplits"),
                SstI18n.text(ShowSpawnTimeClient.AUTO_SPLITS.enabled()
                        ? "value.showspawntime.on" : "value.showspawntime.off"));
    }

    private static Component modeText() {
        return SstI18n.text("option.showspawntime.format", SstI18n.text("option.showspawntime.mode"),
                SstI18n.text("value.showspawntime.autosplits_mode."
                        + ShowSpawnTimeClient.CONFIG.autoSplitsMode.name().toLowerCase(java.util.Locale.ROOT)));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float deltaTicks) {
        super.extractRenderState(context, mouseX, mouseY, deltaTicks);
        context.centeredText(font, title, width / 2, 18, 0xFFFFFFFF);
        context.text(font, SstI18n.text("option.showspawntime.livesplit_host"),
                width / 2 - 100, 100, 0xFFAAAAAA);
        context.text(font, SstI18n.text("option.showspawntime.livesplit_port"),
                width / 2 - 100, 142, 0xFFAAAAAA);
    }

    @Override
    public void onClose() {
        String host = hostField == null ? "" : hostField.getValue().trim();
        if (!host.isEmpty()) {
            ShowSpawnTimeClient.CONFIG.autoSplitsHost = host;
        }
        if (portField != null) {
            try {
                int port = Integer.parseInt(portField.getValue());
                if (port >= 1 && port <= 65535) {
                    ShowSpawnTimeClient.CONFIG.autoSplitsPort = port;
                }
            } catch (NumberFormatException ignored) {
            }
        }
        ShowSpawnTimeClient.CONFIG.save();
        if (minecraft != null) SstClientScreens.setScreen(minecraft, parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
