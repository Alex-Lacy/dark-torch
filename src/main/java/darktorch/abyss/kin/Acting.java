package darktorch.abyss.kin;

/** A creature that does one thing at a time, each with a movement of its own: 0 is nothing in particular, and the rest are numbered in the order its renderer lists them. */
public interface Acting {
    int act();

    /** The tick what it's doing began, on whichever side is asked. */
    int since();

    /** How long it takes to die, in ticks. */
    int dies();
}
