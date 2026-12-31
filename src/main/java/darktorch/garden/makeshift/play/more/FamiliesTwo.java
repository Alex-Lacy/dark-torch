package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.doing.Doing;
import darktorch.garden.makeshift.parts.Touch;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.neoforged.bus.api.IEventBus;

/** What play adds for bodies of mercy, wrath, laurel, paper, dream and kingdom. */
public final class FamiliesTwo {
    private FamiliesTwo() {}

    /** Its acts are numbered from here to 189. */
    public static final int FIRST = 160;
    /** How many ticks each act lasts, by its number. 0 lasts until something ends it. */
    public static final Map<Integer, Integer> LENGTHS = Map.of();

    /** Things it does that break into its mark's want and its wandering. */
    public static final List<Supplier<Doing>> URGENT = List.of();
    /** Things it does when nothing presses. */
    public static final List<Supplier<Doing>> IDLE = List.of();
    /** What a hand can do to it, asked after the rest of play. */
    public static final List<Touch> TOUCHES = List.of();
    /** What each mark wants: the thing it does, made once for each makeshift. */
    public static final Map<Mark, Supplier<Doing>> WANTS = Map.of();

    /** Registers and events. Called once, when the mod is made. */
    public static void register(IEventBus modBus) {}

    /** Run for every makeshift, every tick, on the server. */
    public static void tick(Makeshift m) {}
}
