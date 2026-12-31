package darktorch.garden.makeshift.parts;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.doing.Doing;
import darktorch.garden.makeshift.play.Play;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.neoforged.bus.api.IEventBus;

/** Everything play adds: how a makeshift answers a hand and a knock, what its mark wants, its habit, the moves it learns, and its friends. */
public final class PlayParts {
    private PlayParts() {}

    /** Registers, events and messages. Called once, when the mod is made. */
    public static void register(IEventBus modBus) {
        Play.register(modBus);
    }

    /** Things it does that break into its mark's want and its wandering. */
    public static final List<Supplier<Doing>> URGENT = Play.URGENT;
    /** Things it does when nothing presses. */
    public static final List<Supplier<Doing>> IDLE = Play.IDLE;
    /** What a hand can do to it. */
    public static final List<Touch> TOUCHES = Play.TOUCHES;
    /** What each mark of this part's wants: the thing it does, made once for each makeshift. */
    public static final Map<Mark, Supplier<Doing>> WANTS = Play.WANTS;
    /** Run for every makeshift, every tick, on the server. */
    public static final List<Consumer<Makeshift>> TICKS = List.of(Play::tick);
}
