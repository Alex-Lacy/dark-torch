package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.doing.Acts;
import darktorch.garden.makeshift.doing.Doing;
import darktorch.garden.makeshift.parts.Touch;
import darktorch.garden.makeshift.play.Knocked;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;

/** What play adds for bodies of mercy, wrath, laurel, paper, dream and kingdom. */
public final class FamiliesTwo {
    private FamiliesTwo() {}

    /** Its acts are numbered from here to 189. */
    public static final int FIRST = 160;
    /** A wrath one turns on whoever knocked it and butts them, and then has nothing left for a while. */
    public static final int ANSWERS = FIRST, SPENT = FIRST + 1;
    /** Shuffles back from a wrath one it doesn't know. */
    public static final int STEPS_BACK = FIRST + 2;
    /** A laurel one, on its way back to where it was knocked from. */
    public static final int RETURNS = FIRST + 3;
    /** A kingdom one takes a knock: one step back, and one forward. */
    public static final int TAKES_IT = FIRST + 4;
    /** A mercy one pats whoever knocked it, and holds a mitt out to whoever is out of its reach. */
    public static final int PATS_BACK = FIRST + 5, HOLDS_OUT = FIRST + 6;
    /** A dream one slides without waking, opens its dots where it stops, and leans on the leg of whoever patted it. */
    public static final int SLID = FIRST + 7, WAKES = FIRST + 8, LEANS_ON = FIRST + 9;
    /** A paper one in the wind of a knock, and coming down. */
    public static final int BLOWN = FIRST + 10, LANDS = FIRST + 11;

    /** How many ticks each act lasts, by its number. 0 lasts until something ends it. */
    public static final Map<Integer, Integer> LENGTHS = Map.ofEntries(
            Map.entry(ANSWERS, 18),
            Map.entry(SPENT, 60),
            Map.entry(STEPS_BACK, 14),
            Map.entry(RETURNS, 0),
            Map.entry(TAKES_IT, 20),
            Map.entry(PATS_BACK, 32),
            Map.entry(HOLDS_OUT, 40),
            Map.entry(SLID, 0),
            Map.entry(WAKES, 30),
            Map.entry(LEANS_ON, 70),
            Map.entry(BLOWN, 0),
            Map.entry(LANDS, 12));

    /** Things it does that break into its mark's want and its wandering. */
    public static final List<Supplier<Doing>> URGENT = List.of();
    /** Things it does when nothing presses. */
    public static final List<Supplier<Doing>> IDLE = List.of();
    /** What a hand can do to it, asked after the rest of play. */
    public static final List<Touch> TOUCHES = List.of();
    /** What each mark wants: the thing it does, made once for each makeshift. */
    public static final Map<Mark, Supplier<Doing>> WANTS = Map.of();

    /** Registers and events. Called once, when the mod is made. */
    public static void register(IEventBus modBus) {
        modBus.addListener(FamiliesTwoTests::onRegister);
        NeoForge.EVENT_BUS.addListener(FamiliesTwoCommands::register);
    }

    /** Run for every makeshift, every tick, on the server. */
    public static void tick(Makeshift m) {
        MercyForgives.tick(m);
        WrathAnswers.tick(m);
        WrathCrowd.tick(m);
        LaurelReturns.tick(m);
        PaperCarried.tick(m);
        DreamSleeps.tick(m);
        KingdomStands.tick(m);
        FamiliesTwoBeats.tick(m);
        FamiliesTwoCommands.tick(m);
        // An echo of one of these has nothing under way that would ever end it.
        int act = m.act();
        if (act == RETURNS && !LaurelReturns.returning(m) || (act == BLOWN || act == SLID) && !PaperCarried.carried(m)) m.act(Acts.NONE);
    }

    /** Whether anything is still coming of a knock it has had. */
    public static boolean busy(Makeshift m) {
        return Knocked.sliding(m) || LaurelReturns.returning(m) || KingdomStands.taking(m) || m.act() == ANSWERS;
    }

    /** Whether there is ground to stand on there, no lower than a step, and nothing in the way. */
    static boolean stands(Makeshift m, Vec3 at) {
        BlockPos in = BlockPos.containing(at.x, at.y + 0.1, at.z), under = BlockPos.containing(at.x, at.y - 0.6, at.z);
        return m.level().getBlockState(in).getCollisionShape(m.level(), in).isEmpty() && !m.level().getBlockState(under).getCollisionShape(m.level(), under).isEmpty();
    }

    /** Wherever another knock was taking it, it goes no further. */
    static void stops(Makeshift m) {
        if (m.notes.remove("slide") != null) moves(m, Vec3.ZERO);
    }

    /** Moves it this far this tick, along the ground. */
    static void moves(Makeshift m, Vec3 by) {
        m.setDeltaMovement(by.x, m.getDeltaMovement().y, by.z);
    }
}
