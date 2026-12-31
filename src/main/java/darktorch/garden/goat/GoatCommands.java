package darktorch.garden.goat;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import darktorch.abyss.AbyssMap;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/** /darktorch garden_goat: for trying it out. */
final class GoatCommands {
    private GoatCommands() {}

    static void register(CommandDispatcher<CommandSourceStack> to) {
        to.register(Commands.literal("darktorch").then(Commands.literal("garden_goat").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("new").executes(c -> make(c.getSource())))
                .then(Commands.literal("pick").then(Commands.argument("n", IntegerArgumentType.integer(0, 99)).executes(c -> pick = IntegerArgumentType.getInteger(c, "n"))))
                .then(Commands.literal("stage").then(Commands.argument("n", IntegerArgumentType.integer(1, 3)).then(Commands.argument("marks", StringArgumentType.greedyString()).executes(c -> stage(c.getSource(), IntegerArgumentType.getInteger(c, "n"), StringArgumentType.getString(c, "marks"))))))
                .then(Commands.literal("old").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    Fold fold = Fold.of(c.getSource().getServer());
                    if (fold.views.knots.post(c.getSource().getServer(), p.getUUID()) instanceof GlobalPos post && post.dimension() == p.level().dimension() && OldGoat.comes(fold, p, post)) return 1;
                    c.getSource().sendFailure(Component.literal("It's here already, or there's no post, or there aren't perches enough"));
                    return 0;
                }))
                .then(Commands.literal("send").executes(c -> send(c.getSource(), AbyssMap.BINAH))
                        .then(Commands.argument("floor", IntegerArgumentType.integer(0, AbyssMap.MALKUTH)).executes(c -> send(c.getSource(), IntegerArgumentType.getInteger(c, "floor")))))
                .then(Commands.literal("call").executes(c -> call(c.getSource())))
                .then(Commands.literal("ripen").then(Commands.literal("on").executes(c -> ripens(c.getSource(), true))).then(Commands.literal("off").executes(c -> ripens(c.getSource(), false))))
                .then(Commands.literal("horns").then(Commands.argument("shape", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(SHAPES, b)).then(Commands.argument("length", IntegerArgumentType.integer(0, 4)).executes(c -> {
                    int shape = SHAPES.indexOf(StringArgumentType.getString(c, "shape")), length = IntegerArgumentType.getInteger(c, "length");
                    return shape < 0 ? 0 : changes(c.getSource(), g -> {
                        g.family.horns = shape;
                        g.family.own = shape == 0 ? Family.NONE : shape;
                        g.best = new int[] {0, 6, 12, 20, 32}[length];
                    });
                }))))
                .then(Commands.literal("lean").then(Commands.argument("shape", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(SHAPES, b)).executes(c -> {
                    int shape = SHAPES.indexOf(StringArgumentType.getString(c, "shape"));
                    return shape < 0 ? 0 : changes(c.getSource(), g -> {
                        g.family.horns = g.family.own = Family.NONE;
                        g.practised.clear();
                        for (int k = 0; k < GoatRecord.REMEMBERS; k++) g.practised.add(shape == 0 ? k % 4 + 1 : shape);
                    });
                })))
                .then(Commands.literal("comein").executes(c -> changes(c.getSource(), g -> {
                    g.grew = true;
                    g.setHorns();
                })))
                .then(Commands.literal("sure").then(Commands.argument("kind", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(List.of("up", "long", "drop", "twist"), b)).executes(c -> {
                    int kind = named(HopKind.values(), StringArgumentType.getString(c, "kind")).ordinal();
                    return changes(c.getSource(), g -> {
                        if (g.own() != kind) g.family.reach |= 1 << kind;
                        g.tries[kind] = Math.max(g.tries[kind], GoatRecord.SURE_OWN);
                    });
                })))
                .then(Commands.literal("ripe").then(Commands.argument("mark", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(Mark.values()).map(Mark::getSerializedName), b)).then(Commands.argument("stage", IntegerArgumentType.integer(0, 2)).executes(c -> {
                    Mark m = named(Mark.values(), StringArgumentType.getString(c, "mark"));
                    int stage = IntegerArgumentType.getInteger(c, "stage");
                    return changes(c.getSource(), g -> {
                        g.carried.add(m);
                        g.worn.put(m.place, m);
                        g.family.stage.remove(m);
                        int n = 1;
                        do g.family.licks.put(m, n++); while (g.ripeness(m) < stage && n <= 12);
                    });
                }))))
                .then(Commands.literal("bell").executes(c -> {
                    GoatRecord g = nearest(c.getSource()).goat();
                    if (g.family.horns == Family.NONE) g.setHorns();
                    if (g.own() < 1) g.family.own = 1;
                    g.tries[g.own()] = Math.max(g.tries[g.own()], GoatRecord.SURE_OWN);
                    g.best = Math.max(g.best, Fold.BELLED_AT);
                    if (Fold.of(c.getSource().getServer()).bells(c.getSource().getPlayerOrException(), g) != null) return 1;
                    c.getSource().sendFailure(Component.literal("It has the bell already, or it isn't at home at a post"));
                    return 0;
                }))
                .then(Commands.literal("list").executes(c -> list(c.getSource())))
                .then(Commands.literal("wear").then(Commands.argument("mark", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(Mark.values()).map(Mark::getSerializedName), b)).executes(c -> {
                    Mark m = named(Mark.values(), StringArgumentType.getString(c, "mark"));
                    return changes(c.getSource(), g -> {
                        g.carried.add(m);
                        g.worn.put(m.place, m);
                        if (g.lead < 0) g.lead = m.place.ordinal();
                    });
                })))
                .then(Commands.literal("lead").then(Commands.argument("place", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(List.of("horns", "fleece", "legs", "eyes"), b)).executes(c -> {
                    int at = named(Mark.Place.values(), StringArgumentType.getString(c, "place")).ordinal();
                    return changes(c.getSource(), g -> g.lead = at);
                })))
                .then(Commands.literal("act").then(Commands.argument("act", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(Kid.Act.values()).map(a -> a.name().toLowerCase(Locale.ROOT)), b)).executes(c -> {
                    Kid kid = nearest(c.getSource());
                    kid.hold(STAGED);
                    kid.play(named(Kid.Act.values(), StringArgumentType.getString(c, "act")));
                    return 1;
                })))
                .then(Commands.literal("hop").then(Commands.argument("to", BlockPosArgument.blockPos()).executes(c -> hop(c.getSource(), BlockPosArgument.getLoadedBlockPos(c, "to"), 0, -1))
                        .then(Commands.argument("flub", IntegerArgumentType.integer(0, 3)).executes(c -> hop(c.getSource(), BlockPosArgument.getLoadedBlockPos(c, "to"), IntegerArgumentType.getInteger(c, "flub"), -1))
                                .then(Commands.argument("style", IntegerArgumentType.integer(0, GoatRecord.KINDS - 1)).executes(c -> hop(c.getSource(), BlockPosArgument.getLoadedBlockPos(c, "to"), IntegerArgumentType.getInteger(c, "flub"), IntegerArgumentType.getInteger(c, "style")))))))
                .then(Commands.literal("laden").then(Commands.argument("which", IntegerArgumentType.integer(0, 3)).executes(c -> changes(c.getSource(), g -> {
                    g.carried.addAll(java.util.EnumSet.range(Mark.CHOKMAH, Mark.MALKUTH));
                    g.ladenHorns = (IntegerArgumentType.getInteger(c, "which") & 1) != 0;
                    g.ladenEyes = (IntegerArgumentType.getInteger(c, "which") & 2) != 0;
                }))))
                .then(Commands.literal("bead").then(Commands.argument("colour", IntegerArgumentType.integer(-1, 0xFFFFFF)).executes(c -> changes(c.getSource(), g -> g.beads.add(IntegerArgumentType.getInteger(c, "colour"))))))
                .then(Commands.literal("camp").executes(c -> camp(c.getSource())))
                .then(Commands.literal("trick").then(Commands.argument("trick", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(Flourish.values()).map(f -> f.name().toLowerCase(Locale.ROOT)), b)).executes(c -> {
                    Kid kid = nearest(c.getSource());
                    kid.hold(STAGED);
                    return kid.flourishes(named(Flourish.values(), StringArgumentType.getString(c, "trick"))) ? 1 : 0;
                })))
                .then(Commands.literal("teach").then(Commands.argument("trick", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(Flourish.values()).map(f -> f.name().toLowerCase(Locale.ROOT)), b)).executes(c -> {
                    Fold.of(c.getSource().getServer()).learns(c.getSource().getPlayerOrException().getUUID(), named(Flourish.values(), StringArgumentType.getString(c, "trick")));
                    return 1;
                })))
                .then(Commands.literal("free").executes(c -> {
                    nearest(c.getSource()).release(STAGED);
                    return 1;
                }))
                .then(Commands.literal("count").executes(c -> {
                    int n = living(c.getSource().getServer(), null);
                    c.getSource().sendSuccess(() -> Component.literal("Goat bodies in every world: " + n), false);
                    return n;
                }))));
    }

    /** What holds a goat that's told what to do here, until "free". */
    private static final Object STAGED = new Object();
    private static final List<String> SHAPES = List.of("prongs", "spires", "sabres", "curls", "corkscrews");

    private static int ripens(CommandSourceStack source, boolean is) {
        Fold.of(source.getServer()).ripens(is);
        source.sendSuccess(() -> Component.literal(is ? "Marks ripen" : "Marks don't ripen"), true);
        return 1;
    }

    private static final SimpleCommandExceptionType NO_GOAT = new SimpleCommandExceptionType(Component.literal("No goat of yours is near")), NOTHING = new SimpleCommandExceptionType(Component.literal("There's nothing of that name"));

    private static <E extends Enum<E>> E named(E[] all, String name) throws CommandSyntaxException {
        for (E e : all) if (e.name().equalsIgnoreCase(name)) return e;
        throw NOTHING.create();
    }

    /** The one of somebody's goats that these commands are for, counting from one, or nought for the nearest. */
    private static int pick;

    static @org.jspecify.annotations.Nullable Kid picked(ServerPlayer p) {
        Fold fold = Fold.of(p.level().getServer());
        List<GoatRecord> own = fold.of(p.getUUID());
        return pick < 1 || pick > own.size() ? null : Lick.body(fold, own.get(pick - 1).id);
    }

    /** Goat n, tied here if there wasn't one, wearing just these marks. The first of them leads. */
    private static int stage(CommandSourceStack source, int n, String marks) throws CommandSyntaxException {
        ServerPlayer p = source.getPlayerOrException();
        Fold fold = Fold.of(source.getServer());
        while (fold.of(p.getUUID()).size() < n) {
            make(source);
            List<GoatRecord> all = fold.of(p.getUUID());
            if (fold.views.knots.post(source.getServer(), p.getUUID()) instanceof GlobalPos post) all.getLast().post = post;
        }
        GoatRecord g = fold.of(p.getUUID()).get(n - 1);
        g.worn.clear();
        g.lead = -1;
        for (String name : marks.trim().split(" +")) {
            if (name.equals("none")) continue;
            Mark m = named(Mark.values(), name);
            g.carried.add(m);
            g.worn.put(m.place, m);
            if (g.lead < 0) g.lead = m.place.ordinal();
        }
        fold.setDirty();
        if (fold.views.kid(g.id) instanceof Kid kid) kid.refresh();
        pick = n;
        return n;
    }

    /** The nearest body of the caller's own goats. */
    private static Kid nearest(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer p = source.getPlayerOrException();
        if (picked(p) instanceof Kid k) return k;
        return p.level().getEntitiesOfClass(Kid.class, p.getBoundingBox().inflate(64), k -> k.goat() != null && k.goat().owner.equals(p.getUUID())).stream().min(Comparator.comparingDouble(k -> k.distanceToSqr(p))).orElseThrow(NO_GOAT::create);
    }

    private static int changes(CommandSourceStack source, java.util.function.Consumer<GoatRecord> how) throws CommandSyntaxException {
        Kid kid = nearest(source);
        how.accept(kid.goat());
        Fold.of(source.getServer()).setDirty();
        kid.refresh();
        return 1;
    }

    /** To stand on top of the block given. */
    private static int hop(CommandSourceStack source, BlockPos to, int flub, int style) throws CommandSyntaxException {
        Kid kid = nearest(source);
        kid.hold(STAGED);
        if (style < 0 ? kid.hop(to, flub) : kid.hop(to, flub, style)) return 1;
        source.sendFailure(Component.literal("It can't hop there"));
        return 0;
    }

    /** How many bodies there really are, counted in the worlds and not taken from what {@link Views} thinks. All of them, or one goat's. */
    static int living(MinecraftServer server, @org.jspecify.annotations.Nullable UUID goat) {
        int n = 0;
        for (ServerLevel level : server.getAllLevels()) for (Entity e : level.getAllEntities()) if (e instanceof Kid k && k.isAlive() && (goat == null || goat.equals(k.of()))) n++;
        return n;
    }

    private static int make(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer p = source.getPlayerOrException();
        Fold fold = Fold.of(source.getServer());
        GoatRecord g = Fold.blank(p);
        g.name = fold.named(p.getUUID());
        g.post = GlobalPos.of(p.level().dimension(), p.blockPosition());
        fold.add(g);
        source.sendSuccess(() -> Component.literal(g.name + " is at home at " + g.post.pos().toShortString()), false);
        return 1;
    }

    private static int send(CommandSourceStack source, int floor) throws CommandSyntaxException {
        ServerPlayer p = source.getPlayerOrException();
        if (!Floors.CAMPED.contains(floor)) {
            source.sendFailure(Component.literal("There are no camps with a Vigil Lamp on that floor"));
            return 0;
        }
        Fold fold = Fold.of(source.getServer());
        GoatRecord g = fold.of(p.getUUID()).stream().filter(r -> r.home() && r.post != null && r.post.dimension() == p.level().dimension()).min(Comparator.comparingDouble(r -> r.post.pos().distSqr(p.blockPosition()))).orElse(null);
        if (g == null) {
            source.sendFailure(Component.literal("None of your goats is at home in this world"));
            return 0;
        }
        fold.send(g, floor);
        source.sendSuccess(() -> Component.literal(g.name + " has gone down to " + AbyssMap.floorKey(floor)), false);
        return 1;
    }

    /** What an old goat has to go by at the nearest camp, for whoever is laying them out, who's put down beside its lamp. */
    private static int camp(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer p = source.getPlayerOrException();
        ServerLevel level = p.level();
        BlockPos lamp = Floors.lamp(level, p.position(), 96);
        if (lamp == null) {
            source.sendFailure(Component.literal("No lamp near"));
            return 0;
        }
        int near = 0, far = 0, flat = 0, longest = 0;
        for (BlockPos q : BlockPos.betweenClosed(lamp.offset(-Follow.FOLD, -8, -Follow.FOLD), lamp.offset(Follow.FOLD, 8, Follow.FOLD))) {
            if (!Perches.within(q, lamp, Follow.FOLD) || !Perches.perch(level, q, null)) continue;
            if (!Perches.raised(level, q)) flat++;
            else {
                far++;
                if (Perches.within(q, lamp, Follow.CAMP)) near++;
            }
        }
        long began = System.nanoTime();
        for (int n = 3; n <= 16; n++) if (OldGoat.route(level, lamp, n, net.minecraft.util.RandomSource.create(lamp.asLong())) != null) longest = n;
        int a = near, b = far, d = flat, most = longest;
        long took = (System.nanoTime() - began) / 1000000;
        for (BlockPos q : BlockPos.withinManhattan(lamp, 6)) if (Perches.stands(level, q) && q.distManhattan(lamp) > 1) {
            p.teleportTo(q.getX() + 0.5, Hop.top(level, q).y, q.getZ() + 0.5);
            break;
        }
        source.sendSuccess(() -> Component.literal("Camp on floor " + Floors.at(level, p.position()) + " at " + lamp.toShortString() + ": raised within 8: " + a + ", within 12: " + b + ", flat: " + d + ", longest route " + most + ", " + took + " ms"), false);
        return most;
    }

    private static int call(CommandSourceStack source) throws CommandSyntaxException {
        Fold fold = Fold.of(source.getServer());
        List<GoatRecord> away = fold.of(source.getPlayerOrException().getUUID()).stream().filter(g -> !g.home()).toList();
        away.forEach(fold::call);
        source.sendSuccess(() -> Component.literal("Called home: " + away.size()), false);
        return away.size();
    }

    private static int list(CommandSourceStack source) {
        var goats = Fold.of(source.getServer()).goats();
        for (GoatRecord g : goats) source.sendSuccess(() -> Component.literal(g.name + " of " + g.ownerName + ": " + (!g.home() ? "away on " + AbyssMap.floorKey(g.floor) : g.waits != null ? "waiting at " + g.waits.pos().toShortString() : g.post != null ? "home at " + g.post.pos().toShortString() : "with its owner") + ", bodies " + living(source.getServer(), g.id)), false);
        return goats.size();
    }
}
