package darktorch.garden.dim;

import darktorch.DarkTorchMod;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import org.jspecify.annotations.Nullable;

/**
 * One Dim that has moved in, as the server's record keeps it (the Dark Room spec, section 12). It is a player's for
 * good: nothing here is ever removed by what happens to a nook. Its {@link Dim} body is only a view of it. What it has grown into
 * (section 17) is kept here too: its knacks, its firsts, the body it grew, its bond, and which life of its line it is.
 */
public final class Resident {
    /** How far your Dim's lean goes each way (section 7). */
    public static final int LEAN_LIMIT = 6;
    /** How long a belly burns brighter after eating, in ticks (section 6.1). */
    static final int FED_TICKS = 600;

    public final Kind kind;
    /** The build it took from your Dim when it filled in. Your own Dim's follows its lean instead. */
    Build build = Build.PLAIN;
    /** A build this version doesn't know, kept as it was saved; it looks plain meanwhile. */
    @Nullable String oldBuild;
    int belly, tuft, pattern;
    /** Which arrival it was in its household, from 1. */
    int arrival;
    /** Only your Dim's: below 0 long, above 0 round; and one bit for each floor's spark. */
    int lean, sparks;
    /** Your Dim's wick is bent at the tip, and stays so through every stage (section 7). */
    boolean bentWick;
    /** The name a name tag gave it, or none. */
    String name = "";

    /** Its number in its household, for good: a line has many Stubs, and this tells them apart (section 17.4). 0 until it has joined one. */
    int id;
    /** The four knacks' points, and the finished things gathered towards the next point of each ({@link Knacks}). */
    final int[] knacks = new int[Knacks.COUNT], towards = new int[Knacks.COUNT];
    /** When each knack was last raised, counting up: of two as strong, the later one shapes it. */
    final int[] raised = new int[Knacks.COUNT];
    /** How many lives its line had before it; and the number of the elder that lit it, or 0. */
    int lives, litBy;
    /** What it grew up into, as {@link Dim#grown()}; 0 while young. */
    int grown;
    /** It has passed its flame on: it stays as it is. */
    boolean elder;
    /** The elder's flame colour in its tuft; 0 for none. */
    int streak;
    /** -7 Apart to 7 Near (section 17.5). */
    int bond;
    /** The firsts of a first life, or the deeds of a later one, one bit each; and rounds of Tag finished towards the first ({@link Firsts}). */
    int firsts, rounds;
    /** Lights it helped drink dark, by flame: warm, cold, strange; and the last one's. */
    final int[] drank = new int[3];
    int drankLast;
    /** The callers it has beaten, one bit each ({@link Callers}). */
    int beat;
    /** The tricks an elder has taught it: acts (section 17.2's School). */
    final java.util.Set<Integer> learnt = new java.util.TreeSet<>();

    // Not saved: where it is just now.
    @Nullable Nook nook;
    /** The cell it lives in, and the cell it is in at the moment (a tap calls it away for a while). */
    @Nullable BlockPos home, at;
    @Nullable Dim body;
    /** Whether it is at home, in its owner's dark lantern, or somebody's guest (section 12). Only "carried" is saved: a guest wakes at home. */
    enum Out { HOME, CARRIED, GUEST }

    Out out = Out.HOME;
    /** A guest's own household, and the cell its lantern hangs in. */
    @Nullable Household guestOf;
    @Nullable BlockPos lantern;
    /** The fire it sits by, out of its lantern. */
    @Nullable BlockPos fire;
    /** When what the echo last copied was done. */
    int echoed;
    long awayUntil, fedAt = -FED_TICKS;
    /** Its candle has only just been lit: nobody seats it until it has stepped out ({@link Line}). */
    boolean kindling;
    /** As read from a save, until the record has found it again: the number of the window it lived in (0: none), and its cell there. */
    long wasIn, wasAt;

    Resident(Kind kind) {
        this.kind = kind;
        belly = tuft = kind.tuft;
        bentWick = kind == Kind.STUB;
        Knacks.gift(this);
    }

    /** The body's stage from -2 (long 2) to 2 (round 2): your Dim's comes from its lean, anyone else's from its build. */
    public int stage() {
        if (kind != Kind.STUB) return build.ordinal() - Build.PLAIN.ordinal();
        int far = Math.abs(lean);
        return Integer.signum(lean) * (far >= 5 ? 2 : far >= 2 ? 1 : 0);
    }

    /** Whether it is of its owner's line: the Stub they began with, or one lit from it. */
    public boolean ofLine() { return kind == Kind.STUB; }

    public int lean() { return lean; }
    public int knack(int which) { return knacks[which]; }
    /** All its points together. */
    public int points() { return java.util.Arrays.stream(knacks).sum(); }
    public int id() { return id; }
    public Build build() { return Build.of(stage()); }
    public int belly() { return belly; }
    public @Nullable Dim body() { return body != null && !body.isRemoved() ? body : null; }
    public @Nullable Nook nook() { return nook; }
    /** The cell it is in now, or null while it is only in the record. */
    public @Nullable BlockPos at() { return at; }

    void pattern(int p) {
        pattern = p;
        if (body() != null) body.pattern(p);
    }

