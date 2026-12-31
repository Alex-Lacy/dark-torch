package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.doing.Doing;
import darktorch.garden.makeshift.parts.Touch;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.bus.api.IEventBus;
import org.jspecify.annotations.Nullable;

/** What the marks wave, flame, crown, wheel, oar and rain want, and where each is found. */
public final class MarksOne {
    private MarksOne() {}

    /** Its acts are numbered from here to 229. */
    public static final int FIRST = 190;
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

    /** The want a blank stamp takes from this block. */
    public static @Nullable Mark in(Level level, BlockPos pos, BlockState state) {
        return null;
    }

    /** The want it takes from water or any other fluid. */
    public static @Nullable Mark inFluid(Level level, BlockPos pos, FluidState fluid) {
        return null;
    }

    /** The want it takes from a creature or a thing that isn't a block. */
    public static @Nullable Mark of(Entity e) {
        return null;
    }

    /** The want it takes from the air, where whoever holds it stands and looks. */
    public static @Nullable Mark inAir(Player p) {
        return null;
    }
}
