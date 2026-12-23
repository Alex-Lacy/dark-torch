package darktorch.companion;

/** The eight faces of the Eleventh. Each has its own eyes and its own pose (see the model). */
public enum Mood {
    CALM, SURPRISED, HAPPY, SLEEPY, ASLEEP, CROSS, SAD, HUNTED;

    private static final Mood[] ALL = values();

    public static Mood byId(int id) {
        return id < 0 || id >= ALL.length ? CALM : ALL[id];
    }
}
