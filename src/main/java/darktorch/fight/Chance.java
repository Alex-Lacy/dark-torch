package darktorch.fight;

import net.minecraft.server.level.ServerPlayer;

/**
 * A fight's prize by chance, for each player who won it (balance/relics/29, section 1): one win in so many, and certain by twice
 * that many wins without it, so that nobody's luck runs bad for ever. Kept on the player, by name.
 */
public final class Chance {
    private Chance() {}

    private static String key(String what) {
        return "darktorch_misses_" + what;
    }

    /** Whether this win gives it. */
    public static boolean wins(ServerPlayer p, String what, int oneIn) {
        var data = p.getPersistentData();
        int missed = data.getIntOr(key(what), 0);
        if (missed + 1 >= 2 * oneIn || p.getRandom().nextInt(oneIn) == 0) {
            data.remove(key(what));
            return true;
        }
        data.putInt(key(what), missed + 1);
        return false;
    }

    public static int missed(ServerPlayer p, String what) {
        return p.getPersistentData().getIntOr(key(what), 0);
    }
}
