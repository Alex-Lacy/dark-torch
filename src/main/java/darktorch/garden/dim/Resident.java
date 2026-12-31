package darktorch.garden.dim;

import darktorch.DarkTorchMod;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import org.jspecify.annotations.Nullable;

/**
 * One Dim that has moved in, as the server's record keeps it (the Dark Room spec, section 12). It is a player's for
 * good: nothing here is ever removed by what happens to a nook. Its {@link Dim} body is only a view of it.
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
    /** As read from a save, until the record has found it again: the number of the window it lived in (0: none), and its cell there. */
    long wasIn, wasAt;

    Resident(Kind kind) {
        this.kind = kind;
        belly = tuft = kind.tuft;
        bentWick = kind == Kind.STUB;
    }

    /** The body's stage from -2 (long 2) to 2 (round 2): your Dim's comes from its lean, anyone else's from its build. */
    public int stage() {
        if (kind != Kind.STUB) return build.ordinal() - Build.PLAIN.ordinal();
        int far = Math.abs(lean);
        return Integer.signum(lean) * (far >= 5 ? 2 : far >= 2 ? 1 : 0);
    }

    public int lean() { return lean; }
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
        d.set(Dim.YOURS, kind == Kind.STUB);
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
            return r;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
