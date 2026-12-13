package com.lazyvillager.compat;

import java.util.function.Predicate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.schedule.Activity;

/** Version specific calls, Minecraft 1.21.1. Each era has its own copy in common/src/<era>/java. */
public final class Compat {
    private Compat() {}

    /** What the villager's schedule says it should be doing now (WORK, REST, ...). Same as Brain.updateActivityFromSchedule. */
    public static Activity scheduledActivity(Villager villager, ServerLevel level) {
        return villager.getBrain().getSchedule().getActivityAt((int) (level.getDayTime() % 24000L));
    }

    public static boolean shouldRestock(Villager villager, ServerLevel level) {
        return villager.shouldRestock();
    }

    /** Is this POI a workstation for the villager's current profession? */
    public static boolean holdsJobSite(Villager villager, Holder<PoiType> poi) {
        return villager.getVillagerData().getProfession().heldJobSite().test(poi);
    }

    public static String dimensionId(ServerLevel level) {
        return level.dimension().location().toString();
    }

    /** Operators only (permission level 2, like /kill). */
    public static Predicate<CommandSourceStack> isAdmin() {
        return source -> source.hasPermission(2);
    }
}
