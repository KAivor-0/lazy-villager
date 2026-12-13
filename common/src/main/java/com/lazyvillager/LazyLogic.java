package com.lazyvillager;

import com.lazyvillager.duck.LazyVillagerState;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Decides when a villager is "lazy" (its brain is not ticked) and runs the small
 * amount of work a lazy villager still needs (restocking, looking at its customer).
 *
 * <p>All checks are conservative: when in doubt, the villager keeps its normal AI.
 */
public final class LazyLogic {
    /** Vanilla WorkAtPoi checks every 300 ticks with a 50% chance. */
    static final int WORK_INTERVAL = 300;
    /** Vanilla WorkAtPoi only works within this distance of the job site. */
    static final double WORK_DISTANCE = 1.73;
    /** Highest block a villager can step onto (vanilla step height is 0.6). */
    static final double STEP_HEIGHT = 0.6;
    /** Villager hitbox height. */
    static final double VILLAGER_HEIGHT = 1.95;

    private LazyLogic() {}

    /**
     * Called instead of {@code brain.tick()} from {@code Villager.customServerAiStep}.
     *
     * @return true if the vanilla brain should tick this tick
     */
    public static boolean shouldTickBrain(Villager villager, ServerLevel level) {
        LazyVillagerState state = (LazyVillagerState) villager;
        LazyConfig config = LazyConfig.get();
        long time = level.getGameTime();

        // Mod switched off or villager excluded by an admin: plain vanilla.
        if (!config.enabled || state.lazyvillager$isKeepAwake()) {
            if (state.lazyvillager$isLazy()) {
                wake(villager, state, time);
            }
            return true;
        }

        boolean checkTick = (time + villager.getId()) % config.checkIntervalTicks == 0;

        if (state.lazyvillager$isLazy()) {
            if (mustWakeNow(villager, state)) {
                wake(villager, state, time);
                return true;
            }
            if (checkTick && !isEligible(villager, level)) {
                wake(villager, state, time);
                return true;
            }
            lazyTick(villager, level, time);
            return false;
        }

        if (checkTick && time >= state.lazyvillager$getCooldownUntil() && isEligible(villager, level)) {
            makeLazy(villager, state, level);
            lazyTick(villager, level, time);
            return false;
        }
        return true;
    }

    // ------------------------------------------------------------------ eligibility

    /** All conditions for making a villager lazy. See PLAN.md section 8. */
    public static boolean isEligible(Villager villager, ServerLevel level) {
        return whyNotEligible(villager, level) == null;
    }

    /**
     * Explains why a villager can't become lazy, or returns null if it can.
     * Used by {@link #isEligible}, the tests and {@code /lazyvillager why}.
     */
    public static String whyNotEligible(Villager villager, ServerLevel level) {
        LazyConfig config = LazyConfig.get();
        if (!config.enabled) return "mod disabled in config";
        if (((LazyVillagerState) villager).lazyvillager$isKeepAwake()) return "kept awake by an admin";
        if (!villager.isAlive()) return "dead";
        if (villager.isBaby()) return "baby";
        if (villager.isSleeping()) return "sleeping";
        if (villager.hurtTime > 0) return "recently hurt";

        Brain<Villager> brain = villager.getBrain();

        // Must be employed with a workstation that still exists.
        Optional<GlobalPos> jobSite = brain.getMemory(MemoryModuleType.JOB_SITE);
        if (jobSite.isEmpty()) return "no job site";
        if (jobSite.get().dimension() != level.dimension()) return "job site in another dimension";
        BlockPos jobPos = jobSite.get().pos();
        if (!level.getPoiManager().exists(jobPos, poi -> villager.getVillagerData().profession().value().heldJobSite().test(poi))) {
            return "job site block missing at " + jobPos.toShortString();
        }

        // Iron farms and breeders keep beds right next to their villagers: leave those alone.
        Optional<GlobalPos> home = brain.getMemory(MemoryModuleType.HOME);
        if (config.farmBedDistance > 0
            && home.isPresent()
            && home.get().dimension() == level.dimension()
            && home.get().pos().closerToCenterThan(villager.position(), config.farmBedDistance)) {
            return "bed nearby (iron farm?)";
        }

        return whyNotTrapped(villager, level);
    }

    /** True if the villager can't walk anywhere: boxed in on all 4 sides, or sitting in a boat/minecart. */
    public static boolean isTrapped(Villager villager, ServerLevel level) {
        return whyNotTrapped(villager, level) == null;
    }

