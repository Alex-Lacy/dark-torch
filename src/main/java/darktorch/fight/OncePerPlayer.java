package darktorch.fight;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

/** What each player can be given only one time, by name. It's kept on them, and they still have had it after they die. */
public final class OncePerPlayer {
    private static final String KEY = "darktorch_had_once";

    private OncePerPlayer() {}

    public static boolean had(Player p, String what) {
        return p.getPersistentData().getCompoundOrEmpty(Player.PERSISTED_NBT_TAG).getCompoundOrEmpty(KEY).getBooleanOr(what, false);
    }

    /** Whether it's theirs to be given now. If so, it won't be again. */
    public static boolean gives(Player p, String what) {
        if (had(p, what)) return false;
        CompoundTag kept = p.getPersistentData().getCompoundOrEmpty(Player.PERSISTED_NBT_TAG), all = kept.getCompoundOrEmpty(KEY);
        all.putBoolean(what, true);
        kept.put(KEY, all);
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, kept);
        return true;
    }

    /** As if they'd never had it, so that it can be theirs again. */
    public static void forgets(Player p, String what) {
        p.getPersistentData().getCompoundOrEmpty(Player.PERSISTED_NBT_TAG).getCompoundOrEmpty(KEY).remove(what);
    }
}
