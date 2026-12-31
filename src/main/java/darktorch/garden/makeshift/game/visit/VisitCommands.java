package darktorch.garden.makeshift.game.visit;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.game.Crew;
import darktorch.garden.makeshift.game.Heads;
import java.util.Comparator;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * {@code /darktorch garden_makeshift visit <crew> [how many]}, {@code visit leave}, {@code visit gone}, {@code visit tally} and {@code toss}, for
 * operators: some of a crew come to see you now, or go; what you have won off them; and the two nearest who can start tossing a head about.
 */
final class VisitCommands {
    private VisitCommands() {}

    private static final double NEAR = 24;

    static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("darktorch").then(Commands.literal("garden_makeshift").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("toss").executes(VisitCommands::toss))
                .then(Commands.literal("visit")
                        .then(Commands.literal("leave").executes(c -> ends(c, false)))
                        .then(Commands.literal("gone").executes(c -> ends(c, true)))
                        .then(Commands.literal("tally").executes(VisitCommands::tally))
                        .then(Commands.argument("crew", IntegerArgumentType.integer(1, Crew.CREWS)).executes(c -> visit(c, 3))
                                .then(Commands.argument("many", IntegerArgumentType.integer(1, 3)).executes(c -> visit(c, IntegerArgumentType.getInteger(c, "many"))))))));
    }

    private static int visit(CommandContext<CommandSourceStack> c, int many) throws CommandSyntaxException {
        Visit v = Visit.begin(c.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(c, "crew"), many);
        return v == null ? 0 : v.members.size();
    }

    private static int ends(CommandContext<CommandSourceStack> c, boolean now) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Visit v = Visit.of(p);
        if (v == null) return 0;
        int n = v.members.size();
        if (now) Visit.over(p);
        else v.leave();
        return n;
    }

    private static int tally(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        c.getSource().sendSuccess(() -> Component.literal(Visits.won(p) + ", " + Visits.longestRally(p)), false);
        return Visits.won(p);
    }

    /** Everyone else gets on with what they were doing. */
    private static int toss(CommandContext<CommandSourceStack> c) {
        List<Makeshift> all = c.getSource().getLevel().getEntitiesOfClass(Makeshift.class, AABB.ofSize(c.getSource().getPosition(), NEAR * 2, NEAR * 2, NEAR * 2));
        var m = all.stream().sorted(Comparator.comparingDouble(o -> o.distanceToSqr(c.getSource().getPosition()))).filter(o -> Heads.partner(o, true) != null).findFirst();
        m.ifPresent(Heads::tossSoon);
        return m.isPresent() ? 1 : 0;
    }
}
