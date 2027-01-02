package darktorch.garden.makeshift.game;

/**
 * The one shot each born habit has of its own in Heads, played every third time it bumps its head back, so that a player who knows the somebody
 * can see it coming. {@code side}: how far to the side of the player, in blocks. {@code deep}: how far behind them, or in front if less than 0.
 * {@code ticks}: how much longer than usual it takes.
 */
record Shot(double side, double deep, int ticks) {
    /** Every third bump. */
    public static final int OFTEN = 3;

    public static final Shot[] BY_HABIT = {
            // Looks back over its shoulder: over yours.
            new Shot(0.4, 2.2, 2),
            // Sneezes: a short one that drops.
            new Shot(0, -1.6, -3),
            // Pats its head: high, and straight down on yours.
            new Shot(0, 0, 8),
            // Counts: always as far to the same side.
            new Shot(2, 0, 0),
            // Spins: wide and quick.
            new Shot(-2.3, 0.6, -2),
            // Hums: long and slow.
            new Shot(1.4, 1.6, 5),
            // Waves: always to the other side.
            new Shot(-1.8, 0, 0),
            // Trips: it hardly gets there.
            new Shot(0.8, -2, 0),
            // Stands on one foot: a little to one side and late.
            new Shot(1.2, -0.6, 4),
            // Hides its dots: right at you, fast.
            new Shot(0, 0.3, -5),
            // Dawdles: the slowest of all.
            new Shot(-1, 1, 10),
            // Straightens things: exactly the middle.
            new Shot(0, -0.5, 1)};

    public static Shot of(int habit) {
        return BY_HABIT[Math.floorMod(habit, BY_HABIT.length)];
    }
}
