package darktorch.music;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * A song that grows with a fight: several versions of one song, the same length to the sample, read side by side and
 * mixed here, so they can never drift apart. Only one is heard outside a crossfade. A change of step is put on the next
 * beat or bar the song's rules ask for, measured from the point the mixer has reached, and a one-shot (a riser or a
 * drop) can be laid in so that it lands on that beat. The song loops itself, every version together.
 *
 * <p>Plain Java, so it can be tested with a fake clock: the game's stream (the client's LayeredStream) feeds it decoders.
 */
public final class LayerMixer {
    /** One version of the song, decoding to interleaved stereo floats. */
    public interface Source {
        /** Fills dst with up to frames frames (two floats each); returns how many it gave, fewer only at its end. */
        int read(float[] dst, int frames) throws IOException;

        default void close() throws IOException {}
    }

    public interface Opener {
        /** Opens a version (or a one-shot) by name, from its start. */
        Source open(String name) throws IOException;
    }

    /** How a step comes in: at once, on the next beat or on the next bar; how long its crossfade is; and its one-shot. */
    public record Rule(String on, double fadeSeconds, double fadeBeats, boolean endsOnBar, String entry, long leadFrames) {
        public static final Rule DEFAULT = new Rule("bar", 1, 0, false, null, 0);
    }

    public record Song(double bpm, int beatsPerBar, long samples, int rate, List<String> versions, Map<String, Rule> rules, Rule fallback) {
        public Rule rule(String step) { return rules.getOrDefault(step, fallback); }
        public double beat() { return rate * 60.0 / bpm; }
    }

    /** A step that turns everything off: the song runs on, silent. */
    public static final String SILENT = "silent";
    /** Ducking for a staged scene: about 6 dB. */
    public static final float DUCKED = 0.5f;

    private final Song song;
    private final Opener opener;
    private final Source[] sources;
    private final float[][] bufs;
    private float[] from, to;
    private long fadeStart, fadeEnd;
    private float duckFrom = 1, duckTo = 1;
    private long duckStart, duckEnd;
    private long clock;
    private String applied;
    private boolean ducked;
    private final List<Entry> entries = new ArrayList<>();
    /** The last change: when it was asked for (the mixer's clock) and when its crossfade starts and ends. */
    private long askedAt = -1, changeAt = -1, changeEnd = -1;

    private record Entry(Source source, long start) {}

    public LayerMixer(Song song, Opener opener, String step) throws IOException {
        this.song = song;
        this.opener = opener;
        int n = song.versions().size();
        sources = new Source[n];
        bufs = new float[n][];
        for (int i = 0; i < n; i++) sources[i] = opener.open(song.versions().get(i));
        to = target(step);
        from = to.clone();
        applied = step;
    }

    public long clock() { return clock; }
    public String step() { return applied; }
    public long songPos() { return clock % song.samples(); }
    public long askedAt() { return askedAt; }
    public long changeAt() { return changeAt; }
    public long changeEnd() { return changeEnd; }

    private float[] target(String step) {
        float[] g = new float[sources.length];
        int i = song.versions().indexOf(step);
        if (i >= 0) g[i] = 1;
        return g;
    }

    /** Each version's gain at a point of the clock. */
    public float gain(int version, long t) {
        if (t >= fadeEnd) return to[version];
        if (t < fadeStart) return from[version];
        float a = (float) (t - fadeStart) / (fadeEnd - fadeStart);
        return from[version] + (to[version] - from[version]) * a;
    }

    private float duck(long t) {
        if (t >= duckEnd) return duckTo;
        if (t < duckStart) return duckFrom;
        float a = (float) (t - duckStart) / (duckEnd - duckStart);
        return duckFrom + (duckTo - duckFrom) * a;
    }

    /** Ducks the whole song (a reading, say) or lifts it again, over half a second from now. */
    public void duck(boolean on) {
        if (on == ducked) return;
        ducked = on;
        duckFrom = duck(clock);
        duckTo = on ? DUCKED : 1;
        duckStart = clock;
        duckEnd = clock + song.rate() / 2;
    }

