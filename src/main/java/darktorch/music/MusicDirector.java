package darktorch.music;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.IntConsumer;

/**
 * Decides, tick by tick, what music a player hears in the Abyss (sound/music-build-spec.md): a floor's own music now
 * and then with long silences between, a fade whenever they change floor, and a boss's music for the fight, after a
 * short silence. It knows nothing of Minecraft's sound system: the client feeds it a {@link Scene} each tick and does
 * what it says through {@link Out}, so the game tests can run it without sound.
 */
public final class MusicDirector {

    /** Every number in one place, in ticks, so they can be tuned. Starting points from the spec. */
    public static final class Tuning {
        private Tuning() {}

        /** Fading out on leaving a floor: to silence in about 4 seconds. */
        public static int FADE = 80;
        /** Fading the floor's music out when a boss fight starts. */
        public static int FIGHT_FADE = 30;
        /** A boss's music ending, quickly. */
        public static int BOSS_END_FADE = 20;
        /** Between a boss's phase tracks: a quick fade under the phase's own big sound. */
        public static int PHASE_FADE = 10;
        /** Wait between floor tracks: 10 to 20 minutes, scaled by the player's music frequency setting. */
        public static int WAIT_MIN = 12000, WAIT_MAX = 24000;
        /** On a floor whose music the player has never heard: 1 to 2 minutes after they've been there 30 seconds. */
        public static int FIRST_SETTLE = 600, FIRST_MIN = 1200, FIRST_MAX = 2400;
        /** How much of a first track must play before the floor counts as heard. */
        public static int HEARD = 400;
        /** Silence at a fight's start before the boss's music: until the first attack, at most 8 seconds; 2 on a rematch. */
        public static int BOSS_SILENCE = 160, REMATCH_SILENCE = 40;
        /** A fight with the same boss within this long of the last counts as a rematch: 10 minutes. */
        public static int REMATCH_WITHIN = 12000;
        /** Quiet after a boss fight before any floor music: 3 minutes. */
        public static int BOSS_QUIET = 3600;
        /** Most numbered extra tracks looked for on a floor (music.abyss.chokmah.2 and on). */
        public static int MAX_VARIANTS = 6;
    }

    /** What the world looks like to the player this tick. */
    public record Scene(int floor, String floorName, String boss, boolean underWay, int phase, boolean alive, boolean musicOn, float frequency) {
        public static Scene outside(boolean musicOn) {
            return new Scene(-1, null, null, false, 0, true, musicOn, 1f);
        }
    }

    /** What the director asks of the game. */
    public interface Out {
        /** Starts a track by its sound event's name, at full volume. */
        void play(String event);
        /** Stops whatever music is playing, ours or Minecraft's. */
        void stop();
        /** Sets how loud the playing music is, from 0 to 1. */
        void gain(float g);
        /** Whether a sound event with that name exists, with something in it. */
        boolean has(String event);
        /** Whether the track that was started is still sounding. */
        boolean playing();
        /** Whether any music at all is playing (Minecraft's own included). */
        boolean anyPlaying();
        void log(String message);
        /** Whether a track is a growing song (one stream, several versions, see LayerMixer). */
        default boolean layered(String event) { return false; }
        /** Moves the growing song to a step, and ducks it or not. */
        default void step(String step, boolean duck) {}
    }

    /**
     * A fight's phase, for a growing song, says the step: 1, 2, 3 and so on are its versions, 0 is its thin "hold",
     * below 0 is silence (the song runs on unheard), and 100 more than any of these ducks it about 6 dB.
     */
    public static final int HOLD = 0, SILENT = -1, DUCK = 100;

    public static String stepFor(int phase) {
        int p = phase >= DUCK - 1 ? phase - DUCK : phase;
        return p == HOLD ? "hold" : p < 0 ? LayerMixer.SILENT : String.valueOf(p);
    }

    public static boolean duckFor(int phase) { return phase >= DUCK - 1; }

    /** A fight's song: the trial's are named for themselves (music.trial.rounds), every other boss's after the boss. */
    public static String songEvent(String boss) {
        return bossEvent(boss, 1);
    }

    private final Out out;
    private final Random random;
    /** Called once a floor's first track has played long enough to count. */
    private final IntConsumer heardNow;
    private final Set<Integer> heard = new HashSet<>();

    private long now;
    private int floor = Integer.MIN_VALUE;
    private String floorName;
    private long nextFloorAt = Long.MAX_VALUE, quietUntil;
    private final Map<Integer, String> lastTrack = new HashMap<>();

    /** The track playing (null for none), whether it's a boss's, which phase, and since when. */
    private String current;
    private boolean bossTrack;
    private int currentPhase;
    private long startedAt;
    private float gain = 1f;
    /** A fade under way: ticks left of how many. */
    private int fadeLeft, fadeOf;
    /** A fade of music that isn't ours (Minecraft's, carried in). */
    private boolean fadingForeign;

    private String fight;
    private long fightStart;
    private boolean rematch;
    private int fightPhase;
    private final Map<String, Long> lastFightEnd = new HashMap<>();

    public Out out() { return out; }

