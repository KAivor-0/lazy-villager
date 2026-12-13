package com.lazyvillager.fabric;

import com.lazyvillager.LazyCommands;
import com.lazyvillager.LazyVillager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;

public final class LazyVillagerFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        LazyVillager.init("Fabric", FabricLoader.getInstance().getConfigDir());
        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) -> LazyCommands.register(dispatcher));
    }
}