    /**
     * Moves to a step (a version's name, or SILENT), on the beat or bar its rule asks for, counted from the point the
     * mixer has reached. A step asked for during a crossfade starts from the mix as it then is.
     */
    public void want(String step) throws IOException {
        if (step.equals(applied)) return;
        Rule r = song.rule(step);
        double beat = song.beat();
        double fade = r.fadeBeats() > 0 ? r.fadeBeats() * beat : r.fadeSeconds() * song.rate();
        long lead = r.entry() == null ? 0 : r.leadFrames();
        long start, end, landing;
        if (r.on().equals("now")) {
            start = clock;
            end = clock + Math.round(fade);
            landing = clock + lead;
        } else {
            double unit = r.on().equals("beat") ? beat : beat * song.beatsPerBar();
            long need = r.endsOnBar() ? Math.max(Math.round(fade), lead) : lead;
            landing = nextBoundary(unit, need);
            if (r.endsOnBar()) {
                start = landing - Math.round(fade);
                end = landing;
            } else {
                start = landing;
                end = landing + Math.round(fade);
            }
        }
        float[] now = new float[sources.length];
        for (int i = 0; i < now.length; i++) now[i] = gain(i, Math.max(start, clock));
        from = now;
        to = target(step);
        fadeStart = Math.max(start, clock);
        fadeEnd = Math.max(end, fadeStart + 1);
        if (r.entry() != null) entries.add(new Entry(opener.open(r.entry()), Math.max(clock, landing - lead)));
        askedAt = clock;
        changeAt = fadeStart;
        changeEnd = fadeEnd;
        applied = step;
    }

    /** The first beat or bar line, on the clock, at least so many frames from now. The song's grid starts again at every loop. */
    long nextBoundary(double unit, long need) {
        long pos = songPos(), loopStart = clock - pos;
        double at = Math.ceil((pos + need) / unit) * unit;
        if (at < song.samples() - 0.5) return loopStart + Math.round(at);
        // Past the end of this pass: on the next pass's grid.
        long left = song.samples() - pos;
        double again = Math.ceil(Math.max(0, need - left) / unit) * unit;
        return loopStart + song.samples() + Math.round(again);
    }

    /**
     * Mixes the next frames into out (interleaved stereo), stopping at the end of a pass so every version starts the
     * next one together. Returns how many frames it wrote, always at least one.
     */
    public int mix(float[] out, int frames) throws IOException {
        long left = song.samples() - songPos();
        int n = (int) Math.max(1, Math.min(frames, left));
        Arrays.fill(out, 0, n * 2, 0f);
        for (int v = 0; v < sources.length; v++) {
            if (bufs[v] == null || bufs[v].length < n * 2) bufs[v] = new float[n * 2];
            float[] b = bufs[v];
            int got = sources[v].read(b, n);
            if (got < n) Arrays.fill(b, got * 2, n * 2, 0f);
            float g0 = gain(v, clock), g1 = gain(v, clock + n);
            boolean flat = g0 == g1 && !(fadeStart > clock && fadeStart < clock + n) && !(fadeEnd > clock && fadeEnd < clock + n);
            if (flat && g0 == 0) continue;
            for (int f = 0; f < n; f++) {
                float g = flat ? g0 : gain(v, clock + f);
                out[f * 2] += b[f * 2] * g;
                out[f * 2 + 1] += b[f * 2 + 1] * g;
            }
        }
        // One-shots, on top, from their own start.
        for (Iterator<Entry> it = entries.iterator(); it.hasNext(); ) {
            Entry e = it.next();
            if (e.start() >= clock + n) continue;
            int skip = (int) Math.max(0, e.start() - clock), m = n - skip;
            float[] b = new float[m * 2];
            int got = e.source().read(b, m);
            for (int f = 0; f < got; f++) {
                out[(skip + f) * 2] += b[f * 2];
                out[(skip + f) * 2 + 1] += b[f * 2 + 1];
            }
            if (got < m) {
                e.source().close();
                it.remove();
            }
        }
        for (int f = 0; f < n; f++) {
            float d = duck(clock + f);
            out[f * 2] = Math.clamp(out[f * 2] * d, -1f, 1f);
            out[f * 2 + 1] = Math.clamp(out[f * 2 + 1] * d, -1f, 1f);
        }
        clock += n;
        if (songPos() == 0) loop();
        return n;
    }

    /** Every version back to its start, together. */
    private void loop() throws IOException {
        for (int v = 0; v < sources.length; v++) {
            sources[v].close();
            sources[v] = opener.open(song.versions().get(v));
        }
    }

    public void close() throws IOException {
        for (Source s : sources) s.close();
        for (Entry e : entries) e.source().close();
        entries.clear();
    }
}
