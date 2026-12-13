package com.lazyvillager.mixin;

import com.lazyvillager.duck.LazyVillagerState;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Saves the admin keep-awake flag with the villager (Minecraft 26.x save API). */
@Mixin(Villager.class)
public abstract class VillagerSaveMixin {
    private static final String KEEP_AWAKE_KEY = "lazyvillager_keep_awake";

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void lazyvillager$save(ValueOutput output, CallbackInfo ci) {
        if (((LazyVillagerState) this).lazyvillager$isKeepAwake()) {
            output.putBoolean(KEEP_AWAKE_KEY, true);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void lazyvillager$load(ValueInput input, CallbackInfo ci) {
        ((LazyVillagerState) this).lazyvillager$setKeepAwake(input.getBooleanOr(KEEP_AWAKE_KEY, false));
    }
}
