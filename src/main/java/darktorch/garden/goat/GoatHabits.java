package darktorch.garden.goat;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import darktorch.DarkTorchMod;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jspecify.annotations.Nullable;

/** What goats do by themselves in their fold: the habits of the mark that leads ({@link Habits}), and what they get up to together ({@link FlockLife}). */
@Mod(DarkTorchMod.MODID)
public final class GoatHabits {
    /** Blocks: how near an owner with a brush, or with a trouble to be licked off, has the goat's attention. */
    private static final int BRUSHED = 8, CARRIES = 12;

    public GoatHabits(IEventBus modBus) {
        if (FMLEnvironment.getDist().isDedicatedServer()) GoatHabitsTests.register(modBus);
        IEventBus bus = NeoForge.EVENT_BUS;
        bus.addListener((ServerTickEvent.Post e) -> tick(e.getServer()));
        // Before Uses, which passes over a goat that something holds.
        bus.addListener(EventPriority.HIGH, GoatHabits::used);
        bus.addListener((PlayerEvent.PlayerRespawnEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p && !e.isEndConquered()) FlockLife.respawned(p);
        });
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> FlockLife.left(e.getEntity().getUUID()));
        bus.addListener((RegisterCommandsEvent e) -> commands(e.getDispatcher()));
        bus.addListener((ServerStoppedEvent e) -> {
            Routine.ALL.clear();
            Habits.clear();
            FlockLife.clear();
            Rains.clear();
        });
    }

    private static void tick(MinecraftServer server) {
        // What's already going on. Choosing what to do next comes seldom.
        for (Routine r : List.copyOf(Routine.ALL)) r.tick();
        Habits.tick(server);
        if (server.getTickCount() % 10 == 0) Habits.pass(server);
        if (server.getTickCount() % 20 == 5) FlockLife.pass(server);
        if (server.getTickCount() % 20 == 15) Rains.pass(server);
    }

    /** Somebody wants something of it: it stops, and is free for whatever that is. */
    private static void used(PlayerInteractEvent.EntityInteract e) {
        if (!(e.getTarget() instanceof Kid kid) || !(e.getEntity() instanceof ServerPlayer p)) return;
        if (kid.heldBy() instanceof Routine r) {
            if (r.name.equals("pile")) FlockLife.met(kid);
            r.ends();
        }
        if (e.getHand() == InteractionHand.MAIN_HAND && e.getItemStack().isEmpty() && !p.isSecondaryUseActive()) Habits.petted(p, kid);
    }

    // ---- Which goats, and where ----

    /** The body of a goat that's at home in its fold, or null. */
    static @Nullable Kid home(Fold fold, GoatRecord g) {
        Views.Body b = fold.views.body(g.id);
        return b == null || b.why() != Views.Why.HOME || !b.stands() || g.old || g.waits != null || g.post == null || fold.views.knots.isLoose(g.id) ? null : b.kid();
    }

    /** At home, and with nothing to do. */
    static boolean free(Kid kid) {
        GoatRecord g = kid.isRemoved() ? null : kid.goat();
        return g != null && kid.heldBy() == null && !kid.idle.going() && !kid.busy() && kid.onGround() && kid.playing() == Kid.Act.IDLE && home(fold(kid), g) == kid;
    }

    /** Nor does its owner seem to be about to do something with it. */
    static boolean bored(Kid kid) {
        if (!free(kid)) return false;
        ServerPlayer p = near(kid, CARRIES);
        return p == null || !Lick.could(p, kid) && !(p.distanceTo(kid) < BRUSHED && (p.getMainHandItem().is(Items.BRUSH) || p.getOffhandItem().is(Items.BRUSH)));
    }

    /** Dozing by day, as the one with the moon's eye does. It's never too sleepy to play. */
    static boolean dozes(Kid kid) {
        return kid.heldBy() instanceof Routine r && r.name.equals(Mark.YESOD.getSerializedName()) && kid.playing() == Kid.Act.NAP;
    }

    static Fold fold(Kid kid) {
        return Fold.of(((ServerLevel) kid.level()).getServer());
    }

    /** Its owner, if they're this near. */
    static @Nullable ServerPlayer near(Kid kid, double within) {
        ServerPlayer p = kid.owner();
        return p != null && p.level() == kid.level() && p.isAlive() && !p.isSpectator() && p.distanceTo(kid) <= within ? p : null;
    }

    /** Its owner, if they're in the fold with it. */
    static @Nullable ServerPlayer visits(Kid kid) {
        ServerPlayer p = kid.owner();
        BlockPos middle = kid.isRemoved() ? null : fold(kid).views.anchor(kid);
        return p != null && middle != null && p.level() == kid.level() && p.isAlive() && !p.isSpectator() && Perches.within(p.blockPosition(), middle, Follow.FOLD) ? p : null;
    }

    /** Hops at once to the best block in reach that's in its fold, or false. */
    static boolean hops(Kid kid, int style, Predicate<BlockPos> only, ToDoubleFunction<BlockPos> mark) {
        BlockPos middle = fold(kid).views.anchor(kid);
        if (middle == null) return false;
        int tries = 8;
        for (BlockPos p : kid.perches(mark)) {
            if (!only.test(p) || !Perches.within(p, middle, Idle.FOLD) || !Perches.stands((ServerLevel) kid.level(), p)) continue;
            if (kid.hop(p, 0, style)) return true;
            if (--tries <= 0) return false;
        }
        return false;
    }

    /** The nearest block that it could be on in one hop, but not right beside it, or null. */
    static @Nullable BlockPos reach(Kid kid, Predicate<BlockPos> only) {
        BlockPos middle = fold(kid).views.anchor(kid), here = kid.standing();
        if (middle == null) return null;
        for (BlockPos p : kid.perches(p -> p.distSqr(here))) if (p.distSqr(here) >= 4 && Perches.within(p, middle, Idle.FOLD) && Perches.stands((ServerLevel) kid.level(), p) && only.test(p)) return p;
        return null;
    }

    /** The best block in its fold that it can get to, no further off than this, or null. */
    static @Nullable BlockPos seek(Kid kid, int within, Predicate<BlockPos> only, ToDoubleFunction<BlockPos> mark) {
        record Spot(BlockPos at, double mark) {}
        ServerLevel level = (ServerLevel) kid.level();
        BlockPos middle = fold(kid).views.anchor(kid), here = kid.standing();
        if (middle == null) return null;
        List<Spot> all = new ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(here.offset(-within, -4, -within), here.offset(within, 8, within)))
            if (Perches.within(p, middle, Idle.FOLD) && Perches.stands(level, p) && only.test(p)) all.add(new Spot(p.immutable(), mark.applyAsDouble(p)));
        all.sort(java.util.Comparator.comparingDouble(Spot::mark));
        List<Spot> every = List.copyOf(all);
        // What's right beside somewhere it couldn't get to, such as the rest of that roof, isn't tried either.
        for (int tries = 0; tries < 3 && !all.isEmpty(); tries++) {
            BlockPos to = all.getFirst().at;
            if (Perches.path(kid, to) != null) return to;
            all.removeIf(s -> s.at.closerThan(to, 4));
        }
        // With treetops and roofs all round that isn't enough: then the best of wherever it can get to.
        java.util.Set<BlockPos> can = every.isEmpty() ? java.util.Set.of() : Perches.reached(kid);
        for (Spot s : every) if (can.contains(s.at) && Perches.path(kid, s.at) != null) return s.at;
        return null;
    }

    /** The nth number of this goat's or flock's own, always the same, so that no two keep time with each other. */
    static int own(UUID id, int n, int below) {
        long h = id.getMostSignificantBits() ^ id.getLeastSignificantBits() * 31 ^ n * 0x9E3779B97F4A7C15L;
        h = (h ^ h >>> 33) * 0xFF51AFD7ED558CCDL;
        h = (h ^ h >>> 33) * 0xC4CEB9FE1A85EC53L;
        return (int) Math.floorMod(h ^ h >>> 33, (long) below);
    }

    // ---- One thing after another ----

    /**
     * Something that one goat or a few are doing. It holds them for as long as that takes, and lets them all go when it's done, when any of them is
     * taken from it or is no longer at home, or when it has taken too long.
     */
    static final class Routine {
        static final List<Routine> ALL = new ArrayList<>();
        /** Hops on the way to one place, at most. */
        private static final int FARTHEST = 14;

        private record Timed(int at, Runnable does) {}

        final String name;
        final List<Kid> kids;
        final ServerLevel level;
        private final int longest;
        private final Deque<Runnable> next = new ArrayDeque<>();
        private final List<Timed> timed = new ArrayList<>();
        private int age, rests;
        private boolean over;

        private Routine(String name, List<Kid> kids, int longest) {
            this.name = name;
            this.kids = List.copyOf(kids);
            this.longest = longest;
            level = (ServerLevel) kids.getFirst().level();
        }

        /** Takes hold of them, who must all be {@link #free}. */
        static Routine takes(String name, List<Kid> kids, int longest) {
            Routine r = new Routine(name, kids, longest);
            for (Kid k : kids) k.hold(r);
            ALL.add(r);
            return r;
        }

        /** Once they're all on the ground with nothing else to do. */
        Routine then(Runnable does) {
            next.addLast(does);
            return this;
        }

        Routine plays(Kid kid, Kid.Act act) {
            return then(() -> kid.play(act));
        }

        Routine rests(int ticks) {
            return then(() -> rests = ticks);
        }

        /** In so many ticks from now, whatever they're doing then. */
        void in(int ticks, Runnable does) {
            timed.add(new Timed(age + ticks, does));
        }

        Routine goes(Kid kid, BlockPos to) {
            return goes(List.of(kid), List.of(to));
        }

        /** Each to its own place, all at once. If one can't, it's over. */
        Routine goes(List<Kid> who, List<BlockPos> to) {
            List<Walk> all = new ArrayList<>();
            for (int k = 0; k < who.size(); k++) all.add(new Walk(who.get(k), to.get(k)));
            return then(new Runnable() {
                int hops;

                @Override
                public void run() {
                    boolean there = true;
                    for (Walk w : all) {
                        if (w.kid.standing().equals(w.to)) continue;
                        there = false;
                        if (hops >= FARTHEST || !w.hops()) {
                            ends();
                            return;
                        }
                    }
                    hops++;
                    if (!there) next.addFirst(this);
                }
            });
        }

        private final class Walk {
            final Kid kid;
            final BlockPos to;
            private Deque<BlockPos> way = new ArrayDeque<>();
            private @Nullable BlockPos at;

            Walk(Kid kid, BlockPos to) {
                this.kid = kid;
                this.to = to.immutable();
            }

            boolean hops() {
                if (way.isEmpty() || !kid.standing().equals(at) || kid.taken(way.peek())) {
                    List<BlockPos> found = Perches.path(kid, to);
                    if (found == null || found.isEmpty()) return false;
                    way = new ArrayDeque<>(found);
                }
                at = way.poll();
                if (kid.hop(at, 0) || kid.hop(at, 0, Hop.PLAIN)) return true;
                // Something hangs in the way of that one: another that brings it nearer, and it looks again from there.
                way.clear();
                return GoatHabits.hops(kid, Hop.PLAIN, p -> true, p -> p.distSqr(to));
            }
        }

        private boolean mine(Kid kid) {
            GoatRecord g = kid.isRemoved() ? null : kid.goat();
            return g != null && kid.heldBy() == this && home(fold(kid), g) == kid;
        }

        void tick() {
            if (over) return;
            if (++age > longest || !kids.stream().allMatch(this::mine)) {
                ends();
                return;
            }
            for (Timed t : List.copyOf(timed)) {
                if (t.at > age || over) continue;
                timed.remove(t);
                t.does.run();
            }
            if (over || kids.stream().anyMatch(k -> k.busy() || !k.onGround()) || rests > 0 && --rests > 0) return;
            if (next.isEmpty()) ends();
            else next.poll().run();
        }

        void ends() {
            if (over) return;
            over = true;
            ALL.remove(this);
            for (Kid k : kids) {
                // Whoever has it now has told it what to do.
                if (k.heldBy() != this) continue;
                k.release(this);
                if (!k.isRemoved() && !k.hopping() && k.playing().ticks == 0 && k.playing() != Kid.Act.IDLE) k.play(Kid.Act.IDLE);
            }
        }
    }

    // ---- For the camera ----

    private static final SimpleCommandExceptionType NOTHING = new SimpleCommandExceptionType(Component.literal("Nothing to do: it needs goats that are at home with nothing hold of them, and somewhere to do it"));

    private static void commands(CommandDispatcher<CommandSourceStack> to) {
        var flock = Commands.literal("flock");
        for (FlockLife.Kind kind : FlockLife.Kind.values()) flock.then(Commands.literal(kind.name().toLowerCase(java.util.Locale.ROOT)).executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            return says(c.getSource(), FlockLife.now(p, kind), "They're at it: " + kind.name().toLowerCase(java.util.Locale.ROOT));
        }));
        to.register(Commands.literal("darktorch").then(Commands.literal("garden_goat").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("habit").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    Kid kid = GoatCommands.picked(p) instanceof Kid k ? k : Lick.nearest(p);
                    return says(c.getSource(), kid != null && Habits.now(kid), "The habit of its leading mark");
                }))
                .then(Commands.literal("rain").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    Kid kid = GoatCommands.picked(p) instanceof Kid k ? k : Lick.nearest(p);
                    if (kid != null && kid.heldBy() instanceof Routine r) r.ends();
                    return says(c.getSource(), kid != null && Rains.now(kid), "It rains, and something will come up");
                }))
                .then(flock)));
    }

    private static int says(CommandSourceStack source, boolean done, String what) throws CommandSyntaxException {
        if (!done) throw NOTHING.create();
        source.sendSuccess(() -> Component.literal(what), false);
        return 1;
    }

    /** Where its mouth is, about. */
    static Vec3 nose(Kid kid) {
        return kid.getEyePosition().add(ahead(kid).scale(0.5)).subtract(0, 0.05, 0);
    }

    static Vec3 ahead(Kid kid) {
        return Vec3.directionFromRotation(0, kid.getYRot());
    }
}
