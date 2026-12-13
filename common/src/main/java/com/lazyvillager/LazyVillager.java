package com.lazyvillager;

import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Loader-independent entry point. Each loader calls {@link #init} once at startup.
 */
public final class LazyVillager {
    public static final String MOD_ID = "lazyvillager";
    public static final Logger LOGGER = LoggerFactory.getLogger("Lazy Villager");

    private LazyVillager() {}

    public static void init(String loader, Path configDir) {
        LazyConfig.init(configDir);
        LOGGER.info("Lazy Villager loaded on {}", loader);
    }
}
