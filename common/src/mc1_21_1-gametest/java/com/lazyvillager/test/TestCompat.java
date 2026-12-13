package com.lazyvillager.test;

import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.npc.Villager;

/** Test calls that differ between versions. Minecraft 1.21.1. */
final class TestCompat {
    private TestCompat() {}

    static RuntimeException failure(GameTestHelper helper, String message) {
        return new GameTestAssertException(message);
    }

    /** Saves {@code from} and loads the result into {@code to}, like a chunk unload and reload. */
    static void copySaveData(GameTestHelper helper, Villager from, Villager to) {
        CompoundTag tag = new CompoundTag();
        from.saveWithoutId(tag);
        to.load(tag);
    }
}
