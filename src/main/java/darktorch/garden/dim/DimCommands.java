package darktorch.garden.dim;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import darktorch.DarkTorchMod;
import java.util.Arrays;
import java.util.Locale;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.jspecify.annotations.Nullable;

/**
 * {@code /darktorch garden_dim …} (the Dark Room spec, section 15): sets up a household by hand, so that films can be
 * staged. Those need permission level 2; {@code page},
 * {@code trust} and {@code untrust} are for everyone.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class DimCommands {
    private DimCommands() {}

    private interface Act {
        /** What it did, or null with nothing said. */
        String run(ServerPlayer p, ServerLevel level, Roost roost, Household h) throws CommandSyntaxException;
    }

    /** First of all, so that what anyone may use here isn't shut behind the staging commands' permission. */
    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.HIGHEST)
    static void onRegister(RegisterCommandsEvent event) {
        var kind = Commands.argument("kind", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(Kind.values()).map(k -> k.name().toLowerCase(Locale.ROOT)), b));
        event.getDispatcher().register(Commands.literal("darktorch").then(Commands.literal("garden_dim")
                .then(Commands.literal("page").executes(c -> {
                    PageNet.open(c.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("trust").then(Commands.argument("player", GameProfileArgument.gameProfile()).executes(c -> trust(c, true))))
                .then(Commands.literal("untrust").then(Commands.argument("player", GameProfileArgument.gameProfile()).executes(c -> trust(c, false))))
                // DimStage fills this one in.
                .then(staging("stage"))
                .then(staging("give").then(kind
                        .executes(c -> run(c, (p, l, r, h) -> give(c, l, r, h, null)))
                        .then(Commands.argument("stage", IntegerArgumentType.integer(-2, 2)).executes(c -> run(c, (p, l, r, h) -> give(c, l, r, h, IntegerArgumentType.getInteger(c, "stage")))))))
                .then(staging("lean").then(Commands.argument("n", IntegerArgumentType.integer(-Resident.LEAN_LIMIT, Resident.LEAN_LIMIT)).executes(c -> run(c, (p, l, r, h) -> {
                    if (h.yours() == null) return "You have no Dim of your own yet.";
                    h.yours().lean(IntegerArgumentType.getInteger(c, "n"));
                    return "Lean " + h.yours().lean() + ", stage " + h.yours().stage();
                }))))
                .then(staging("belly").then(Commands.argument("kind", StringArgumentType.word()).then(Commands.argument("rgb", StringArgumentType.word()).executes(c -> run(c, (p, l, r, h) -> {
                    Kind k = kind(c);
                    Resident d = k == null ? null : h.get(k);
                    if (d == null) return "None of that kind lives with you.";
                    try {
                        d.belly(Integer.parseInt(StringArgumentType.getString(c, "rgb"), 16));
                    } catch (NumberFormatException e) {
                        return "A colour is six hex digits, such as 2848d8.";
                    }
                    return k.name() + "'s belly is " + StringArgumentType.getString(c, "rgb");
                })))))
                .then(staging("spark").then(Commands.argument("floor", IntegerArgumentType.integer(0, Sparks.COUNT - 1)).executes(c -> run(c, (p, l, r, h) -> {
                    if (h.yours() == null) return "You have no Dim of your own yet.";
                    Sparks.keep(h.yours(), h.yours().sparks ^ 1 << IntegerArgumentType.getInteger(c, "floor"));
                    return "Your Dim has " + Integer.bitCount(h.yours().sparks) + " sparks.";
                }))))
                // What raising brings (section 17), for films and for the art.
                .then(staging("knack").then(Commands.argument("which", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(KNACKS, b)).then(Commands.argument("points", IntegerArgumentType.integer(0, 63)).executes(c -> run(c, (p, l, r, h) -> {
                    int k = KNACKS.indexOf(StringArgumentType.getString(c, "which"));
                    Resident d = h.yours();
                    if (d == null || k < 0) return d == null ? NONE : "A knack is one of " + String.join(", ", KNACKS) + ".";
                    d.knacks[k] = IntegerArgumentType.getInteger(c, "points");
                    d.raised[k] = Arrays.stream(d.raised).max().getAsInt() + 1;
                    d.wears();
                    Growing.refresh(h);
                    return KNACKS.get(k) + " " + d.knacks[k] + ", " + d.points() + " of " + Knacks.cap(d.lives) + " in all.";
                })))))
                .then(staging("lives").then(Commands.argument("n", IntegerArgumentType.integer(0, 12)).executes(c -> run(c, (p, l, r, h) -> {
                    int n = IntegerArgumentType.getInteger(c, "n");
                    Resident d = h.yours();
                    if (d == null) return NONE;
                    d.lives = n;
                    d.streak = n == 0 ? 0 : Growing.COLOURS[0];
                    d.wears();
                    Growing.refresh(h);
                    return n + " lives before it; it holds " + Knacks.cap(n) + ", " + Knacks.single(n) + " in one.";
                }))))
                .then(staging("bond").then(Commands.argument("n", IntegerArgumentType.integer(-Bond.LIMIT, Bond.LIMIT)).executes(c -> run(c, (p, l, r, h) -> {
                    int n = IntegerArgumentType.getInteger(c, "n");
                    Resident d = h.yours();
                    if (d == null) return NONE;
                    d.bond = n;
                    d.wears();
                    Growing.refresh(h);
                    return "Bond " + n + (Bond.near(d) ? ", Near." : Bond.apart(d) ? ", Apart." : ".");
                }))))
                .then(staging("firsts").then(Commands.argument("bits", IntegerArgumentType.integer(0, 127)).executes(c -> run(c, (p, l, r, h) -> {
                    int n = IntegerArgumentType.getInteger(c, "bits");
                    Resident d = h.yours();
                    if (d == null) return NONE;
                    d.firsts = n;
                    d.grown = 0;
                    d.wears();
                    Growing.refresh(h);
                    return Growing.ready(d) ? "It grows up at your next torch show." : "Its firsts are " + Firsts.list(d);
                }))))
                .then(staging("pennants").then(Commands.argument("bits", IntegerArgumentType.integer(0, 63)).executes(c -> run(c, (p, l, r, h) -> {
                    int n = IntegerArgumentType.getInteger(c, "bits");
                    Resident d = h.yours();
                    if (d == null) return NONE;
                    h.pennants = d.beat = n;
                    for (Nook at : r.nooksOf(h.owner)) at.flagged.clear();
                    return Integer.bitCount(n) + " pennants. They hang on any note block of yours within a moment.";
                }))))
                .then(staging("run").then(Commands.argument("caller", IntegerArgumentType.integer(0, 5)).executes(c -> run(c, (p, l, r, h) -> {
                    int n = IntegerArgumentType.getInteger(c, "caller");
                    Resident d = h.yours();
                    if (d == null) return NONE;
                    return d.nook() != null && Run.stage(p, l, d.nook(), n) ? "They line up." : "A Run needs your own Dim at home in a window with a note block at one end and four more cells with room to pass.";
                }))))
                .then(staging("ask").then(Commands.argument("what", IntegerArgumentType.integer(0, 5)).executes(c -> run(c, (p, l, r, h) -> {
                    int n = IntegerArgumentType.getInteger(c, "what");
                    Resident d = h.yours();
                    if (d == null) return NONE;
                    if (d.nook() == null || d.body() == null) return "Your Dim isn't in a window near you.";
                    Bond.asks(l, d.nook(), h, d, n);
                    return "It asks.";
                }))))
                .then(staging("grown").then(Commands.literal("young").executes(c -> run(c, (p, l, r, h) -> {
                    if (h.yours() == null) return NONE;
                    h.yours().grown = 0;
                    h.yours().elder = false;
                    h.yours().wears();
                    Growing.refresh(h);
                    return "It is young again.";
                }))).then(Commands.literal("now").executes(c -> run(c, (p, l, r, h) -> {
                    if (h.yours() == null) return NONE;
                    Growing.up(l, h, h.yours());
                    return "It grows up.";
                }))).then(look(false)))
                .then(staging("elder").then(look(true)))
                .then(staging("pass").executes(c -> run(c, (p, l, r, h) -> {
                    Resident d = h.yours();
                    if (d == null || d.nook() == null || d.at() == null) return NONE;
                    if (d.grown == 0) d.grown = Dim.grown(Dim.LEAPER, Dim.WARM, 0);
                    if (d.beat == 0) h.pennants |= d.beat = 1;
                    int[] had = d.knacks.clone();
                    // Only what it could have earned is passed on.
                    for (int i = 0; d.points() < Knacks.cap(d.lives); i++) if (d.knacks[i % 4] < Knacks.single(d.lives)) d.knacks[i % 4]++;
                    d.wears();
                    return "It is ready to pass its flame on" + (Arrays.equals(had, d.knacks) ? "" : ", its knacks filled to " + Arrays.toString(d.knacks)) + ". Set a candle beside it, and hold an empty hand on the candle's pane.";
                })))
                .then(staging("lesson").executes(c -> run(c, (p, l, r, h) -> {
                    Nook n = nearest(l, r, p);
                    if (n == null) return "No live window of yours here.";
                    n.lessonAt = n.playAt = 1;
                    return n.lectern == null ? "No lectern stands in it." : "Whatever the School here has to teach or to play begins within a moment.";
                })))
                .then(staging("clear").executes(c -> run(c, (p, l, r, h) -> {
                    Nooks.empty(l, r, p.getUUID());
                    return "Your household is empty. Lures still standing will draw their kinds again.";
                })))
                .then(staging("tag").then(Commands.literal("start").executes(c -> run(c, (p, l, r, h) -> {
                    Resident d = h.yours();
                    return d != null && d.nook() != null && Tag.start(l, d.nook(), p) ? "Tag has begun." : "Tag needs your own Dim at home with three empty dark cells it can reach.";
                }))))
                .then(staging("seek").executes(c -> run(c, (p, l, r, h) -> {
                    Resident d = h.yours();
                    return d != null && d.nook() != null && Seek.start(l, d.nook(), p) ? "Seek has begun." : "Seek needs your own Dim at home with three empty dark cells it can reach.";
                })))
                .then(staging("heap").executes(c -> run(c, (p, l, r, h) -> {
                    Nook n = nearest(l, r, p);
                    return n != null && Heap.begin(l, n, h) ? "They are heaping up. Any touch wakes them." : "A heap needs eight residents in a live window with three empty dark cells side by side.";
                })))
                .then(staging("first_night").executes(c -> run(c, (p, l, r, h) -> {
                    if (h.size() > 0 || !r.nooksOf(p.getUUID()).isEmpty()) return "Only for somebody with no Dim and no window yet.";
                    FirstNight.ends(l, p.getUUID());
                    h.gifted = false;
                    FirstNight.tick(p, true);
                    return r.meetings.containsKey(p.getUUID()) ? "Somebody is at the edge of the light." : "Stand near a torch, a lantern or a campfire, looking at floor where its light is fading.";
                })))
                .then(staging("lantern").executes(c -> run(c, (p, l, r, h) -> {
                    Resident d = h.yours();
                    if (d == null || d.nook() == null || !Lantern.enters(p, l, d.nook(), d.at(), p.getMainHandItem())) return "Hold a dark lantern, with your own Dim in its window.";
                    return "Your Dim is in the lantern.";
                })))
                .then(staging("show").executes(c -> run(c, (p, l, r, h) -> {
                    Nook n = nearest(l, r, p);
                    return n != null && Show.begin(l, r, n, p.blockPosition(), p.getUUID()) ? "The show has begun." : "No live window of yours with anyone in it here.";
                })))));
    }

    private static final String NONE = "You have no Dim of your own yet.";
    private static final java.util.List<String> KNACKS = java.util.List.of("spring", "glow", "slip", "thirst");
    private static final java.util.List<String> BODIES = java.util.List.of("leaper", "beacon", "cowl", "cask", "flicker", "geyser", "lighthouse", "corona"), FLAMES = java.util.List.of("warm", "cold", "strange"), BEARINGS = java.util.List.of("neither", "near", "apart");

    /** {@code <body> <flame> <bearing>}: that look for your own Dim, or for a new elder of its line. */
    private static com.mojang.brigadier.builder.RequiredArgumentBuilder<CommandSourceStack, String> look(boolean elder) {
        return Commands.argument("body", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(BODIES, b)).then(Commands.argument("flame", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(FLAMES, b))
                .then(Commands.argument("bearing", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(BEARINGS, b)).executes(c -> run(c, (p, l, r, h) -> {
                    int body = BODIES.indexOf(StringArgumentType.getString(c, "body")), flame = FLAMES.indexOf(StringArgumentType.getString(c, "flame")), bearing = BEARINGS.indexOf(StringArgumentType.getString(c, "bearing"));
                    Resident d = h.yours();
                    if (d == null) return NONE;
                    if (body < 0 || flame < 0 || bearing < 0) return "A body is one of " + String.join(", ", BODIES) + "; a flame " + String.join(", ", FLAMES) + "; a bearing " + String.join(", ", BEARINGS) + ".";
                    int look = Dim.grown(Dim.LEAPER + body, flame + 1, bearing);
                    if (!elder) {
                        d.grown = look;
                        d.wears();
                        Growing.refresh(h);
                        return "Your Dim is a " + BODIES.get(body) + ".";
                    }
                    Resident old = new Resident(Kind.STUB);
                    old.grown = look;
                    old.elder = true;
                    old.lives = (int) h.each().stream().filter(o -> o.elder).count();
                    d.lives = Math.max(d.lives, old.lives + 1);
                    d.wears();
                    old.knacks[body % 4] = Knacks.SINGLE;
                    h.add(old);
                    Nook n = nearest(l, r, p);
                    if (n != null) {
                        var cell = Arrivals.free(n, h, n.pane(n.cells().getFirst()));
                        if (cell != null) Nooks.moveIn(old, n, cell);
                    }
                    Nooks.seat(l, r, h);
                    if (old.nook != null && old.body() == null && Nooks.watched(l, old.nook)) Nooks.show(l, old);
                    Growing.refresh(h);
                    return "An elder " + BODIES.get(body) + (old.nook == null ? " is in the record; no window of yours has room." : " lives with you.");
                }))));
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> staging(String name) {
        return Commands.literal(name).requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS));
    }

    private static int run(CommandContext<CommandSourceStack> c, Act act) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Roost roost = Roost.of(p.level().getServer());
        String said = act.run(p, p.level(), roost, roost.household(p.getUUID()));
        roost.setDirty();
        c.getSource().sendSuccess(() -> Component.literal(said), false);
        return 1;
    }

    /** Lets somebody feed, put in, take out and break in every nook of the caller's, or stops that. */
    private static int trust(CommandContext<CommandSourceStack> c, boolean trusted) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Roost roost = Roost.of(p.level().getServer());
        var friends = roost.household(p.getUUID()).trusted;
        int n = 0;
        for (var who : GameProfileArgument.getGameProfiles(c, "player")) {
            if (who.id().equals(p.getUUID())) continue;
            if (trusted ? friends.add(who.id()) : friends.remove(who.id())) n++;
            c.getSource().sendSuccess(() -> Component.translatable("commands.darktorch.garden_dim." + (trusted ? "trust" : "untrust"), who.name()), false);
        }
        roost.setDirty();
        return n;
    }

    private static @Nullable Kind kind(CommandContext<CommandSourceStack> c) {
        try {
            return Kind.valueOf(StringArgumentType.getString(c, "kind").toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static @Nullable Nook nearest(ServerLevel level, Roost roost, ServerPlayer p) {
        Nook best = null;
        for (Nook n : roost.nooksOf(p.getUUID()))
            if (n.level == level.dimension() && n.live() && (best == null || n.distance(p.position()) < best.distance(p.position()))) best = n;
        return best;
    }

    /** Adds a resident to the caller's household, seated in their nearest live nook if it has room. */
    private static String give(CommandContext<CommandSourceStack> c, ServerLevel level, Roost roost, Household h, @Nullable Integer stage) {
        Kind k = kind(c);
        if (k == null) return "No such kind.";
        Nook n = nearest(level, roost, c.getSource().getPlayer());
        Nook.Outline waiting = Arrivals.outline(roost, h, k);
        if (waiting != null) for (Nook at : roost.nooksOf(h.owner)) if (at.outlines.remove(waiting) && waiting.body() != null) waiting.body.discard();
        Resident r = h.join(k);
        if (stage != null) {
            if (k == Kind.STUB) r.lean(new int[]{-5, -2, 0, 2, 5}[stage + 2]);
            else {
                r.build = Build.of(stage);
                if (r.body() != null) r.body.stage(r.stage());
            }
        }
        if (r.out != Resident.Out.HOME) return "Your Dim is out with you.";
        if (n != null && r.nook == null) {
            var cell = Arrivals.free(n, h, n.pane(n.cells().getFirst()));
            if (cell != null) Nooks.moveIn(r, n, cell);
        }
        Nooks.seat(level, roost, h);
        if (r.nook != null && r.nook == n && r.body() == null && Nooks.watched(level, n)) Nooks.opensEyes(level, Nooks.show(level, r), Arrivals.EYES_TICKS);
        return k.name() + (r.nook == null ? " is in the record; no window of yours has room." : " lives with you now.");
    }
}
