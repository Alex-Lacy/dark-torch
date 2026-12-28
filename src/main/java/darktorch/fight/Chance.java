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

    /** Kept through death, with what the player keeps (as OncePerPlayer is). */
    private static net.minecraft.nbt.CompoundTag data(ServerPlayer p) {
        var all = p.getPersistentData();
        if (!all.contains(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG)) all.put(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG, new net.minecraft.nbt.CompoundTag());
        return all.getCompoundOrEmpty(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG);
    }

    /** Whether this win gives it. */
    public static boolean wins(ServerPlayer p, String what, int oneIn) {
        var data = data(p);
        int missed = data.getIntOr(key(what), 0);
        if (missed + 1 >= 2 * oneIn || p.getRandom().nextInt(oneIn) == 0) {
            data.remove(key(what));
            return true;
        }
        data.putInt(key(what), missed + 1);
        return false;
    }

    public static int missed(ServerPlayer p, String what) {
        return data(p).getIntOr(key(what), 0);
    }
}
