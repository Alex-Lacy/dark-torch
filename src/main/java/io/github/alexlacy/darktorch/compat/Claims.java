package io.github.alexlacy.darktorch.compat;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.neoforged.fml.ModList;

/**
 * Claim rules from Dominion, when it is installed: whether something at one position (a fire, a micro
 * sun) may burn or ignite another. Dominion guards vanilla fire itself; Dark Torch's fires spread by their
 * own code, so they ask here. Looked up by name, so Dark Torch needs nothing from Dominion to build or run.
 */
public final class Claims {
    private Claims() {}

    private static final MethodHandle MAY_AFFECT = find();

    private static MethodHandle find() {
        if (!ModList.get().isLoaded("dominion")) return null;
        try {
            Class<?> rules = Class.forName("io.github.alexlacy.dominion.border.BorderRules");
            return MethodHandles.publicLookup().findStatic(rules, "mayAffect",
                    MethodType.methodType(boolean.class, LevelReader.class, BlockPos.class, BlockPos.class));
        } catch (ReflectiveOperationException | LinkageError e) {
            io.github.alexlacy.darktorch.DarkTorchMod.LOGGER.warn("Dominion is installed but its claim rules weren't found; Dark Torch fires ignore claims", e);
            return null;
        }
    }

    /** True if whatever is at {@code from} may burn or ignite {@code to} (always true without Dominion). */
    public static boolean mayAffect(LevelReader level, BlockPos from, BlockPos to) {
        if (MAY_AFFECT == null) return true;
        try {
            return (boolean) MAY_AFFECT.invokeExact(level, from, to);
        } catch (Throwable t) {
            return true;
        }
    }
}
