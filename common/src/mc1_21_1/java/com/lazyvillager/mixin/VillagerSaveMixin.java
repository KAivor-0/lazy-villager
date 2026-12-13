package com.lazyvillager.mixin;

import com.lazyvillager.duck.LazyVillagerState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.npc.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Saves the admin keep-awake flag with the villager (Minecraft 1.21.1, NBT save API). */
@Mixin(Villager.class)
public abstract class VillagerSaveMixin {
    private static final String KEEP_AWAKE_KEY = "lazyvillager_keep_awake";

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void lazyvillager$save(CompoundTag tag, CallbackInfo ci) {
        if (((LazyVillagerState) this).lazyvillager$isKeepAwake()) {
            tag.putBoolean(KEEP_AWAKE_KEY, true);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void lazyvillager$load(CompoundTag tag, CallbackInfo ci) {
        ((LazyVillagerState) this).lazyvillager$setKeepAwake(tag.getBoolean(KEEP_AWAKE_KEY));
    }
}
