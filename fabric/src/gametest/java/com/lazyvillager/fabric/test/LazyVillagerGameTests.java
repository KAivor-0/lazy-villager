package com.lazyvillager.fabric.test;

import com.lazyvillager.test.LazyVillagerBenchmark;
import com.lazyvillager.test.LazyVillagerTests;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/** Registers the shared {@link LazyVillagerTests} with Fabric's game test API. */
public final class LazyVillagerGameTests {
    @GameTest(maxTicks = 200)
    public void trappedVillagerGoesLazy(GameTestHelper helper) {
        LazyVillagerTests.trappedVillagerGoesLazy(helper);
    }

    @GameTest(maxTicks = 200)
    public void villagerWithOpenSideKeepsAi(GameTestHelper helper) {
        LazyVillagerTests.villagerWithOpenSideKeepsAi(helper);
    }

    @GameTest(maxTicks = 400)
    public void openingTheCellWakesVillager(GameTestHelper helper) {
        LazyVillagerTests.openingTheCellWakesVillager(helper);
    }

    @GameTest(maxTicks = 200)
    public void unemployedVillagerKeepsAi(GameTestHelper helper) {
        LazyVillagerTests.unemployedVillagerKeepsAi(helper);
    }

    @GameTest(maxTicks = 200)
    public void ironFarmVillagerWithBedKeepsAi(GameTestHelper helper) {
        LazyVillagerTests.ironFarmVillagerWithBedKeepsAi(helper);
    }

    @GameTest(maxTicks = 200)
    public void villagerInBoatGoesLazy(GameTestHelper helper) {
        LazyVillagerTests.villagerInBoatGoesLazy(helper);
    }

    @GameTest(maxTicks = 3000)
    public void lazyVillagerRestocks(GameTestHelper helper) {
        LazyVillagerTests.lazyVillagerRestocks(helper);
    }

    @GameTest(maxTicks = 200)
    public void keptAwakeVillagerKeepsAi(GameTestHelper helper) {
        LazyVillagerTests.keptAwakeVillagerKeepsAi(helper);
    }

    @GameTest(maxTicks = 20)
    public void keepAwakeIsSavedWithVillager(GameTestHelper helper) {
        LazyVillagerTests.keepAwakeIsSavedWithVillager(helper);
    }

    @GameTest(maxTicks = 20)
    public void commandsAreRegistered(GameTestHelper helper) {
        LazyVillagerTests.commandsAreRegistered(helper);
    }

    /** Skipped unless started with -Pbenchmark. */
    @GameTest(maxTicks = LazyVillagerBenchmark.MAX_TICKS, structure = "lazyvillager:benchmark_area")
    public void tradingHallBenchmark(GameTestHelper helper) {
        LazyVillagerBenchmark.run(helper);
    }
}
