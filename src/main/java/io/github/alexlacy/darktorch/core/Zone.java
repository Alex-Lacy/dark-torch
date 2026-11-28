package io.github.alexlacy.darktorch.core;

/**
 * The darkness round a Darkness Singularity: far too big for a flood fill, so it is a plain sphere that
 * ignores walls (a singularity swallows light through stone). Full darkness and a full abyssal core out
 * to {@link #core} blocks, the core thinning to nothing over the next {@link #CORE_FADE}, and the
 * darkness itself fading over the {@link #FADE} blocks after the core.
 */
public final class Zone {
    public static final int FADE = 15;
    public static final int CORE_FADE = 8;

    /** Abyssal depth above this marks a piercing core, which even a full abyssal armour set can't see through. */
    public static final int PIERCING = 9;

    public final int x, y, z, core;
    /** The corrupted singularity: its core reads deeper than any abyssal source can. */
    public final boolean piercing;

    /** A micro sun: the same sphere, but it gives light instead of drinking it. */
    public final boolean sun;

    public Zone(int x, int y, int z, int core, boolean piercing) {
        this(x, y, z, core, piercing, false);
    }

    public Zone(int x, int y, int z, int core, boolean piercing, boolean sun) {
        this.sun = sun;
        this.x = x;
        this.y = y;
        this.z = z;
        this.core = core;
        this.piercing = piercing;
    }

    public int reach() {
        return core + FADE;
    }

    private double distance(int wx, int wy, int wz) {
        double dx = wx - x, dy = wy - y, dz = wz - z;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /** A sun's light (0..15) at a world position: full out to the core, then fading a level a block. */
    public int brightAt(int wx, int wy, int wz) {
        double d = distance(wx, wy, wz) - core;
        if (d <= 0) return 15;
        return (int) Math.max(0, Math.round(15 - d));
    }

    /** Darkness (0..15) at a world position. */
    public int darkAt(int wx, int wy, int wz) {
        double d = distance(wx, wy, wz) - core;
        if (d <= 0) return DarkCube.MAX_STRENGTH;
        return (int) Math.max(0, Math.round(DarkCube.MAX_STRENGTH - d));
    }

    /** Abyssal depth at a world position, on the same scale as {@link DarkCube#abyssAt}. */
    public int abyssAt(int wx, int wy, int wz) {
        int deepest = piercing ? 15 : DarkCube.MAX_STRENGTH - DarkCube.ABYSS_OFFSET;
        double d = distance(wx, wy, wz) - core;
        if (d <= 0) return deepest;
        return (int) Math.max(0, Math.round(deepest * (1 - d / CORE_FADE)));
    }

    public boolean touchesSection(int sx, int sy, int sz) {
        int r = reach();
        int bx = sx << 4, by = sy << 4, bz = sz << 4;
        return x + r >= bx && x - r <= bx + 15 && y + r >= by && y - r <= by + 15 && z + r >= bz && z - r <= bz + 15;
    }
}
