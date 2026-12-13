package com.lazyvillager;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Settings, stored in {@code config/lazyvillager.json}. Missing values fall back to the defaults
 * below; the file is rewritten on load so new options show up for players.
 * Reload in game with {@code /lazyvillager reload}.
 */
public final class LazyConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "lazyvillager.json";

    private static Path file;
    private static LazyConfig current = new LazyConfig();

    // ------------------------------------------------------------------ options (defaults)

    /** Master switch. When false, every villager behaves exactly like vanilla. */
    public boolean enabled = true;
    /** How often each villager is checked, in ticks (20 = 1 second). */
    public int checkIntervalTicks = 100;
    /** A bed this close to a villager means iron farm / breeder: it keeps its AI. 0 turns the rule off. */
    public double farmBedDistance = 8.0;
    /** Make villagers sitting in boats and minecarts lazy too. */
    public boolean lazyInVehicles = true;
    /** Lazy villagers restock at their workstation (same rules as vanilla). */
    public boolean restock = true;
    /** Lazy villagers play their work sound when they work at their workstation, like vanilla. */
    public boolean workSounds = true;
    /** After being hurt, a villager keeps its AI for this many ticks (panic, reputation). */
    public int hurtCooldownTicks = 600;

    // ------------------------------------------------------------------ access

    public static LazyConfig get() {
        return current;
    }

    /** Called once by each loader at startup. */
    public static void init(Path configDir) {
        file = configDir.resolve(FILE_NAME);
        reload();
    }

    /** Re-reads the file. Returns an error message, or null if it loaded fine. */
    public static String reload() {
        if (file == null) {
            return "config not initialised";
        }
        LazyConfig loaded = new LazyConfig();
        String error = null;
        if (Files.exists(file)) {
            try (Reader reader = Files.newBufferedReader(file)) {
                LazyConfig fromFile = GSON.fromJson(reader, LazyConfig.class);
                if (fromFile != null) {
                    loaded = fromFile;
                }
            } catch (Exception e) {
                error = "Could not read " + file + ": " + e.getMessage() + " (using defaults)";
                LazyVillager.LOGGER.error(error);
            }
        }
        loaded.clamp();
        current = loaded;
        if (error == null) {
            save();
        }
        return error;
    }

    private void clamp() {
        checkIntervalTicks = Math.max(1, Math.min(checkIntervalTicks, 6000));
        farmBedDistance = Math.max(0.0, Math.min(farmBedDistance, 64.0));
        hurtCooldownTicks = Math.max(0, hurtCooldownTicks);
    }

    private static void save() {
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file)) {
                GSON.toJson(current, writer);
            }
        } catch (IOException e) {
            LazyVillager.LOGGER.warn("Could not write {}: {}", file, e.getMessage());
        }
    }
}
