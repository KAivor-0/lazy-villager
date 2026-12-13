package com.lazyvillager.duck;

import net.minecraft.world.phys.Vec3;

/**
 * Extra per-villager state, added to {@code Villager} by VillagerMixin.
 * Not saved: after a world load the villager is checked again within 5 seconds.
 */
public interface LazyVillagerState {
    boolean lazyvillager$isLazy();

    void lazyvillager$setLazy(boolean lazy);

    /** Where the villager was when it became lazy. Moving away from it wakes the villager. */
    Vec3 lazyvillager$getLazyPos();

    void lazyvillager$setLazyPos(Vec3 pos);

    boolean lazyvillager$wasPassenger();

    void lazyvillager$setWasPassenger(boolean passenger);

    /** Game time before which the villager may not become lazy again (e.g. after being hurt). */
    long lazyvillager$getCooldownUntil();

    void lazyvillager$setCooldownUntil(long gameTime);

    /** Set by an admin with /lazyvillager keepawake: this villager always keeps its AI. Saved with the villager. */
    boolean lazyvillager$isKeepAwake();

    void lazyvillager$setKeepAwake(boolean keepAwake);
}
