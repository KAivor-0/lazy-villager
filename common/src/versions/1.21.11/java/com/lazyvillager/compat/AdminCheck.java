package com.lazyvillager.compat;

import java.util.function.Predicate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

/** Operators only (permission level 2, like /kill). Minecraft 26.3. */
final class AdminCheck {
    private AdminCheck() {}

    static Predicate<CommandSourceStack> isAdmin() {
        return Commands.hasPermission(Commands.LEVEL_GAMEMASTERS);
    }
}
