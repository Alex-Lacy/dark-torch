package darktorch.fight;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * The sculpted face of the Deep: for each of its moods how high its skin stands in every place, and how pale it is there under a light.
 * It comes from the art thread's face.py, as text: a mood's name, and 96 lines of 72 places from its brow down, first how pale (0 to f, or a dot
 * where it isn't the face) and then how high.
 */
public final class Countenance {
    private Countenance() {}

    public static final int ACROSS = 72, DOWN = 96, ASLEEP = FaceOfTheDeep.Mood.values().length;
    private static final byte[][] PALE = new byte[ASLEEP + 1][ACROSS * DOWN], HIGH = new byte[ASLEEP + 1][ACROSS * DOWN];

    static {
        try (var in = new BufferedReader(new InputStreamReader(Countenance.class.getResourceAsStream("/data/darktorch/face_of_the_deep/moods.txt"), StandardCharsets.US_ASCII))) {
            for (String name = in.readLine(); name != null; name = in.readLine()) {
                int m = name.equals("asleep") ? ASLEEP : FaceOfTheDeep.Mood.valueOf(name.toUpperCase(java.util.Locale.ROOT)).ordinal();
                for (int z = 0; z < DOWN; z++) {
                    String line = in.readLine();
                    for (int x = 0; x < ACROSS; x++) {
                        char pale = line.charAt(x), high = line.charAt(ACROSS + 1 + x);
                        PALE[m][z * ACROSS + x] = (byte) (pale == '.' ? -1 : Character.digit(pale, 16));
                        HIGH[m][z * ACROSS + x] = (byte) (high == '=' ? -2 : high == '-' ? -1 : high - '0');
                    }
                }
            }
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    /** Its place in the tables, or -1. They're drawn with the eye it was struck in on the east side. */
    private static int place(int x, int z, int struck) {
        int across = struck < 0 ? -x : x, col = across < 0 ? ACROSS / 2 - 1 + across : ACROSS / 2 + across, row = z + DOWN / 2;
        return col < 0 || col >= ACROSS || row < 0 || row >= DOWN ? -1 : row * ACROSS + col;
    }

    static int high(int x, int z, int mood, int struck) {
        int at = place(x, z, struck);
        return at < 0 ? 0 : HIGH[mood][at];
    }

    /** How high its skin stands somewhere when it's drowsy, for its picture as it comes. */
    public static int lifted(int x, int z) {
        return high(x, z, 0, 1);
    }

    /** From 0 to 1, or less than 0 where there's no face. */
    public static float pale(int x, int z, int mood, int struck) {
        int at = place(x, z, struck);
        return at < 0 || PALE[mood][at] < 0 ? -1 : PALE[mood][at] / 15f;
    }
}
