package com.lazyvillager.compat;

import java.util.function.Predicate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.schedule.Activity;

/** Version specific calls, Minecraft 26.x. Each era has its own copy in common/src/<era>/java. */
public final class Compat {
    private Compat() {}

    /** What the villager's schedule says it should be doing now (WORK, REST, ...). */
    public static Activity scheduledActivity(Villager villager, ServerLevel level) {
        return level.environmentAttributes().getValue(EnvironmentAttributes.VILLAGER_ACTIVITY, villager.position());
    }

    public static boolean shouldRestock(Villager villager, ServerLevel level) {
        return villager.shouldRestock(level);
    }

    /** Is this POI a workstation for the villager's current profession? */
    public static boolean holdsJobSite(Villager villager, Holder<PoiType> poi) {
        return villager.getVillagerData().profession().value().heldJobSite().test(poi);
    }

    public static String dimensionId(ServerLevel level) {
        return level.dimension().identifier().toString();
    }

    /** Operators only (permission level 2, like /kill). */
    public static Predicate<CommandSourceStack> isAdmin() {
        return AdminCheck.isAdmin();
    }
}
