package darktorch.companion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

/**
 * Everything one Eleventh is, apart from its body: its nature, name, what it can do, who it likes and what it
 * remembers. Kept with the world under the relic's own id (see Minds), so it outlives the body and the item.
 */
public final class Mind {
    /** Friendship runs from -100 to 100. Its owner freed it, so it starts out fond of them. */
    public static final int OWNER_START = 40, MOST = 100, SULKS_BELOW = 20, FORGIVES_AT = 26;
    /** Friendship it will give for petting and treats in one day; the rest has to come from doing things together. */
    static final int EASY_PER_DAY = 12;
    static final int MOST_MOMENTS = 12;

    /** Gold beads it hatches with, and the ones that bring something new (see Eleventh.growUp). */
    static final int FIRST_BEADS = 4, COPIES = 5, PRESENTS = 6, HIDES = 7, HEALS = 8, GUESSES = 9, COUNTED = 10;

    /** The kinds of moment it keeps, with the face it wears when it thinks back. */
    public enum Kind {
        HATCHED(Mood.SURPRISED), FIRST(Mood.HAPPY), FETCHED(Mood.HAPPY), SAVED_YOU(Mood.HUNTED), KNOCKED_OUT(Mood.SAD), UNKIND(Mood.SAD), NAMED(Mood.HAPPY), GIFT(Mood.HAPPY);

        final Mood mood;

        Kind(Mood mood) {
            this.mood = mood;
        }
    }

    public record Moment(Kind kind, Item picture) {}

    Nature nature = Nature.KIND;
    String name = "";
    private final Map<UUID, Integer> friends = new HashMap<>();
    final int[] watched = new int[Skill.values().length], jobs = new int[Skill.values().length], liking = new int[Skill.values().length];
    final List<Moment> moments = new ArrayList<>();
    /** Game times, saved so that putting it away and calling it out again resets nothing. */
    long flashAt, restUntil, spokeAt;
    long easyDay = -1;
    int easyToday, knockouts;
    /** The most gold beads it has ever had. What came with one stays, even if the bead goes dark again. */
    int grown = FIRST_BEADS;
    /** The last day it found a present, and when it last brought something it wasn't asked for. */
    long presentDay = -1, guessedAt;
    /** How often it has been asked for each thing, by the picture it thinks of it in. */
    private final Map<Item, Integer> wants = new HashMap<>();
    boolean sulking, refusedLast;
    /** Skills it has written for itself, what it has found out about its owner, and what it couldn't work out. */
    final List<Learned> learned = new ArrayList<>();
    /** Whom it has told that it thinks with help from outside, and whether they are content with that. */
    private @Nullable UUID answeredBy;
    private boolean agreed;
    final List<String> notes = new ArrayList<>(), stumped = new ArrayList<>();
    /** How it fights (close, never, or a skill of its own) and how near it keeps. */
    String fights = "close", keeps = "normal";
    long studyDay = -1;
    int studied;
    /** What it is working out just now, and whether its owner had wished for it. Not saved: it starts again. */
    @Nullable Study study;
    boolean studyWished;
    /** What the one before it cared for most: the only thing the forgetting leaves behind. */
    Item before = Items.AIR;

    /** Who has it now, and what is put before what it knew of whoever had it earlier. */
    private @Nullable UUID keeper;
    private static final String EARLIER = "of an earlier owner: ";

    /** Out with this owner. If it was somebody else's until now it is the same one still, but knows whom its memories are of. */
    void meets(UUID owner) {
        if (keeper != null && !keeper.equals(owner)) {
            notes.replaceAll(n -> n.startsWith(EARLIER) ? n : EARLIER + n);
            wants.clear();
        }
        keeper = owner;
    }

    /** Lost with its relic, and found again as somebody new: it can still do all it could, and that's all that is left. */
    Mind reborn(Nature as) {
        Mind m = new Mind();
        m.nature = as;
        System.arraycopy(watched, 0, m.watched, 0, watched.length);
        System.arraycopy(jobs, 0, m.jobs, 0, jobs.length);
        m.learned.addAll(learned);
        m.fights = fights;
        m.before = favourite();
        return m;
    }

    /** Whether this owner has been told that it thinks with help from outside. */
    boolean answered(UUID owner) {
        return owner.equals(answeredBy);
    }

    boolean agreed(UUID owner) {
        return agreed && answered(owner);
    }

    void answer(UUID owner, boolean yes) {
        answeredBy = owner;
        agreed = yes;
    }

