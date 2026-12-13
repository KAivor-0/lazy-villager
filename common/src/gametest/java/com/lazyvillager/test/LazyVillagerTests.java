package com.lazyvillager.test;

import com.lazyvillager.LazyLogic;
import com.lazyvillager.duck.LazyVillagerState;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

/**
 * In-game tests shared by both loaders (Fabric and NeoForge only register them).
 * Each test builds a tiny setup inside an empty 8x8x8 area.
 * Layout: stone floor at y=0, villager at (3, 1, 3), lectern (its job site) north of it.
 */
public final class LazyVillagerTests {
    private static final BlockPos VILLAGER = new BlockPos(3, 1, 3);
    private static final BlockPos LECTERN = VILLAGER.north();

    /** One test: id (snake_case), time limit in ticks, and the test itself. */
    public record Case(String name, int maxTicks, Consumer<GameTestHelper> body) {}

    public static final List<Case> ALL = List.of(
        new Case("trapped_villager_goes_lazy", 200, LazyVillagerTests::trappedVillagerGoesLazy),
        new Case("villager_with_open_side_keeps_ai", 200, LazyVillagerTests::villagerWithOpenSideKeepsAi),
        new Case("opening_the_cell_wakes_villager", 400, LazyVillagerTests::openingTheCellWakesVillager),
        new Case("unemployed_villager_keeps_ai", 200, LazyVillagerTests::unemployedVillagerKeepsAi),
        new Case("iron_farm_villager_with_bed_keeps_ai", 200, LazyVillagerTests::ironFarmVillagerWithBedKeepsAi),
        new Case("villager_in_boat_goes_lazy", 200, LazyVillagerTests::villagerInBoatGoesLazy),
        new Case("lazy_villager_restocks", 3000, LazyVillagerTests::lazyVillagerRestocks),
        new Case("kept_awake_villager_keeps_ai", 200, LazyVillagerTests::keptAwakeVillagerKeepsAi),
        new Case("keep_awake_is_saved_with_villager", 20, LazyVillagerTests::keepAwakeIsSavedWithVillager),
        new Case("commands_are_registered", 20, LazyVillagerTests::commandsAreRegistered)
    );

    private LazyVillagerTests() {}

    // ------------------------------------------------------------------ tests

    public static void trappedVillagerGoesLazy(GameTestHelper helper) {
        Villager villager = librarianInCell(helper, true);
        helper.runAfterDelay(150, () -> {
            assertLazy(helper, villager, true, "trapped librarian should be lazy");
            helper.succeed();
        });
    }

    public static void villagerWithOpenSideKeepsAi(GameTestHelper helper) {
        Villager villager = librarianInCell(helper, false);
        helper.runAfterDelay(150, () -> {
            assertLazy(helper, villager, false, "villager with an open side must keep its AI");
            helper.succeed();
        });
    }

    public static void openingTheCellWakesVillager(GameTestHelper helper) {
        Villager villager = librarianInCell(helper, true);
        helper.runAfterDelay(150, () -> {
            assertLazy(helper, villager, true, "should be lazy before the cell is opened");
            clearWall(helper, Direction.SOUTH);
        });
        helper.runAfterDelay(300, () -> {
            assertLazy(helper, villager, false, "should wake up after the cell is opened");
            helper.succeed();
        });
    }

    public static void unemployedVillagerKeepsAi(GameTestHelper helper) {
        buildCell(helper, true);
        // No workstation in reach, otherwise vanilla gives it a job (and then it may become lazy).
        helper.setBlock(LECTERN, Blocks.STONE);
        Villager villager = helper.spawn(EntityTypes.VILLAGER, VILLAGER);
        helper.runAfterDelay(150, () -> {
            assertLazy(helper, villager, false, "unemployed villagers must keep their AI");
            helper.succeed();
        });
    }

