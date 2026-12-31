package darktorch.garden.yard.client;

import darktorch.client.YardChildAnimations;
import darktorch.garden.yard.Acts;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.animation.AnimationDefinition;

/** The movement each of {@link Acts} is drawn with. One that has none yet is drawn standing about. */
public final class ActMoves {
    private ActMoves() {}

    static final Map<Integer, AnimationDefinition> ALL = new HashMap<>();

    /** Call it while the client is loading, before renderers are made. */
    public static void put(int act, AnimationDefinition how) {
        ALL.put(act, how);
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
    }
}
