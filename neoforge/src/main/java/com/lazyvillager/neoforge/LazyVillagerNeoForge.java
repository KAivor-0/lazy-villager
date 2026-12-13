package com.lazyvillager.neoforge;

import com.lazyvillager.LazyCommands;
import com.lazyvillager.LazyVillager;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;

@Mod(LazyVillager.MOD_ID)
public final class LazyVillagerNeoForge {
    /** Only exists in test runs (the gametest source set), never in the released jar. */
    private static final String TEST_REGISTRAR = "com.lazyvillager.neoforge.test.NeoForgeGameTests";

    public LazyVillagerNeoForge(IEventBus modBus) {
        LazyVillager.init("NeoForge", FMLPaths.CONFIGDIR.get());
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> LazyCommands.register(event.getDispatcher()));

        if (GameTestHooks.isGametestEnabled()) {
            try {
                Class.forName(TEST_REGISTRAR).getMethod("register", IEventBus.class).invoke(null, modBus);
            } catch (ClassNotFoundException e) {
                // Normal game with game tests switched on: our tests just aren't on the classpath.
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Could not register Lazy Villager game tests", e);
            }
        }
    }
}