    int friendship(UUID who, UUID owner) {
        return friends.getOrDefault(who, who.equals(owner) ? OWNER_START : 0);
    }

    void befriend(UUID who, UUID owner, int by) {
        friends.put(who, Math.clamp(friendship(who, owner) + by, -MOST, MOST));
    }

    /** Petting, treats and kind words: worth something, but only so much in a day. Returns whether it counted. */
    boolean easyFriendship(UUID who, UUID owner, int by, long day) {
        if (day != easyDay) {
            easyDay = day;
            easyToday = 0;
        }
        int left = EASY_PER_DAY - easyToday;
        // Making up after a quarrel is never refused.
        if (friendship(who, owner) < FORGIVES_AT) left = by;
        if (left <= 0) return false;
        int take = Math.min(by, left);
        easyToday += take;
        befriend(who, owner, take);
        return true;
    }

    /** Its name in its own colour, for telling its owner about it. */
    net.minecraft.network.chat.Component called() {
        var plain = name.isEmpty() ? net.minecraft.network.chat.Component.translatable("entity.darktorch.eleventh") : net.minecraft.network.chat.Component.literal(name);
        return plain.withStyle(s -> s.withColor(nature.colour));
    }

    void askedFor(Item picture) {
        wants.merge(picture, 1, Integer::sum);
    }

    /** What its owner asks for most, once it's plain that they do. */
    Item mostWanted() {
        Item best = Items.AIR;
        int n = 1;
        for (var e : wants.entrySet()) if (e.getValue() > n) {
            best = e.getKey();
            n = e.getValue();
        }
        return best;
    }

    /** Whether it has the idea of a thing: it saw it done, or puzzled it out. It will try anything, idea or no idea. */
    boolean knows(Skill s) {
        return watched[s.ordinal()] > 0 || s == Skill.FIGHT && nature == Nature.FIERCE;
    }

    int stage(Skill s) {
        return Skill.stage(jobs[s.ordinal()]);
    }

    void remember(Kind kind, Item picture) {
        Moment m = new Moment(kind, picture);
        if (moments.contains(m)) return;
        // It never forgets the day it hatched; after that the oldest goes first.
        if (moments.size() >= MOST_MOMENTS) moments.remove(1);
        moments.add(m);
    }

    /** What it has cared for most: a gift first, else the thing it has fetched or learned last. */
    Item favourite() {
        for (int i = moments.size() - 1; i >= 0; i--) if (moments.get(i).kind == Kind.GIFT) return moments.get(i).picture;
        for (int i = moments.size() - 1; i >= 0; i--) if (moments.get(i).kind == Kind.FETCHED || moments.get(i).kind == Kind.FIRST) return moments.get(i).picture;
        return Items.AIR;
    }

    @Nullable Learned skill(String name) {
        for (Learned l : learned) if (l.name.equals(name)) return l;
        return null;
    }

    /** Keeps a new skill, in place of any of the same name. When there's no more room the least used goes. */
    void learns(Learned l) {
        learned.removeIf(o -> o.name.equals(l.name));
        if (learned.size() >= Learned.MOST) learned.remove(learned.stream().min(java.util.Comparator.comparingInt((Learned o) -> o.used)).orElseThrow());
        learned.add(l);
        // A way of fighting is for the next fight, not for now.
        if (l.fights()) fights = l.name;
    }

    void note(String what) {
        notes.remove(what);
        if (notes.size() >= 16) notes.removeFirst();
        notes.add(what);
    }

    void stumps(String wish) {
        if (stumped.size() >= 6) stumped.removeFirst();
        stumped.add(wish);
    }

    private static Item item(String id) {
        Identifier key = Identifier.tryParse(id);
        return key == null ? Items.AIR : BuiltInRegistries.ITEM.getValue(key);
    }

