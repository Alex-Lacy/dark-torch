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
    private static final MethodHandle OWNER_AT = findOwnerAt();
    private static final MethodHandle MAY_BREAK_FOR = findMayBreakFor();

    private static MethodHandle findOwnerAt() {
        if (!ModList.get().isLoaded("dominion")) return null;
        try {
            Class<?> territory = Class.forName("io.github.alexlacy.dominion.Territory");
            return MethodHandles.publicLookup().findStatic(territory, "ownerAt", MethodType.methodType(java.util.Optional.class, BlockPos.class));
        } catch (ReflectiveOperationException | LinkageError e) {
            io.github.alexlacy.darktorch.DarkTorchMod.LOGGER.warn("Dominion is installed but its territory owners weren't found; Abaddon won't break blocks", e);
            return null;
        }
    }

    /** Dominion's own answer to "may blocks here be broken for this player" (newer Dominion versions only). */
    private static MethodHandle findMayBreakFor() {
        if (!ModList.get().isLoaded("dominion")) return null;
        try {
            Class<?> territory = Class.forName("io.github.alexlacy.dominion.Territory");
            return MethodHandles.publicLookup().findStatic(territory, "mayBreakFor",
                    MethodType.methodType(boolean.class, net.minecraft.world.level.LevelAccessor.class, BlockPos.class, java.util.UUID.class));
        } catch (ReflectiveOperationException | LinkageError e) {
            return null; // an older Dominion: fall back to the summoner's own land only
        }
    }

    /** True when Dominion is installed, so territory rules decide what may be broken. */
    public static boolean present() {
        return ModList.get().isLoaded("dominion");
    }

    /**
     * May a boss summoned by {@code summoner} break the block at {@code pos}? Wherever the summoner could break
     * blocks themselves: their own land and land whose owner has granted them an Alliance treaty. Never the
     * wilderness. (An older Dominion without that check: the summoner's own land only.)
     */
    public static boolean summonerMayBreak(net.minecraft.world.level.LevelAccessor level, BlockPos pos, java.util.UUID summoner) {
        if (summoner == null) return false;
        try {
            if (MAY_BREAK_FOR != null) return (boolean) MAY_BREAK_FOR.invokeExact(level, pos, summoner);
            if (OWNER_AT == null) return false;
            java.util.Optional<?> owner = (java.util.Optional<?>) OWNER_AT.invokeExact(pos);
            return owner.isPresent() && owner.get().equals(summoner);
        } catch (Throwable t) {
            return false;
        }
    }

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
