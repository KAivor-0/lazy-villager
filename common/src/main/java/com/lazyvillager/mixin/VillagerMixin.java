package com.lazyvillager.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.lazyvillager.LazyLogic;
import com.lazyvillager.duck.LazyVillagerState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Villager.class)
public abstract class VillagerMixin implements LazyVillagerState {
    @Unique private boolean lazyvillager$lazy;
    @Unique private Vec3 lazyvillager$lazyPos = Vec3.ZERO;
    @Unique private boolean lazyvillager$wasPassenger;
    @Unique private long lazyvillager$cooldownUntil;
    @Unique private boolean lazyvillager$keepAwake;

    @Unique private static final String KEEP_AWAKE_KEY = "lazyvillager_keep_awake";

    /** Skip the expensive brain tick while the villager is lazy. */
    @WrapOperation(
        method = "customServerAiStep",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/ai/Brain;tick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;)V"
        )
    )
    private void lazyvillager$maybeSkipBrain(Brain<?> brain, ServerLevel level, LivingEntity body, Operation<Void> original) {
        if (LazyLogic.shouldTickBrain((Villager) (Object) this, level)) {
            original.call(brain, level, body);
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void lazyvillager$save(ValueOutput output, CallbackInfo ci) {
        if (this.lazyvillager$keepAwake) {
            output.putBoolean(KEEP_AWAKE_KEY, true);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void lazyvillager$load(ValueInput input, CallbackInfo ci) {
        this.lazyvillager$keepAwake = input.getBooleanOr(KEEP_AWAKE_KEY, false);
    }

    @Override public boolean lazyvillager$isLazy() { return this.lazyvillager$lazy; }
    @Override public void lazyvillager$setLazy(boolean lazy) { this.lazyvillager$lazy = lazy; }
    @Override public Vec3 lazyvillager$getLazyPos() { return this.lazyvillager$lazyPos; }
    @Override public void lazyvillager$setLazyPos(Vec3 pos) { this.lazyvillager$lazyPos = pos; }
    @Override public boolean lazyvillager$wasPassenger() { return this.lazyvillager$wasPassenger; }
    @Override public void lazyvillager$setWasPassenger(boolean passenger) { this.lazyvillager$wasPassenger = passenger; }
    @Override public long lazyvillager$getCooldownUntil() { return this.lazyvillager$cooldownUntil; }
    @Override public void lazyvillager$setCooldownUntil(long gameTime) { this.lazyvillager$cooldownUntil = gameTime; }
    @Override public boolean lazyvillager$isKeepAwake() { return this.lazyvillager$keepAwake; }
    @Override public void lazyvillager$setKeepAwake(boolean keepAwake) { this.lazyvillager$keepAwake = keepAwake; }
}
