package darktorch.garden.makeshift.doing;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import org.jspecify.annotations.Nullable;

/** Whatever the mark on its brow wants. */
final class MarkWant implements Doing {
    private Mark mark = Mark.NONE;
    private @Nullable Doing want;

    @Override
    public boolean wants(Makeshift m) {
        if (m.mark() != mark) {
            mark = m.mark();
            var w = mark.want();
            want = w == null ? null : w.get();
        }
        return want != null && want.wants(m);
    }

    @Override
    public void start(Makeshift m) {
        if (want.act() != Acts.NONE) m.act(want.act());
        want.start(m);
    }

    @Override
    public void tick(Makeshift m, int t) {
        want.tick(m, t);
    }

    @Override
    public boolean done(Makeshift m, int t) {
        return m.mark() != mark || want.done(m, t);
    }

    @Override
    public void stop(Makeshift m) {
        want.stop(m);
        if (want.act() != Acts.NONE && m.act() == want.act()) m.act(Acts.NONE);
    }

    @Override
    public boolean holds() {
        return want.holds();
    }
}
