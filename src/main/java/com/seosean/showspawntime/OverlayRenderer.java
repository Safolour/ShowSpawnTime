package com.seosean.showspawntime;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionHand;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class OverlayRenderer {
    private static final Identifier KNIFE_BLOCKING_MODIFIER = Identifier.withDefaultNamespace("weapon.melee.knife.slow");
    private static final Identifier ULTIMATE_KNIFE_BLOCKING_MODIFIER = Identifier.withDefaultNamespace("weapon.melee.ultimateknife.slow");
    private static final Map<Integer, List<Integer>> OLD_ONE_WAVES = new HashMap<>();
    private static final Map<Integer, List<Integer>> GIANT_WAVES = new HashMap<>();
    private static final Map<Integer, Set<Integer>> PORTAL_GIANT_WAVES = Map.ofEntries(
            Map.entry(25, Set.of(2,4,6)), Map.entry(30, Set.of(2,5,8)), Map.entry(35, Set.of(2,4,6)),
            Map.entry(42, Set.of(3,6)), Map.entry(44, Set.of(2,4,6)), Map.entry(47, Set.of(2,4,6)),
            Map.entry(50, Set.of(2,4,6)), Map.entry(52, Set.of(1,3,5)), Map.entry(54, Set.of(1,3,5)),
            Map.entry(57, Set.of(1,3,5,7)), Map.entry(62, Set.of(6)), Map.entry(63, Set.of(1,3)),
            Map.entry(64, Set.of(2,4,6)), Map.entry(67, Set.of(6)), Map.entry(68, Set.of(2,4,6)));
    private static final Map<Integer, Set<Integer>> PORTAL_GHAST_WAVES = Map.ofEntries(
            Map.entry(27, Set.of(2,4)), Map.entry(30, Set.of(3,6,9)), Map.entry(33, Set.of(2,6,10)),
            Map.entry(36, Set.of(2,5,7,8)), Map.entry(39, Set.of(1,5,7,10,13)));
    private static final Map<Integer, Set<Integer>> PORTAL_TERMINAL_WAVES = Map.ofEntries(
            Map.entry(45, Set.of(7)), Map.entry(47, Set.of(3)), Map.entry(49, Set.of(12)),
            Map.entry(50, Set.of(3,5)), Map.entry(52, Set.of(4,6)), Map.entry(54, Set.of(4,6)),
            Map.entry(55, Set.of(3,5,7)), Map.entry(57, Set.of(4,6,8)), Map.entry(60, Set.of(6)),
            Map.entry(61, Set.of(2,3,4,5,6)), Map.entry(64, Set.of(1,3,5)), Map.entry(65, Set.of(2,4,6)),
            Map.entry(66, Set.of(2,4,6)), Map.entry(68, Set.of(1,3,5)), Map.entry(69, Set.of(6)));
    private static final Map<Integer, Set<Integer>> PORTAL_NUCLEAR_WAVES = Map.ofEntries(
            Map.entry(43, Set.of(7)), Map.entry(48, Set.of(4,6)), Map.entry(58, Set.of(2,4,6,8)),
            Map.entry(62, Set.of(2,4)), Map.entry(67, Set.of(1,2,3,4,5)));
    private static final Map<Integer, Set<Integer>> PORTAL_DHP_WAVES = Map.ofEntries(
            Map.entry(60, Set.of(6)), Map.entry(63, Set.of(6)), Map.entry(66, Set.of(3,5,7)),
            Map.entry(69, Set.of(2,4)));
    private static final Map<Integer, List<Integer>> BOTH_WAVES = new HashMap<>();

    static {
        OLD_ONE_WAVES.put(40, List.of(5)); OLD_ONE_WAVES.put(45, List.of(3,4)); OLD_ONE_WAVES.put(46, List.of(4));
        OLD_ONE_WAVES.put(48, List.of(4)); OLD_ONE_WAVES.put(54, List.of(5)); OLD_ONE_WAVES.put(55, List.of(6));
        OLD_ONE_WAVES.put(58, List.of(5)); OLD_ONE_WAVES.put(59, List.of(1,2,3,4,5,6)); OLD_ONE_WAVES.put(60, List.of(3,4));
        OLD_ONE_WAVES.put(64, List.of(5,6)); OLD_ONE_WAVES.put(67, List.of(6)); OLD_ONE_WAVES.put(68, List.of(5,6));
        OLD_ONE_WAVES.put(69, List.of(5,6)); OLD_ONE_WAVES.put(70, List.of(2,3)); OLD_ONE_WAVES.put(74, List.of(4,5,6));
        OLD_ONE_WAVES.put(77, List.of(6)); OLD_ONE_WAVES.put(78, List.of(5,6)); OLD_ONE_WAVES.put(79, List.of(5,6));
        OLD_ONE_WAVES.put(80, List.of(2,3)); OLD_ONE_WAVES.put(84, List.of(4,5,6)); OLD_ONE_WAVES.put(87, List.of(6));
        OLD_ONE_WAVES.put(88, List.of(5,6)); OLD_ONE_WAVES.put(89, List.of(5,6)); OLD_ONE_WAVES.put(90, List.of(2,3));
        OLD_ONE_WAVES.put(94, List.of(4,5,6)); OLD_ONE_WAVES.put(97, List.of(6)); OLD_ONE_WAVES.put(98, List.of(5,6));
        OLD_ONE_WAVES.put(99, List.of(5,6)); OLD_ONE_WAVES.put(100, List.of(2,3));

        GIANT_WAVES.put(15, List.of(6)); GIANT_WAVES.put(20, List.of(3,5)); GIANT_WAVES.put(22, List.of(4,6));
        GIANT_WAVES.put(24, List.of(2,4,6)); GIANT_WAVES.put(30, List.of(1,2,3)); GIANT_WAVES.put(36, List.of(2,3));
        GIANT_WAVES.put(37, List.of(2,3)); GIANT_WAVES.put(38, List.of(2,3)); GIANT_WAVES.put(39, List.of(2,3));
        GIANT_WAVES.put(40, List.of(2,3)); GIANT_WAVES.put(41, List.of(2,3)); GIANT_WAVES.put(42, List.of(1,2,3));
        GIANT_WAVES.put(43, List.of(2,4,6)); GIANT_WAVES.put(44, List.of(1,2,3)); GIANT_WAVES.put(45, List.of(2));
        GIANT_WAVES.put(47, List.of(3)); GIANT_WAVES.put(50, List.of(2,4)); GIANT_WAVES.put(51, List.of(2,4));
        GIANT_WAVES.put(52, List.of(2,4)); GIANT_WAVES.put(53, List.of(2,4)); GIANT_WAVES.put(54, List.of(4));
        GIANT_WAVES.put(55, List.of(1,2,3,4)); GIANT_WAVES.put(58, List.of(4)); GIANT_WAVES.put(65, List.of(4,5,6));
        GIANT_WAVES.put(75, List.of(4,5,6)); GIANT_WAVES.put(85, List.of(4,5,6)); GIANT_WAVES.put(95, List.of(4,5,6));

        BOTH_WAVES.put(54, List.of(2)); BOTH_WAVES.put(55, List.of(5)); BOTH_WAVES.put(58, List.of(2));
        BOTH_WAVES.put(70, List.of(4,5,6)); BOTH_WAVES.put(80, List.of(4,5,6)); BOTH_WAVES.put(90, List.of(4,5,6));
        BOTH_WAVES.put(100, List.of(4,5,6));
    }

    public void render(GuiGraphicsExtractor context) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) {
            return;
        }
        renderAutoSplits(context, client);
        if (!ShowSpawnTimeClient.STATE.isInZombies()) {
            return;
        }
        renderSpawnTimes(context, client);
        renderPowerups(context, client);
        renderDps(context, client);
        renderLightningRod(context, client);
    }

    public MutableComponent enhanceSidebarLine(PlayerScoreEntry entry, Component name) {
        if (name == null) {
            return Component.empty();
        }
        GameState state = ShowSpawnTimeClient.STATE;
        if (!state.isZombiesTitle()) {
            return name.copy();
        }

        String plain = ScoreboardSnapshot.trim(name);
        MutableComponent base = name.copy();
        if (ShowSpawnTimeClient.CONFIG.wave3LeftNotice && ShowSpawnTimeClient.LANG.isZombiesLeft(plain)
                && (state.map() == ZombiesMap.DEAD_END || state.map() == ZombiesMap.BAD_BLOOD)) {
            int left = state.waveThreeLeft();
            int actual = numberAfterColon(plain);
            if (left > 0 && actual >= 0) {
                return base.append(Component.literal(" | ").withStyle(ChatFormatting.WHITE))
                        .append(Component.literal(Integer.toString(left)).withStyle(actual <= left ? ChatFormatting.GREEN : ChatFormatting.RED));
            }
        }

        String colon = plain.contains("：") ? "：" : plain.contains(":") ? ":" : "";
        if (colon.isEmpty()) {
            return base;
        }
        String displayedName = plain.split(PatternQuote.quote(colon), 2)[0].trim();
        AbstractClientPlayer player = findPlayer(entry.owner(), displayedName);
        Map<String, Long> cooldowns = state.fastReviveCooldowns();
        String cooldownName = findCooldownName(entry.owner(), displayedName, cooldowns);
        if (player == null && cooldownName == null) {
            return base;
        }
        String playerName = player != null ? player.getName().getString() : cooldownName;
        ChatFormatting healthColor = null;
        if (ShowSpawnTimeClient.CONFIG.playerHealthNotice && player != null && !player.isInvisible()) {
            healthColor = player.getHealth() > player.getMaxHealth() / 2 ? ChatFormatting.GREEN
                    : player.getHealth() > player.getMaxHealth() / 4 ? ChatFormatting.YELLOW : ChatFormatting.RED;
        }
        Long deadline = cooldowns.get(playerName);
        if (deadline != null && deadline <= System.nanoTime()) {
            deadline = null;
        }
        String raw = ScoreboardSnapshot.plainText(base);
        int colonIndex = raw.indexOf('：');
        if (colonIndex < 0) colonIndex = raw.indexOf(':');
        if (colonIndex < 0) {
            return base;
        }
        MutableComponent healthText = healthColor == null ? Component.empty() : Component.literal("(").withStyle(ChatFormatting.WHITE)
                .append(Component.literal(Integer.toString((int) player.getHealth())).withStyle(healthColor))
                .append(Component.literal(") ").withStyle(ChatFormatting.WHITE));
        MutableComponent cooldownText = deadline == null || ShowSpawnTimeClient.CONFIG.fastRevivePosition == SstConfig.FastRevivePosition.OFF
                ? Component.empty() : Component.literal("(").withStyle(ChatFormatting.WHITE)
                .append(SstI18n.text("hud.showspawntime.seconds", String.format("%.1f", (deadline - System.nanoTime()) / 1_000_000_000.0))
                        .withStyle(ChatFormatting.LIGHT_PURPLE))
                .append(Component.literal(") ").withStyle(ChatFormatting.WHITE));
        boolean blockingWithKnife = isBlockingWithKnife(player);
        MutableComponent nameText = blockingWithKnife
                ? Component.literal(raw.substring(0, colonIndex)).withStyle(ChatFormatting.RED)
                : styledSlice(base, 0, colonIndex);
        MutableComponent colonAndValue = styledSlice(base, colonIndex, raw.length());
        return switch (ShowSpawnTimeClient.CONFIG.fastRevivePosition) {
            case FRONT -> Component.empty().append(cooldownText).append(healthText).append(nameText).append(colonAndValue);
            case MID -> Component.empty().append(healthText).append(cooldownText).append(nameText).append(colonAndValue);
            case BEHIND -> Component.empty().append(healthText).append(nameText).append(cooldownText).append(colonAndValue);
            case OFF -> Component.empty().append(healthText).append(nameText).append(colonAndValue);
        };
    }

    public Component colorBlockingPlayerName(Component line) {
        if (!ShowSpawnTimeClient.STATE.isZombiesTitle()) {
            return line;
        }
        Minecraft client = Minecraft.getInstance();
        if (client.level == null) {
            return line;
        }
        String raw = ScoreboardSnapshot.plainText(line);
        for (AbstractClientPlayer player : client.level.players()) {
            if (!isBlockingWithKnife(player)) {
                continue;
            }
            String playerName = player.getName().getString();
            int nameIndex = raw.indexOf(playerName);
            if (nameIndex >= 0) {
                return Component.empty()
                        .append(styledSlice(line, 0, nameIndex))
                        .append(Component.literal(playerName).withStyle(ChatFormatting.RED))
                        .append(styledSlice(line, nameIndex + playerName.length(), raw.length()));
            }
        }
        return line;
    }

    private void renderSpawnTimes(GuiGraphicsExtractor context, Minecraft client) {
        int[] times = ShowSpawnTimeClient.STATE.roundTimes();
        int round = ShowSpawnTimeClient.STATE.currentRound();
        if (round == 0 || times.length == 0) {
            return;
        }
        Font renderer = client.font;
        int screenWidth = context.guiWidth();
        int screenHeight = context.guiHeight();
        int x = ShowSpawnTimeClient.CONFIG.xSpawnTime < 0
                ? screenWidth - renderer.width("➤ W2 00:00")
                : (int) (ShowSpawnTimeClient.CONFIG.xSpawnTime * screenWidth);
        int y = ShowSpawnTimeClient.CONFIG.ySpawnTime < 0
                ? screenHeight - renderer.lineHeight * 7
                : (int) (ShowSpawnTimeClient.CONFIG.ySpawnTime * screenHeight);
        int gameMilliseconds = ShowSpawnTimeClient.STATE.gameMilliseconds();
        int nextWave = nextWave(times, gameMilliseconds);
        if (nextWave > 0) {
            int arrowY = y + renderer.lineHeight * (5 - times.length + nextWave);
            context.text(renderer, "➤ ", x, arrowY, 0xFFCC00CC);
        }
        int textX = x + renderer.width("➤ ");
        for (int index = 0; index < times.length; index++) {
            int wave = index + 1;
            int lineY = y + renderer.lineHeight * (5 - times.length + wave);
            List<PortalWaveType> portalTypes = ShowSpawnTimeClient.STATE.map() == ZombiesMap.PORTAL_LAB
                    ? portalWaveTypes(round, wave) : List.of();
            String label = waveLabel(wave, portalTypes);
            int remainingMilliseconds = times[index] * 1_000 - gameMilliseconds;
            String time = ShowSpawnTimeClient.CONFIG.spawnTimeCountdown
                    ? countdownTime(remainingMilliseconds) : formatTime(times[index]);
            context.text(renderer, label + time,
                    textX, lineY,
                    0xFF000000 | waveColor(round, wave, nextWave, remainingMilliseconds <= 0, portalTypes));
        }
    }

    private void renderPowerups(GuiGraphicsExtractor context, Minecraft client) {
        if (!ShowSpawnTimeClient.CONFIG.powerupAlert) {
            return;
        }
        Font renderer = client.font;
        int x = ShowSpawnTimeClient.CONFIG.xPowerup < 0 ? 0
                : (int) (ShowSpawnTimeClient.CONFIG.xPowerup * context.guiWidth());
        int y = ShowSpawnTimeClient.CONFIG.yPowerup < 0
                ? context.guiHeight() / 2 - renderer.lineHeight * 4
                : (int) (ShowSpawnTimeClient.CONFIG.yPowerup * context.guiHeight());
        int queue = 0;
        for (PowerupManager.PowerupType type : ShowSpawnTimeClient.POWERUPS.incoming()) {
            MutableComponent text = SstI18n.text("hud.showspawntime.powerup.incoming", type.text().withStyle(type.color))
                    .withStyle(ChatFormatting.RED);
            context.text(renderer, text, x, y + renderer.lineHeight * queue++, 0xFFFFFFFF);
        }
        for (PowerupManager.ActivePowerup powerup : ShowSpawnTimeClient.POWERUPS.active()) {
            ChatFormatting color = powerup.secondsRemaining() <= 10 && powerup.secondsRemaining() % 2 == 0
                    ? ChatFormatting.WHITE : powerup.type().color;
            MutableComponent text = SstI18n.text("hud.showspawntime.powerup.active",
                    powerup.type().text().withStyle(color),
                    "00:" + String.format("%02d", powerup.secondsRemaining())).withStyle(ChatFormatting.AQUA);
            context.text(renderer, text, x, y + renderer.lineHeight * queue++, 0xFFFFFFFF);
        }
    }

    private void renderDps(GuiGraphicsExtractor context, Minecraft client) {
        if (!ShowSpawnTimeClient.CONFIG.dpsCounter || !ShowSpawnTimeClient.STATE.gameStarted()) {
            return;
        }
        Font renderer = client.font;
        Component dummy = SstI18n.text("hud.showspawntime.dps", SstI18n.text("powerup.showspawntime.insta_kill"));
        int x = ShowSpawnTimeClient.CONFIG.xDpsCounter < 0
                ? (int) (context.guiWidth() * 0.75) - renderer.width(dummy)
                : (int) (ShowSpawnTimeClient.CONFIG.xDpsCounter * context.guiWidth());
        int y = ShowSpawnTimeClient.CONFIG.yDpsCounter < 0
                ? context.guiHeight() - renderer.lineHeight * 3
                : (int) (ShowSpawnTimeClient.CONFIG.yDpsCounter * context.guiHeight());
        MutableComponent text = SstI18n.text("hud.showspawntime.dps",
                ShowSpawnTimeClient.DPS.instaKillActive()
                        ? SstI18n.text("powerup.showspawntime.insta_kill").withStyle(ChatFormatting.RED)
                        : Component.literal(trimDouble(ShowSpawnTimeClient.DPS.dps())).withStyle(ChatFormatting.AQUA));
        context.text(renderer, text, x, y, 0xFFFFFFFF);
    }

    private void renderAutoSplits(GuiGraphicsExtractor context, Minecraft client) {
        if (!ShowSpawnTimeClient.AUTO_SPLITS.running()) {
            return;
        }
        String time = ShowSpawnTimeClient.AUTO_SPLITS.formattedTime();
        Font renderer = client.font;
        int x = ShowSpawnTimeClient.CONFIG.xAutoSplits < 0
                ? context.guiWidth() - renderer.width(time)
                : (int) (ShowSpawnTimeClient.CONFIG.xAutoSplits * context.guiWidth());
        int y = ShowSpawnTimeClient.CONFIG.yAutoSplits < 0
                ? context.guiHeight() - renderer.lineHeight
                : (int) (ShowSpawnTimeClient.CONFIG.yAutoSplits * context.guiHeight());
        context.text(renderer, time, x, y, 0xFFFFFFFF);
    }

    private void renderLightningRod(GuiGraphicsExtractor context, Minecraft client) {
        if (!ShowSpawnTimeClient.CONFIG.lightningRodQueue || ShowSpawnTimeClient.STATE.lightningDisplayTicks() <= 0) {
            return;
        }
        Font renderer = client.font;
        int centerX = context.guiWidth() / 2;
        int y = (int) (context.guiHeight() / 1.2F);
        String[] lights = {"❶", "❷", "❸", "❹"};
        String display = "❶ ▬ ❷ ▬ ❸ ▬ ❹";
        int start = centerX - renderer.width(display) / 2;
        int x = start;
        int alpha = Math.min(255, ShowSpawnTimeClient.STATE.lightningDisplayTicks() * 255 / 20);
        for (int index = 0; index < lights.length; index++) {
            int rgb = index < ShowSpawnTimeClient.STATE.lightningUses() ? 0xFFFF00 : 0x808080;
            int color = alpha << 24 | rgb;
            context.text(renderer, lights[index], x, y, color);
            x += renderer.width(lights[index]);
            if (index + 1 < lights.length) {
                context.text(renderer, " ▬ ", x, y, alpha << 24 | 0x00FF00);
                x += renderer.width(" ▬ ");
            }
        }
    }

    private static String findCooldownName(String owner, String displayedName, Map<String, Long> cooldowns) {
        String ownerName = ScoreboardSnapshot.trim(owner);
        for (String name : cooldowns.keySet()) {
            if (name.equals(ownerName) || name.equals(displayedName)) {
                return name;
            }
        }
        return null;
    }

    private static MutableComponent styledSlice(Component text, int start, int end) {
        MutableComponent result = Component.empty();
        if (text == null || start >= end) {
            return result;
        }
        int[] offset = {0};
        visitSafe(text, Style.EMPTY, (style, string) -> {
            int segmentStart = offset[0];
            int segmentEnd = segmentStart + string.length();
            int from = Math.max(start, segmentStart);
            int to = Math.min(end, segmentEnd);
            if (from < to) {
                result.append(Component.literal(string.substring(from - segmentStart, to - segmentStart)).setStyle(style));
            }
            offset[0] = segmentEnd;
        });
        return result;
    }

    private static void visitSafe(Component text, Style parent, java.util.function.BiConsumer<Style, String> consumer) {
        if (text == null) {
            return;
        }
        Style style = text.getStyle() == null ? parent : text.getStyle().applyTo(parent);
        String nodeText = nodePlainText(text);
        if (!nodeText.isEmpty()) {
            consumer.accept(style, nodeText);
        }
        for (Component sibling : text.getSiblings()) {
            visitSafe(sibling, style, consumer);
        }
    }

    private static String nodePlainText(Component text) {
        if (text == null) {
            return "";
        }
        var contents = text.getContents();
        if (contents instanceof net.minecraft.network.chat.contents.PlainTextContents plain) {
            return plain.text() == null ? "" : plain.text();
        }
        StringBuilder result = new StringBuilder();
        try {
            contents.visit(value -> {
                if (value != null) {
                    result.append(value);
                }
                return java.util.Optional.empty();
            });
        } catch (RuntimeException ignored) {
        }
        return result.toString();
    }

    private static boolean isBlockingWithKnife(AbstractClientPlayer player) {
        if (!ShowSpawnTimeClient.CONFIG.blockingPlayerHighlight || player == null) {
            return false;
        }
        if (player.isUsingItem() && player.getUsedItemHand() == InteractionHand.MAIN_HAND) {
            ItemStack activeItem = player.getUseItem();
            if (activeItem.is(Items.IRON_SWORD) && activeItem.getUseAnimation() == ItemUseAnimation.BLOCK) {
                return true;
            }
        }
        KnifeType knifeType = knifeType(player.getMainHandItem());
        return knifeType != null && hasKnifeBlockingModifier(player, knifeType);
    }

    private static KnifeType knifeType(ItemStack item) {
        CustomData customData = item.get(DataComponents.CUSTOM_DATA);
        if (customData == null) {
            return null;
        }
        var nbt = customData.copyTag();
        String weapon = nbt.getStringOr("weapon", "");
        KnifeType knifeType = switch (weapon) {
            case "knife" -> KnifeType.KNIFE;
            case "ultimateknife" -> KnifeType.ULTIMATE_KNIFE;
            default -> null;
        };
        if (knifeType == null) {
            return null;
        }
        for (var tag : nbt.getListOrEmpty("tag")) {
            if (weapon.equals(tag.asString().orElse(""))) {
                return knifeType;
            }
        }
        return null;
    }

    private static boolean hasKnifeBlockingModifier(AbstractClientPlayer player, KnifeType knifeType) {
        AttributeInstance movementSpeed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (movementSpeed == null) {
            return false;
        }
        return movementSpeed.hasModifier(knifeType == KnifeType.KNIFE
                ? KNIFE_BLOCKING_MODIFIER : ULTIMATE_KNIFE_BLOCKING_MODIFIER);
    }

    private enum KnifeType {
        KNIFE,
        ULTIMATE_KNIFE
    }

    private static AbstractClientPlayer findPlayer(String owner, String displayedName) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null) return null;
        String ownerName = ScoreboardSnapshot.trim(owner);
        for (AbstractClientPlayer player : client.level.players()) {
            String profileName = player.getName().getString();
            if (profileName.equals(ownerName)
                    || displayedName.equals(ScoreboardSnapshot.trim(player.getDisplayName()))) {
                return player;
            }
        }
        return null;
    }

    private int waveColor(int round, int wave, int nextWave, boolean passed, List<PortalWaveType> portalTypes) {
        boolean next = wave == nextWave;
        ZombiesMap map = ShowSpawnTimeClient.STATE.map();
        if (map == ZombiesMap.PORTAL_LAB) {
            if (passed) return 0x5A5A5A;
            if (!portalTypes.isEmpty()) {
                PortalWaveType priority = portalTypes.get(portalTypes.size() - 1);
                return next ? priority.brightColor : priority.dimColor;
            }
        }
        if (ShowSpawnTimeClient.CONFIG.colorAlert && map == ZombiesMap.ALIEN_ARCADIUM) {
            if (BOTH_WAVES.getOrDefault(round, List.of()).contains(wave)) return next ? 0xFF0000 : passed ? 0x5A5A5A : 0x783300;
            if (GIANT_WAVES.getOrDefault(round, List.of()).contains(wave)) return next ? 0x0099FF : passed ? 0x5A5A5A : 0x663399;
            if (OLD_ONE_WAVES.getOrDefault(round, List.of()).contains(wave)) return next ? 0x00FF00 : passed ? 0x5A5A5A : 0x006666;
        }
        return next ? 0xFFFF00 : passed ? 0x5A5A5A : 0x808080;
    }

    private static List<PortalWaveType> portalWaveTypes(int round, int wave) {
        List<PortalWaveType> types = new ArrayList<>();
        if (PORTAL_GIANT_WAVES.getOrDefault(round, Set.of()).contains(wave)) types.add(PortalWaveType.GIANT);
        if (PORTAL_GHAST_WAVES.getOrDefault(round, Set.of()).contains(wave)) types.add(PortalWaveType.GHAST);
        if (PORTAL_TERMINAL_WAVES.getOrDefault(round, Set.of()).contains(wave) || round == 59) types.add(PortalWaveType.TERMINAL);
        if (PORTAL_NUCLEAR_WAVES.getOrDefault(round, Set.of()).contains(wave)) types.add(PortalWaveType.NUCLEAR);
        if (PORTAL_DHP_WAVES.getOrDefault(round, Set.of()).contains(wave)) types.add(PortalWaveType.DHP);
        return types;
    }

    private static String waveLabel(int wave, List<PortalWaveType> types) {
        if (types.isEmpty()) {
            return "W" + wave + " ";
        }
        List<String> labels = new ArrayList<>();
        for (PortalWaveType type : types) {
            labels.add(SstI18n.string(type.translationKey));
        }
        return "W" + wave + " " + String.join("+", labels) + " ";
    }

    private enum PortalWaveType {
        GIANT("hud.showspawntime.giant", 0x5500FF, 0x007777),
        GHAST("hud.showspawntime.ghast", 0xFFA500, 0x884400),
        TERMINAL("hud.showspawntime.terminal", 0xFF0000, 0x880000),
        NUCLEAR("hud.showspawntime.nuclear", 0x00FF00, 0x008800),
        DHP("hud.showspawntime.dhp", 0xFF00FF, 0x880088);

        private final String translationKey;
        private final int brightColor;
        private final int dimColor;

        PortalWaveType(String translationKey, int brightColor, int dimColor) {
            this.translationKey = translationKey;
            this.brightColor = brightColor;
            this.dimColor = dimColor;
        }
    }

    private static int nextWave(int[] times, int milliseconds) {
        for (int index = 0; index < times.length; index++) {
            if (milliseconds < times[index] * 1_000) return index + 1;
        }
        return 0;
    }

    private static String countdownTime(int remainingMilliseconds) {
        if (remainingMilliseconds <= 0) {
            return SstI18n.string("hud.showspawntime.spawned");
        }
        return SstI18n.string("hud.showspawntime.seconds", String.format("%.1f", remainingMilliseconds / 1_000.0));
    }

    private static String formatTime(int seconds) {
        return String.format("%02d:%02d", seconds / 60, seconds % 60);
    }

    private static String trimDouble(double value) {
        return value == Math.rint(value) ? Long.toString(Math.round(value)) : String.format("%.2f", value);
    }

    private static int numberAfterColon(String text) {
        String[] split = text.split("[:：]", 2);
        if (split.length < 2) return -1;
        String digits = split[1].replaceAll("[^0-9]", "");
        return digits.isEmpty() ? -1 : Integer.parseInt(digits);
    }

    private static final class PatternQuote {
        private static String quote(String value) {
            return java.util.regex.Pattern.quote(value);
        }
    }
}
