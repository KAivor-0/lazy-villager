package com.lazyvillager.test;

import com.lazyvillager.LazyConfig;
import com.lazyvillager.LazyVillager;
import com.lazyvillager.duck.LazyVillagerState;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.level.block.Blocks;

/**
 * Trading hall benchmark: N librarians, each in its own 1x1 cell with a lectern.
 *
 * <p>Measures the server's tick time (MSPT) in three phases, in the same world:
 * mod OFF, mod ON, mod OFF again (the second OFF phase shows that the gain isn't just the JVM warming up).
 *
 * <p>Only runs when started with {@code -Dlazyvillager.benchmark=true}
 * ({@code ./gradlew :fabric:runGameTest -Pbenchmark} or {@code :neoforge:runGameTestServer -Pbenchmark}).
 * Writes {@code lazyvillager-benchmark.json} into the run folder.
 */
public final class LazyVillagerBenchmark {
    public static final String NAME = "trading_hall_benchmark";
    public static final int VILLAGERS = Integer.getInteger("lazyvillager.benchmark.villagers", 200);

    /** The benchmark area (structure benchmark_area, 44 x 4 x 64) fits 20 x 20 cells. */
    private static final int COLUMNS = 20;
    public static final int MAX_VILLAGERS = 400;
    private static final int SETUP = 100;
    private static final int WARMUP = 300;    // let villagers settle (and become lazy) before measuring
    private static final int MEASURE = 1200;  // 1 minute of game time per phase
    private static final int SAMPLE = 100;    // the server keeps the last 100 tick times
    private static final int PHASE = WARMUP + MEASURE;
    public static final int MAX_TICKS = SETUP + 3 * PHASE + 200;

    private LazyVillagerBenchmark() {}

    public static boolean enabled() {
        return Boolean.getBoolean("lazyvillager.benchmark");
    }

    public static void run(GameTestHelper helper) {
        if (!enabled()) {
            helper.succeed(); // normal test runs skip the benchmark
            return;
        }

        if (VILLAGERS < 1 || VILLAGERS > MAX_VILLAGERS) {
            throw TestCompat.failure(helper, "villagers must be between 1 and " + MAX_VILLAGERS + ", got " + VILLAGERS);
        }

        LazyConfig config = LazyConfig.get();
        boolean wasEnabled = config.enabled;
        config.enabled = false;

        List<Villager> villagers = buildHall(helper);
        MinecraftServer server = helper.getLevel().getServer();

        String[] phaseNames = {"vanilla (mod off)", "Lazy Villager (mod on)", "vanilla again (mod off)"};
        List<List<Double>> samples = new ArrayList<>();
        int[] lazyCounts = new int[3];
        for (int i = 0; i < 3; i++) {
            samples.add(new ArrayList<>());
        }

        helper.onEachTick(() -> {
            long t = helper.getTick();
            if (t < SETUP) return;
            int phase = (int) ((t - SETUP) / PHASE);
            long inPhase = (t - SETUP) % PHASE;
            if (phase > 2) return;

            if (inPhase == 0) {
                config.enabled = phase == 1;
                LazyVillager.LOGGER.info("[benchmark] phase {}: {}", phase + 1, phaseNames[phase]);
            }
            if (inPhase >= WARMUP && (inPhase - WARMUP) % SAMPLE == 0 && inPhase > WARMUP) {
                samples.get(phase).add(averageMspt(server));
            }
            if (inPhase == WARMUP) {
                lazyCounts[phase] = countLazy(villagers);
            }
            if (inPhase == PHASE - 1) {
                samples.get(phase).add(averageMspt(server));
            }
        });

        helper.runAfterDelay(SETUP + 3L * PHASE + 5, () -> {
            config.enabled = wasEnabled;
            String report = report(phaseNames, samples, lazyCounts, villagers);
            LazyVillager.LOGGER.info("[benchmark]\n{}", report);
            if (lazyCounts[1] < villagers.size() * 0.95) {
                throw TestCompat.failure(helper, "only " + lazyCounts[1] + " of " + villagers.size() + " villagers became lazy");
            }
            helper.succeed();
        });
    }

