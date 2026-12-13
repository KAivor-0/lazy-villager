package com.lazyvillager.fabric.test;

import com.lazyvillager.test.LegacyTestFunctions;
import java.util.Collection;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;

/** Fabric game tests on Minecraft 1.21.1 (old test system). Test bodies are shared, see common/src/gametest. */
public class LazyVillagerGameTests {
    @GameTestGenerator
    public Collection<TestFunction> lazyVillagerTests() {
        return LegacyTestFunctions.all();
    }
}
