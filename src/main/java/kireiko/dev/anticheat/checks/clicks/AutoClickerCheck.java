package kireiko.dev.anticheat.checks.clicks;


import com.github.retrooper.packetevents.manager.server.ServerVersion;
import com.github.retrooper.packetevents.protocol.player.InteractionHand;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientInteractEntity;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerBlockPlacement;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerDigging;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientUseItem;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.floats.FloatList;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicInteger;
import kireiko.dev.anticheat.MX;
import kireiko.dev.anticheat.checks.MetricType;
import kireiko.dev.anticheat.core.PacketCheckHandler;
import kireiko.dev.anticheat.core.data.ConfigLabel;
import kireiko.dev.anticheat.core.events.CPacketEvent;
import kireiko.dev.anticheat.core.player.PlayerProfile;
import kireiko.dev.anticheat.managers.CheckManager;
import kireiko.dev.anticheat.utils.version.VersionUtil;
import kireiko.dev.millennium.math.Statistics;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.intellij.lang.annotations.MagicConstant;
import org.jetbrains.annotations.NotNull;

import static com.github.retrooper.packetevents.protocol.packettype.PacketType.Play.Client.*;
import static kireiko.dev.anticheat.checks.CheckType.AUTO_CLICK;

public final class AutoClickerCheck implements PacketCheckHandler {
    private static final int USE_MAIN = 0;
    private static final int USE_OFF = 1;
    private static final int MAIN_BLOCK = 2;
    private static final int OFF_BLOCK = 3;
    private static final int INTERACT_MAIN = 4;
    private static final int INTERACT_OFF = 5;
    private static final int INTERACT_AT_MAIN = 6;
    private static final int INTERACT_AT_OFF = 7;
    private static final int INTERACT_EMPTY_MARKED = 8;

    private final PlayerProfile profile;
    private volatile long leftOldTime = System.currentTimeMillis(), rightOldTime = System.currentTimeMillis(),
                                lastAttack = System.currentTimeMillis(), lastBlockPlacement = System.currentTimeMillis(), lastCompletedDig = System.currentTimeMillis(), lastCancelledDig = System.currentTimeMillis();
    private volatile @MagicConstant(intValues = {USE_MAIN, USE_OFF, MAIN_BLOCK, OFF_BLOCK, INTERACT_MAIN, INTERACT_OFF, INTERACT_AT_MAIN, INTERACT_AT_OFF, INTERACT_EMPTY_MARKED}) int useType = USE_OFF;

    private final FloatList leftStackLong = new FloatArrayList();
    private final FloatList leftStack = new FloatArrayList();
    private volatile boolean leftEnabled = true;
    private AtomicInteger validLeftWindows = new AtomicInteger(), invalidLeftWindows = new AtomicInteger();

    private final FloatList rightStackLong = new FloatArrayList();
    private final FloatList rightStack = new FloatArrayList();
    private AtomicInteger validRightWindows = new AtomicInteger(), invalidRightWindows = new AtomicInteger();

    private Path outputFolder;

    private boolean entropyQuery = false;
    private boolean kurtosisQuery = false;
    private Map<String, Object> localCfg = new TreeMap<>();

    @Override
    public ConfigLabel config() {
        localCfg.put("enabled", false);
        localCfg.put("addGlobalVl", 20);
        return new ConfigLabel("auto_clicker", localCfg);
    }
    @Override
    public void applyConfig(Map<String, Object> params) {
        localCfg = params;
    }

    @Override
    public Map<String, Object> getConfig() {
        return localCfg;
    }


    public AutoClickerCheck(PlayerProfile profile) {
        this.profile = profile;
        if (CheckManager.classCheck(this.getClass()))
            this.localCfg = CheckManager.getConfig(this.getClass());
        outputFolder = MX.getInstance().getDataPath().resolve("clicks");
        outputFolder.toFile().mkdir();
    }

