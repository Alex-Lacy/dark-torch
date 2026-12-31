package darktorch.garden.fledge;

import com.mojang.serialization.Codec;

/** A bird's tail, which is the last notable thing done while it was carried. A stub is plain. New ones go at the end, because they are sent by number. */
public enum Tail {
    STUB(false),
    /** Elder guardian, Wither, ender dragon, Abaddon. */
    SPINED_FAN(true), BLACK_PLUMES(true), STREAMER(true), BURNT_PINION(true),
    /** A night slept far from home, a fish caught, a ripe crop harvested, a trade with a villager. */
    CRESCENT(false), FISH(false), WHEAT(false), BOB(false);

    /** It's for a boss, which counts above anything peaceful. */
    public final boolean boss;

    Tail(boolean boss) {
        this.boss = boss;
    }

    public static final Codec<Tail> CODEC = Named.codec(values());
}
