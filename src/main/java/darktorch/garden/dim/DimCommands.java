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
                .then(staging("clear").executes(c -> run(c, (p, l, r, h) -> {
                    Nooks.empty(l, r, p.getUUID());
                    return "Your household is empty. Lures still standing will draw their kinds again.";
                })))
                .then(staging("tag").then(Commands.literal("start").executes(c -> run(c, (p, l, r, h) -> {
                    Resident d = h.yours();
                    return d != null && d.nook() != null && Tag.start(l, d.nook(), p) ? "Tag has begun." : "Tag needs the page to have been opened once (/darktorch garden_dim page), and your own Dim at home with three empty dark cells it can reach.";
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
                    if (!Nooks.mayFlare(l, p.getUUID())) return "Open the page once first: /darktorch garden_dim page";
                    return n != null && Show.begin(l, r, n, p.blockPosition()) ? "The show has begun." : "No live window of yours with anyone in it here.";
                })))));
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
