package darktorch.mixin;

/** A chunk that remembers which of its sections have anything that ticks at random, so the Abyss's 254 sections a chunk need not all be looked at every tick. */
public interface TickingSections {
    /** Indexes of the sections with random-ticking blocks or fluids, looked at again every so often or after a change. */
    int[] darktorch$ticking(long now);
}
