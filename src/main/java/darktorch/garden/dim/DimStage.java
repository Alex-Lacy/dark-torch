package darktorch.garden.dim;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import darktorch.DarkTorchMod;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * Puts Dims in any look by hand, for films and for checking the art (the Dark Room spec, sections 2, 8, 9 and 10). It only sets what the server
 * would set, for operators, and changes no record.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
public final class DimStage {
    private DimStage() {}

    private interface Does {
        void to(Dim dim, CommandContext<CommandSourceStack> c) throws CommandSyntaxException;
    }

    @SubscribeEvent
    static void commands(RegisterCommandsEvent event) {
        var who = Commands.argument("who", EntityArgument.entities());
        who.then(one("kind", "name", StringArgumentType.word(), (d, c) -> d.kind(Kind.valueOf(text(c, "name").toUpperCase(java.util.Locale.ROOT)))));
        who.then(one("stage", "stage", IntegerArgumentType.integer(-2, 2), (d, c) -> d.stage(number(c, "stage"))));
        who.then(one("belly", "colour", StringArgumentType.word(), (d, c) -> d.belly(colour(c))));
        who.then(one("tuft", "colour", StringArgumentType.word(), (d, c) -> d.tuft(colour(c))));
        who.then(one("flags", "bits", IntegerArgumentType.integer(0), (d, c) -> d.flags(number(c, "bits"))));
        who.then(one("sparks", "bits", IntegerArgumentType.integer(0), (d, c) -> d.sparks(number(c, "bits"))));
        who.then(one("pattern", "number", IntegerArgumentType.integer(0), (d, c) -> d.pattern(number(c, "number"))));
        who.then(one("bright", "much", FloatArgumentType.floatArg(0, 4), (d, c) -> d.bright(FloatArgumentType.getFloat(c, "much"))));
        who.then(one("flare", "ticks", IntegerArgumentType.integer(0), (d, c) -> d.flare(number(c, "ticks"))));
        // Section 17: its four knacks, the lives before it, its elder's colour, its bond, and the body it has grown or would grow, with its flame and its bearing.
        who.then(one("lives", "many", IntegerArgumentType.integer(0, 9), (d, c) -> d.lives(number(c, "many"))));
        who.then(one("streak", "colour", StringArgumentType.word(), (d, c) -> d.streak(colour(c))));
        who.then(one("bond", "steps", IntegerArgumentType.integer(-7, 7), (d, c) -> d.bond(number(c, "steps"))));
        who.then(Commands.literal("knacks").then(Commands.argument("spring", IntegerArgumentType.integer(0, 40)).then(Commands.argument("glow", IntegerArgumentType.integer(0, 40))
                .then(Commands.argument("slip", IntegerArgumentType.integer(0, 40)).then(Commands.argument("thirst", IntegerArgumentType.integer(0, 40))
                        .executes(c -> each(c, (d, q) -> d.knacks(number(q, "spring"), number(q, "glow"), number(q, "slip"), number(q, "thirst")))))))));
        who.then(look("grown", (d, c) -> d.grown(look(c))));
        who.then(look("shadow", (d, c) -> d.shadow(look(c))));
        // The change itself: dark, and then somebody else.
        who.then(look("grow_up", (d, c) -> {
            d.act(Dim.GROW_UP, look(c));
            int to = look(c);
            Nooks.later((net.minecraft.server.level.ServerLevel) d.level(), Growing.TURNS, () -> d.grown(to));
        }));
        // Which caller it is, 0 to 5, in that caller's colours.
        who.then(one("caller", "which", IntegerArgumentType.integer(0, 5), (d, c) -> {
            int which = number(c, "which"), look[] = Callers.LOOKS[which];
            d.tuft(look[0]);
            d.belly(look[1]);
            d.stage(look[2]);
            d.flags(Dim.CALLER | which * Dim.CALLER_IS);
        }));
        // Bits by name: outline, asleep, eyes, guest, yours, loose, hiding, elder.
        who.then(Commands.literal("is").then(Commands.argument("flag", StringArgumentType.word()).executes(c -> each(c, (d, q) -> d.set(flag(q), true)))
                .then(Commands.literal("off").executes(c -> each(c, (d, q) -> d.set(flag(q), false))))));
        who.then(one("front", "way", IntegerArgumentType.integer(0, 3), (d, c) -> d.front(net.minecraft.core.Direction.from2DDataValue(number(c, "way")))));
        // A Dim that belongs to somebody who has never met this player, and one that belongs to nobody again.
        who.then(Commands.literal("stranger").executes(c -> each(c, (d, q) -> {
            d.owner(STRANGER);
            DimNet.strangers.add(STRANGER);
        })).then(Commands.literal("off").executes(c -> each(c, (d, q) -> d.owner(null)))));
        who.then(Commands.literal("fill").executes(c -> each(c, (d, q) -> {
            d.fill();
            d.set(Dim.OUTLINE, false);
        })));
        who.then(Commands.literal("act").then(Commands.argument("act", IntegerArgumentType.integer(0)).executes(c -> each(c, (d, q) -> d.act(number(q, "act"), 0)))
                .then(Commands.argument("arg", IntegerArgumentType.integer()).executes(c -> each(c, (d, q) -> d.act(number(q, "act"), number(q, "arg")))))));
        who.then(Commands.literal("hop").then(Commands.argument("x", IntegerArgumentType.integer()).then(Commands.argument("y", IntegerArgumentType.integer())
                .then(Commands.argument("z", IntegerArgumentType.integer()).executes(c -> each(c, (d, q) -> hop(d, q, 9)))
                        .then(Commands.argument("ticks", IntegerArgumentType.integer(1)).executes(c -> each(c, (d, q) -> hop(d, q, number(q, "ticks")))))))));
        who.then(Commands.literal("look").then(Commands.literal("player").executes(c -> each(c, (d, q) -> d.lookAtPlayer()))).then(Commands.literal("ahead").executes(c -> each(c, (d, q) -> d.lookAhead())))
                .then(Commands.literal("at").then(Commands.argument("spot", BlockPosArgument.blockPos()).executes(c -> each(c, (d, q) -> d.lookAt(BlockPosArgument.getBlockPos(q, "spot")))))));

        var arg = Commands.argument("arg", IntegerArgumentType.integer()).executes(c -> fx(c, number(c, "arg")));
        var to = Commands.literal("to").then(Commands.argument("dim", EntityArgument.entity()).executes(c -> fx(c, EntityArgument.getEntity(c, "dim").getId())));
        // Which effect, the pane, its side as a number (south 0, west 1, north 2, east 3), where on it, a colour, and a number or a Dim.
        var fx = Commands.literal("fx").then(Commands.argument("effect", IntegerArgumentType.integer(0, 10)).then(Commands.argument("pane", BlockPosArgument.blockPos())
                .then(Commands.argument("face", IntegerArgumentType.integer(0, 3)).then(Commands.argument("u", FloatArgumentType.floatArg(0, 1)).then(Commands.argument("v", FloatArgumentType.floatArg(0, 1))
                        .then(Commands.argument("colour", StringArgumentType.word()).then(arg).then(to)))))));
        event.getDispatcher().register(Commands.literal("darktorch").then(Commands.literal("garden_dim").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("stage").then(who).then(fx).then(carry()))));
    }

    private static final java.util.UUID STRANGER = new java.util.UUID(0xDA7C, 1);

    /** A Dim in the dark lantern you hold: its kind, stage and belly, or off. Only in a world of your own, since it is set for this game's own client. */
    private static ArgumentBuilder<CommandSourceStack, ?> carry() {
        return Commands.literal("carry").then(Commands.literal("off").executes(c -> {
            DimNet.carried = null;
            return 1;
        })).then(Commands.argument("kind", StringArgumentType.word()).then(Commands.argument("stage", IntegerArgumentType.integer(-2, 2)).then(Commands.argument("colour", StringArgumentType.word()).executes(c -> {
            DimNet.carried = new int[] {Kind.valueOf(text(c, "kind").toUpperCase(java.util.Locale.ROOT)).ordinal(), number(c, "stage"), colour(c), 0};
            return 1;
        }))));
    }

    private static final java.util.List<String> BODIES = java.util.List.of("young", "leaper", "beacon", "cowl", "cask", "flicker", "geyser", "lighthouse", "corona"),
            FLAMES = java.util.List.of("none", "warm", "cold", "strange"), BEARINGS = java.util.List.of("neither", "near", "apart");

    /** A body, a flame and a bearing, by name. */
    private static ArgumentBuilder<CommandSourceStack, ?> look(String what, Does does) {
        return Commands.literal(what).then(Commands.argument("body", StringArgumentType.word()).suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(BODIES, b))
                .then(Commands.argument("flame", StringArgumentType.word()).suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(FLAMES, b)).executes(c -> each(c, does))
                        .then(Commands.argument("bearing", StringArgumentType.word()).suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(BEARINGS, b)).executes(c -> each(c, does)))));
    }

    private static int look(CommandContext<CommandSourceStack> c) {
        int bearing = 0;
        for (var n : c.getNodes()) if (n.getNode().getName().equals("bearing")) bearing = Math.max(0, BEARINGS.indexOf(text(c, "bearing")));
        return Dim.grown(Math.max(0, BODIES.indexOf(text(c, "body"))), Math.max(0, FLAMES.indexOf(text(c, "flame"))), bearing);
    }

    private static int flag(CommandContext<CommandSourceStack> c) {
        return switch (text(c, "flag")) {
            case "outline" -> Dim.OUTLINE;
            case "asleep" -> Dim.ASLEEP;
            case "eyes" -> Dim.EYES_ONLY;
            case "guest" -> Dim.GUEST;
            case "yours" -> Dim.YOURS;
            case "loose" -> Dim.LOOSE;
            case "hiding" -> Dim.HIDING;
            case "elder" -> Dim.ELDER;
            default -> 0;
        };
    }

    private static ArgumentBuilder<CommandSourceStack, ?> one(String what, String name, ArgumentType<?> type, Does does) {
        return Commands.literal(what).then(Commands.argument(name, type).executes(c -> each(c, does)));
    }

    private static int each(CommandContext<CommandSourceStack> c, Does does) throws CommandSyntaxException {
        int n = 0;
        for (var e : EntityArgument.getEntities(c, "who"))
            if (e instanceof Dim d) {
                does.to(d, c);
                n++;
            }
        return n;
    }

    private static void hop(Dim d, CommandContext<CommandSourceStack> c, int ticks) {
        // One that was summoned hasn't been told its cell.
        if (d.to().equals(BlockPos.ZERO)) d.seat(d.blockPosition());
        BlockPos at = d.to();
        d.hop(at.offset(number(c, "x"), number(c, "y"), number(c, "z")), ticks);
    }

    private static int fx(CommandContext<CommandSourceStack> c, int arg) throws CommandSyntaxException {
        DimNet.show(c.getSource().getLevel(), new DimNet.Fx(number(c, "effect"), BlockPosArgument.getBlockPos(c, "pane"), number(c, "face"),
                FloatArgumentType.getFloat(c, "u"), FloatArgumentType.getFloat(c, "v"), colour(c), arg));
        return 1;
    }

    private static int number(CommandContext<CommandSourceStack> c, String name) {
        return IntegerArgumentType.getInteger(c, name);
    }

    private static String text(CommandContext<CommandSourceStack> c, String name) {
        return StringArgumentType.getString(c, name);
    }

    /** Six hex digits, as FFA028. */
    private static int colour(CommandContext<CommandSourceStack> c) {
        return Integer.parseInt(text(c, "colour"), 16);
    }
}
