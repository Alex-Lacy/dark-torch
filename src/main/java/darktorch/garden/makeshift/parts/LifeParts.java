package darktorch.garden.makeshift.parts;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.doing.Doing;
import darktorch.garden.makeshift.life.Hands;
import darktorch.garden.makeshift.life.Life;
import darktorch.garden.makeshift.life.Living;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.neoforged.bus.api.IEventBus;

/**
 * Everything one part of the makeshifts adds, in one place, so that the parts can be written side by side. Whoever owns this part changes
 * this file and adds files of their own, and leaves the other parts' files and the shared ones alone.
 */
public final class LifeParts {
    private LifeParts() {}

    /** Registers, events and messages. Called once, when the mod is made. */
    public static void register(IEventBus modBus) {
        Life.register(modBus);
    }

    /** Things it does that break into its mark's want and its wandering. */
    public static final List<Supplier<Doing>> URGENT = Living.URGENT;
    /** Things it does when nothing presses. */
    public static final List<Supplier<Doing>> IDLE = Living.IDLE;
    /** What a hand can do to it. */
    public static final List<Touch> TOUCHES = List.of(new Hands());
    /** Run for every makeshift, every tick, on the server. */
    public static final List<Consumer<Makeshift>> TICKS = Living.TICKS;
}
