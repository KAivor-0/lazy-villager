package com.lazyvillager.test;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

/** Test calls that differ between versions. Minecraft 26.x and 1.21.11. */
final class TestCompat {
    private TestCompat() {}

    static RuntimeException failure(GameTestHelper helper, String message) {
        return helper.assertionException(message);
    }

    /** Saves {@code from} and loads the result into {@code to}, like a chunk unload and reload. */
    static void copySaveData(GameTestHelper helper, Villager from, Villager to) {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
        from.saveWithoutId(output);
        to.load(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), output.buildResult()));
    }
}
