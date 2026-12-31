package darktorch.garden.yard.client;

import darktorch.client.YardChildAnimations;
import darktorch.garden.yard.Acts;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.animation.AnimationDefinition;

/** The movement each of {@link Acts} is drawn with. One that has none yet is drawn standing about. */
public final class ActMoves {
    private ActMoves() {}

    /** Down a slide in her block, and about nothing in it. Not acts: she does {@link Acts#SLIDE} and {@link Acts#IDLE} either way. */
    static final int IN_BLOCK = -1, ROCK = -9;
    /** Held over whatever else she does: her legs in her block, and her arms round a boat or up with a bell or a feather. */
    static final int BOXED = -2, CARRY = -3, RAISE = -4, RIDE = -5, SPREAD = -6, LOW = -7, RAISE_WIDE = -8;
    /** Skipping, which has arms of its own. */
    static final int SKIP = darktorch.garden.yard.Poses.SKIP;

    static final Map<Integer, AnimationDefinition> ALL = new HashMap<>();

    /** Call it while the client is loading, before renderers are made. */
    public static void put(int act, AnimationDefinition how) {
        ALL.put(act, how);
    }

    /** One the model may not have yet. */
    private static void named(int act, String name) {
        try {
            put(act, (AnimationDefinition) YardChildAnimations.class.getField(name).get(null));
        } catch (ReflectiveOperationException e) {
            // Drawn without it.
        }
    }

    static {
        put(Acts.IDLE, YardChildAnimations.IDLE);
        put(Acts.HOP, YardChildAnimations.HOP);
        put(Acts.SLIDE, YardChildAnimations.SLIDE);
        put(Acts.FREE, YardChildAnimations.FREE);
        put(Acts.BUTT, YardChildAnimations.BUTT);
        put(Acts.TUMBLE, YardChildAnimations.TUMBLE);
        put(Acts.GLAD, YardChildAnimations.GLAD);
        put(Acts.LOOK, YardChildAnimations.LOOK);
        put(Acts.SIT, YardChildAnimations.SIT);
        put(Acts.PAT, YardChildAnimations.PAT);
        put(Acts.FEEL, YardChildAnimations.FEEL);
        put(Acts.ROLL, YardChildAnimations.ROLL);
        put(Acts.AIM, YardChildAnimations.AIM);
        put(Acts.DRAW, YardChildAnimations.DRAW);
        put(Acts.WAVE, YardChildAnimations.WAVE);
        put(Acts.CLAP, YardChildAnimations.CLAP);
        put(Acts.HOLD, YardChildAnimations.HOLD);
        put(Acts.WOBBLE, YardChildAnimations.WOBBLE);
        put(Acts.SPLASH, YardChildAnimations.SPLASH);
        put(Acts.PEEK, YardChildAnimations.PEEK);
        put(Acts.SHAKE, YardChildAnimations.SHAKE);
        put(Acts.TEACH, YardChildAnimations.TEACH);
        put(Acts.REACH, YardChildAnimations.REACH);
        put(Acts.WAKE, YardChildAnimations.WAKE);
        put(Acts.ASLEEP, YardChildAnimations.ASLEEP);
        put(Acts.TICKLE, YardChildAnimations.TICKLE);
        put(Acts.LAUGH, YardChildAnimations.LAUGH);
        put(Acts.COUNT, YardChildAnimations.COUNT);
        put(Acts.CHEER, YardChildAnimations.CHEER);
        put(ROCK, YardChildAnimations.ROCK);
        put(IN_BLOCK, YardChildAnimations.SLIDE_BLOCK);
        put(Acts.HIDDEN, YardChildAnimations.ASLEEP);
        put(Acts.TRACK, YardChildAnimations.TRACK);
        put(Acts.WARM, YardChildAnimations.WARM);
        put(SPREAD, YardChildAnimations.SPREAD);
        put(BOXED, YardChildAnimations.BOXED);
        put(CARRY, YardChildAnimations.CARRY);
        put(RIDE, YardChildAnimations.RIDE);
        put(RAISE, YardChildAnimations.RAISE);
        named(LOW, "LUG");
        named(RAISE_WIDE, "RAISE_WIDE");
    }
}
