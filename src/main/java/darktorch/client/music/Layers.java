package darktorch.client.music;

import net.minecraft.resources.Identifier;

/**
 * What the growing song should be doing, set by the music director on the game's thread and read by the stream on the
 * sound engine's. Music plays one song at a time, so there is one wish: a step (a version's name, or "silent"), and
 * whether to duck.
 */
public final class Layers {
    private Layers() {}

    private static volatile String want;
    private static volatile boolean ducked;
    private static volatile long askedNanos;
    private static volatile LayeredStream playing;

    /** The .layers.json beside a sound file, which makes it a growing song. */
    public static Identifier definitionFor(Identifier soundFile) {
        String p = soundFile.getPath();
        return soundFile.withPath((p.endsWith(".ogg") ? p.substring(0, p.length() - 4) : p) + ".layers.json");
    }

    /** Asks for a step. Takes effect at the next beat or bar its rule asks for. */
    public static void step(String step) {
        if (step.equals(want)) return;
        want = step;
        askedNanos = System.nanoTime();
    }

    public static void duck(boolean on) { ducked = on; }

    /** Forgets the wish, so the next song opens on its own first step. */
    public static void reset() {
        want = null;
        ducked = false;
    }

    public static String want() { return want; }
    public static boolean ducked() { return ducked; }
    static long askedNanos() { return askedNanos; }
    public static LayeredStream playing() { return playing; }

    static void playing(LayeredStream s) { playing = s; }

    static void closed(LayeredStream s) {
        if (playing == s) playing = null;
    }
}