    public MusicDirector(Out out, Random random, IntConsumer heardNow) {
        this.out = out;
        this.random = random;
        this.heardNow = heardNow;
    }

    /** The floors the player has already heard, as the server remembers them. */
    public void heard(Set<Integer> floors) {
        heard.clear();
        heard.addAll(floors);
    }

    public static String floorEvent(String floorName) {
        return "darktorch:music.abyss." + floorName;
    }

    public static String bossEvent(String boss, int phase) {
        return (boss.startsWith("trial.") ? "darktorch:music." : "darktorch:music.boss.") + boss + (phase > 1 ? "." + phase : "");
    }

    public void tick(Scene s) {
        now++;
        lastFrequency = s.frequency();
        if (!s.musicOn()) {
            // No music at volume zero: stop at once, and start nothing.
            if (current != null || fadeLeft > 0) halt("music volume is off");
            return;
        }
        if (s.floor() != floor) arrive(s);
        fightTick(s);
        fadeTick();
        if (current != null && fadeLeft == 0 && !out.playing()) ended();
        if (current == null && fadeLeft == 0) startSomething(s);
        if (current != null && !bossTrack && fadeLeft == 0 && !heard.contains(floor) && now - startedAt >= Tuning.HEARD && current.startsWith(floorEvent(floorName == null ? "" : floorName))) {
            heard.add(floor);
            heardNow.accept(floor);
            out.log("floor " + floorName + " now counts as heard");
        }
    }

    // ---- floors ----

    private void arrive(Scene s) {
        int was = floor;
        floor = s.floor();
        floorName = s.floorName();
        if (floor < 0) {
            nextFloorAt = Long.MAX_VALUE;
            if (current != null) fadeOut(Tuning.FADE, "left the Abyss");
            return;
        }
        // Whatever was playing fades away within a few seconds: ours, or Minecraft's carried in from outside.
        if (current != null && !bossTrack) fadeOut(Tuning.FADE, "left floor " + was);
        else if (current == null && was < 0) {
            if (out.anyPlaying()) {
                fadingForeign = true;
                fadeLeft = fadeOf = Tuning.FADE;
                out.log("fading Minecraft's music on entering the Abyss");
            }
        }
        nextFloorAt = heard.contains(floor)
                ? now + wait(s.frequency())
                : now + Tuning.FIRST_SETTLE + between(Tuning.FIRST_MIN, Tuning.FIRST_MAX);
        out.log("on " + floorName + (heard.contains(floor) ? "" : " (never heard)") + ": music in " + (nextFloorAt - now) / 20 + " s, if it has any");
    }

    private int wait(float frequency) {
        return Math.max(20, Math.round(between(Tuning.WAIT_MIN, Tuning.WAIT_MAX) * frequency));
    }

    private int between(int min, int max) {
        return min + random.nextInt(Math.max(1, max - min + 1));
    }

    /** The floor's tracks: music.abyss.<floor>, then .2, .3 and on, as far as they exist. */
    private List<String> tracks(String name) {
        List<String> all = new ArrayList<>();
        String base = floorEvent(name);
        if (out.has(base)) all.add(base);
        for (int i = 2; i <= Tuning.MAX_VARIANTS; i++) if (out.has(base + "." + i)) all.add(base + "." + i);
        return all;
    }

    // ---- bosses ----

    private void fightTick(Scene s) {
        String boss = s.alive() ? s.boss() : null;
        if (fight != null && !fight.equals(boss)) endFight(s.alive() ? "the fight is over" : "the player died");
        if (boss == null) return;
        if (fight == null) {
            fight = boss;
            fightStart = now;
            endPlayed = false;
            fightPhase = s.phase();
            Long last = lastFightEnd.get(boss);
            rematch = last != null && now - last <= Tuning.REMATCH_WITHIN;
            out.log("fight with " + boss + " begins" + (rematch ? " (a rematch)" : ""));
            if (current != null && !bossTrack) fadeOut(Tuning.FIGHT_FADE, "a fight began");
            else if (current == null && fadeLeft == 0 && out.anyPlaying()) {
                fadingForeign = true;
                fadeLeft = fadeOf = Tuning.FIGHT_FADE;
            }
        }
        // A phase change: a growing song moves on in step; otherwise a quick fade to the phase's own track, if it has one.
        if (s.phase() != fightPhase && out.layered(songEvent(fight))) {
            fightPhase = s.phase();
            out.step(stepFor(fightPhase), duckFor(fightPhase));
            out.log("step " + stepFor(fightPhase) + (duckFor(fightPhase) ? ", ducked" : ""));
        } else if (s.phase() != fightPhase) {
            fightPhase = s.phase();
            if (current != null && bossTrack && fadeLeft == 0 && out.has(bossEvent(fight, fightPhase)) && !current.equals(bossEvent(fight, fightPhase)))
                fadeOut(Tuning.PHASE_FADE, "phase " + fightPhase);
        }
        bossUnderWay = s.underWay();
    }

    private boolean bossUnderWay, endPlayed;