    @Override
    public void event(Object o) {
        if (!(boolean) localCfg.get("enabled") || VersionUtil.getVersion().isNewerThanOrEquals(ServerVersion.V_1_21_11)) return;
        if (o instanceof CPacketEvent) {
            var event = ((CPacketEvent) o).getPacketEvent();
            var type = event.getPacketType();
            switch (type) {
                case USE_ITEM -> {
                    WrapperPlayClientUseItem packet = new WrapperPlayClientUseItem(event);
                    if (packet.getHand() == InteractionHand.MAIN_HAND) {
                        if (useType == INTERACT_MAIN) {
                            return;
                        }
                        if (useType <= USE_OFF || useType == INTERACT_EMPTY_MARKED) {
                            markRight();
                        }
                    } else if (packet.getHand() == InteractionHand.OFF_HAND) {
                        if (useType == USE_OFF || useType == INTERACT_EMPTY_MARKED) {
                            markRight();
                        }
                    }
                    useType = packet.getHand() == InteractionHand.MAIN_HAND ? USE_MAIN : USE_OFF;
                }
                case PLAYER_DIGGING -> {
                    WrapperPlayClientPlayerDigging packet = new WrapperPlayClientPlayerDigging(event);
                    switch (packet.getAction()) {
                        case START_DIGGING -> {
                            long currMill = System.currentTimeMillis();
                            long lastCompletedDig = currMill - this.lastCompletedDig;
                            long lastCancelledDig = currMill - this.lastCancelledDig;
                            if (lastCompletedDig > 400 && lastCancelledDig >= 50) {
                                markLeft();
                            }
                            leftEnabled = false;
                        }
                        case FINISHED_DIGGING -> {
                            lastCompletedDig = System.currentTimeMillis();
                            leftEnabled = true;
                        }
                        case CANCELLED_DIGGING -> {
                            lastCancelledDig = System.currentTimeMillis();
                            leftEnabled = true;
                        }
                    }
                }
                case PLAYER_BLOCK_PLACEMENT -> {
                    WrapperPlayClientPlayerBlockPlacement packet = new WrapperPlayClientPlayerBlockPlacement(event);
                    if (packet.getHand() == InteractionHand.MAIN_HAND) {
                        markRight();
                    } else if (packet.getHand() == InteractionHand.OFF_HAND && useType == OFF_BLOCK) {
                        //TODO impossible scenario
                        return;
                    }
                    useType = packet.getHand() == InteractionHand.MAIN_HAND ? MAIN_BLOCK : OFF_BLOCK;
                    lastBlockPlacement = System.currentTimeMillis();
                }
                case ANIMATION -> {
                    if (leftEnabled) {
                        long currMill = System.currentTimeMillis();
                        long lastBlockPlacement = currMill - this.lastBlockPlacement;
                        long lastAttack = currMill - this.lastAttack;
                        long lastCompletedDig = currMill - this.lastCompletedDig;
                        long lastCancelledDig = currMill - this.lastCancelledDig;
                        if (lastBlockPlacement > 10 && lastAttack > 3 && lastCompletedDig > 300 && lastCancelledDig >= 50) {
                            markLeft();
                        }
                    }
                }
                default -> {
                    boolean attack = false;
                    if (VersionUtil.getVersion().isNewerThanOrEquals(ServerVersion.V_26_1)) {
                        attack = type == ATTACK;
                    } else {
                        if (type == INTERACT_ENTITY) {
                            WrapperPlayClientInteractEntity packet = new WrapperPlayClientInteractEntity(event);
                            if (packet.getAction() != WrapperPlayClientInteractEntity.InteractAction.ATTACK) {
                                int oldType = useType;
                                useType = packet.getAction() == WrapperPlayClientInteractEntity.InteractAction.INTERACT
                                                        ? packet.getHand() == InteractionHand.MAIN_HAND ? INTERACT_MAIN
                                                            : INTERACT_OFF
                                                        : packet.getHand() == InteractionHand.MAIN_HAND ? INTERACT_AT_MAIN
                                                            : INTERACT_AT_OFF;
                                boolean valid = switch (useType) {
                                    case INTERACT_AT_MAIN -> oldType == INTERACT_OFF || oldType < INTERACT_MAIN;
                                    case INTERACT_MAIN -> oldType == INTERACT_AT_MAIN;
                                    case INTERACT_AT_OFF -> oldType == INTERACT_MAIN;
                                    case INTERACT_OFF -> {
                                        Player player = event.getPlayer();
                                        if (oldType == INTERACT_AT_OFF && player.getInventory().getItemInOffHand().isEmpty()) {
                                            useType = INTERACT_EMPTY_MARKED;
                                            yield true;
                                        }
                                        yield false;
                                    }
                                    default -> throw new IllegalStateException("Unexpected value: " + oldType);
                                };

                                if (!valid) {
                                    //TODO impossible scenario
                                }
                            } else {
                                attack = true;
                            }
                        }
                    }
                    if (attack) {
                        if (!leftEnabled) {
                            //TODO impossible scenario
                            return;
                        }
                        lastAttack = System.currentTimeMillis();
                        markLeft();
                    }

                }
            }
        } else if (o instanceof BlockBreakEvent event) {
            if (event.isCancelled()) return;
            if (!leftEnabled) {
                leftEnabled = true;
                lastCompletedDig = System.currentTimeMillis();
            }
        }
    }

