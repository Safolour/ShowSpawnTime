package com.seosean.showspawntime;

import net.minecraft.client.Minecraft;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class ScoreboardSnapshot {
    private volatile State state = new State(Component.empty(), "", List.of(), List.of());

    public void update(Minecraft client) {
        if (client.level == null) {
            clear();
            return;
        }

        Scoreboard scoreboard = client.level.getScoreboard();
        Objective objective = scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
        if (objective == null) {
            clear();
            return;
        }

        Component titleText = objective.getDisplayName();
        if (titleText == null) {
            titleText = Component.empty();
        }
        String title = trim(titleText);
        List<String> lines = new ArrayList<>();
        List<ScoreboardLine> rawLines = new ArrayList<>();

        try {
            scoreboard.listPlayerScores(objective).stream()
                    .filter(entry -> entry != null && !entry.isHidden())
                    .sorted(Comparator.comparingInt(PlayerScoreEntry::value).reversed())
                    .forEach(entry -> {
                        Component display = decorateEntry(scoreboard, entry);
                        String plain = trim(display);
                        if (!plain.isEmpty()) {
                            lines.add(plain);
                            rawLines.add(new ScoreboardLine(display, plain, entry.owner(), entry.value()));
                        }
                    });
            state = new State(titleText, title, List.copyOf(lines), List.copyOf(rawLines));
        } catch (RuntimeException exception) {
            ShowSpawnTimeClient.LOGGER.warn("Failed to snapshot Hypixel scoreboard", exception);
            if (!title.isEmpty()) {
                state = new State(titleText, title, List.copyOf(lines), List.copyOf(rawLines));
            }
        }
    }

    public void clear() {
        state = new State(Component.empty(), "", List.of(), List.of());
    }

    public Component titleText() {
        Component titleText = state.titleText();
        return titleText == null ? Component.empty() : titleText;
    }

    public String title() {
        return state.title();
    }

    public List<String> lines() {
        return state.lines();
    }

    public List<ScoreboardLine> rawLines() {
        return state.rawLines();
    }

    public String line(int row) {
        List<String> lines = state.lines();
        if (row < 1 || row > lines.size()) {
            return "";
        }
        return lines.get(row - 1);
    }

    public int size() {
        return state.lines().size();
    }

    public boolean isZombiesTitle() {
        return isZombiesTitle(state.title());
    }

    public boolean isInZombiesGame() {
        State snapshot = state;
        if (!isZombiesTitle(snapshot.title())) {
            return false;
        }
        if (snapshot.lines().isEmpty()) {
            return true;
        }
        if (snapshot.lines().stream().anyMatch(ShowSpawnTimeClient.LANG::isZombiesLeft)) {
            return true;
        }
        String joined = String.join(" ", snapshot.lines()).toLowerCase();
        return joined.contains("round")
                || joined.contains("回合")
                || joined.contains("dead end")
                || joined.contains("bad blood")
                || joined.contains("alien")
                || joined.contains("the lab")
                || joined.contains("prison")
                || joined.contains("穷途")
                || joined.contains("窮途")
                || joined.contains("坏血")
                || joined.contains("壞血")
                || joined.contains("外星");
    }

    public static boolean isZombiesTitle(String string) {
        String s = trim(string);
        return s.contains("ZOMBIES") || s.contains("僵尸末日") || s.contains("殭屍末日");
    }

    public static String trim(Component text) {
        return trim(plainText(text));
    }

    private static Component decorateEntry(Scoreboard scoreboard, PlayerScoreEntry entry) {
        Component display = entry.ownerName();
        if (display == null) {
            String owner = entry.owner();
            display = Component.literal(owner == null ? "" : owner);
        }
        try {
            Component decorated = PlayerTeam.formatNameForTeam(scoreboard.getPlayersTeam(entry.owner()), display);
            return decorated == null ? display : decorated;
        } catch (RuntimeException exception) {
            return display;
        }
    }

    public static String plainText(Component text) {
        if (text == null) {
            return "";
        }
        try {
            String value = text.getString();
            return value == null ? "" : value;
        } catch (RuntimeException exception) {
            return "";
        }
    }

    public static String trim(String text) {
        if (text == null) {
            return "";
        }
        String stripped = ChatFormatting.stripFormatting(text);
        if (stripped == null) {
            stripped = text;
        }
        return stripped.replaceAll("§[a-zA-Z0-9]", "")
                .replaceAll(ShowSpawnTimeClient.EMOJI_REGEX, "").trim();
    }

    private record State(Component titleText, String title, List<String> lines, List<ScoreboardLine> rawLines) {
    }

    public record ScoreboardLine(Component display, String plain, String owner, int score) {
    }
}
