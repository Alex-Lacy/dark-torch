package darktorch.music;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.Test;

/**
 * The growing songs' mixer on a fake clock. Each made-up version plays a constant level on the left that says which
 * version it is, and on the right how far through the song it has read: so wherever the gains sum to one, the right
 * channel shows whether every version is still at the same sample.
 */
class LayerMixerTest {
    static final int RATE = 1000;
    /** 120 to the minute, four to a bar: a beat is 500 frames, a bar 2000; the song is 5 bars and a beat long. */
    static final long SAMPLES = 10_500;

    static LayerMixer.Song song(Map<String, LayerMixer.Rule> rules) {
        return new LayerMixer.Song(120, 4, SAMPLES, RATE, List.of("hold", "1", "2", "3"), rules, LayerMixer.Rule.DEFAULT);
    }

    /** A version: left is its number, right its own read position through the song. */
    static LayerMixer.Opener opener() {
        return name -> {
            if (name.startsWith("to")) return oneShot(300);
            float level = name.equals("hold") ? 0.05f : Integer.parseInt(name) * 0.1f;
            return new LayerMixer.Source() {
                long pos;

                @Override
                public int read(float[] dst, int frames) {
                    int n = (int) Math.min(frames, SAMPLES - pos);
                    for (int f = 0; f < n; f++) {
                        dst[f * 2] = level;
                        dst[f * 2 + 1] = (float) (pos + f) / SAMPLES * 0.5f;
                    }
                    pos += n;
                    return n;
                }
            };
        };
    }

    static LayerMixer.Source oneShot(int length) {
        return new LayerMixer.Source() {
            int pos;

            @Override
            public int read(float[] dst, int frames) {
                int n = Math.min(frames, length - pos);
                for (int f = 0; f < n; f++) {
                    dst[f * 2] = 0.5f;
                    dst[f * 2 + 1] = 0;
                }
                pos += n;
                return n;
            }
        };
    }

    /** Runs the mixer to a point of the clock, in chunks of a given size, and returns the left channel frame by frame. */
    static float[] run(LayerMixer m, long until, int chunk, float[] right) throws Exception {
        float[] left = new float[(int) until];
        float[] out = new float[chunk * 2];
        while (m.clock() < until) {
            long at = m.clock();
            int n = m.mix(out, (int) Math.min(chunk, until - at));
            for (int f = 0; f < n; f++) {
                left[(int) at + f] = out[f * 2];
                if (right != null) right[(int) at + f] = out[f * 2 + 1];
            }
        }
        return left;
    }

    @Test
    void everyVersionStaysInStepThroughChangesAndLoops() throws Exception {
        LayerMixer m = new LayerMixer(song(Map.of("hold", new LayerMixer.Rule("now", 0, 2, false, null, 0),
                "1", new LayerMixer.Rule("beat", 0, 1, false, null, 0))), opener(), "1");
        Random r = new Random(3);
        String[] steps = {"hold", "1", "2", "3"};
        float[] out = new float[2 * 700];
        long until = SAMPLES * 4 + 123;
        while (m.clock() < until) {
            if (r.nextInt(3) == 0) m.want(steps[r.nextInt(steps.length)]);
            long at = m.clock();
            int n = m.mix(out, 1 + r.nextInt(700));
            for (int f = 0; f < n; f++) {
                long pos = (at + f) % SAMPLES;
                assertEquals(pos * 0.5f / SAMPLES, out[f * 2 + 1], 1e-4f, "out of step at frame " + (at + f));
            }
        }
    }

    @Test
    void aChangeLandsOnTheNextBar() throws Exception {
        LayerMixer m = new LayerMixer(song(Map.of()), opener(), "1");
        run(m, 300, 100, null);
        m.want("2");
        float[] left = run(m, 6000, 128, null);
        // Nothing moves before the bar at 2000; then a one-second crossfade to 2.
        for (int t = 300; t < 2000; t++) assertEquals(0.1f, left[t], 1e-5f, "early at " + t);
        assertTrue(left[2100] > 0.1f && left[2100] < 0.2f, "fading at 2100: " + left[2100]);
        for (int t = 3000; t < 6000; t++) assertEquals(0.2f, left[t], 1e-5f, "at " + t);
        assertEquals(300, m.askedAt());
        assertEquals(2000, m.changeAt());
    }

    @Test
    void aCrossfadeCanEndOnTheBarWithItsOneShotLanding() throws Exception {
        // A beat's fade that ends on the bar, and a one-shot that starts 700 frames before the bar.
        LayerMixer m = new LayerMixer(song(Map.of("2", new LayerMixer.Rule("bar", 0, 1, true, "to2", 700))), opener(), "1");
        run(m, 1500, 100, null);
        m.want("2");
        float[] left = run(m, 5000, 97, null);
        // 1500 + 700 is past the bar at 2000, so it waits for the bar at 4000: the one-shot starts at 3300, the fade at 3500.
        assertEquals(4000, m.changeEnd());
        for (int t = 1500; t < 3300; t++) assertEquals(0.1f, left[t], 1e-5f, "early at " + t);
        assertEquals(0.6f, left[3300], 1e-5f, "the one-shot starts 700 before the bar");
        assertEquals(0.2f, left[4100], 1e-5f, "on 2 from the bar");
    }

    @Test
    void holdComesAtOnceAndTheLoopKeepsTheGrid() throws Exception {
        LayerMixer m = new LayerMixer(song(Map.of("hold", new LayerMixer.Rule("now", 0, 2, false, null, 0))), opener(), "1");
        run(m, 10_200, 100, null);
        m.want("hold");
        assertEquals(10_200, m.changeAt(), "hold should start at once");
        // A bar's change asked for 300 frames before the loop: the next pass's first bar is its very start.
        LayerMixer n = new LayerMixer(song(Map.of()), opener(), "1");
        run(n, 10_200, 100, null);
        n.want("2");
        assertEquals(SAMPLES, n.changeAt(), "the first bar of the next pass");
    }

    @Test
    void silentAndDucked() throws Exception {
        LayerMixer m = new LayerMixer(song(Map.of(LayerMixer.SILENT, new LayerMixer.Rule("now", 0.5, 0, false, null, 0))), opener(), "2");
        m.duck(true);
        float[] left = run(m, 1000, 100, null);
        assertEquals(0.1f, left[900], 1e-5f, "ducked by half");
        m.want(LayerMixer.SILENT);
        left = run(m, 2000, 100, null);
        assertEquals(0f, left[1999], 1e-6f, "silent");
    }
}
