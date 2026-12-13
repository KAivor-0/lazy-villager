package com.lazyvillager;

import com.lazyvillager.duck.LazyVillagerState;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * {@code /lazyvillager} admin commands (operators only):
 * <ul>
 *   <li>{@code stats}: how many villagers are lazy, per dimension</li>
 *   <li>{@code why [villager]}: is this villager lazy, and if not, why not</li>
 *   <li>{@code keepawake [villager]}: toggle "always keep the normal AI" for one villager</li>
 *   <li>{@code reload}: re-read config/lazyvillager.json</li>
 * </ul>
 * Without a target, {@code why} and {@code keepawake} use the villager you are looking at.
 */
public final class LazyCommands {
    private static final double LOOK_RANGE = 8.0;
    private static final SimpleCommandExceptionType NOT_A_VILLAGER =
        new SimpleCommandExceptionType(Component.literal("That is not a villager."));
    private static final SimpleCommandExceptionType NO_VILLAGER_IN_VIEW = new SimpleCommandExceptionType(
        Component.literal("Look at a villager (within 8 blocks) or name one, e.g. @e[type=villager,limit=1,sort=nearest]"));

    private LazyCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal(LazyVillager.MOD_ID)
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.literal("stats").executes(c -> stats(c.getSource())))
                .then(Commands.literal("reload").executes(c -> reload(c.getSource())))
                .then(Commands.literal("why")
                    .executes(c -> why(c.getSource(), lookedAt(c.getSource())))
                    .then(Commands.argument("villager", EntityArgument.entity())
                        .executes(c -> why(c.getSource(), argument(c)))))
                .then(Commands.literal("keepawake")
                    .executes(c -> keepAwake(c.getSource(), lookedAt(c.getSource())))
                    .then(Commands.argument("villager", EntityArgument.entity())
                        .executes(c -> keepAwake(c.getSource(), argument(c)))))
        );
    }

    // ------------------------------------------------------------------ subcommands

    private static int stats(CommandSourceStack source) {
        int totalLazy = 0;
        int totalVillagers = 0;
        for (ServerLevel level : source.getServer().getAllLevels()) {
            int lazy = 0;
            int villagers = 0;
            int keptAwake = 0;
            for (Villager villager : level.getEntities(EntityTypes.VILLAGER, v -> true)) {
                villagers++;
                LazyVillagerState state = (LazyVillagerState) villager;
                if (state.lazyvillager$isLazy()) lazy++;
                if (state.lazyvillager$isKeepAwake()) keptAwake++;
            }
            if (villagers == 0) continue;
            totalLazy += lazy;
            totalVillagers += villagers;
            String line = level.dimension().identifier() + ": " + lazy + " / " + villagers + " villagers lazy"
                + (keptAwake > 0 ? " (" + keptAwake + " kept awake)" : "");
            source.sendSuccess(() -> Component.literal(line), false);
        }
        int lazyAll = totalLazy;
        int villagersAll = totalVillagers;
        source.sendSuccess(() -> Component.literal("Total: " + lazyAll + " / " + villagersAll + " loaded villagers are lazy")
            .withStyle(ChatFormatting.GREEN), false);
        if (!LazyConfig.get().enabled) {
            source.sendSuccess(() -> Component.literal("Lazy Villager is disabled in the config.").withStyle(ChatFormatting.YELLOW), false);
        }
        return lazyAll;
    }

    private static int reload(CommandSourceStack source) {
        String error = LazyConfig.reload();
        if (error != null) {
            source.sendFailure(Component.literal(error));
            return 0;
        }
        source.sendSuccess(() -> Component.literal("Lazy Villager config reloaded."), true);
        return 1;
    }

    private static int why(CommandSourceStack source, Villager villager) {
        boolean lazy = ((LazyVillagerState) villager).lazyvillager$isLazy();
        String reason = LazyLogic.whyNotEligible(villager, (ServerLevel) villager.level());
        Component name = villager.getDisplayName();
        if (lazy) {
            source.sendSuccess(() -> Component.empty().append(name).append(Component.literal(" is lazy (AI paused).").withStyle(ChatFormatting.GREEN)), false);
        } else if (reason == null) {
            source.sendSuccess(() -> Component.empty().append(name).append(Component.literal(" can be lazy; it will be at its next check (within a few seconds).")), false);
        } else {
            source.sendSuccess(() -> Component.empty().append(name).append(Component.literal(" keeps its AI: " + reason).withStyle(ChatFormatting.YELLOW)), false);
        }
        return lazy ? 1 : 0;
    }

    private static int keepAwake(CommandSourceStack source, Villager villager) {
        LazyVillagerState state = (LazyVillagerState) villager;
        boolean keepAwake = !state.lazyvillager$isKeepAwake();
        state.lazyvillager$setKeepAwake(keepAwake);
        Component name = villager.getDisplayName();
        String text = keepAwake
            ? " will always keep its AI now. Run the command again to undo."
            : " can be lazy again.";
        source.sendSuccess(() -> Component.empty().append(name).append(Component.literal(text)), true);
        return 1;
    }

    // ------------------------------------------------------------------ target helpers

    private static Villager argument(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Entity entity = EntityArgument.getEntity(context, "villager");
        if (entity instanceof Villager villager) {
            return villager;
        }
        throw NOT_A_VILLAGER.create();
    }

    /** The villager the command user is looking at, within 8 blocks. */
    private static Villager lookedAt(CommandSourceStack source) throws CommandSyntaxException {
        Entity looker = source.getEntityOrException();
        Vec3 eye = looker.getEyePosition();
        Vec3 view = looker.getViewVector(1.0F).scale(LOOK_RANGE);
        AABB area = looker.getBoundingBox().expandTowards(view).inflate(1.0);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(looker, eye, eye.add(view), area, e -> e instanceof Villager, LOOK_RANGE * LOOK_RANGE);
        if (hit != null && hit.getEntity() instanceof Villager villager) {
            return villager;
        }
        throw NO_VILLAGER_IN_VIEW.create();
    }
}
