package darktorch.garden.makeshift.doing;

import darktorch.garden.makeshift.Makeshift;
import java.util.List;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;

/**
 * Decides what a makeshift does next. To add something, write a {@link Doing} and give it a line in {@link #ALL}: whatever comes first in the
 * list is asked first, and breaks into anything after it. What its mark wants comes after being sent somewhere and before the rest.
 */
public final class Chooser {
    private static final Supplier<Doing> MARK = MarkWant::new;
    private static final List<Supplier<Doing>> ALL = all();

    /** Sent somewhere; then what each part says presses; then its mark; then what each part says it does idly; then wandering. */
    private static List<Supplier<Doing>> all() {
        List<Supplier<Doing>> all = new java.util.ArrayList<>();
        all.add(Sent::new);
        all.addAll(darktorch.garden.makeshift.parts.LifeParts.URGENT);
        all.addAll(darktorch.garden.makeshift.parts.GameParts.URGENT);
        all.addAll(darktorch.garden.makeshift.parts.PlayParts.URGENT);
        all.add(MARK);
        all.addAll(darktorch.garden.makeshift.parts.GameParts.IDLE);
        all.addAll(darktorch.garden.makeshift.parts.PlayParts.IDLE);
        all.addAll(darktorch.garden.makeshift.parts.LifeParts.IDLE);
        all.add(Wander::new);
        return List.copyOf(all);
    }

    private final List<Doing> all = ALL.stream().map(Supplier::get).toList();
    private @Nullable Doing now;
    private int t, think;

    public void tick(Makeshift m) {
        if (now != null && now.done(m, t)) end(m);
        if (now != null) now.tick(m, t++);
        if (--think > 0) return;
        think = 10 + m.getRandom().nextInt(11);
        if (now != null && now.holds()) return;
        for (Doing d : all) {
            if (d == now) return;
            if (!d.wants(m)) continue;
            if (now != null) end(m);
            now = d;
            t = 0;
            if (d.act() != Acts.NONE) m.act(d.act());
            d.start(m);
            return;
        }
    }

    private void end(Makeshift m) {
        now.stop(m);
        if (now.act() != Acts.NONE && m.act() == now.act()) m.act(Acts.NONE);
        now = null;
    }
}
