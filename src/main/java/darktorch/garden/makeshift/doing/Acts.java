package darktorch.garden.makeshift.doing;

/** The numbers of everything it can be seen doing, as they're sent. Each has its pose in {@code client.pose.ActPoses}. Add at the end. */
public final class Acts {
    private Acts() {}

    public static final int NONE = 0;
    /** Down before a leap. */
    public static final int CROUCH = 1;
    /** Ice pushes off, and hits something. */
    public static final int PUSH = 2, BUMP = 3;
}
