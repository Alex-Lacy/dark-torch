package darktorch.garden.goat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;

/** The bands of a goat's blanket: the hair, top and legs of its owner's skin. Their own game reads them, and they're kept with the player for whichever goats come later. */
final class Colours {
    private Colours() {}

    /** Ticks between one time somebody's colours are taken and the next. */
    private static final int SELDOM = 40;
    private static final Map<UUID, Integer> LAST = new HashMap<>();

    static void clear() {
        LAST.clear();
    }

    static void left(UUID who) {
        LAST.remove(who);
    }

    /** From a client. */
    static void asked(ServerPlayer p, int hair, int top, int legs) {
        int now = p.level().getServer().getTickCount();
        Integer last = LAST.get(p.getUUID());
        if (last != null && now - last < SELDOM) return;
        LAST.put(p.getUUID(), now);
        set(p, hair, top, legs);
    }

    static void set(ServerPlayer p, int hair, int top, int legs) {
        Kept.coloured(p, List.of(hair & 0xFFFFFF, top & 0xFFFFFF, legs & 0xFFFFFF));
        pass(p);
    }

    /** Puts them on any of their goats that hasn't got them yet. */
    static void pass(ServerPlayer p) {
        List<Integer> c = Kept.of(p).colours();
        if (c.size() != 3) return;
        Fold fold = Fold.of(p.level().getServer());
        for (GoatRecord g : fold.of(p.getUUID())) {
            if (g.blanket[0] == c.get(0) && g.blanket[1] == c.get(1) && g.blanket[2] == c.get(2)) continue;
            for (int k = 0; k < 3; k++) g.blanket[k] = c.get(k);
            fold.setDirty();
            if (Lick.body(fold, g.id) instanceof Kid kid) kid.refresh();
        }
    }
}
