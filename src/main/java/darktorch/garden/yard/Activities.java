package darktorch.garden.yard;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.server.level.ServerLevel;
import org.jspecify.annotations.Nullable;

/** What a child may take it into her head to do, besides slides and perches. Added once, when the game starts. */
public final class Activities {
    private Activities() {}

    @FunctionalInterface
    public interface Activity {
        /** The steps of it for this child now, or null if it isn't for her or there's nothing here to do it with. Asked every few seconds, so it should be quick. */
        @Nullable List<Step> choose(YardChild child, ServerLevel level);
    }

    record Entry(Activity what, int weight) {}

    static final List<Entry> ALL = new CopyOnWriteArrayList<>();

    /** weight: how often she picks it, against 2 for a slide and 1 for a perch. */
    public static void add(Activity what, int weight) {
        ALL.add(new Entry(what, weight));
    }
}
