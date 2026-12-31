package darktorch.garden.dim;

import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import org.jspecify.annotations.Nullable;

/** Everything one player's Dims are and know (the Dark Room spec, section 12): one resident of each kind at most, for good. */
public final class Household {
    public final UUID owner;
    private final Map<Kind, Resident> residents = new EnumMap<>(Kind.class);
    private int arrivals;
    /** Dims of kinds this version doesn't know, as they were saved: they are written back untouched, and return when it does. */
    final List<CompoundTag> unknown = new ArrayList<>();

    /** Kept for Tag, visitors, trust and the page (sections 8, 11 and 12). */
    int tricks, wins, bestFlare;
    boolean pageSeen;
    /** Every pair of dark lights tried, as "A+B" in the kinds' order, and the kind that came of it, or "" for none (section 11). */
    final Map<String, String> tried = new java.util.LinkedHashMap<>();
    final Set<UUID> trusted = new HashSet<>();
    final Map<UUID, Integer> visitors = new HashMap<>();

    /** Whose Dims yours has met, and the acts it has learned from them (section 12). */
    final Set<UUID> acquainted = new HashSet<>();
    final Set<Integer> learned = new java.util.TreeSet<>();
    /** Whether the first-night gift has been given (section 13). */
    boolean gifted;

    /** Steering (section 7), not saved: whether the owner has been far enough away, and whether a greeting would count now. */
    boolean away = true, greeting;

    Household(UUID owner) {
        this.owner = owner;
    }

    public boolean has(Kind k) { return residents.containsKey(k); }
    public @Nullable Resident get(Kind k) { return residents.get(k); }
    /** Your Dim: the Stub, the one you steer. */
    public @Nullable Resident yours() { return residents.get(Kind.STUB); }
    public int size() { return residents.size(); }

    /** Everyone, in the order they arrived. */
    public List<Resident> all() {
        List<Resident> out = new ArrayList<>(residents.values());
        out.sort(java.util.Comparator.comparingInt(r -> r.arrival));
        return out;
    }

    Collection<Resident> each() { return residents.values(); }

    /** Taps by which a visitor becomes somebody the Dims know (section 12). */
    static final int TAPS_TO_KNOW = 3;

    /** Whether the Dims here know a player: their owner, somebody trusted, or a visitor who has tapped three times. */
    public boolean knows(UUID player) {
        return player.equals(owner) || trusted.contains(player) || visitors.getOrDefault(player, 0) >= TAPS_TO_KNOW;
    }

    /** Counts a visitor's tap. True for the one by which they come to be known. */
    boolean met(UUID player) {
        return !knows(player) && visitors.merge(player, 1, Integer::sum) >= TAPS_TO_KNOW;
    }

    /** Whether they have learned the wave, which the first win at Tag teaches (section 8.2). Until then no resident waves. */
    boolean waves() {
        return (tricks & Tag.TRICK_WAVE) != 0;
    }

    /** How they say hello: a wave once they know it, a pleased puff before. */
    int hello() {
        return waves() ? Dim.WAVE : Dim.PUFF;
    }

    /** The build your Dim has now, which everyone who fills in takes for good. */
    public Build mark() {
        return yours() == null ? Build.PLAIN : yours().build();
    }

    /** A new resident, or the one who is here already. */
    Resident join(Kind k) {
        return residents.computeIfAbsent(k, kind -> {
            Resident r = new Resident(kind);
            r.build = mark();
            r.arrival = ++arrivals;
            return r;
        });
    }

    /** Only for the staging command: no play ever empties a household. */
    void empty() {
        residents.clear();
        arrivals = 0;
    }

    CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putString("owner", owner.toString());
        t.putInt("arrivals", arrivals);
        t.putInt("tricks", tricks);
        t.putInt("wins", wins);
        t.putInt("best_flare", bestFlare);
        t.putBoolean("page_seen", pageSeen);
        ListTag list = new ListTag();
        for (Resident r : all()) list.add(r.save());
        for (CompoundTag u : unknown) list.add(u.copy());
        t.put("residents", list);
        ListTag friends = new ListTag();
        for (UUID id : trusted) friends.add(StringTag.valueOf(id.toString()));
        t.put("trusted", friends);
        CompoundTag known = new CompoundTag();
        visitors.forEach((id, taps) -> known.putInt(id.toString(), taps));
        t.put("visitors", known);
        CompoundTag pairs = new CompoundTag();
        tried.forEach(pairs::putString);
        t.put("tried", pairs);
        ListTag others = new ListTag();
        for (UUID id : acquainted) others.add(StringTag.valueOf(id.toString()));
        t.put("acquainted", others);
        t.putIntArray("learned", learned.stream().mapToInt(i -> i).toArray());
        t.putBoolean("gifted", gifted);
        return t;
    }

    /** Null if it can't be told whose it was. Anything else that is damaged is left out, and the rest kept. */
    static @Nullable Household load(CompoundTag t) {
        UUID owner = id(t.getStringOr("owner", ""));
        if (owner == null) return null;
        Household h = new Household(owner);
        h.arrivals = t.getIntOr("arrivals", 0);
        h.tricks = t.getIntOr("tricks", 0);
        h.wins = t.getIntOr("wins", 0);
        h.bestFlare = t.getIntOr("best_flare", 0);
        h.pageSeen = t.getBooleanOr("page_seen", false);
        ListTag list = t.getListOrEmpty("residents");
        for (int i = 0; i < list.size(); i++) {
            CompoundTag saved = list.getCompoundOrEmpty(i);
            if (saved.isEmpty()) continue;
            Resident r = Resident.load(saved);
            if (r != null) h.residents.putIfAbsent(r.kind, r);
            else {
                DarkTorchMod.LOGGER.warn("A Dim of {}'s is of a kind this version doesn't know, {}; its data is kept", owner, saved.getStringOr("kind", "?"));
                h.unknown.add(saved);
            }
        }
        ListTag friends = t.getListOrEmpty("trusted");
        for (int i = 0; i < friends.size(); i++) {
            UUID friend = id(friends.getStringOr(i, ""));
            if (friend != null) h.trusted.add(friend);
        }
        CompoundTag known = t.getCompoundOrEmpty("visitors");
        for (String id : known.keySet()) {
            UUID visitor = id(id);
            if (visitor != null) h.visitors.put(visitor, known.getIntOr(id, 0));
        }
        CompoundTag pairs = t.getCompoundOrEmpty("tried");
        for (String p : pairs.keySet()) h.tried.put(p, pairs.getStringOr(p, ""));
        ListTag others = t.getListOrEmpty("acquainted");
        for (int i = 0; i < others.size(); i++) {
            UUID other = id(others.getStringOr(i, ""));
            if (other != null) h.acquainted.add(other);
        }
        for (int act : t.getIntArray("learned").orElse(new int[0])) h.learned.add(act);
        h.gifted = t.getBooleanOr("gifted", false);
        return h;
    }

    /** A player's id as it was saved, or null (and a line in the log) if it isn't one. */
    static @Nullable UUID id(String s) {
        try {
            return UUID.fromString(s);
        } catch (IllegalArgumentException e) {
            DarkTorchMod.LOGGER.warn("The Dark Room's record has \"{}\" where a player's id should be; it is left out", s);
            return null;
        }
    }
}