    public static void ironFarmVillagerWithBedKeepsAi(GameTestHelper helper) {
        Villager villager = librarianInCell(helper, true);
        // Bed two blocks east, outside the cell: typical iron farm layout.
        BlockPos foot = VILLAGER.east(2);
        BlockPos head = foot.north();
        helper.setBlock(foot, Blocks.BED.pick(DyeColor.RED).defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH).setValue(BedBlock.PART, BedPart.FOOT));
        helper.setBlock(head, Blocks.BED.pick(DyeColor.RED).defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH).setValue(BedBlock.PART, BedPart.HEAD));
        villager.getBrain().setMemory(MemoryModuleType.HOME, GlobalPos.of(helper.getLevel().dimension(), helper.absolutePos(head)));
        helper.runAfterDelay(150, () -> {
            assertLazy(helper, villager, false, "villager with a bed nearby (iron farm) must keep its AI");
            helper.succeed();
        });
    }

    public static void villagerInBoatGoesLazy(GameTestHelper helper) {
        floor(helper);
        helper.setBlock(LECTERN, Blocks.LECTERN);
        Boat boat = helper.spawn(EntityTypes.OAK_BOAT, VILLAGER);
        Villager villager = spawnLibrarian(helper);
        villager.startRiding(boat);
        helper.runAfterDelay(150, () -> {
            assertLazy(helper, villager, true, "employed villager in a boat should be lazy");
            helper.succeed();
        });
    }

    public static void lazyVillagerRestocks(GameTestHelper helper) {
        helper.setTime(3000); // work hours
        Villager villager = librarianInCell(helper, true);
        MerchantOffer offer = new MerchantOffer(new ItemCost(Items.EMERALD, 1), new ItemStack(Items.BOOK), 4, 1, 0.05F);
        for (int i = 0; i < 4; i++) {
            offer.increaseUses();
        }
        villager.getOffers().clear();
        villager.getOffers().add(offer);

        helper.succeedWhen(() -> {
            assertLazy(helper, villager, true, "should be lazy while restocking");
            if (offer.isOutOfStock()) {
                throw helper.assertionException("offer not restocked yet");
            }
        });
    }

    public static void keptAwakeVillagerKeepsAi(GameTestHelper helper) {
        Villager villager = librarianInCell(helper, true);
        ((LazyVillagerState) villager).lazyvillager$setKeepAwake(true);
        helper.runAfterDelay(150, () -> {
            assertLazy(helper, villager, false, "villager kept awake by an admin must keep its AI");
            helper.succeed();
        });
    }

    public static void keepAwakeIsSavedWithVillager(GameTestHelper helper) {
        floor(helper);
        Villager original = helper.spawn(EntityTypes.VILLAGER, VILLAGER);
        ((LazyVillagerState) original).lazyvillager$setKeepAwake(true);

        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
        original.saveWithoutId(output);
        CompoundTag saved = output.buildResult();

        Villager copy = helper.spawn(EntityTypes.VILLAGER, VILLAGER.east());
        copy.load(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), saved));
        if (!((LazyVillagerState) copy).lazyvillager$isKeepAwake()) {
            throw helper.assertionException("keep-awake flag was not saved");
        }
        helper.succeed();
    }

    public static void commandsAreRegistered(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        for (String command : new String[] {"lazyvillager stats", "lazyvillager reload"}) {
            boolean[] succeeded = {false};
            CommandSourceStack source = server.createCommandSourceStack().withLevel(helper.getLevel())
                .withSuppressedOutput()
                .withCallback((success, result) -> succeeded[0] = success);
            server.getCommands().performPrefixedCommand(source, command);
            if (!succeeded[0]) {
                throw helper.assertionException("command failed: /" + command);
            }
        }
        helper.succeed();
    }

    // ------------------------------------------------------------------ setup helpers

    private static void floor(GameTestHelper helper) {
        for (int x = 0; x < 8; x++) {
            for (int z = 0; z < 8; z++) {
                helper.setBlock(x, 0, z, Blocks.STONE);
            }
        }
    }

    /** Stone floor, lectern to the north, stone walls on the other sides (2 high). */
    private static void buildCell(GameTestHelper helper, boolean closed) {
        floor(helper);
        helper.setBlock(LECTERN, Blocks.LECTERN);
        helper.setBlock(LECTERN.above(), Blocks.STONE);
        for (Direction side : new Direction[] {Direction.EAST, Direction.WEST, Direction.SOUTH}) {
            if (!closed && side == Direction.SOUTH) {
                continue;
            }
            helper.setBlock(VILLAGER.relative(side), Blocks.STONE);
            helper.setBlock(VILLAGER.relative(side).above(), Blocks.STONE);
        }
    }

    private static void clearWall(GameTestHelper helper, Direction side) {
        helper.setBlock(VILLAGER.relative(side), Blocks.AIR);
        helper.setBlock(VILLAGER.relative(side).above(), Blocks.AIR);
    }

    private static Villager librarianInCell(GameTestHelper helper, boolean closed) {
        buildCell(helper, closed);
        return spawnLibrarian(helper);
    }

    private static Villager spawnLibrarian(GameTestHelper helper) {
        Villager villager = helper.spawn(EntityTypes.VILLAGER, VILLAGER);
        villager.setVillagerData(villager.getVillagerData().withProfession(helper.getLevel().registryAccess(), VillagerProfession.LIBRARIAN));
        villager.setVillagerXp(1); // has traded before: keeps its job like a real trading hall villager
        villager.refreshBrain(helper.getLevel()); // vanilla does this when a villager gets a job
        // The game registers a newly placed lectern as a workstation a tick later,
        // so give the villager its job site after that (like a real villager claiming it).
        helper.runAfterDelay(5, () -> {
            BlockPos lectern = helper.absolutePos(LECTERN);
            helper.getLevel().getPoiManager().take(poi -> true, (poi, pos) -> pos.equals(lectern), lectern, 1);
            villager.getBrain().setMemory(MemoryModuleType.JOB_SITE, GlobalPos.of(helper.getLevel().dimension(), lectern));
        });
        return villager;
    }

    private static void assertLazy(GameTestHelper helper, Villager villager, boolean expected, String message) {
        boolean lazy = ((LazyVillagerState) villager).lazyvillager$isLazy();
        if (lazy != expected) {
            String why = LazyLogic.whyNotEligible(villager, helper.getLevel());
            throw helper.assertionException(message + " (lazy=" + lazy + ", reason: " + (why == null ? "eligible" : why)
                + ", pos " + villager.position() + ")");
        }
    }

}
