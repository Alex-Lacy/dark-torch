package darktorch.abyss;

import darktorch.abyss.Hearts.Heart;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The night in a crypt, between the trials and its door. While the Wrestler is held there its three lamps burn down one after another, the
 * door stays shut and the Doorkeeper stays out. If he gets away they're as they were; if he's held till morning the door opens.
 */
public final class Nights {
    private Nights() {}

    /** How many lamps have gone out so far, in each crypt that's having its night. */
    private static final Map<ServerLevel, Map<Heart, Integer>> NOW = new WeakHashMap<>();

    /** A crypt near somebody where he might come, or null. */
    public static @Nullable Heart crypt(ServerLevel level, Vec3 near) {
        Heart h = Tiferet.country(level, near);
        return h != null && h.alive() && near.distanceTo(pillow(h)) < 60 && ready(level, h) ? h : null;
    }

    public static Vec3 pillow(Heart h) {
        return Tiferet.at(h, 0, CityBuilder.crypt(h) + 1, 3);
    }

    /** Which way is down the room from it, away from the lamps. */
    public static float yaw(Heart h) {
        Vec3 to = Tiferet.at(h, 0, 0, 1).subtract(Tiferet.at(h, 0, 0, 0));
        return (float) Math.toDegrees(Math.atan2(-to.x, to.z));
    }

    private static @Nullable Heart of(ServerLevel level, Vec3 at) {
        return Tiferet.country(level, at);
    }

    private static boolean ready(ServerLevel level, Heart h) {
        if (on(level, h)) return true;
        for (int k = 0; k < 3; k++) if (!Trials.lit(level, h, k)) return false;
        return true;
    }

    /** Whether there's a pillow there. Away from any city there always is. */
    public static boolean ready(ServerLevel level, Vec3 at) {
        Heart h = of(level, at);
        return h == null || ready(level, h);
    }

    /** Why somebody can't lie down there, or null if they can. */
    public static @Nullable String refuses(ServerLevel level, Vec3 at, Player p) {
        Heart h = of(level, at);
        if (h == null) return null;
        if (Keepers.keeper(level, h) != null) return "keeper";
        for (int k = 0; k < 3; k++) if (!Trials.won(level, p, h, k)) return "courts";
        return null;
    }

    static boolean on(ServerLevel level, Heart h) {
        return NOW.containsKey(level) && NOW.get(level).containsKey(h);
    }

    static boolean out(ServerLevel level, Heart h, int lamp) {
        return on(level, h) && NOW.get(level).get(h) > lamp;
    }

    public static void falls(ServerLevel level, Vec3 at) {
        burns(level, at, 0);
    }

    public static void burns(ServerLevel level, Vec3 at, int lamps) {
        Heart h = of(level, at);
        if (h != null) NOW.computeIfAbsent(level, l -> new HashMap<>()).put(h, lamps);
    }

    public static void over(ServerLevel level, Vec3 at, boolean held) {
        Heart h = of(level, at);
        if (h == null || !on(level, h)) return;
        NOW.get(level).remove(h);
        if (held) Trials.opens(level, h);
    }
}