    private void endFight(String why) {
        lastFightEnd.put(fight, now);
        out.log("fight with " + fight + " ends: " + why);
        fight = null;
        quietUntil = now + Tuning.BOSS_QUIET;
        nextFloorAt = Math.max(nextFloorAt == Long.MAX_VALUE ? 0 : nextFloorAt, quietUntil);
        if (floor < 0) nextFloorAt = Long.MAX_VALUE;
        if (current != null && bossTrack) fadeOut(Tuning.BOSS_END_FADE, "the fight ended");
    }

    // ---- playing ----

    private void startSomething(Scene s) {
        if (fight != null) {
            long silence = rematch ? Tuning.REMATCH_SILENCE : Tuning.BOSS_SILENCE;
            if (!bossUnderWay && now - fightStart < silence) return;
            if (out.layered(songEvent(fight))) {
                out.step(stepFor(fightPhase), duckFor(fightPhase));
                start(songEvent(fight), true);
                return;
            }
            String track = out.has(bossEvent(fight, fightPhase)) ? bossEvent(fight, fightPhase) : bossEvent(fight, 1);
            if (!out.has(track)) return;
            // An ending plays once, and then it is quiet.
            if (track.endsWith(".end")) {
                if (endPlayed) return;
                endPlayed = true;
            }
            start(track, true);
            return;
        }
        if (floor < 0 || floorName == null || now < quietUntil || now < nextFloorAt) return;
        List<String> tracks = tracks(floorName);
        if (tracks.isEmpty()) return;   // a place with no track yet is silent
        String last = lastTrack.get(floor);
        if (tracks.size() > 1 && last != null) tracks.remove(last);
        String track = tracks.get(random.nextInt(tracks.size()));
        lastTrack.put(floor, track);
        start(track, false);
    }

    private void start(String track, boolean boss) {
        current = track;
        bossTrack = boss;
        currentPhase = fightPhase;
        startedAt = now;
        gain = 1f;
        out.gain(1f);
        out.play(track);
        out.log("playing " + track);
    }

    /** The track came to its end by itself. */
    private void ended() {
        out.log(current + " ended");
        boolean boss = bossTrack;
        current = null;
        // A boss's music repeats until the fight is over: startSomething starts it again this tick.
        if (!boss && floor >= 0) nextFloorAt = now + wait(lastFrequency);
    }

    private float lastFrequency = 1f;

    private void fadeOut(int ticks, String why) {
        if (fadeLeft > 0 && fadeLeft <= ticks) return;
        // From wherever the volume is now, so a fade made shorter doesn't jump back up first.
        fadeLeft = Math.max(1, ticks);
        fadeOf = (int) Math.ceil(fadeLeft / Math.max(gain, 0.01f));
        out.log("fading " + current + ": " + why);
    }

    private void fadeTick() {
        if (fadeLeft <= 0) return;
        fadeLeft--;
        gain = (float) fadeLeft / fadeOf;
        out.gain(gain);
        if (fadeLeft > 0) return;
        // Held until the old track has really stopped, so it never sounds on the next floor or over a boss.
        out.stop();
        out.gain(1f);
        gain = 1f;
        fadingForeign = false;
        if (current != null) out.log(current + " faded out");
        current = null;
        bossTrack = false;
    }

    private void halt(String why) {
        out.stop();
        out.gain(1f);
        out.log("stopped: " + why);
        current = null;
        bossTrack = false;
        fadeLeft = 0;
        gain = 1f;
    }

    /** Leaving the world, or anything else that must end it all now. */
    public void reset() {
        if (current != null || fadeLeft > 0) halt("reset");
        floor = Integer.MIN_VALUE;
        fight = null;
    }

    // ---- for the debug command and tests ----

    /** Plays this floor's music now (or the fight's, if there is one), ending any wait or quiet. */
    public void playNow() {
        nextFloorAt = now;
        quietUntil = now;
        fightStart = Long.MIN_VALUE / 2;
        if (current != null) halt("asked to play now");
    }

    /** Plays one track by its event name now, whatever the floor or fight (for hearing them all). */
    public void playTrack(String event) {
        if (current != null || fadeLeft > 0) halt("asked for " + event);
        start(event, false);
    }

    public String current() { return current; }
    public float gain() { return gain; }
    public boolean fading() { return fadeLeft > 0; }
    public String fight() { return fight; }
    public long now() { return now; }

    public String describe() {
        StringBuilder b = new StringBuilder();
        b.append("floor ").append(floorName == null ? "none" : floorName);
        b.append(", playing ").append(current == null ? "nothing" : current).append(String.format(" at %.0f%%", gain * 100));
        if (fadeLeft > 0) b.append(", fading (").append(fadeLeft).append(" ticks left)");
        if (fight != null) b.append(", fight with ").append(fight).append(bossUnderWay ? " (under way)" : " (waiting)");
        if (now < quietUntil) b.append(", quiet for ").append((quietUntil - now) / 20).append(" s");
        if (current == null && nextFloorAt != Long.MAX_VALUE) b.append(", next floor track in ").append(Math.max(0, nextFloorAt - now) / 20).append(" s");
        b.append(", heard ").append(heard);
        return b.toString();
    }
}
