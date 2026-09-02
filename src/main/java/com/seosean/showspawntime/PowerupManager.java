package com.seosean.showspawntime;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.ChatFormatting;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class PowerupManager {
    private static final Integer[] R2_MAX_DE = {2, 8, 12, 16, 21, 26};
    private static final Integer[] R2_MAX_BB = {2, 5, 8, 12, 16, 21, 26};
    private static final Integer[] R3_MAX_DEBB = {3, 6, 9, 13, 17, 22, 27};
    private static final Integer[] R2_MAX_TL = {2, 8, 12, 16, 21, 26, 31, 36};
    private static final Integer[] R3_MAX_TL = {3, 6, 9, 13, 17, 22, 27, 32, 37};
    private static final Integer[] R2_MAX_PR = {2, 5, 8, 12, 16, 21, 26};
    private static final Integer[] R3_MAX_PR = {3, 6, 9, 13, 17, 22, 27};
    private static final Integer[] R2_MAX_AA = {2, 5, 8, 12, 16, 21, 26, 31, 36, 41, 46, 51, 61, 66, 71, 76, 81, 86, 91, 96};
    private static final Integer[] R3_MAX_AA = {3, 6, 9, 13, 17, 22, 27, 32, 37, 42, 47, 52, 62, 67, 72, 77, 82, 87, 92, 97};
    private static final Integer[] R2_INS_DE = {2, 8, 11, 14, 17, 23};
    private static final Integer[] R2_INS_BB = {2, 5, 8, 11, 14, 17, 23};
    private static final Integer[] R3_INS_DEBB = {3, 6, 9, 12, 18, 21, 24};
    private static final Integer[] R2_INS_AA = {2, 5, 8, 11, 14, 17, 20, 23};
    private static final Integer[] R3_INS_AA = {3, 6, 9, 12, 15, 18, 21};
    private static final Integer[] R2_INS_TL = {2, 8, 11, 14, 17, 23};
    private static final Integer[] R3_INS_TL = {3, 6, 9, 12, 18, 21, 24};
    private static final Integer[] R2_INS_PR = {2, 5, 8, 11, 14, 17, 23};
    private static final Integer[] R3_INS_PR = {3, 6, 9, 12, 15, 18, 21, 24};
    private static final Integer[] R5_SS_AA = {5, 15, 45, 55, 65, 75, 85, 95, 105};
    private static final Integer[] R6_SS_AA = {6, 16, 26, 36, 46, 66, 76, 86, 96};
    private static final Integer[] R7_SS_AA = {7, 17, 27, 37, 47, 67, 77, 87, 97};

    private final Map<UUID, ActivePowerup> active = new LinkedHashMap<>();
    private final Map<UUID, Tombstone> tombstones = new LinkedHashMap<>();
    private final List<PendingActivation> pendingActivations = new ArrayList<>();
    private final EnumSet<PowerupType> incoming = EnumSet.noneOf(PowerupType.class);
    private List<Integer> instaRounds = new ArrayList<>();
    private List<Integer> maxRounds = new ArrayList<>();
    private List<Integer> spreeRounds = new ArrayList<>();
    private boolean fzbPerkDebugDisplay;

    public void reset() {
        active.clear();
        tombstones.clear();
        pendingActivations.clear();
        incoming.clear();
        instaRounds = new ArrayList<>();
        maxRounds = new ArrayList<>();
        spreeRounds = new ArrayList<>();
    }

    public void tick(Minecraft client, GameState state) {
        if (client.level == null) {
            return;
        }

        tombstones.entrySet().removeIf(entry -> entry.getValue().expiresAtTick <= state.clientTicks());
        for (var iterator = active.entrySet().iterator(); iterator.hasNext();) {
            ActivePowerup powerup = iterator.next().getValue();
            if (powerup.remainingTicks <= 0 || powerup.entity.isRemoved()) {
                iterator.remove();
                tombstones.put(powerup.entity.getUUID(),
                        new Tombstone(powerup.type, state.clientTicks() + 20));
                continue;
            }
            powerup.remainingTicks--;
        }
        processPendingActivations(state.clientTicks());
        if (!ShowSpawnTimeClient.CONFIG.powerupAlert) {
            return;
        }

        if (state.clientTicks() % 5 == 0 && state.isInZombies()) {
            for (Entity entity : client.level.entitiesForRendering()) {
                if (entity instanceof ArmorStand armorStand && armorStand.getCustomName() != null) {
                    detectArmorStand(armorStand, state);
                } else if (entity instanceof ItemEntity item && item.getCustomName() != null && item.isNoGravity()) {
                    detectItem(item, state);
                }
            }
        }

    }

    public void setFzbPerkDebugDisplay(boolean enabled) {
        fzbPerkDebugDisplay = enabled;
    }

    public Component debugTranslationKeys(ItemEntity item) {
        if (!fzbPerkDebugDisplay || item == null || !item.hasCustomName()) {
            return null;
        }
        Set<String> keys = translationKeys(item.getCustomName());
        return keys.isEmpty() ? null : Component.literal(String.join("\n", keys)).withStyle(ChatFormatting.YELLOW);
    }

    public void onRoundStarted(int round, ZombiesMap map, int gameMilliseconds) {
        incoming.clear();
        if (bossRounds(map).contains(round)) {
            active.clear();
        }
        if (instaRounds.contains(round)) {
            incoming.add(PowerupType.INSTA_KILL);
        }
        if (maxRounds.contains(round)) {
            incoming.add(PowerupType.MAX_AMMO);
        }
        if (spreeRounds.contains(round)) {
            incoming.add(PowerupType.SHOPPING_SPREE);
        }
    }

    public PowerupType onActivated(String message, GameState state) {
        if (!ShowSpawnTimeClient.CONFIG.powerupAlert || !state.isInZombies()) {
            return PowerupType.NULL;
        }
        if (!ShowSpawnTimeClient.LANG.contains(message, "zombies.game.activated")
                && !ShowSpawnTimeClient.LANG.contains(message, "zombies.game.activated.2")) {
            return PowerupType.NULL;
        }

        PowerupType type = typeFromActivatedMessage(message);
        if (type == PowerupType.NULL) {
            return type;
        }

        learnFromActivationChat(type, state.currentRound(), state.gameMilliseconds(), state.map());
        pendingActivations.add(new PendingActivation(type, state.clientTicks() + 5));
        return type;
    }

    public void setInstaPattern(int baseRound, ZombiesMap map) {
        instaRounds = instaPattern(baseRound, map);
    }

    public void setMaxPattern(int baseRound, ZombiesMap map) {
        maxRounds = maxPattern(baseRound, map);
    }

    public void setSpreePattern(int baseRound) {
        spreeRounds = switch (baseRound) {
            case 5 -> asList(R5_SS_AA);
            case 6 -> asList(R6_SS_AA);
            case 7 -> asList(R7_SS_AA);
            default -> new ArrayList<>();
        };
    }

    public List<Component> predictions(int currentRound) {
        List<Component> predictions = new ArrayList<>();
        addPrediction(predictions, PowerupType.INSTA_KILL, instaRounds, currentRound);
        addPrediction(predictions, PowerupType.MAX_AMMO, maxRounds, currentRound);
        addPrediction(predictions, PowerupType.SHOPPING_SPREE, spreeRounds, currentRound);
        return predictions;
    }

    public List<ActivePowerup> active() {
        return active.values().stream()
                .sorted(Comparator.comparingInt(ActivePowerup::remainingTicks))
                .toList();
    }

    public List<PowerupType> incoming() {
        return List.copyOf(incoming);
    }

    public ActivePowerup find(Entity entity) {
        return entity == null ? null : active.get(entity.getUUID());
    }

    private void detectArmorStand(ArmorStand armorStand, GameState state) {
        if (active.containsKey(armorStand.getUUID()) || tombstones.containsKey(armorStand.getUUID())) {
            return;
        }
        Component customName = armorStand.getCustomName();
        if (customName == null) {
            return;
        }
        PowerupType type = PowerupType.fromName(customName.getString());
        registerPowerup(type, armorStand, customName, state);
    }

    private void detectItem(ItemEntity item, GameState state) {
        Component customName = item.getCustomName();
        if (customName == null) {
            return;
        }
        Set<String> keys = translationKeys(customName);
        ActivePowerup existing = active.get(item.getUUID());
        if (existing != null) {
            existing.synchronizeWarningColor(keys);
            return;
        }
        if (tombstones.containsKey(item.getUUID())) {
            return;
        }
        PowerupType type = PowerupType.fromTranslationKeys(keys);
        Component originalName = type.dropTranslationKey == null ? customName : Component.translatable(type.dropTranslationKey);
        ActivePowerup powerup = registerPowerup(type, item, originalName, state);
        if (powerup != null) {
            powerup.synchronizeWarningColor(keys);
        }
    }

    private ActivePowerup registerPowerup(PowerupType type, Entity entity, Component customName, GameState state) {
        if (type == PowerupType.NULL) {
            return null;
        }
        ActivePowerup powerup = new ActivePowerup(type, entity, customName);
        active.put(entity.getUUID(), powerup);
        incoming.remove(type);
        learnFromEntityObservation(type, state.currentRound(), state.gameMilliseconds(), state.map());
        return powerup;
    }

    private static Set<String> translationKeys(Component text) {
        Set<String> keys = new LinkedHashSet<>();
        collectTranslationKeys(text, keys);
        return keys;
    }

    private static void collectTranslationKeys(Component text, Set<String> keys) {
        if (text == null) {
            return;
        }
        if (text.getContents() instanceof TranslatableContents translatable) {
            keys.add(translatable.getKey());
            for (Object argument : translatable.getArgs()) {
                if (argument instanceof Component argumentText) {
                    collectTranslationKeys(argumentText, keys);
                }
            }
        }
        for (Component sibling : text.getSiblings()) {
            collectTranslationKeys(sibling, keys);
        }
    }

    private void learnFromActivationChat(PowerupType type, int round, int gameMilliseconds, ZombiesMap map) {
        if (round <= 0) {
            return;
        }
        if (type == PowerupType.INSTA_KILL && instaRounds.isEmpty()) {
            if (round == 2 || round == 3 && gameMilliseconds <= 500) setInstaPattern(2, map);
            else if (round == 3 || round == 4) setInstaPattern(3, map);
        } else if (type == PowerupType.MAX_AMMO && maxRounds.isEmpty()) {
            if (round == 2 || round == 3 && gameMilliseconds <= 500) setMaxPattern(2, map);
            else if (round == 3 || round == 4) setMaxPattern(3, map);
        } else if (type == PowerupType.SHOPPING_SPREE && spreeRounds.isEmpty()) {
            if (round == 5 || round == 6 && gameMilliseconds <= 500) setSpreePattern(5);
            else if (round == 6 || round == 7 && gameMilliseconds <= 500) setSpreePattern(6);
            else if (round == 7 || round == 8) setSpreePattern(7);
        }
    }

    private void learnFromEntityObservation(PowerupType type, int round, int gameMilliseconds, ZombiesMap map) {
        learnPattern(type, round, gameMilliseconds, map, 1_000);
    }

    private void processPendingActivations(int clientTick) {
        if (pendingActivations.isEmpty()) {
            return;
        }
        for (var iterator = pendingActivations.iterator(); iterator.hasNext();) {
            PendingActivation pending = iterator.next();
            if (pending.executeAtTick > clientTick) {
                continue;
            }
            boolean claimed = tombstones.entrySet().removeIf(entry -> entry.getValue().type == pending.type);
            if (!claimed) {
                incoming.remove(pending.type);
            }
            iterator.remove();
        }
    }

    private void claim(ActivePowerup powerup, int clientTick) {
        active.remove(powerup.entity.getUUID());
        tombstones.put(powerup.entity.getUUID(), new Tombstone(powerup.type, clientTick + 20));
    }

    private void learnPattern(PowerupType type, int round, int gameMilliseconds, ZombiesMap map,
                              int thresholdMilliseconds) {
        if (round <= 0) {
            return;
        }
        if (type == PowerupType.INSTA_KILL && instaRounds.isEmpty()) {
            int base = inferPattern(round, gameMilliseconds, thresholdMilliseconds,
                    instaPattern(2, map), instaPattern(3, map), 2, 3);
            if (base != 0) {
                setInstaPattern(base, map);
            }
        } else if (type == PowerupType.MAX_AMMO && maxRounds.isEmpty()) {
            int base = inferPattern(round, gameMilliseconds, thresholdMilliseconds,
                    maxPattern(2, map), maxPattern(3, map), 2, 3);
            if (base != 0) {
                setMaxPattern(base, map);
            }
        } else if (type == PowerupType.SHOPPING_SPREE && spreeRounds.isEmpty()) {
            int base = inferSpreePattern(round, gameMilliseconds, thresholdMilliseconds);
            if (base != 0) {
                setSpreePattern(base);
            }
        }
    }

    private static int inferPattern(int round, int gameMilliseconds, int thresholdMilliseconds,
                                    List<Integer> earlierPattern, List<Integer> laterPattern,
                                    int earlierBase, int laterBase) {
        if (earlierPattern.contains(round)) {
            return earlierBase;
        }
        if (laterPattern.contains(round) && gameMilliseconds <= thresholdMilliseconds) {
            return earlierBase;
        }
        if (laterPattern.contains(round)
                || gameMilliseconds <= thresholdMilliseconds && laterPattern.contains(round - 1)) {
            return laterBase;
        }
        return 0;
    }

    private static int inferSpreePattern(int round, int gameMilliseconds, int thresholdMilliseconds) {
        List<Integer> roundFive = asList(R5_SS_AA);
        List<Integer> roundSix = asList(R6_SS_AA);
        List<Integer> roundSeven = asList(R7_SS_AA);
        if (roundFive.contains(round)) return 5;
        if (roundSix.contains(round) && gameMilliseconds <= thresholdMilliseconds) return 5;
        if (roundSix.contains(round)) return 6;
        if (roundSeven.contains(round) && gameMilliseconds <= thresholdMilliseconds) return 6;
        if (roundSeven.contains(round)
                || gameMilliseconds <= thresholdMilliseconds && roundSeven.contains(round - 1)) return 7;
        return 0;
    }

    private static List<Integer> instaPattern(int baseRound, ZombiesMap map) {
        return switch (map) {
            case DEAD_END -> asList(baseRound == 2 ? R2_INS_DE : R3_INS_DEBB);
            case BAD_BLOOD -> asList(baseRound == 2 ? R2_INS_BB : R3_INS_DEBB);
            case THE_LAB -> asList(baseRound == 2 ? R2_INS_TL : R3_INS_TL);
            case ALIEN_ARCADIUM -> asList(baseRound == 2 ? R2_INS_AA : R3_INS_AA);
            case PRISON -> asList(baseRound == 2 ? R2_INS_PR : R3_INS_PR);
            default -> List.of();
        };
    }

    private static List<Integer> maxPattern(int baseRound, ZombiesMap map) {
        return switch (map) {
            case DEAD_END -> asList(baseRound == 2 ? R2_MAX_DE : R3_MAX_DEBB);
            case BAD_BLOOD -> asList(baseRound == 2 ? R2_MAX_BB : R3_MAX_DEBB);
            case THE_LAB -> asList(baseRound == 2 ? R2_MAX_TL : R3_MAX_TL);
            case ALIEN_ARCADIUM -> asList(baseRound == 2 ? R2_MAX_AA : R3_MAX_AA);
            case PRISON -> asList(baseRound == 2 ? R2_MAX_PR : R3_MAX_PR);
            default -> List.of();
        };
    }

    private PowerupType typeFromActivatedMessage(String message) {
        if (ShowSpawnTimeClient.LANG.contains(message, "zombies.game.instakill.lower")) {
            return PowerupType.INSTA_KILL;
        }
        if (ShowSpawnTimeClient.LANG.contains(message, "zombies.game.maxammo.lower")) {
            return PowerupType.MAX_AMMO;
        }
        if (ShowSpawnTimeClient.LANG.contains(message, "zombies.game.doublegold.lower")) {
            return PowerupType.DOUBLE_GOLD;
        }
        if (ShowSpawnTimeClient.LANG.contains(message, "zombies.game.bonusgold.lower")) {
            return PowerupType.BONUS_GOLD;
        }
        if (ShowSpawnTimeClient.LANG.contains(message, "zombies.game.carpenter.lower")) {
            return PowerupType.CARPENTER;
        }
        if (ShowSpawnTimeClient.LANG.contains(message, "zombies.game.shoppingspree.lower")) {
            return PowerupType.SHOPPING_SPREE;
        }
        return PowerupType.NULL;
    }

    private static List<Integer> bossRounds(ZombiesMap map) {
        return switch (map) {
            case ALIEN_ARCADIUM -> List.of(25, 35, 56, 57, 101);
            case DEAD_END -> List.of(5, 10, 15, 20, 25, 30);
            case BAD_BLOOD -> List.of(10, 15, 20, 25, 30);
            case THE_LAB -> List.of(5, 10, 15, 20, 25, 30, 35, 40);
            case PRISON -> List.of(10, 20, 30);
            default -> List.of();
        };
    }

    private static void addPrediction(List<Component> target, PowerupType type, List<Integer> rounds, int currentRound) {
        MutableComponent powerup = type.predictionText().withStyle(type.color);
        MutableComponent now = SstI18n.text("value.showspawntime.powerup_prediction.now")
                .withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD);
        MutableComponent in = SstI18n.text("value.showspawntime.powerup_prediction.in").withStyle(ChatFormatting.WHITE);
        for (int index = 0; index < rounds.size(); index++) {
            int round = rounds.get(index);
            if (round >= currentRound) {
                if (round == currentRound && index + 1 < rounds.size()) {
                    target.add(SstI18n.text("message.showspawntime.powerup_prediction.now_next",
                            powerup, now, SstI18n.text("message.showspawntime.powerup_prediction.next", rounds.get(index + 1))
                                    .withStyle(ChatFormatting.GRAY)));
                } else if (round == currentRound) {
                    target.add(SstI18n.text("message.showspawntime.powerup_prediction.now", powerup, now));
                } else {
                    target.add(SstI18n.text("message.showspawntime.powerup_prediction.round", powerup, in,
                            Component.literal(Integer.toString(round)).withStyle(ChatFormatting.AQUA)));
                }
                return;
            }
        }
    }

    private static List<Integer> asList(Integer[] values) {
        return new ArrayList<>(Arrays.asList(values));
    }

    public enum PowerupType {
        NULL(ChatFormatting.WHITE, "powerup.showspawntime.unknown"),
        INSTA_KILL(ChatFormatting.RED, "powerup.showspawntime.insta_kill", "zb.powerup.instakill.0"),
        MAX_AMMO(ChatFormatting.BLUE, "powerup.showspawntime.max_ammo", "zb.powerup.maxammo.0"),
        DOUBLE_GOLD(ChatFormatting.GOLD, "powerup.showspawntime.double_gold", "zb.powerup.doublegold.0"),
        TRIPLE_GOLD(ChatFormatting.GOLD, "powerup.showspawntime.triple_gold", "zb.powerup.triplegold.0",
                "zb.powerup.triplegold.1"),
        QUADRUPLE_GOLD(ChatFormatting.GOLD, "powerup.showspawntime.quadruple_gold", "zb.powerup.quadruplegold.0",
                "zb.powerup.quadruplegold.1"),
        CARPENTER(ChatFormatting.DARK_BLUE, "powerup.showspawntime.carpenter", "zb.powerup.carpenter.0"),
        BONUS_GOLD(ChatFormatting.YELLOW, "powerup.showspawntime.bonus_gold", "zb.powerup.bonusgold.0"),
        SHOPPING_SPREE(ChatFormatting.DARK_PURPLE, "powerup.showspawntime.shopping_spree", "zb.powerup.shoppingspree.0"),
        PURIFICATION(ChatFormatting.AQUA, "powerup.showspawntime.purification", "zb.powerup.purification.0");

        public final ChatFormatting color;
        private final String translationKey;
        private final String dropTranslationKey;
        private final String warningTranslationKey;

        PowerupType(ChatFormatting color, String translationKey) {
            this(color, translationKey, null, null);
        }

        PowerupType(ChatFormatting color, String translationKey, String dropTranslationKey) {
            this(color, translationKey, dropTranslationKey, null);
        }

        PowerupType(ChatFormatting color, String translationKey, String dropTranslationKey, String warningTranslationKey) {
            this.color = color;
            this.translationKey = translationKey;
            this.dropTranslationKey = dropTranslationKey;
            this.warningTranslationKey = warningTranslationKey;
        }

        public MutableComponent text() {
            return SstI18n.text(translationKey);
        }

        public MutableComponent predictionText() {
            return switch (this) {
                case INSTA_KILL -> SstI18n.text("powerup.showspawntime.prediction.insta_kill");
                case MAX_AMMO -> SstI18n.text("powerup.showspawntime.prediction.max_ammo");
                case SHOPPING_SPREE -> SstI18n.text("powerup.showspawntime.prediction.shopping_spree");
                default -> text();
            };
        }

        private static PowerupType fromTranslationKeys(Set<String> keys) {
            for (PowerupType type : values()) {
                if (type.dropTranslationKey != null && (keys.contains(type.dropTranslationKey)
                        || type.warningTranslationKey != null && keys.contains(type.warningTranslationKey))) {
                    return type;
                }
            }
            return NULL;
        }

        public static PowerupType fromName(String name) {
            if (ShowSpawnTimeClient.LANG.equals(name, "zombies.game.instakill.upper")) return INSTA_KILL;
            if (ShowSpawnTimeClient.LANG.equals(name, "zombies.game.maxammo.upper")) return MAX_AMMO;
            if (ShowSpawnTimeClient.LANG.equals(name, "zombies.game.doublegold.upper")) return DOUBLE_GOLD;
            if (ShowSpawnTimeClient.LANG.equals(name, "zombies.game.bonusgold.upper")) return BONUS_GOLD;
            if (ShowSpawnTimeClient.LANG.equals(name, "zombies.game.carpenter.upper")) return CARPENTER;
            if (ShowSpawnTimeClient.LANG.equals(name, "zombies.game.shoppingspree.upper")) return SHOPPING_SPREE;
            return NULL;
        }
    }

    private record PendingActivation(PowerupType type, int executeAtTick) {
    }

    private record Tombstone(PowerupType type, int expiresAtTick) {
    }

    public final class ActivePowerup {
        private final PowerupType type;
        private final Entity entity;
        private final Component originalName;
        private int remainingTicks = 1_200;
        private boolean warningSynchronized;

        private ActivePowerup(PowerupType type, Entity entity, Component originalName) {
            this.type = type;
            this.entity = entity;
            this.originalName = originalName.copy();
        }

        private void synchronizeWarningColor(Set<String> keys) {
            if (!warningSynchronized && type.warningTranslationKey != null
                    && keys.contains(type.warningTranslationKey)) {
                remainingTicks = 200;
                warningSynchronized = true;
            }
        }

        public PowerupType type() {
            return type;
        }

        public int remainingTicks() {
            return Math.max(0, remainingTicks);
        }

        public int secondsRemaining() {
            return Math.max(0, remainingTicks / 20);
        }

        public Component countdownName() {
            Component name = ShowSpawnTimeClient.CONFIG.powerupCountdown
                    ? originalName.copy().append(Component.literal(" 00:" + String.format("%02d", secondsRemaining()))
                            .withStyle(ChatFormatting.AQUA))
                    : originalName;
            return ShowSpawnTimeClient.CONFIG.powerupNameTagShadow
                    ? name.copy().setStyle(name.getStyle().withShadowColor(0xFF000000))
                    : name;
        }
    }
}
