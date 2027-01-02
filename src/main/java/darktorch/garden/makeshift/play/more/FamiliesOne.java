package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.doing.Doing;
import darktorch.garden.makeshift.parts.Touch;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;

/** What play adds for bodies of slime, glass, loose, ash, star and night. */
public final class FamiliesOne {
    private FamiliesOne() {}

    /** Its acts are numbered from here to 159. */
    public static final int FIRST = 130;
    /** Held against slime, and then popped off it. */
    public static final int STUCK = 130;
    /** Slumped sand that another has just slid up over. */
    public static final int SLID_OVER = 131;
    /** Quite still in the rain, looking up. */
    public static final int STANDS_IN_RAIN = 132;
    /** Night's store of knocks going, all as one. */
    public static final int LETS_GO = 133;
    /** Sand heaping itself up before a block it must get onto. */
    public static final int GATHERS = 134;
    /** How many ticks each act lasts, by its number. 0 lasts until something ends it. */
    public static final Map<Integer, Integer> LENGTHS = Map.of(STUCK, 36, SLID_OVER, LooseSlump.LIES, STANDS_IN_RAIN, 0, LETS_GO, 26, GATHERS, 20);

    /** Things it does that break into its mark's want and its wandering. */
    public static final List<Supplier<Doing>> URGENT = List.of(NightStands::new);
    /** Things it does when nothing presses. */
    public static final List<Supplier<Doing>> IDLE = List.of(AshFollows::new);
    /** What a hand can do to it, asked after the rest of play. */
    public static final List<Touch> TOUCHES = List.of();
    /** What each mark wants: the thing it does, made once for each makeshift. */
    public static final Map<Mark, Supplier<Doing>> WANTS = Map.of();

    /** How far it has fallen, as {@code Knocked} keeps it. */
    private static final String HIGHEST = "highest";

    /** Registers and events. Called once, when the mod is made. */
    public static void register(IEventBus modBus) {
        FamiliesOneSent.register(modBus);
        modBus.addListener(FamiliesOneTests::onRegister);
        NeoForge.EVENT_BUS.addListener(FamiliesOneCommands::register);
    }

    /** Run for every makeshift, every tick, on the server. */
    public static void tick(Makeshift m) {
        FamiliesOneFlags.tick(m);
        FamiliesOneFlights.tick(m);
        SlimeCatch.tick(m);
        GlassHead.tick(m);
        LooseSlump.tick(m);
        AshPrints.tick(m);
        StarDrift.tick(m);
        NightStore.tick(m);
        FamiliesOneSounds.beats(m);
        if (landsSoftly(m)) m.notes.remove(HIGHEST);
    }

    /** Whether a fall is nothing to it: slime and sand give, and star comes down slowly under the sky. */
    private static boolean landsSoftly(Makeshift m) {
        return switch (m.family(Makeshift.FEET)) {
            case SLIME, LOOSE -> true;
            case STAR -> !m.stilts() && (m.onGround() || underTheSky(m));
            default -> false;
        };
    }

    // ---- For the others ----

    /** Whether rain is falling on it, or a cloud is over it. The sky is looked at once in twenty ticks. */
    public static boolean rainedOn(Makeshift m) {
        return FamiliesOneSky.rainedOn(m);
    }

    /** Says that it is under a cloud this tick. Whoever has the cloud says so for as long as it is. */
    public static void underCloud(Makeshift m) {
        FamiliesOneSky.underCloud(m);
    }

    /** Whether star has the sky over it to hang from. */
    public static boolean underTheSky(Makeshift m) {
        return FamiliesOneSky.open(m);
    }

    /** A real pat, by a player's hand or another's mitt, which is what lets a night one's store go. A shove is not one. */
    public static void patted(Makeshift m) {
        if (m.family(Makeshift.BELLY) == Family.NIGHT) NightStore.patted(m);
    }

    /** How hard the knock is that a night one has stored up, or 0. */
    public static float stored(Makeshift m) {
        return NightStore.stored(m);
    }
}
