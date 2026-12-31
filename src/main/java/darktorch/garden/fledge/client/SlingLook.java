package darktorch.garden.fledge.client;

import darktorch.garden.fledge.Fledge;
import darktorch.garden.fledge.Sling;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

/** What a player has in the basket on their back: an egg, a flier, or both, and whether the flier ducks or leans out. */
record SlingLook(@Nullable EggLook egg, @Nullable BirdLook flier, boolean ducks, boolean leans) {
    private static final SlingLook NONE = new SlingLook(null, null, false, false);

    /** The only place that reads a player's sling. */
    static SlingLook of(Player player) {
        SlingLook shown = FledgeShow.sling(player);
        if (shown != null) return shown;
        Sling sling = player.getExistingDataOrNull(Fledge.SLING);
        if (sling == null) return NONE;
        // seam: hasEgg with the egg's fields; the flier's look with its origins, flags and wingOuter; flierDuck and flierLean
        return new SlingLook(sling.egg().map(EggLook::of).orElse(null), sling.flier().map(m -> BirdLook.of(m, false)).orElse(null), false, false);
    }

    /** What has been seen on one back, so that a new colour climbs over the last, and a flier goes down and comes up again. */
    private static final class Seen {
        @Nullable String fill, under;
        double filledSince = -1000, last = -1;
        /** Ticks into DUCK, and 0 to 1 of LEAN_OUT. */
        float duck, lean;
    }

    private static final Map<Player, Seen> SEEN = new WeakHashMap<>();
    /** Ticks a new colour takes to climb each of its six steps. */
    private static final float CLIMBS = 3.5f;
    /** DUCK is down by the first of these and starts up at the second, and is over at the third. */
    private static final float DOWN = 10, RISES = 21, UP = 34;

    static void forget() {
        SEEN.clear();
    }

    /** This back at this moment, or null if there's nothing on it. */
    static @Nullable Drawn drawn(Player player, float partial) {
        SlingLook look = of(player);
        if (look.egg == null && look.flier == null) {
            SEEN.remove(player);
            return null;
        }
        double now = player.level().getGameTime() + (double) partial;
        Seen was = SEEN.computeIfAbsent(player, p -> new Seen());
        float passed = was.last < 0 ? 0 : (float) Math.clamp(now - was.last, 0, 20);
        was.last = now;

        EggState egg = new EggState();
        egg.basket = true;
        egg.clock = (float) (now % 48);
        egg.egg = look.egg != null;
        if (look.egg != null) {
            egg.look = look.egg;
            egg.kept = look.egg.kept();
            String fill = look.egg.filled() > 0 ? look.egg.fill() : null;
            if (!java.util.Objects.equals(fill, was.fill)) {
                was.under = was.fill;
                was.fill = fill;
                was.filledSince = now;
            }
            egg.under = was.under;
            egg.filled = Math.min(look.egg.filled(), 1 + (int) ((now - was.filledSince) / CLIMBS));
            egg.peep = look.egg.peepAt() < 0 ? -1 : (float) (now - look.egg.peepAt());
        } else was.fill = was.under = null;

        BirdState bird = null;
        if (look.flier != null) {
            if (look.ducks) was.duck = was.duck == 0 || was.duck > RISES ? Math.max(passed, 0.01f) : Math.min(was.duck + passed, Math.max(DOWN, Math.min(was.duck, RISES)));
            else if (was.duck > 0) was.duck = Math.max(was.duck, RISES) + passed;
            if (was.duck >= UP) was.duck = 0;
            was.lean = Math.clamp(was.lean + (look.leans ? passed : -passed) / 6, 0, 1);
            bird = new BirdState();
            bird.look = look.flier;
            bird.basket = true;
            bird.clock = (float) ((now + Math.floorMod(player.getUUID().hashCode(), 160)) % 480);
            bird.duck = was.duck;
            bird.lean = was.lean;
        }
        return new Drawn(egg, bird);
    }

    record Drawn(EggState egg, @Nullable BirdState flier) {}
}
