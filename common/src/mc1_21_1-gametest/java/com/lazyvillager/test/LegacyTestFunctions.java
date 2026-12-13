package com.lazyvillager.test;

import java.util.List;
import net.minecraft.gametest.framework.TestFunction;

/**
 * Minecraft 1.21.1 still uses the old game test system (TestFunction lists from a @GameTestGenerator).
 * This turns the shared test cases into that form; each loader's 1.21.1 test class returns it.
 */
public final class LegacyTestFunctions {
    private static final String BATCH = "lazyvillager";

    private LegacyTestFunctions() {}

    public static List<TestFunction> all() {
        // With -Pbenchmark only the benchmark runs, alone, so other tests don't disturb the timing.
        if (LazyVillagerBenchmark.enabled()) {
            return List.of(new TestFunction(BATCH, LazyVillagerBenchmark.NAME, "lazyvillager:benchmark_area",
                LazyVillagerBenchmark.MAX_TICKS, 0, true, LazyVillagerBenchmark::run));
        }
        return LazyVillagerTests.ALL.stream()
            .map(test -> new TestFunction(BATCH, test.name(), "lazyvillager:empty_8", test.maxTicks(), 0, true, test.body()))
            .toList();
    }
}
