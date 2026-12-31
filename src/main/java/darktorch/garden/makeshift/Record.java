package darktorch.garden.makeshift;

import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * One somebody, for good: what a pair of dots keeps whatever body it wears. The server keeps these with the world, and a body is only a view
 * of one. Change a field and call {@link #changed()}.
 */
public final class Record {
    private static final Codec<Map<UUID, Integer>> FRIENDS = Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.INT);

    /** Where the somebody is: up and about (or napping), folded into its owner's pack, or sitting at home as bare dots. */
    public static final int AWAKE = 0, POCKETED = 1, BARE = 2;

    public UUID id = UUID.randomUUID();
    /** Null while it is wild. */
    public @Nullable UUID owner;
    /** Goes up each time it is picked up, and each time the dots come home without their item. An item with an older number does nothing. */
    public int serial;
    public int dots, habit;
    /** One bit for each signature move it has learned. Never cleared. */
    public long learned;
    /** Pats toward learning each signature move, and times it has watched its best friend do each. */
    public final int[] pats = new int[64], watched = new int[64];
    public int mark;
    /** Feet, belly, head. Null where it has none. */
    public final @Nullable BlockState[] blocks = new BlockState[3];
    public @Nullable GlobalPos home;
    public int state = AWAKE;
    /** How much play it has shared with each other somebody. Never goes down. */
    public final Map<UUID, Integer> friends = new HashMap<>();
    /** How many climbs and knocks it has shared with each. Never goes down. */
    public final Map<UUID, Integer> grips = new HashMap<>();
    /** Heads: points its owner has won from it, points it has won, and the longest rally. */
    public int headsWon, headsLost, longestRally;
    public int tallestStack;
    /** Has stood in a summit, and in the last one. */
    public boolean star, starLast;
    /** Has been told to sit where it is. */
    public boolean sits;
    /** One bit for each family it has worn, in each place, and one for each mark. */
    public final long[] worn = new long[3];
    public long marksWorn;
    public @Nullable String name;
    /** Which kind of country or floor it came from, for the page. -1 for one that came from nowhere in particular. */
    public int from = -1;
    /** Who a wild one came to find. Nobody else can make it theirs. */
    public @Nullable UUID meant;
    /** False while it stands as a shut-eyed stack that nobody has come near yet. */
    public boolean woken = true;
    /** Whether its owner has ever put it down. Until then it goes along with them of its own accord. */
    public boolean settled;

    /** Set by whoever keeps the records. */
    transient Runnable changed = () -> {};

    public void changed() {
        changed.run();
    }

    /** How many blocks it wears. */
    public int size() {
        int n = 0;
        for (BlockState b : blocks) if (b != null) n++;
        return n;
    }

    /** Puts a block, or nothing, in one of its places, and remembers that it has worn it there. */
    public void wear(int place, @Nullable BlockState b) {
        blocks[place] = b;
        if (b != null) worn[place] |= 1L << Family.of(b).ordinal();
    }

    // ---- Kept with the world ----

    CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.store("id", UUIDUtil.CODEC, id);
        t.storeNullable("owner", UUIDUtil.CODEC, owner);
        t.storeNullable("meant", UUIDUtil.CODEC, meant);
        t.putInt("serial", serial);
        t.putInt("dots", dots);
        t.putInt("habit", habit);
        t.putLong("learned", learned);
        t.putIntArray("pats", pats);
        t.putIntArray("watched", watched);
        t.putInt("mark", mark);
        for (int i = 0; i < 3; i++) t.storeNullable("block" + i, BlockState.CODEC, blocks[i]);
        t.storeNullable("home", GlobalPos.CODEC, home);
        t.putInt("state", state);
        t.store("friends", FRIENDS, friends);
        t.store("grips", FRIENDS, grips);
        t.putInt("heads_won", headsWon);
        t.putInt("heads_lost", headsLost);
        t.putInt("longest_rally", longestRally);
        t.putInt("tallest_stack", tallestStack);
        t.putBoolean("star", star);
        t.putBoolean("star_last", starLast);
        t.putBoolean("sits", sits);
        t.putLongArray("worn", worn);
        t.putLong("marks_worn", marksWorn);
        if (name != null) t.putString("name", name);
        t.putInt("from", from);
        t.putBoolean("woken", woken);
        t.putBoolean("settled", settled);
        return t;
    }

    static Record load(CompoundTag t) {
        Record r = new Record();
        r.id = t.read("id", UUIDUtil.CODEC).orElse(r.id);
        r.owner = t.read("owner", UUIDUtil.CODEC).orElse(null);
        r.meant = t.read("meant", UUIDUtil.CODEC).orElse(null);
        r.serial = t.getIntOr("serial", 0);
        r.dots = t.getIntOr("dots", 0);
        r.habit = t.getIntOr("habit", 0);
        r.learned = t.getLongOr("learned", 0);
        t.getIntArray("pats").ifPresent(a -> System.arraycopy(a, 0, r.pats, 0, Math.min(a.length, r.pats.length)));
        t.getIntArray("watched").ifPresent(a -> System.arraycopy(a, 0, r.watched, 0, Math.min(a.length, r.watched.length)));
        r.mark = t.getIntOr("mark", 0);
        for (int i = 0; i < 3; i++) r.blocks[i] = t.read("block" + i, BlockState.CODEC).orElse(null);
        r.home = t.read("home", GlobalPos.CODEC).orElse(null);
        r.state = t.getIntOr("state", AWAKE);
        t.read("friends", FRIENDS).ifPresent(r.friends::putAll);
        t.read("grips", FRIENDS).ifPresent(r.grips::putAll);
        r.headsWon = t.getIntOr("heads_won", 0);
        r.headsLost = t.getIntOr("heads_lost", 0);
        r.longestRally = t.getIntOr("longest_rally", 0);
        r.tallestStack = t.getIntOr("tallest_stack", 0);
        r.star = t.getBooleanOr("star", false);
        r.starLast = t.getBooleanOr("star_last", false);
        r.sits = t.getBooleanOr("sits", false);
        t.getLongArray("worn").ifPresent(a -> System.arraycopy(a, 0, r.worn, 0, Math.min(a.length, 3)));
        r.marksWorn = t.getLongOr("marks_worn", 0);
        r.name = t.getString("name").orElse(null);
        r.from = t.getIntOr("from", -1);
        r.woken = t.getBooleanOr("woken", true);
        r.settled = t.getBooleanOr("settled", false);
        return r;
    }

    /** The other somebody it has shared most with, if that is at least five times. */
    public @Nullable UUID bestFriend() {
        UUID best = null;
        int most = 4;
        for (var e : friends.entrySet()) if (e.getValue() > most) {
            most = e.getValue();
            best = e.getKey();
        }
        return best;
    }
}