    static String whyNotTrapped(Villager villager, ServerLevel level) {
        if (villager.isPassenger()) {
            if (!(villager.getVehicle() instanceof VehicleEntity)) return "riding something that isn't a boat or minecart";
            return LazyConfig.get().lazyInVehicles ? null : "in a boat/minecart (turned off in config)";
        }
        if (!villager.onGround()) return "not on the ground";
        if (villager.isInWater()) return "in water";

        BlockPos feet = villager.blockPosition();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (canWalkInto(level, feet.relative(direction))) {
                return "can walk " + direction.getName();
            }
        }
        return null;
    }

    /**
     * Could a villager standing next to {@code pos} step into it? Errs on the side of "yes",
     * so unsure cases keep their AI.
     */
    static boolean canWalkInto(ServerLevel level, BlockPos pos) {
        BlockState feetState = level.getBlockState(pos);
        if (feetState.is(BlockTags.MOB_INTERACTABLE_DOORS)) {
            return true; // villagers open wooden doors
        }

        VoxelShape feetShape = feetState.getCollisionShape(level, pos);
        double floor = feetShape.isEmpty() ? 0.0 : feetShape.max(Direction.Axis.Y);
        if (floor > STEP_HEIGHT) {
            return false; // wall, fence, full block...
        }

        // Enough head room above where it would stand?
        for (int dy = 1; dy <= 2; dy++) {
            BlockPos above = pos.above(dy);
            BlockState aboveState = level.getBlockState(above);
            if (aboveState.is(BlockTags.MOB_INTERACTABLE_DOORS)) {
                continue;
            }
            VoxelShape aboveShape = aboveState.getCollisionShape(level, above);
            if (!aboveShape.isEmpty() && dy + aboveShape.min(Direction.Axis.Y) < floor + VILLAGER_HEIGHT) {
                return false;
            }
        }
        return true;
    }

    /** Cheap per-tick checks for things that must wake the villager right away. */
    static boolean mustWakeNow(Villager villager, LazyVillagerState state) {
        if (villager.hurtTime > 0 || villager.isSleeping() || villager.isBaby()) {
            return true;
        }
        if (villager.isPassenger() != state.lazyvillager$wasPassenger()) {
            return true;
        }
        Vec3 from = state.lazyvillager$getLazyPos();
        Vec3 now = villager.position();
        double dx = now.x - from.x;
        double dz = now.z - from.z;
        return dx * dx + dz * dz > 0.25 * 0.25 || Math.abs(now.y - from.y) > 0.5;
    }

    // ------------------------------------------------------------------ state changes

    static void makeLazy(Villager villager, LazyVillagerState state, ServerLevel level) {
        state.lazyvillager$setLazy(true);
        state.lazyvillager$setLazyPos(villager.position());
        state.lazyvillager$setWasPassenger(villager.isPassenger());
        // Stop whatever the brain was doing (walking, looking around...) so it doesn't freeze mid-action.
        villager.getBrain().stopAll(level, villager);
        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        villager.getNavigation().stop();
        LazyVillager.LOGGER.debug("Made lazy {}", villager);
    }

    static void wake(Villager villager, LazyVillagerState state, long time) {
        state.lazyvillager$setLazy(false);
        if (villager.hurtTime > 0) {
            state.lazyvillager$setCooldownUntil(time + LazyConfig.get().hurtCooldownTicks);
        }
        LazyVillager.LOGGER.debug("Woke {}", villager);
    }

    // ------------------------------------------------------------------ lazy tick

    /** The little a lazy villager still does each tick. */
    static void lazyTick(Villager villager, ServerLevel level, long time) {
        // Look at the customer (vanilla: LookAndFollowTradingPlayerSink).
        Player customer = villager.getTradingPlayer();
        if (customer != null) {
            villager.getLookControl().setLookAt(customer);
        }

        // Restock (vanilla: WorkAtPoi, every 300 ticks with a 50% chance during work hours).
        if (LazyConfig.get().restock && (time + villager.getId()) % WORK_INTERVAL == 0 && level.getRandom().nextBoolean()) {
            tryWork(villager, level, time);
        }
    }

    static void tryWork(Villager villager, ServerLevel level, long time) {
        Activity activity = level.environmentAttributes().getValue(EnvironmentAttributes.VILLAGER_ACTIVITY, villager.position());
        if (activity != Activity.WORK) {
            return;
        }

        Brain<Villager> brain = villager.getBrain();
        Optional<GlobalPos> jobSite = brain.getMemory(MemoryModuleType.JOB_SITE);
        if (jobSite.isEmpty()
            || jobSite.get().dimension() != level.dimension()
            || !jobSite.get().pos().closerToCenterThan(villager.position(), WORK_DISTANCE)) {
            return;
        }

        brain.setMemory(MemoryModuleType.LAST_WORKED_AT_POI, time);
        if (LazyConfig.get().workSounds) {
            villager.playWorkSound();
        }
        if (villager.shouldRestock(level)) {
            villager.restock();
        }
    }
}
