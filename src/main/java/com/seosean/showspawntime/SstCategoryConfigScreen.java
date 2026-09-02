package com.seosean.showspawntime;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public final class SstCategoryConfigScreen extends Screen {
    private static final int CONTENT_TOP = 38;
    private static final int CONTENT_BOTTOM_MARGIN = 36;
    private final Screen parent;
    private final Category category;
    private final List<AbstractWidget> contentWidgets = new ArrayList<>();
    private final Map<AbstractWidget, Integer> baseY = new IdentityHashMap<>();
    private int scrollOffset;
    private int contentBottom;

    public SstCategoryConfigScreen(Screen parent, Category category, String titleKey) {
        super(SstI18n.text(titleKey));
        this.parent = parent;
        this.category = category;
    }

    @Override
    protected void init() {
        int y = 42;
        switch (category) {
            case SST -> {
                y = addToggle(y, "option.showspawntime.aa_wave_sound", () -> ShowSpawnTimeClient.CONFIG.playAaSound,
                        value -> ShowSpawnTimeClient.CONFIG.playAaSound = value);
                y = addToggle(y, "option.showspawntime.debb_wave_sound", () -> ShowSpawnTimeClient.CONFIG.playDebbSound,
                        value -> ShowSpawnTimeClient.CONFIG.playDebbSound = value);
                y = addField(y, "option.showspawntime.preceded_wave_sound", ShowSpawnTimeClient.CONFIG.precededWaveSound,
                        value -> ShowSpawnTimeClient.CONFIG.precededWaveSound = value);
                y = addField(y, "option.showspawntime.preceded_wave_pitch", Double.toString(ShowSpawnTimeClient.CONFIG.precededWavePitch),
                        value -> ShowSpawnTimeClient.CONFIG.precededWavePitch = parsePitch(value, ShowSpawnTimeClient.CONFIG.precededWavePitch));
                y = addField(y, "option.showspawntime.final_wave_sound", ShowSpawnTimeClient.CONFIG.finalWaveSound,
                        value -> ShowSpawnTimeClient.CONFIG.finalWaveSound = value);
                y = addField(y, "option.showspawntime.final_wave_pitch", Double.toString(ShowSpawnTimeClient.CONFIG.finalWavePitch),
                        value -> ShowSpawnTimeClient.CONFIG.finalWavePitch = parsePitch(value, ShowSpawnTimeClient.CONFIG.finalWavePitch));
                y = addToggle(y, "option.showspawntime.final_wave_countdown", () -> ShowSpawnTimeClient.CONFIG.debbCountdown,
                        value -> ShowSpawnTimeClient.CONFIG.debbCountdown = value);
                y = addField(y, "option.showspawntime.countdown_sound", ShowSpawnTimeClient.CONFIG.countdownSound,
                        value -> ShowSpawnTimeClient.CONFIG.countdownSound = value);
                y = addField(y, "option.showspawntime.countdown_pitch", Double.toString(ShowSpawnTimeClient.CONFIG.countdownPitch),
                        value -> ShowSpawnTimeClient.CONFIG.countdownPitch = parsePitch(value, ShowSpawnTimeClient.CONFIG.countdownPitch));
                y = addToggle(y, "option.showspawntime.aa_boss_colors", () -> ShowSpawnTimeClient.CONFIG.colorAlert,
                        value -> ShowSpawnTimeClient.CONFIG.colorAlert = value);
            }
            case RECORD -> {
                y = addRecord(y, "option.showspawntime.aa_record", true);
                y = addRecord(y, "option.showspawntime.debb_record", false);
                y = addToggle(y, "option.showspawntime.cleanup_time_tips", () -> ShowSpawnTimeClient.CONFIG.cleanUpTime,
                        value -> ShowSpawnTimeClient.CONFIG.cleanUpTime = value);
                y = addToggle(y, "option.showspawntime.spawn_time_countdown", () -> ShowSpawnTimeClient.CONFIG.spawnTimeCountdown,
                        value -> ShowSpawnTimeClient.CONFIG.spawnTimeCountdown = value);
            }
            case POWERUP -> {
                y = addToggle(y, "option.showspawntime.powerup_alert", () -> ShowSpawnTimeClient.CONFIG.powerupAlert,
                        value -> ShowSpawnTimeClient.CONFIG.powerupAlert = value);
                y = addToggle(y, "option.showspawntime.powerup_predict", () -> ShowSpawnTimeClient.CONFIG.powerupPredict,
                        value -> ShowSpawnTimeClient.CONFIG.powerupPredict = value);
                y = addToggle(y, "option.showspawntime.powerup_countdown", () -> ShowSpawnTimeClient.CONFIG.powerupCountdown,
                        value -> ShowSpawnTimeClient.CONFIG.powerupCountdown = value);
                y = addToggle(y, "option.showspawntime.powerup_nametag_shadow", () -> ShowSpawnTimeClient.CONFIG.powerupNameTagShadow,
                        value -> ShowSpawnTimeClient.CONFIG.powerupNameTagShadow = value);
            }
            case QOL -> {
                y = addToggle(y, "option.showspawntime.lr_queue_helper", () -> ShowSpawnTimeClient.CONFIG.lightningRodQueue,
                        value -> ShowSpawnTimeClient.CONFIG.lightningRodQueue = value);
                y = addToggle(y, "option.showspawntime.wave_3_left_notice", () -> ShowSpawnTimeClient.CONFIG.wave3LeftNotice,
                        value -> ShowSpawnTimeClient.CONFIG.wave3LeftNotice = value);
                y = addToggle(y, "option.showspawntime.player_health_notice", () -> ShowSpawnTimeClient.CONFIG.playerHealthNotice,
                        value -> ShowSpawnTimeClient.CONFIG.playerHealthNotice = value);
                y = addToggle(y, "option.showspawntime.blocking_player_highlight", () -> ShowSpawnTimeClient.CONFIG.blockingPlayerHighlight,
                        value -> ShowSpawnTimeClient.CONFIG.blockingPlayerHighlight = value);
                y = addToggle(y, "option.showspawntime.every_wave_countdown", () -> ShowSpawnTimeClient.CONFIG.everyWaveCountdown,
                        value -> ShowSpawnTimeClient.CONFIG.everyWaveCountdown = value);
                y = addRevive(y);
                y = addToggle(y, "option.showspawntime.individual_dps_counter", () -> ShowSpawnTimeClient.CONFIG.dpsCounter,
                        value -> ShowSpawnTimeClient.CONFIG.dpsCounter = value);
            }
        }
        contentBottom = y;
        for (net.minecraft.client.gui.components.events.GuiEventListener element : children()) {
            if (element instanceof AbstractWidget widget) {
                contentWidgets.add(widget);
                baseY.put(widget, widget.getY());
            }
        }
        addRenderableWidget(Button.builder(SstI18n.text("gui.done"), button -> onClose())
                .bounds(width / 2 - 100, height - 30, 200, 20).build());
        updateScroll();
    }

    private int addToggle(int y, String key, BooleanSupplier getter, Consumer<Boolean> setter) {
        Button button = Button.builder(toggleText(key, getter.getAsBoolean()), clicked -> {
            setter.accept(!getter.getAsBoolean());
            clicked.setMessage(toggleText(key, getter.getAsBoolean()));
            ShowSpawnTimeClient.CONFIG.save();
        }).bounds(width / 2 - 100, y, 200, 20).build();
        addRenderableWidget(button);
        return y + 24;
    }

    private int addField(int y, String key, String value, Consumer<String> setter) {
        EditBox field = new EditBox(font, width / 2 - 100, y + 12, 200, 20, SstI18n.text(key));
        field.setValue(value);
        field.setMaxLength(128);
        field.setResponder(setter);
        field.setHint(SstI18n.text(key));
        addRenderableWidget(field);
        return y + 38;
    }

    private int addRecord(int y, String key, boolean aa) {
        Button button = Button.builder(recordText(key, aa), clicked -> {
            if (aa) ShowSpawnTimeClient.CONFIG.aaRoundsRecord = nextRecord(ShowSpawnTimeClient.CONFIG.aaRoundsRecord);
            else ShowSpawnTimeClient.CONFIG.debbRoundsRecord = nextRecord(ShowSpawnTimeClient.CONFIG.debbRoundsRecord);
            clicked.setMessage(recordText(key, aa));
            ShowSpawnTimeClient.CONFIG.save();
        }).bounds(width / 2 - 100, y, 200, 20).build();
        addRenderableWidget(button);
        return y + 24;
    }

    private int addRevive(int y) {
        Button button = Button.builder(reviveText(), clicked -> {
            ShowSpawnTimeClient.CONFIG.fastRevivePosition = ShowSpawnTimeClient.CONFIG.fastRevivePosition.next();
            clicked.setMessage(reviveText());
            ShowSpawnTimeClient.CONFIG.save();
        }).bounds(width / 2 - 100, y, 200, 20).build();
        addRenderableWidget(button);
        return y + 24;
    }

    private static Component toggleText(String key, boolean value) {
        return optionText(key, SstI18n.text(value ? "value.showspawntime.on" : "value.showspawntime.off"));
    }

    private static Component recordText(String key, boolean aa) {
        String value = aa ? ShowSpawnTimeClient.CONFIG.aaRoundsRecord : ShowSpawnTimeClient.CONFIG.debbRoundsRecord;
        return optionText(key, SstI18n.text("value.showspawntime.record." + value.toLowerCase(Locale.ROOT)));
    }

    private static Component reviveText() {
        return optionText("option.showspawntime.fast_revive", SstI18n.text("value.showspawntime.position."
                + ShowSpawnTimeClient.CONFIG.fastRevivePosition.name().toLowerCase(Locale.ROOT)));
    }

    private static Component optionText(String key, Component value) {
        return SstI18n.text("option.showspawntime.format", SstI18n.text(key), value);
    }

    private static String nextRecord(String current) {
        String[] values = {"OFF", "Quintuple", "Tenfold", "ALL"};
        for (int index = 0; index < values.length; index++) {
            if (values[index].equalsIgnoreCase(current)) return values[(index + 1) % values.length];
        }
        return "ALL";
    }

    private static double parsePitch(String value, double fallback) {
        try {
            return Math.max(0.0, Math.min(2.0, Double.parseDouble(value)));
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int maxScroll = Math.max(0, contentBottom - (height - CONTENT_BOTTOM_MARGIN));
        if (maxScroll == 0) return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset - (int) Math.round(verticalAmount * 18.0)));
        updateScroll();
        return true;
    }

    private void updateScroll() {
        int viewportBottom = height - CONTENT_BOTTOM_MARGIN;
        for (AbstractWidget widget : contentWidgets) {
            int y = baseY.get(widget) - scrollOffset;
            widget.setY(y);
            widget.visible = y + widget.getHeight() > CONTENT_TOP && y < viewportBottom;
            widget.active = widget.visible;
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float deltaTicks) {
        super.extractRenderState(context, mouseX, mouseY, deltaTicks);
        context.centeredText(font, title, width / 2, 18, 0xFFFFFFFF);
        if (category == Category.SST) {
            String[] keys = {"option.showspawntime.preceded_wave_sound", "option.showspawntime.preceded_wave_pitch",
                    "option.showspawntime.final_wave_sound", "option.showspawntime.final_wave_pitch",
                    "option.showspawntime.countdown_sound", "option.showspawntime.countdown_pitch"};
            int[] positions = {90, 128, 166, 204, 266, 304};
            for (int index = 0; index < keys.length; index++) {
                int y = positions[index] - scrollOffset;
                if (y >= CONTENT_TOP && y < height - CONTENT_BOTTOM_MARGIN) {
                    context.text(font, SstI18n.text(keys[index]), width / 2 - 100, y, 0xFFAAAAAA);
                }
            }
        }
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

    public enum Category { SST, RECORD, POWERUP, QOL }
}