    /** Average milliseconds per tick over the last 100 ticks. */
    private static double averageMspt(MinecraftServer server) {
        long total = 0;
        long[] times = server.getTickTimesNanos();
        for (long time : times) {
            total += time;
        }
        return total / (double) times.length / 1_000_000.0;
    }

    private static int countLazy(List<Villager> villagers) {
        int lazy = 0;
        for (Villager villager : villagers) {
            if (villager.isAlive() && ((LazyVillagerState) villager).lazyvillager$isLazy()) lazy++;
        }
        return lazy;
    }

    /**
     * Rows of cells. Cell row r is at z = 1 + 3r: lectern at z = 3r (north), stone at z = 3r + 2 (south),
     * stone pillars at even x. Floor at y = 0, walls 2 high.
     */
    private static List<Villager> buildHall(GameTestHelper helper) {
        int rows = (VILLAGERS + COLUMNS - 1) / COLUMNS;
        int maxX = COLUMNS * 2;
        int maxZ = rows * 3;
        for (int x = 0; x <= maxX; x++) {
            for (int z = 0; z <= maxZ; z++) {
                helper.setBlock(x, 0, z, Blocks.STONE);
                boolean cell = x % 2 == 1 && z % 3 == 1;
                boolean lectern = x % 2 == 1 && z % 3 == 0 && z < maxZ;
                if (cell) continue;
                helper.setBlock(x, 1, z, lectern ? Blocks.LECTERN : Blocks.STONE);
                helper.setBlock(x, 2, z, Blocks.STONE);
            }
        }

        List<Villager> villagers = new ArrayList<>();
        for (int i = 0; i < VILLAGERS; i++) {
            BlockPos pos = new BlockPos(1 + 2 * (i % COLUMNS), 1, 1 + 3 * (i / COLUMNS));
            Villager villager = helper.spawn(EntityTypes.VILLAGER, pos);
            villager.setVillagerData(villager.getVillagerData().withProfession(helper.getLevel().registryAccess(), VillagerProfession.LIBRARIAN));
            villager.setVillagerXp(1);
            villager.refreshBrain(helper.getLevel());
            villagers.add(villager);
            // Claim the lectern once the game has registered it (next tick), like a real villager.
            helper.runAfterDelay(5, () -> {
                BlockPos lectern = helper.absolutePos(pos.north());
                helper.getLevel().getPoiManager().take(poi -> true, (poi, p) -> p.equals(lectern), lectern, 1);
                villager.getBrain().setMemory(MemoryModuleType.JOB_SITE, GlobalPos.of(helper.getLevel().dimension(), lectern));
            });
        }
        return villagers;
    }

    private static String report(String[] phaseNames, List<List<Double>> samples, int[] lazyCounts, List<Villager> villagers) {
        StringBuilder text = new StringBuilder();
        StringBuilder json = new StringBuilder("{\n  \"villagers\": " + villagers.size() + ",\n  \"phases\": [\n");
        text.append(String.format(Locale.ROOT, "Trading hall benchmark, %d villagers%n", villagers.size()));
        for (int i = 0; i < 3; i++) {
            List<Double> s = samples.get(i);
            double avg = s.stream().mapToDouble(Double::doubleValue).average().orElse(Double.NaN);
            double min = s.stream().mapToDouble(Double::doubleValue).min().orElse(Double.NaN);
            double max = s.stream().mapToDouble(Double::doubleValue).max().orElse(Double.NaN);
            text.append(String.format(Locale.ROOT, "  %-26s avg %6.2f ms/tick  (min %.2f, max %.2f)  lazy villagers: %d%n",
                phaseNames[i], avg, min, max, lazyCounts[i]));
            json.append(String.format(Locale.ROOT,
                "    {\"name\": \"%s\", \"avgMspt\": %.3f, \"minMspt\": %.3f, \"maxMspt\": %.3f, \"lazyVillagers\": %d, \"samples\": %s}%s%n",
                phaseNames[i], avg, min, max, lazyCounts[i], s.toString(), i < 2 ? "," : ""));
        }
        json.append("  ]\n}\n");
        try {
            Files.writeString(Path.of("lazyvillager-benchmark.json"), json);
        } catch (IOException e) {
            LazyVillager.LOGGER.warn("[benchmark] could not write results: {}", e.getMessage());
        }
        return text.toString();
    }
}
