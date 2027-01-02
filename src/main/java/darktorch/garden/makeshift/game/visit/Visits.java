package darktorch.garden.makeshift.game.visit;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.doing.Doing;
import darktorch.garden.makeshift.game.Heads;
import darktorch.garden.makeshift.game.HeadsTests;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * Makeshifts who come by for a while: one to three of a crew somebody has beaten walk over to where that player's own are up and about, play
 * Heads with them or toss a head about with the others, and go home again. And two of anyone's, with nothing to do, toss a head between them.
 */
public final class Visits {
    private Visits() {}

    /** Its acts are numbered from here to 329. */
    public static final int FIRST = 290;
    /** The other end of a toss: looking up with its mitts ready, and catching it over its own head and throwing it back. */
    public static final int READY = FIRST, CATCHES = FIRST + 1;
    /** Both of them, once it's over. */
    public static final int HURRAH = FIRST + 2;
    /** Goodbye. */
    public static final int WAVES_OFF = FIRST + 3;
    public static final int CATCHING = 12, HURRAHS = 22, WAVING = 44;
    /** How many ticks each act lasts, by its number. 0 lasts until something ends it. */
    public static final Map<Integer, Integer> LENGTHS = Map.of(READY, 0, CATCHES, CATCHING, HURRAH, HURRAHS, WAVES_OFF, WAVING);

    /** The note on a visitor's body that says what visit it is on. */
    static final String NOTE = "visitor";
    /** What is written on its body itself, which is all that is left of it if it is ever saved with the world. */
    static final String TAG = "garden_makeshift_visitor";

    /** Things it does that break into its mark's want and its wandering. */
    public static final List<Supplier<Doing>> URGENT = List.of(Heads.Catches::new, () -> Heads.toss(true), Leaves::new);
    /** Things it does when nothing presses. */
    public static final List<Supplier<Doing>> IDLE = List.of(() -> Heads.toss(false));

    /** Registers and events. Called once, when the mod is made. */
    public static void register(IEventBus modBus) {
        modBus.addListener(VisitTests::onRegister);
        modBus.addListener(HeadsTests::onRegister);
        IEventBus bus = NeoForge.EVENT_BUS;
        bus.addListener(VisitCommands::register);
        bus.addListener((LevelTickEvent.Post e) -> {
            if (e.getLevel() instanceof ServerLevel level) Visit.tick(level);
        });
        // Nobody is left behind by a player who goes.
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> Visit.over(e.getEntity()));
        bus.addListener((PlayerEvent.PlayerChangedDimensionEvent e) -> Visit.over(e.getEntity()));
        bus.addListener((LivingDeathEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) Visit.over(p);
        });
        bus.addListener((ServerStoppingEvent e) -> Visit.allOver());
        bus.addListener((ServerStoppedEvent e) -> {
            Visit.ALL.clear();
            Heads.clear();
        });
        // One that was saved, because the world stopped without a word, was on a visit that's over.
        bus.addListener((EntityJoinLevelEvent e) -> {
            if (e.loadedFromDisk() && e.getEntity() instanceof Makeshift m && m.entityTags().contains(TAG)) e.setCanceled(true);
        });
        bus.addListener((PlayerInteractEvent.EntityInteract e) -> {
            if (e.getTarget() instanceof Makeshift m) touched(m, e.getEntity());
        });
        bus.addListener((AttackEntityEvent e) -> {
            if (e.getTarget() instanceof Makeshift m) touched(m, e.getEntity());
        });
    }

    /** Run for every makeshift, every tick, on the server. */
    public static void tick(Makeshift m) {
        if (m.notes.get(NOTE) instanceof Visit v) v.tick(m);
    }

    /** Whether it is one of a crew's, come to play. */
    public static boolean visitor(Makeshift m) {
        return m.notes.get(NOTE) instanceof Visit;
    }

    /** Whether it is a visitor on its way home, and starts nothing new. */
    public static boolean leaving(Makeshift m) {
        return m.notes.get(NOTE) instanceof Visit v && v.leaving();
    }

    /** A player has had a hand on it, or on a head that is its own or on its way to it. */
    public static void touched(@Nullable Makeshift m, Player p) {
        if (m != null && !p.level().isClientSide() && m.notes.get(NOTE) instanceof Visit v) v.touched(m);
    }

    /** Somebody has won a point at Heads, and if it was off a visitor that is worth writing down. */
    public static void point(Makeshift m, @Nullable UUID player, boolean won, int rally) {
        if (player == null || !visitor(m)) return;
        VisitBook.of(((ServerLevel) m.level()).getServer()).played(player, won, rally);
    }

    /** Points at Heads a player has won off visitors. */
    public static int won(ServerPlayer p) {
        return VisitBook.of(p.level().getServer()).tally(p.getUUID()).won();
    }

    /** The longest rally a player has had with one. */
    public static int longestRally(ServerPlayer p) {
        return VisitBook.of(p.level().getServer()).tally(p.getUUID()).longest();
    }
}
