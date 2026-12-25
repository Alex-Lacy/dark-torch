package darktorch.client.music;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import darktorch.DarkTorchMod;
import darktorch.music.LayerMixer;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.sound.sampled.AudioFormat;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.ChunkedSampleByteBuf;
import net.minecraft.client.sounds.JOrbisAudioStream;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceProvider;

/**
 * The game's side of a growing song: a stream the sound engine plays like any other, made of every version of the song
 * decoded side by side and mixed by a LayerMixer. It hands the engine a quarter of a second at a time (the engine keeps
 * four pieces queued), so a change asked for is heard within about a second plus the wait for its beat.
 *
 * <p>A song is a sound whose file has a {@code .layers.json} beside it (see Layers). That file is the song's own
 * first version, so without this stream it simply plays as one track.
 */
public final class LayeredStream implements AudioStream {
    /** Frames handed over at a time: a quarter of a second at 44.1 kHz. */
    public static final int CHUNK = 11_025;

    private final LayerMixer mixer;
    private final AudioFormat format;
    private final Identifier id;
    private float[] out = new float[CHUNK * 2];
    private String seenStep;
    private boolean seenDuck;
    private long seenAsk = -1;

    private LayeredStream(Identifier id, LayerMixer mixer, AudioFormat format) {
        this.id = id;
        this.mixer = mixer;
        this.format = format;
    }

    /** Opens the song described by a .layers.json. */
    public static LayeredStream open(ResourceProvider resources, Identifier json) throws IOException {
        JsonObject o;
        try (InputStream in = resources.open(json)) {
            o = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        }
        Map<String, Identifier> files = new HashMap<>();
        List<String> versions = new ArrayList<>();
        for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("versions").entrySet()) {
            versions.add(e.getKey());
            files.put(e.getKey(), sound(e.getValue().getAsString()));
        }
        Map<String, LayerMixer.Rule> rules = new HashMap<>();
        LayerMixer.Rule fallback = o.has("default") ? rule(o.getAsJsonObject("default"), LayerMixer.Rule.DEFAULT, files) : LayerMixer.Rule.DEFAULT;
        if (o.has("steps")) for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("steps").entrySet())
            rules.put(e.getKey(), rule(e.getValue().getAsJsonObject(), fallback, files));
        if (o.has("entries")) for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("entries").entrySet())
            files.put(e.getKey(), sound(e.getValue().getAsString()));
        String first = versions.get(0);
        try (InputStream in = resources.open(files.get(first)); JOrbisAudioStream probe = new JOrbisAudioStream(in)) {
            AudioFormat f = probe.getFormat();
            int rate = (int) f.getSampleRate();
            LayerMixer.Song song = new LayerMixer.Song(o.get("bpm").getAsDouble(), o.get("beats_per_bar").getAsInt(), o.get("samples").getAsLong(),
                    rate, versions, rules, fallback);
            String step = Layers.want();
            if (!versions.contains(step) && !LayerMixer.SILENT.equals(step)) step = o.has("start") ? o.get("start").getAsString() : first;
            LayerMixer mixer = new LayerMixer(song, name -> new Ogg(resources, files.get(name)), step);
            mixer.duck(Layers.ducked());
            AudioFormat stereo = new AudioFormat(rate, 16, 2, true, false);
            LayeredStream s = new LayeredStream(json, mixer, stereo);
            s.seenStep = step;
            s.seenDuck = Layers.ducked();
            Layers.playing(s);
            DarkTorchMod.LOGGER.info("[music] layered song {} opens on {}", json, step);
            return s;
        }
    }

    private static Identifier sound(String name) {
        Identifier id = Identifier.parse(name);
        return id.withPath("sounds/" + id.getPath() + ".ogg");
    }

    private static LayerMixer.Rule rule(JsonObject r, LayerMixer.Rule base, Map<String, Identifier> files) {
        return new LayerMixer.Rule(
                r.has("on") ? r.get("on").getAsString() : base.on(),
                r.has("fade_seconds") ? r.get("fade_seconds").getAsDouble() : r.has("fade_beats") ? 0 : base.fadeSeconds(),
                r.has("fade_beats") ? r.get("fade_beats").getAsDouble() : r.has("fade_seconds") ? 0 : base.fadeBeats(),
                r.has("ends_on_bar") ? r.get("ends_on_bar").getAsBoolean() : base.endsOnBar(),
                r.has("entry") ? r.get("entry").getAsString() : null,
                r.has("lead_samples") ? r.get("lead_samples").getAsLong() : 0);
    }

    public Identifier id() { return id; }
    public LayerMixer mixer() { return mixer; }

    @Override
    public AudioFormat getFormat() { return format; }

    @Override
    public synchronized ByteBuffer read(int size) throws IOException {
        String step = Layers.want();
        if (step != null && !step.equals(seenStep)) {
            seenStep = step;
            mixer.want(step);
            seenAsk = Layers.askedNanos();
            // How late this change will be heard: from the ask to this stream seeing it, plus the wait for its beat and the
            // queue still ahead of it (at most four pieces).
            double waited = (System.nanoTime() - seenAsk) / 1e9, toBeat = (mixer.changeAt() - mixer.clock()) / (double) format.getSampleRate();
            DarkTorchMod.LOGGER.info("[music] step {} seen {} s after it was asked; crossfade starts {} s of song later; up to {} s queued ahead",
                    step, String.format("%.3f", waited), String.format("%.3f", toBeat), String.format("%.2f", 4.0 * CHUNK / format.getSampleRate()));
        }
        boolean duck = Layers.ducked();
        if (duck != seenDuck) {
            seenDuck = duck;
            mixer.duck(duck);
        }
        int frames = Math.max(1, Math.min(size / 4, CHUNK));
        if (out.length < frames * 2) out = new float[frames * 2];
        int n = mixer.mix(out, frames);
        ChunkedSampleByteBuf buf = new ChunkedSampleByteBuf(n * 4 + 8);
        for (int i = 0; i < n * 2; i++) buf.accept(out[i]);
        return buf.get();
    }

    @Override
    public synchronized void close() throws IOException {
        mixer.close();
        Layers.closed(this);
    }

    /** One file of the song, decoded to interleaved stereo. */
    static final class Ogg implements LayerMixer.Source {
        private final InputStream in;
        private final JOrbisAudioStream ogg;
        private final boolean mono;
        private final FloatArrayList fifo = new FloatArrayList();
        private int head;
        private boolean ended;

        Ogg(ResourceProvider resources, Identifier file) throws IOException {
            in = resources.open(file);
            ogg = new JOrbisAudioStream(in);
            mono = ogg.getFormat().getChannels() == 1;
        }

        @Override
        public int read(float[] dst, int frames) throws IOException {
            int want = frames * (mono ? 1 : 2);
            while (fifo.size() - head < want && !ended) ended = !ogg.readChunk(fifo::add);
            int have = Math.min(want, fifo.size() - head), n = have / (mono ? 1 : 2);
            for (int f = 0; f < n; f++) {
                if (mono) {
                    float v = fifo.getFloat(head + f);
                    dst[f * 2] = v;
                    dst[f * 2 + 1] = v;
                } else {
                    dst[f * 2] = fifo.getFloat(head + f * 2);
                    dst[f * 2 + 1] = fifo.getFloat(head + f * 2 + 1);
                }
            }
            head += n * (mono ? 1 : 2);
            if (head > 1 << 16) {
                fifo.removeElements(0, head);
                head = 0;
            }
            return n;
        }

        @Override
        public void close() throws IOException {
            ogg.close();
            in.close();
        }
    }
}
