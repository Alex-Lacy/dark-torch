package darktorch.garden.makeshift.game.visit;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.doing.Doing;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.neoforged.bus.api.IEventBus;

/** Makeshifts who come by for a while. */
public final class Visits {
    private Visits() {}

    /** Its acts are numbered from here to 329. */
    public static final int FIRST = 290;
    /** How many ticks each act lasts, by its number. 0 lasts until something ends it. */
    public static final Map<Integer, Integer> LENGTHS = Map.of();

    /** Things it does that break into its mark's want and its wandering. */
    public static final List<Supplier<Doing>> URGENT = List.of();
    /** Things it does when nothing presses. */
    public static final List<Supplier<Doing>> IDLE = List.of();

    /** Registers and events. Called once, when the mod is made. */
    public static void register(IEventBus modBus) {}

    /** Run for every makeshift, every tick, on the server. */
    public static void tick(Makeshift m) {}
}