    private void markLeft() {
        if (!leftEnabled) return;

        float delay = (System.currentTimeMillis() - leftOldTime);
        if (delay < 1250) {
            leftStack.add(delay);
            if (leftStack.size() >= (kurtosisQuery ? 300 : 100)) {
                leftStackLong.addAll(leftStack);
                checkLeft();
                if (leftStackLong.size() >= 5000) {
                    checkLong(leftStackLong, validLeftWindows, invalidLeftWindows);
                    leftStackLong.clear();
                }
            }
        }
        leftOldTime = System.currentTimeMillis();
    }

    private void markRight() {
        float delay = (System.currentTimeMillis() - rightOldTime);
        if (delay < 1250) {
            rightStack.add(delay);
            if (rightStack.size() >= (kurtosisQuery ? 300 : 100)) {
                rightStackLong.addAll(rightStack);
                checkRight();
                if (rightStackLong.size() >= 5000) {
                    checkLong(rightStackLong, validRightWindows, invalidRightWindows);
                    rightStackLong.clear();
                }
            }
        }
        rightOldTime = System.currentTimeMillis();
    }

    private void checkLeft() {
        check(leftStack, true);
    }

    private void checkRight() {
        check(rightStack, false);
    }

    private void check(@NotNull FloatList stack, boolean left) {
        { // analysis
            final DoubleList shannonStack = new DoubleArrayList();
            final DoubleList localDeltaStack = new DoubleArrayList();
            int size = kurtosisQuery ? 30 : 20;
            for (double delay : stack) {
                localDeltaStack.add(delay);
                if (localDeltaStack.size() >= size) {
                    shannonStack.add(Statistics.getShannonEntropy(localDeltaStack));
                    localDeltaStack.clear();
                }
            }
            final float vl = ((Number) localCfg.get("addGlobalVl")).floatValue() / 10;
            double kurtosis = Statistics.getKurtosis(stack);
            profile.debug("&7Auto Clicker Kurtosis (" + kurtosis + ") => <stack>: " + kurtosis);
            if (kurtosis <= 0 || Double.isNaN(kurtosis)) {
                if (kurtosisQuery) {
                    profile.punish(
                            AUTO_CLICK,
                            (left
                             ? "Left Click "
                             : "Right Click ") + "Analysis <negative> [" + kurtosis + "]" + " => Recorded <data> (" + stack + ")",
                            vl
                    );
                    profile.flag(AUTO_CLICK, MetricType.KURTOSIS, (float) kurtosis);
                } else {
                    kurtosisQuery = true;
                }
            } else {
                kurtosisQuery = false;
                final List<Float> jiff = Statistics.getJiffDelta(shannonStack, 2);
                double min = Statistics.getMin(jiff);
                double max = Statistics.getMax(jiff);
                profile.debug("&7Auto Clicker Entropy: (" + min + ", " + max + ")" + ", Entropy: (" + jiff + ") => Initial Entropy Size: " + shannonStack.size() + ". Query? " + entropyQuery);
                if (min < 0.04 && max < 0.06) {
                    if (!entropyQuery) {
                        entropyQuery = true;
                    } else {
                        profile.punish(AUTO_CLICK, (left ? "Left Click " : "Right Click ") + "Analysis <min> (" + jiff + ") => " + min + " => Recorded <data> (" + stack + ")", vl);
                        profile.flag(AUTO_CLICK, MetricType.MIN, (float) min);
                        profile.flag(AUTO_CLICK, MetricType.MAX, (float) max);
                    }
                } else {
                    entropyQuery = false;
                }
            }
        }
        stack.clear();
    }


