package darktorch.garden.makeshift.doing;

/** The numbers of everything it can be seen doing, as they're sent. Each has its pose in {@code client.pose.ActPoses}. Add at the end. */
public final class Acts {
    private Acts() {}

    public static final int NONE = 0;
    /** Down before a leap. */
    public static final int CROUCH = 1;
    /** Ice pushes off, and hits something. */
    public static final int PUSH = 2, BUMP = 3;

    /** Stone goes down a step, a block at a time. Its walk begins it and says how long it takes. */
    public static final int DOWNSTAIRS = 4;

    // Each part of the makeshifts numbers its own acts in its own range, so that they never meet:
    // living with them (waking, sleeping, swapping, being picked up) 10 to 29; play (tempers, knocks, marks, habits, learned acts) 30 to 69;
    // games (Heads, the Stack, crews) 70 to 99; more of play 100 to 129,
    // what is in play.more 130 to 189 (families) and 190 to 249 (marks); more of games 250 to 289; and visits 290 to 329.
}