    private static String id(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putString("nature", nature.name());
        t.putString("name", name);
        CompoundTag f = new CompoundTag();
        friends.forEach((who, n) -> f.putInt(who.toString(), n));
        t.put("friends", f);
        t.putIntArray("watched", watched);
        t.putIntArray("jobs", jobs);
        t.putIntArray("liking", liking);
        ListTag list = new ListTag();
        for (Moment m : moments) {
            CompoundTag c = new CompoundTag();
            c.putString("kind", m.kind.name());
            c.putString("picture", id(m.picture));
            list.add(c);
        }
        t.put("moments", list);
        t.putLong("flash_at", flashAt);
        t.putLong("rest_until", restUntil);
        t.putLong("spoke_at", spokeAt);
        t.putLong("easy_day", easyDay);
        t.putInt("easy_today", easyToday);
        t.putInt("knockouts", knockouts);
        t.putInt("grown", grown);
        t.putLong("present_day", presentDay);
        t.putLong("guessed_at", guessedAt);
        CompoundTag w = new CompoundTag();
        wants.forEach((item, n) -> w.putInt(id(item), n));
        t.put("wants", w);
        t.putInt("sulking", sulking ? 1 : 0);
        t.putString("before", id(before));
        ListTag own = new ListTag();
        for (Learned l : learned) own.add(l.save());
        t.put("learned", own);
        t.put("notes", words(notes));
        t.put("stumped", words(stumped));
        t.putString("fights", fights);
        t.putString("keeps", keeps);
        t.putLong("study_day", studyDay);
        t.putInt("studied", studied);
        if (keeper != null) t.putString("keeper", keeper.toString());
        if (answeredBy != null) t.putString(agreed ? "agreed" : "declined", answeredBy.toString());
        return t;
    }

    private static ListTag words(List<String> all) {
        ListTag l = new ListTag();
        for (String s : all) l.add(net.minecraft.nbt.StringTag.valueOf(s));
        return l;
    }

    static Mind load(CompoundTag t) {
        Mind m = new Mind();
        for (Nature n : Nature.values()) if (n.name().equals(t.getStringOr("nature", ""))) m.nature = n;
        m.name = t.getStringOr("name", "");
        CompoundTag f = t.getCompoundOrEmpty("friends");
        for (String who : f.keySet()) {
            try {
                m.friends.put(UUID.fromString(who), f.getIntOr(who, 0));
            } catch (IllegalArgumentException ignored) {
                // Not a player id: leave it out.
            }
        }
        copy(t, "watched", m.watched);
        copy(t, "jobs", m.jobs);
        copy(t, "liking", m.liking);
        ListTag list = t.getListOrEmpty("moments");
        for (int i = 0; i < list.size(); i++) {
            CompoundTag c = list.getCompoundOrEmpty(i);
            for (Kind k : Kind.values()) if (k.name().equals(c.getStringOr("kind", ""))) m.moments.add(new Moment(k, item(c.getStringOr("picture", ""))));
        }
        m.flashAt = t.getLongOr("flash_at", 0);
        m.restUntil = t.getLongOr("rest_until", 0);
        m.spokeAt = t.getLongOr("spoke_at", 0);
        m.easyDay = t.getLongOr("easy_day", -1);
        m.easyToday = t.getIntOr("easy_today", 0);
        m.knockouts = t.getIntOr("knockouts", 0);
        m.grown = t.getIntOr("grown", FIRST_BEADS);
        m.presentDay = t.getLongOr("present_day", -1);
        m.guessedAt = t.getLongOr("guessed_at", 0);
        CompoundTag w = t.getCompoundOrEmpty("wants");
        for (String of : w.keySet()) if (item(of) != Items.AIR) m.wants.put(item(of), w.getIntOr(of, 0));
        m.sulking = t.getIntOr("sulking", 0) != 0;
        m.before = item(t.getStringOr("before", ""));
        ListTag own = t.getListOrEmpty("learned"), notes = t.getListOrEmpty("notes"), stumped = t.getListOrEmpty("stumped");
        for (int i = 0; i < own.size(); i++) m.learned.add(Learned.load(own.getCompoundOrEmpty(i)));
        for (int i = 0; i < notes.size(); i++) m.notes.add(notes.getStringOr(i, ""));
        for (int i = 0; i < stumped.size(); i++) m.stumped.add(stumped.getStringOr(i, ""));
        m.fights = t.getStringOr("fights", "close");
        m.keeps = t.getStringOr("keeps", "normal");
        m.studyDay = t.getLongOr("study_day", -1);
        m.studied = t.getIntOr("studied", 0);
        try {
            if (t.contains("keeper")) m.keeper = UUID.fromString(t.getStringOr("keeper", ""));
        } catch (IllegalArgumentException e) {
            // Not a player id: it belongs to whoever wears it next.
        }
        for (String said : List.of("agreed", "declined")) try {
            if (t.contains(said)) m.answer(UUID.fromString(t.getStringOr(said, "")), said.equals("agreed"));
        } catch (IllegalArgumentException e) {
            // Not a player id: it asks again.
        }
        return m;
    }

    private static void copy(CompoundTag t, String key, int[] into) {
        int[] from = t.getIntArray(key).orElse(new int[0]);
        System.arraycopy(from, 0, into, 0, Math.min(from.length, into.length));
    }
}
