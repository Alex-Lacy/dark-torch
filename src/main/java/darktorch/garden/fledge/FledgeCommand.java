package darktorch.garden.fledge;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.jspecify.annotations.Nullable;

/** /darktorch garden_fledge: for operators, to set a loft up and see what its records say. */
final class FledgeCommand {
    private FledgeCommand() {}

    static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("darktorch").then(Commands.literal("garden_fledge").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("home").executes(FledgeCommand::home))
                .then(Commands.literal("give").then(Commands.literal("flier").executes(c -> give(c, Stage.FLIER))).then(Commands.literal("egg").executes(c -> give(c, Stage.EGG))))
                .then(Commands.literal("egg").executes(FledgeCommand::egg))
                .then(marks("trip", FledgeCommand::trip))
                .then(marks("chick", (c, m) -> add(c, Stage.CHICK, m)))
                .then(marks("flier", (c, m) -> add(c, Stage.FLIER, m)))
                .then(Commands.literal("deed").then(one("tail", Tail.values()).executes(FledgeCommand::deed)))
                .then(Commands.literal("keter").then(Commands.literal("passes").executes(c -> keter(c, false))).then(Commands.literal("stays").executes(c -> keter(c, true))))
                .then(Commands.literal("hits").then(Commands.argument("hits", IntegerArgumentType.integer(0)).executes(FledgeCommand::hits)))
                .then(Commands.literal("fledge").executes(FledgeCommand::fledge))
                .then(Commands.literal("lay").executes(FledgeCommand::lay))
                .then(Commands.literal("stray").executes(FledgeCommand::stray))
                .then(Commands.literal("release").executes(FledgeCommand::release))
                .then(Commands.literal("play").executes(FledgeCommand::play))
                .then(Commands.literal("approach").then(one("manoeuvre", Manoeuvre.values()).executes(FledgeCommand::approach)))
                .then(Commands.literal("ride").executes(FledgeCommand::ride))
                .then(Commands.literal("round").executes(FledgeCommand::round))
                .then(Commands.literal("flock").then(Commands.argument("n", IntegerArgumentType.integer(0, 500)).executes(FledgeCommand::flock)))
                .then(Commands.literal("hop").executes(FledgeCommand::hop))
                .then(Commands.literal("teach").executes(FledgeCommand::teach))
                .then(Commands.literal("preen").executes(FledgeCommand::preen))
                .then(Commands.literal("spots").executes(FledgeCommand::spots))
                .then(Commands.literal("learn").then(one("manoeuvre", Manoeuvre.values()).executes(FledgeCommand::learn)))
                .then(Commands.literal("grade").then(one("manoeuvre", Manoeuvre.values()).then(one("grade", Grade.values()).executes(c -> grade(c, null))
                        .then(one("place", Down.values()).executes(c -> grade(c, read(c, "place", Down.values())))))))
                .then(Commands.literal("practise").executes(FledgeCommand::practise))
                .then(Commands.literal("homecoming").executes(c -> homecoming(c, null)).then(one("place", Down.values()).executes(c -> homecoming(c, read(c, "place", Down.values())))))
                .then(Commands.literal("arrive").executes(FledgeCommand::arrive))
                .then(Commands.literal("status").executes(FledgeCommand::status))
                .then(Commands.literal("clear").executes(FledgeCommand::clear))));
    }

    private static Lofts lofts(CommandContext<CommandSourceStack> c) {
        return Lofts.of(c.getSource().getServer());
    }

    private static void say(CommandContext<CommandSourceStack> c, String key, Object... with) {
        c.getSource().sendSuccess(() -> Component.translatable("commands.darktorch.garden_fledge." + key, with), false);
    }

    private static int fail(CommandContext<CommandSourceStack> c, String key, Object... with) {
        c.getSource().sendFailure(Component.translatable("commands.darktorch.garden_fledge." + key, with));
        return 0;
    }

    /** Has so many birds overhead, of all sorts, besides those that are there already: for looking at. */
    private static int flock(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Loft loft = lofts(c).loft(p.getUUID());
        var random = p.getRandom();
        for (int i = IntegerArgumentType.getInteger(c, "n"); i > 0; i--) {
            Bird b = loft.add(Stage.FLIER, Where.WHEEL);
            b.marks = new Marks(net.minecraft.util.Util.getRandom(Down.values(), random), net.minecraft.util.Util.getRandom(Crown.values(), random), net.minecraft.util.Util.getRandom(Wings.values(), random),
                    net.minecraft.util.Util.getRandom(Tail.values(), random), null);
        }
        lofts(c).setDirty();
        lofts(c).reconcile(p);
        say(c, "flock", FledgeFlock.looks(loft).size());
        return 1;
    }

    private static Component name(Enum<?> e) {
        return Component.translatable("garden_fledge.darktorch." + e.getClass().getSimpleName().toLowerCase(Locale.ROOT) + "." + e.name().toLowerCase(Locale.ROOT));
    }

    private interface WithMarks {
        int run(CommandContext<CommandSourceStack> c, Marks marks) throws CommandSyntaxException;
    }

    /** {@code <name> <down> <crown> <wings> <tail>}. */
    private static LiteralArgumentBuilder<CommandSourceStack> marks(String name, WithMarks with) {
        return Commands.literal(name).then(one("down", Down.values()).then(one("crown", Crown.values()).then(one("wings", Wings.values()).then(one("tail", Tail.values())
                .executes(c -> with.run(c, new Marks(read(c, "down", Down.values()), read(c, "crown", Crown.values()), read(c, "wings", Wings.values()), read(c, "tail", Tail.values()), null)))))));
    }

    private static RequiredArgumentBuilder<CommandSourceStack, String> one(String name, Enum<?>[] all) {
        return Commands.argument(name, StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(all).map(FledgeCommand::id), b));
    }

    private static String id(Enum<?> e) {
        return e.name().toLowerCase(Locale.ROOT);
    }

    private static <E extends Enum<E>> E read(CommandContext<CommandSourceStack> c, String name, E[] all) throws CommandSyntaxException {
        String said = StringArgumentType.getString(c, name);
        for (E e : all) if (id(e).equalsIgnoreCase(said)) return e;
        throw UNKNOWN.create(said);
    }

    private static final DynamicCommandExceptionType UNKNOWN = new DynamicCommandExceptionType(said -> Component.translatable("commands.darktorch.garden_fledge.unknown", said));

    /** An egg on the back with its trip begun, wherever they are. */
    private static int egg(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        if (give(c, Stage.EGG) == 0) return 0;
        ServerPlayer p = c.getSource().getPlayerOrException();
        Loft loft = lofts(c).loft(p.getUUID());
        loft.trip = new Trip();
        loft.trip.committed = true;
        lofts(c).read(p, loft);
        lofts(c).sling(p);
        return 1;
    }

    /** Makes the trip of the egg on the back one that gives these marks. It goes on from there: a hit or a deeper place still changes it. */
    private static int trip(CommandContext<CommandSourceStack> c, Marks marks) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Loft loft = lofts(c).loft(p.getUUID());
        if (loft.carried(Stage.EGG) == null) return fail(c, "no_egg");
        Trip t = new Trip();
        t.committed = true;
        t.force(marks.down());
        t.hits = marks.crown() == Crown.CAP ? Numbers.CAP_HITS : marks.crown() == Crown.SHARD ? Numbers.SHARD_HITS : 0;
        t.died = marks.crown() == Crown.CROOKED;
        t.gone[marks.wings().ordinal()] = FAR;
        if (marks.tail() != Tail.STUB) t.did(marks.tail());
        if (t.crack() > 0) t.peepAt = p.level().getGameTime();
        loft.trip = t;
        lofts(c).setDirty();
        lofts(c).sling(p);
        say(c, "trip", look(t.marks()));
        return 1;
    }

    /** As if they had just done what gives this tail, on the trip they're on. A boss still outranks what's peaceful. */
    private static int deed(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Loft loft = lofts(c).loft(p.getUUID());
        if (loft.carried(Stage.EGG) == null) return fail(c, "no_egg");
        loft.trip.committed = true;
        Tail tail = read(c, "tail", Tail.values());
        loft.trip.did(tail);
        lofts(c).setDirty();
        say(c, "trip", look(loft.trip.marks()));
        return 1;
    }

    /** What birds let go in Keter do, from now on. */
    private static int keter(CommandContext<CommandSourceStack> c, boolean stays) {
        FledgeConfig.KETER_STAYS.set(stays);
        FledgeConfig.KETER_STAYS.save();
        say(c, stays ? "keter.stays" : "keter.passes");
        return 1;
    }

    /** Further than anybody goes after it. */
    private static final double FAR = 1e9;

    private static int hits(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Loft loft = lofts(c).loft(p.getUUID());
        if (loft.carried(Stage.EGG) == null) return fail(c, "no_egg");
        int before = loft.trip.crack();
        loft.trip.committed = true;
        loft.trip.hits = IntegerArgumentType.getInteger(c, "hits");
        if (loft.trip.crack() > before) {
            loft.trip.peepAt = p.level().getGameTime();
            Sounds.peep(p);
        }
        lofts(c).setDirty();
        lofts(c).sling(p);
        say(c, "hits", loft.trip.hits);
        return 1;
    }

    private static int add(CommandContext<CommandSourceStack> c, Stage stage, Marks marks) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        lofts(c).loft(p.getUUID()).add(stage, Where.NEST).marks = marks;
        lofts(c).setDirty();
        lofts(c).reconcile(p);
        say(c, "add", name(stage), look(marks));
        return 1;
    }

    private static int fledge(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        int n = lofts(c).fledge(p, lofts(c).loft(p.getUUID()));
        say(c, "fledge", n);
        return n;
    }

    /** The first flier at home that may lay does. */
    private static int lay(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Loft loft = lofts(c).loft(p.getUUID());
        for (Bird b : List.copyOf(loft.birds)) {
            if (b.stage != Stage.FLIER || b.where != Where.NEST || lofts(c).layInSight(p, loft, b) == null) continue;
            say(c, "lay", b.order + 1);
            return 1;
        }
        return fail(c, "lay.none");
    }

    /** Brings the stray again, if it has been cleared away. */
    private static int stray(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        Loft loft = lofts(c).loft(c.getSource().getPlayerOrException().getUUID());
        if (loft.stray() != null || loft.nests.isEmpty()) return fail(c, "stray.none");
        loft.callStray();
        lofts(c).setDirty();
        say(c, "stray");
        return 1;
    }

    private static String look(Marks m) {
        return id(m.down()) + " " + id(m.crown()) + " " + id(m.wings()) + " " + id(m.tail()) + (m.wingOuter() == null ? "" : " / " + id(m.wingOuter())) + (m.order() == null ? "" : " (" + id(m.order()) + ")");
    }

    private static int home(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        lofts(c).loft(p.getUUID()).home = GlobalPos.of(p.level().dimension(), p.blockPosition());
        lofts(c).setDirty();
        say(c, "home", p.blockPosition().toShortString());
        return 1;
    }

    private static int give(CommandContext<CommandSourceStack> c, Stage stage) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Loft loft = lofts(c).loft(p.getUUID());
        if (loft.carried(stage) != null) return fail(c, "give.already", name(stage));
        loft.add(stage, Where.CARRIED);
        lofts(c).setDirty();
        lofts(c).sling(p);
        say(c, "give", name(stage));
        return 1;
    }

    private static int release(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Bird bird = lofts(c).loft(p.getUUID()).carried(Stage.FLIER);
        if (bird == null || !lofts(c).release(p, bird)) return fail(c, "release.none");
        say(c, "release", bird.flightLeft);
        return 1;
    }

    /** The nearest of somebody's birds that is at rest, or null. */
    private static @Nullable FledgeBird nearest(ServerPlayer p, Stage stage) {
        return Lofts.bodies(p.getUUID()).stream().filter(b -> b.level() == p.level() && b.stage() == stage && b.free()).min(Comparator.comparingDouble(b -> b.distanceToSqr(p))).orElse(null);
    }

    /** The nearest flier comes straight to the fist, with no round first. */
    private static int play(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        FledgeBird body = nearest(p, Stage.FLIER);
        if (body == null || !Play.start(p, body, 0)) return fail(c, "nobody");
        say(c, "play");
        return 1;
    }

    /** The nearest flier comes straight to the fist this way, whatever it knows, and does so until it's caught twice or left alone. */
    private static int approach(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Manoeuvre m = read(c, "manoeuvre", Manoeuvre.values());
        FledgeBird body = nearest(p, Stage.FLIER);
        if (body == null || !Play.start(p, body, 0, m)) return fail(c, "nobody");
        say(c, "play");
        return 1;
    }

    /** The nearest flier comes along on the back. */
    private static int ride(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        FledgeBird body = nearest(p, Stage.FLIER);
        if (body == null || !lofts(c).ride(p, body.bird)) return fail(c, "nobody");
        say(c, "ride");
        return 1;
    }

    /** The nearest flier flies the round and goes home. */
    private static int round(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        FledgeBird body = nearest(p, Stage.FLIER);
        if (body == null) return fail(c, "nobody");
        body.round(lofts(c).loft(p.getUUID()));
        say(c, "round");
        return 1;
    }

    /** The nearest chick tries for the fist. */
    private static int hop(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        FledgeBird body = nearest(p, Stage.CHICK);
        if (body == null || !Life.hop(p, body)) return fail(c, "nobody");
        say(c, "hop");
        return 1;
    }

    /** A flier whose own chick has something to learn from it practises that. */
    private static int teach(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Loft loft = lofts(c).loft(p.getUUID());
        for (FledgeBird b : Lofts.bodies(p.getUUID())) {
            Bird bird = loft.bird(b.bird);
            if (bird == null || b.stage() != Stage.FLIER || !b.idle() || !Life.teaches(loft, bird) || !Life.practise(p.level(), p.getUUID(), loft, b, p)) continue;
            say(c, "teach");
            return 1;
        }
        return fail(c, "teach.none");
    }

    /** Two fliers at rest come down by the nest and see to each other's feathers. */
    private static int preen(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        List<FledgeBird> two = Lofts.bodies(p.getUUID()).stream().filter(b -> b.stage() == Stage.FLIER && b.idle()).toList();
        if (two.size() < 2 || !Life.pair(p.level(), lofts(c).loft(p.getUUID()), two.get(0), two.get(1), 1, p.getRandom())) return fail(c, "nobody");
        say(c, "preen");
        return 1;
    }

    /** Every flier at rest goes to the spot it likes, if there is one. */
    private static int spots(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        int n = 0;
        for (FledgeBird b : Lofts.bodies(p.getUUID())) {
            if (b.stage() != Stage.FLIER || !b.idle()) continue;
            b.spotAt(Spots.of(p.level(), lofts(c).loft(p.getUUID()), b));
            if (b.spot() == null) continue;
            b.home();
            n++;
        }
        say(c, "spots", n);
        return n;
    }

    /** The nearest flier learns something, as its newest. */
    private static int learn(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Manoeuvre m = read(c, "manoeuvre", Manoeuvre.values());
        FledgeBird body = nearest(p, Stage.FLIER);
        Bird bird = body == null ? null : lofts(c).loft(p.getUUID()).bird(body.bird);
        if (bird == null) return fail(c, "nobody");
        bird.learned.remove(m);
        bird.learn(m);
        body.shown = 0;
        lofts(c).setDirty();
        say(c, "learn", bird.order + 1, id(m));
        return 1;
    }

    /** The nearest flier flies something so well from now on, even if it was better at it, with ribbons from there. It learns it if it doesn't know it. */
    private static int grade(CommandContext<CommandSourceStack> c, @Nullable Down from) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Manoeuvre m = read(c, "manoeuvre", Manoeuvre.values());
        Grade g = read(c, "grade", Grade.values());
        FledgeBird body = nearest(p, Stage.FLIER);
        Bird bird = body == null ? null : lofts(c).loft(p.getUUID()).bird(body.bird);
        if (bird == null) return fail(c, "nobody");
        bird.learn(m);
        bird.grades.put(m, g);
        if (from != null) bird.ribbons.put(m, from);
        lofts(c).setDirty();
        say(c, "grade", bird.order + 1, name(g), name(m));
        return 1;
    }

    /** The nearest flier flies something at the roof of the nest box. */
    private static int practise(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        FledgeBird body = nearest(p, Stage.FLIER);
        if (body == null) return fail(c, "nobody");
        if (!Life.practise(p.level(), p.getUUID(), lofts(c).loft(p.getUUID()), body, p)) return fail(c, "practise.none");
        say(c, "practise");
        return 1;
    }

    /** The nearest flier was let go somewhere, and its owner has beaten it home. */
    private static int homecoming(CommandContext<CommandSourceStack> c, @Nullable Down from) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Loft loft = lofts(c).loft(p.getUUID());
        FledgeBird body = nearest(p, Stage.FLIER);
        Bird bird = body == null ? null : loft.bird(body.bird);
        if (bird == null || loft.home == null || !loft.near(p.level(), p.position())) return fail(c, "nobody");
        bird.where = Where.FLYING;
        bird.flightLeft = Numbers.FLIGHT_SECONDS_LEAST * 20;
        if (from != null) bird.releasedAt = from;
        body.discard();
        lofts(c).setDirty();
        lofts(c).reconcile(p);
        say(c, "homecoming");
        return 1;
    }

    private static int arrive(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        int n = 0;
        for (Bird b : lofts(c).loft(c.getSource().getPlayerOrException().getUUID()).birds) {
            if (b.where != Where.FLYING) continue;
            b.flightLeft = 0;
            n++;
        }
        lofts(c).setDirty();
        say(c, "arrive", n);
        return n;
    }

    private static int status(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Loft loft = lofts(c).loft(p.getUUID());
        if (loft.home == null) say(c, "status.homeless");
        for (Bird b : loft.birds) say(c, b.changedUnseen ? "status.bird.unseen" : "status.bird", b.order + 1, name(b.stage), name(b.where), b.flightLeft, look(b.marks));
        if (loft.trip.committed) say(c, "status.trip", look(loft.trip.marks()), loft.trip.hits);
        List<FledgeBird> bodies = Lofts.bodies(p.getUUID());
        say(c, "status.bodies", loft.birds.size(), bodies.size());
        return bodies.size();
    }

    /** Takes every bird away, and the trip. Home stays where it is. */
    private static int clear(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Loft loft = lofts(c).loft(p.getUUID());
        int n = loft.birds.size();
        loft.birds.clear();
        loft.trip = new Trip();
        loft.nextOrder = 0;
        lofts(c).setDirty();
        Lofts.discard(p.getUUID());
        lofts(c).sling(p);
        say(c, "clear", n);
        return n;
    }
}