    private void checkLong(@NotNull FloatList stack, @NotNull AtomicInteger validWindows, @NotNull AtomicInteger invalidWindows) {
        int valid = validWindows.get();
        int invalid = invalidWindows.get();

        ObjectList<Window> windows = generateWindows(stack);

        validWindows.getAndAccumulate(valid, Integer::sum);
        invalidWindows.getAndAccumulate(invalid, Integer::sum);

        var currentTime = Instant.now();
        try (FileWriter outputWriter = new FileWriter(outputFolder.resolve(currentTime.toString() + ".txt").toFile());) {
            int count = 1;
            outputWriter.append("UUID: ").append(profile.getPlayer().getUniqueId().toString()).append("\n");
            for (var window : windows) {
                outputWriter.append("Window ").append(String.valueOf(count)).append("\n");
                outputWriter.append("ac: ").append(Arrays.toString(window.ac())).append("\n");
                outputWriter.append("mean: ").append(String.valueOf(window.mean())).append("\n");
                outputWriter.append("std: ").append(String.valueOf(window.std())).append("\n");
                outputWriter.append("cofvar: ").append(String.valueOf(window.cofvar())).append("\n");
                outputWriter.append("longestTolerantStreak: ").append(String.valueOf(window.longestTolerantStreak())).append("\n");
                outputWriter.append("fractionInMedian: ").append(String.valueOf(window.fractionInMedian())).append("\n\n");

                count++;
            }
        } catch (IOException e) {
            MX.getInstance().getSLF4JLogger().error("Failed to write long clicks for {}!", profile.getPlayer().getUniqueId(), e);
        }
    }

    private ObjectList<Window> generateWindows(@NotNull FloatList stack) {
        ObjectList<Window> windows = new ObjectArrayList<>();

        final int lags = 10;
        final int sizePerWindow = 500;
        int times = stack.size() / sizePerWindow;
        final int size = sizePerWindow / 2;
        final int tolerance = 20;

        for (int i = 0; i < times; i++) {
            int in = i * size;
            var intervalList = stack.subList(in, in + sizePerWindow);
            int count = intervalList.size();
            if (count == 0) continue;

            double mean = Statistics.getMean(intervalList);
            double std = Statistics.getStandardDeviation(intervalList);
            double cv = Statistics.getCoefficientOfVariation(intervalList);

            double[] ac = Statistics.getAutoCorrelation(intervalList, mean, lags);

            double median = Statistics.getMedian(intervalList);
            double fractionInTolerance = Statistics.getFractionInMedianTolerance(intervalList.doubleParallelStream(), median, count, tolerance);

            var iter = intervalList.iterator();

            float previousInterval = iter.nextFloat();

            int currentStreak = 0;
            int longestTolerantStreak = 0;

            while (iter.hasNext()) {
                float interval = iter.nextFloat();
                if (Math.abs(interval - previousInterval) <= tolerance) {
                    currentStreak++;
                } else {
                    if (currentStreak > longestTolerantStreak) {
                        longestTolerantStreak = currentStreak;
                    }
                    currentStreak = 0;
                }
                previousInterval = interval;
            }

            if (currentStreak < longestTolerantStreak) {
                longestTolerantStreak = currentStreak;
            }

            windows.add(new Window(ac, mean, std, cv, longestTolerantStreak, fractionInTolerance));
        }
        return windows;
    }

    public record Window(double[] ac, double mean, double std, double cofvar, long longestTolerantStreak, double fractionInMedian) {}
}
