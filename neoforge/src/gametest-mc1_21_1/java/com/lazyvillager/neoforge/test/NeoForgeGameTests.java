package com.lazyvillager.neoforge.test;

import com.lazyvillager.LazyVillager;
import com.lazyvillager.test.LegacyTestFunctions;
import java.util.Collection;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.gametest.GameTestHolder;

/**
 * NeoForge game tests on Minecraft 1.21.1 (old test system). NeoForge finds this class through
 * {@link GameTestHolder} by itself; the namespace lets -Dneoforge.enabledGameTestNamespaces pick it.
 */
@GameTestHolder(LazyVillager.MOD_ID)
public class NeoForgeGameTests {
    /** Called by the mod class on newer versions; nothing to do here. */
    public static void register(IEventBus modBus) {}

    @GameTestGenerator
    public static Collection<TestFunction> lazyVillagerTests() {
        return LegacyTestFunctions.all();
    }
}
