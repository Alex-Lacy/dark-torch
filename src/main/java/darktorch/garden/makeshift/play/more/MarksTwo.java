package darktorch.garden.makeshift.play.more;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.FindPart;
import darktorch.abyss.Slabs;
import darktorch.abyss.kin.QuietBeasts;
import darktorch.darkness.Weather;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.doing.Doing;
import darktorch.garden.makeshift.parts.Touch;
import darktorch.garden.makeshift.play.Move;
import darktorch.garden.makeshift.play.Noise;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import org.jspecify.annotations.Nullable;

/** What the marks puff, fan, laurel, moon and root want, and where each is found. */
public final class MarksTwo {
    private MarksTwo() {}

    /** Echo's find: two clocks on a wall, one a little late. */
    private static final String CLOCKS = "hod_two_clocks";
    /** How far up it must be held to the Moon, in degrees. */
    private static final float UP = 30;

    /** Its acts are numbered from here to 249. */
    public static final int FIRST = 230;
    /** How many ticks each act lasts, by its number. 0 lasts until something ends it. */
    public static final Map<Integer, Integer> LENGTHS = MarksTwoActs.LENGTHS;

    /** Things it does that break into its mark's want and its wandering. */
    public static final List<Supplier<Doing>> URGENT = List.of(MarksTwoPart.Doings::new);
    /** Things it does when nothing presses. */
    public static final List<Supplier<Doing>> IDLE = List.of();
    /** What a hand can do to it, asked after the rest of play. */
    public static final List<Touch> TOUCHES = List.of();
    /** What each mark wants: the thing it does, made once for each makeshift. */
    public static final Map<Mark, Supplier<Doing>> WANTS = Map.of(Mark.PUFF, PuffWant::new, Mark.FAN, FanWant::new, Mark.LAUREL, LaurelWant::new, Mark.MOON, MoonWant::new, Mark.ROOT, RootWant::new);

    /** Registers and events. Called once, when the mod is made. */
    public static void register(IEventBus modBus) {
        modBus.addListener(MarksTwoTests::onRegister);
        LaurelFeats.register();
        RootWant.register();
        NeoForge.EVENT_BUS.addListener(MarksTwoCommands::register);
    }

    /** Run for every makeshift, every tick, on the server. */
    public static void tick(Makeshift m) {
        MarksTwoHerds.tick(m);
        MarksTwoPart.tick(m);
        MarksTwoArc.tick(m);
        RootWant.tick(m);
        LaurelFeats.tick(m);
        LaurelWant.tick(m);
        beats(m);
    }

    /** What is seen and heard of the signature moves, on their beats, made by the blocks it has on. */
    private static void beats(Makeshift m) {
        int t = (int) m.into(0);
        Move move = Move.ofAct(m.act());
        if (move == Move.PUFF) {
            if (t == 10) PuffWant.puffs(m, m.position(), 0.8f);
            if (t == 22) MarksTwoWant.lands(m, 0.7f);
        } else if (move == Move.STRUT) {
            if (t % 12 == 6 && t < 44) Noise.of(m, Makeshift.FEET, SoundType::getStepSound, 0.5f, 1.2f);
        } else if (move == Move.POSE) {
            LaurelWant.sings(m, t);
            if (t == 14 || t == 28) MarksTwoWant.lands(m, 0.4f);
        } else if (move == Move.LEAP) {
            if (t == 5) MoonWant.sets(m);
            if (t == 25) MoonWant.lands(m, false);
        } else if (move == Move.PLANT) {
            if (t < 16 && t % 5 == 2 || t == 42) RootWant.digs(m, 4);
            if (t == 52) MarksTwoWant.lands(m, 0.6f);
        }
    }

    /** The want a blank stamp takes from this block. */
    public static @Nullable Mark in(Level level, BlockPos pos, BlockState state) {
        if (state.is(AbyssBlocks.BRIMSTONE.get())) return Mark.PUFF;
        if (state.is(AbyssBlocks.LAUREL_LEAVES.get())) return Mark.LAUREL;
        if (state.is(AbyssBlocks.PITCH_ROOT.get())) return Mark.ROOT;
        return state.is(AbyssBlocks.CARD_DRAWERS.get()) ? Mark.ECHO : null;
    }

    /** The want it takes from water or any other fluid. */
    public static @Nullable Mark inFluid(Level level, BlockPos pos, FluidState fluid) {
        return null;
    }

    /** The want it takes from a creature or a thing that isn't a block. */
    public static @Nullable Mark of(Entity e) {
        if (e.getType() == QuietBeasts.PEACOCK.get()) return Mark.FAN;
        // Only the server knows which find it is.
        return e instanceof FindPart part && part.find().equals(CLOCKS) ? Mark.ECHO : null;
    }

    /** The want it takes from the air, where whoever holds it stands and looks. */
    public static @Nullable Mark inAir(Player p) {
        if (p.level().dimension() != Abyss.LEVEL) return null;
        int floor = Slabs.slabAt((long) Math.floor(p.getX()), (long) Math.floor(p.getZ()));
        return moon(floor, p.getXRot(), Weather.openSky(p.level(), BlockPos.containing(p.getEyePosition()))) ? Mark.MOON : null;
    }

    /** Held up to the Moon, on the floor that has it, with nothing over the eyes. Any night of the month will do. */
    static boolean moon(int floor, float down, boolean open) {
        return floor == AbyssMap.YESOD && down <= -UP && open;
    }
}
