package com.lazyvillager.neoforge.test;

import com.lazyvillager.LazyVillager;
import com.lazyvillager.test.LazyVillagerBenchmark;
import com.lazyvillager.test.LazyVillagerTests;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/** Registers the shared {@link LazyVillagerTests} with NeoForge. Called by reflection from the mod class. */
public final class NeoForgeGameTests {
    /** Empty test areas, see common/src/gametest/resources/data/lazyvillager/structure. */
    private static final Identifier STRUCTURE = id("empty_8");
    private static final Identifier BENCHMARK_STRUCTURE = id("benchmark_area");

    private NeoForgeGameTests() {}

    public static void register(IEventBus modBus) {
        // With -Pbenchmark only the benchmark runs, alone, so other tests don't disturb the timing.
        List<LazyVillagerTests.Case> tests = LazyVillagerBenchmark.enabled()
            ? List.of(new LazyVillagerTests.Case(LazyVillagerBenchmark.NAME, LazyVillagerBenchmark.MAX_TICKS, LazyVillagerBenchmark::run))
            : LazyVillagerTests.ALL;
        Identifier structure = LazyVillagerBenchmark.enabled() ? BENCHMARK_STRUCTURE : STRUCTURE;

        modBus.addListener((RegisterEvent event) -> {
            if (event.getRegistryKey().equals(Registries.TEST_FUNCTION)) {
                for (LazyVillagerTests.Case test : tests) {
                    event.register(Registries.TEST_FUNCTION, id(test.name()), test::body);
                }
            }
        });

        modBus.addListener((RegisterGameTestsEvent event) -> {
            Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(id("default"));
            for (LazyVillagerTests.Case test : tests) {
                ResourceKey<Consumer<GameTestHelper>> function = ResourceKey.create(Registries.TEST_FUNCTION, id(test.name()));
                event.registerTest(id(test.name()), new FunctionGameTestInstance(
                    function, new TestData<>(environment, structure, test.maxTicks(), 0, true)));
            }
        });
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(LazyVillager.MOD_ID, path);
    }
}
