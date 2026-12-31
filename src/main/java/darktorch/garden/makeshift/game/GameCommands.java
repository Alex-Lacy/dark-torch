package darktorch.garden.makeshift.game;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import java.util.Comparator;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** {@code /darktorch garden_makeshift heads}, {@code stack} and {@code crew <1|2|3>}, for operators: start each of the games now. */
public final class GameCommands {
    private GameCommands() {}

    private static final double NEAR = 24, AHEAD = 5;

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("darktorch").then(Commands.literal("garden_makeshift").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("heads").executes(GameCommands::heads))
                .then(Commands.literal("stack").executes(GameCommands::stack))
                .then(Commands.literal("crew").then(Commands.argument("which", IntegerArgumentType.integer(1, Crew.CREWS)).executes(GameCommands::crew)))));
    }

    private static List<Makeshift> near(CommandContext<CommandSourceStack> c) {
        return c.getSource().getLevel().getEntitiesOfClass(Makeshift.class, AABB.ofSize(c.getSource().getPosition(), NEAR * 2, NEAR * 2, NEAR * 2));
    }

    /** The nearest makeshift that isn't up to something starts a game with whoever asked. */
    private static int heads(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        var m = near(c).stream().filter(o -> !Heads.playing(o) && Stack.of(o) == null && !o.notes.containsKey("crew")).min(Comparator.comparingDouble(o -> o.distanceToSqr(p)));
        m.ifPresent(o -> o.notes.put(Heads.NOW, p.getUUID()));
        return m.isPresent() ? 1 : 0;
    }

    /** Every Ladder about starts up onto the others now. */
    private static int stack(CommandContext<CommandSourceStack> c) {
        List<Makeshift> all = near(c).stream().filter(m -> m.mark() == Mark.LADDER && !m.notes.containsKey("crew")).toList();
        for (Makeshift m : all) {
            m.notes.put(Climb.NOW, true);
            m.notes.remove(Stack.NEXT);
            m.notes.remove(Climb.PERCHED);
        }
        return all.size();
    }

    private static int crew(CommandContext<CommandSourceStack> c) {
        Vec3 ahead = Vec3.directionFromRotation(0, c.getSource().getRotation().y).scale(AHEAD);
        return Crew.call(c.getSource().getLevel(), IntegerArgumentType.getInteger(c, "which"), c.getSource().getPosition().add(ahead), c.getSource().getRotation().y + 180).members.size();
    }
}