    /** Changes the record's belly and the body's with it. */
    void belly(int rgb) {
        belly = rgb & 0xFFFFFF;
        pattern = 0;
        if (body() != null) {
            body.belly(belly);
            body.pattern(pattern);
        }
    }

    void lean(int to) {
        lean = Math.clamp(to, -LEAN_LIMIT, LEAN_LIMIT);
        if (body() != null) body.stage(stage());
    }

    /** Dresses a body as this resident. */
    void dress(Dim d) {
        d.kind(kind);
        d.tuft(tuft);
        d.belly(belly);
        d.pattern(pattern);
        d.sparks(sparks);
        d.stage(stage());
        d.set(Dim.YOURS, bentWick);
        wears(d);
    }

    /** Shows on its body, if it has one, what raising has changed. */
    void wears() {
        if (body() != null) wears(body);
    }

    private void wears(Dim d) {
        d.knacks(knacks[Dim.SPRING], knacks[Dim.GLOW], knacks[Dim.SLIP], knacks[Dim.THIRST]);
        d.lives(lives);
        d.grown(grown);
        d.streak(streak);
        d.bond(bond);
        d.set(Dim.ELDER, elder);
    }

    CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putString("kind", kind.name());
        t.putString("build", oldBuild != null && build == Build.PLAIN ? oldBuild : build.name());
        t.putInt("belly", belly);
        t.putInt("tuft", tuft);
        t.putInt("pattern", pattern);
        t.putInt("arrival", arrival);
        t.putInt("lean", lean);
        t.putInt("sparks", sparks);
        t.putString("name", name);
        if (kind == Kind.STUB) t.putBoolean("bent_wick", bentWick);
        t.putInt("id", id);
        t.putIntArray("knacks", knacks);
        t.putIntArray("towards", towards);
        t.putIntArray("raised", raised);
        t.putInt("lives", lives);
        t.putInt("lit_by", litBy);
        t.putInt("grown", grown);
        t.putBoolean("elder", elder);
        t.putInt("streak", streak);
        t.putInt("bond", bond);
        t.putInt("firsts", firsts);
        t.putInt("rounds", rounds);
        t.putIntArray("drank", drank);
        t.putInt("drank_last", drankLast);
        t.putInt("beat", beat);
        t.putIntArray("learnt", learnt.stream().mapToInt(i -> i).toArray());
        if (out == Out.CARRIED) t.putBoolean("carried", true);
        if (out == Out.HOME && nook != null && home != null) {
            t.putLong("nook", nook.number);
            t.putLong("home", home.asLong());
        }
        return t;
    }

    /** Null for a kind this version doesn't know, whose data the household keeps as it is. */
    static @Nullable Resident load(CompoundTag t) {
        try {
            Resident r = new Resident(Kind.valueOf(t.getStringOr("kind", "")));
            String build = t.getStringOr("build", Build.PLAIN.name());
            try {
                r.build = Build.valueOf(build);
            } catch (IllegalArgumentException e) {
                DarkTorchMod.LOGGER.warn("A Dim ({}) has a build this version doesn't know, {}; it looks plain, and keeps it", r.kind, build);
                r.oldBuild = build;
            }
            r.belly = t.getIntOr("belly", r.kind.tuft);
            r.tuft = t.getIntOr("tuft", r.kind.tuft);
            r.pattern = t.getIntOr("pattern", 0);
            r.arrival = t.getIntOr("arrival", 0);
            r.lean = Math.clamp(t.getIntOr("lean", 0), -LEAN_LIMIT, LEAN_LIMIT);
            r.sparks = t.getIntOr("sparks", 0);
            r.name = t.getStringOr("name", "");
            if (t.getBooleanOr("carried", false)) r.out = Out.CARRIED;
            r.bentWick = t.getBooleanOr("bent_wick", r.bentWick);
            r.wasIn = t.getLongOr("nook", 0);
            r.wasAt = t.getLongOr("home", 0);
            r.id = t.getIntOr("id", 0);
            // One from before section 17 has its kind's gift, as anyone who came later.
            if (t.contains("knacks")) read(t, "knacks", r.knacks);
            read(t, "towards", r.towards);
            read(t, "raised", r.raised);
            r.lives = Math.max(0, t.getIntOr("lives", 0));
            r.litBy = t.getIntOr("lit_by", 0);
            r.grown = t.getIntOr("grown", 0);
            r.elder = t.getBooleanOr("elder", false);
            r.streak = t.getIntOr("streak", 0);
            r.bond = Math.clamp(t.getIntOr("bond", 0), -Bond.LIMIT, Bond.LIMIT);
            r.firsts = t.getIntOr("firsts", 0);
            r.rounds = t.getIntOr("rounds", 0);
            read(t, "drank", r.drank);
            r.drankLast = Math.clamp(t.getIntOr("drank_last", 0), 0, r.drank.length - 1);
            r.beat = t.getIntOr("beat", 0);
            for (int act : t.getIntArray("learnt").orElse(new int[0])) r.learnt.add(act);
            return r;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /** As many of some saved numbers as there are places for; none may be less than 0. */
    private static void read(CompoundTag t, String what, int[] into) {
        int[] saved = t.getIntArray(what).orElse(new int[0]);
        for (int i = 0; i < into.length; i++) into[i] = i < saved.length ? Math.max(0, saved[i]) : 0;
    }
}
