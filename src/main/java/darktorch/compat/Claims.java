package darktorch.compat;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.neoforged.fml.ModList;

/**
 * Claim rules from Dominion, when it is installed, through Dominion's API class (DominionApi, version 1): whether
 * something at one position (a fire, a micro sun) may burn or ignite another, and where a boss may break blocks for
 * the player who summoned it. Dominion guards vanilla fire itself; Dark Torch's fires spread by their own code, so
 * they ask here. Found by name, so Dark Torch needs nothing from Dominion to build or run.
 *
 * <p>Without Dominion, or with a Dominion too old (or too new) for this API version, fires ignore claims and
 * Abaddon breaks nothing, and the log says why.
 */
public final class Claims {
    private Claims() {}

    /** The DominionApi version this code is written against. */
    static final int API_VERSION = 1;

    private static final MethodHandle MAY_AFFECT = find("mayAffect", MethodType.methodType(boolean.class, LevelReader.class, BlockPos.class, BlockPos.class));
    private static final MethodHandle MAY_BREAK = find("mayBreak", MethodType.methodType(boolean.class, LevelAccessor.class, BlockPos.class, UUID.class));

    private static final MethodHandle IS_CLAIMED = find("isClaimed", MethodType.methodType(boolean.class, LevelAccessor.class, BlockPos.class));

    private static MethodHandle find(String name, MethodType type) {
        if (!present()) return null;
        try {
            Class<?> api = Class.forName("dominion.api.DominionApi");
            int version = api.getField("VERSION").getInt(null);
            if (version != API_VERSION) {
                darktorch.DarkTorchMod.LOGGER.warn("Dominion's API is version {} but this Dark Torch knows version {}; update both mods together. "
                        + "Until then Dark Torch fires ignore claims and Abaddon breaks no blocks.", version, API_VERSION);
                return null;
            }
            return MethodHandles.publicLookup().findStatic(api, name, type);
        } catch (ReflectiveOperationException | LinkageError e) {
            darktorch.DarkTorchMod.LOGGER.warn("Dominion is installed but has no DominionApi.{} (an older Dominion?); update both mods together. "
                    + "Until then Dark Torch fires ignore claims and Abaddon breaks no blocks.", name);
            return null;
        }
    }

    /** True when Dominion is installed, so territory rules decide what may be broken. */
    public static boolean present() {
        return ModList.get().isLoaded("dominion");
    }

    /**
     * May a boss summoned by {@code summoner} break the block at {@code pos}? Wherever the summoner could break
     * blocks themselves: their own land and land whose owner has granted them an Alliance treaty, summoner online or
     * not. Never the wilderness or anyone else's land.
     */
    public static boolean summonerMayBreak(LevelAccessor level, BlockPos pos, UUID summoner) {
        if (summoner == null || MAY_BREAK == null) return false;
        try {
            return (boolean) MAY_BREAK.invokeExact(level, pos, summoner);
        } catch (Throwable t) {
            return false;
        }
    }

    /** May a player take or change the block at {@code pos} themselves? In the wilderness, and wherever they could break blocks. */
    public static boolean mayTake(LevelAccessor level, BlockPos pos, UUID player) {
        if (IS_CLAIMED == null || MAY_BREAK == null) return true;
        try {
            return !(boolean) IS_CLAIMED.invokeExact(level, pos) || (boolean) MAY_BREAK.invokeExact(level, pos, player);
        } catch (Throwable t) {
            return false;
        }
    }

    /** Whether anybody has claimed the block at {@code pos} (never without Dominion). */
    public static boolean claimed(LevelAccessor level, BlockPos pos) {
        if (IS_CLAIMED == null) return false;
        try {
            return (boolean) IS_CLAIMED.invokeExact(level, pos);
        } catch (Throwable t) {
            return true;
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
