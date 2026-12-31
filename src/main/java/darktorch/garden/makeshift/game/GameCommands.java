package darktorch.garden.makeshift.game;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import java.util.Comparator;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * For operators, under {@code /darktorch garden_makeshift}: {@code heads}, {@code stack} and {@code crew <1 to 6>} start each of the games now, and {@code crew
 * away} sends them all off again. {@code twelve} puts down twelve who will climb each other, {@code topple} brings down whatever stands nearest,
 * {@code onto} tries one kind of feet on one kind of belly, {@code point} has one point, and {@code place <1 to 6>} says where a crew is at home, or makes it here.
 */
public final class GameCommands {
    private GameCommands() {}

    private static final double NEAR = 24, AHEAD = 5;

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("darktorch").then(Commands.literal("garden_makeshift").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("heads").executes(GameCommands::heads))
                .then(Commands.literal("stack").executes(GameCommands::stack))
                .then(Commands.literal("crew").then(Commands.literal("away").executes(GameCommands::away)).then(Commands.argument("which", IntegerArgumentType.integer(1, Crew.CREWS)).executes(GameCommands::crew)))
                .then(Commands.literal("twelve").then(Commands.literal("kingdom").executes(c -> twelve(c, Twelve.KINGDOM, true))).then(Commands.literal("overworld").executes(c -> twelve(c, Twelve.OVERWORLD, true)))
                        .then(Commands.literal("strangers").executes(c -> twelve(c, Twelve.OVERWORLD, false))))
                .then(Commands.literal("topple").executes(GameCommands::topple))
                .then(Commands.literal("onto").then(Commands.argument("belly", BlockStateArgument.block(event.getBuildContext())).then(Commands.argument("feet", BlockStateArgument.block(event.getBuildContext()))
                        .executes(c -> onto(c, false)).then(Commands.literal("friends").executes(c -> onto(c, true))))))
                .then(Commands.literal("point").executes(c -> Points.point(c.getSource().getPlayerOrException()) == null ? 0 : 1))
                .then(Commands.literal("place").then(Commands.argument("which", IntegerArgumentType.integer(1, Crew.CREWS)).executes(GameCommands::place)
                        .then(Commands.literal("here").executes(GameCommands::placeHere))
                        .then(Commands.literal("forget").executes(c -> {
                            Places.forget(c.getSource().getServer(), IntegerArgumentType.getInteger(c, "which"));
                            return 1;
                        }))))));
    }

    private static List<Makeshift> near(CommandContext<CommandSourceStack> c) {
        return c.getSource().getLevel().getEntitiesOfClass(Makeshift.class, AABB.ofSize(c.getSource().getPosition(), NEAR * 2, NEAR * 2, NEAR * 2));
    }

    /** The nearest makeshift that isn't up to something starts a game with whoever asked. */
    private static int heads(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        var m = near(c).stream().filter(o -> !Heads.playing(o) && Stack.of(o) == null && !Crew.member(o)).min(Comparator.comparingDouble(o -> o.distanceToSqr(p)));
        m.ifPresent(o -> o.notes.put(Heads.NOW, p.getUUID()));
        return m.isPresent() ? 1 : 0;
    }

    /** Every Ladder about starts up onto the others now. */
    private static int stack(CommandContext<CommandSourceStack> c) {
        List<Makeshift> all = near(c).stream().filter(m -> m.mark() == Mark.LADDER && !Crew.member(m)).toList();
        for (Makeshift m : all) {
            m.notes.put(Climb.NOW, true);
            m.notes.remove(Stack.NEXT);
            m.notes.remove(Climb.PERCHED);
        }
        return all.size();
    }

    private static int crew(CommandContext<CommandSourceStack> c) {
        Vec3 ahead = Vec3.directionFromRotation(0, c.getSource().getRotation().y).scale(AHEAD);
        Crew crew = Crew.call(c.getSource().getLevel(), IntegerArgumentType.getInteger(c, "which"), c.getSource().getPosition().add(ahead), c.getSource().getRotation().y + 180);
        // It is there for whoever called it, and goes when they do.
        if (c.getSource().getPlayer() != null) crew.whose = c.getSource().getPlayer().getUUID();
        return crew.members.size();
    }

    private static int away(CommandContext<CommandSourceStack> c) {
        List<Crew> all = List.copyOf(Crew.ALL);
        all.forEach(Crew::dismiss);
        return all.size();
    }

    private static int twelve(CommandContext<CommandSourceStack> c, Block[][] bodies, boolean friends) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Vec3 ahead = Vec3.directionFromRotation(0, p.getYRot());
        List<Makeshift> all = Twelve.put(p.level(), bodies, friends, p.getUUID(), p.position().add(ahead.scale(AHEAD)), p.getYRot() + 180);
        Twelve.climb(all);
        return all.size();
    }

    private static int topple(CommandContext<CommandSourceStack> c) {
        Vec3 at = c.getSource().getPosition();
        var near = Stack.ALL.stream().filter(s -> s.level == c.getSource().getLevel() && s.size() > 1).min(Comparator.comparingDouble(s -> s.members.getFirst().position().distanceTo(at)));
        near.ifPresent(Stack::topple);
        return near.isPresent() ? 1 : 0;
    }

    /** Two, and the second climbs onto the first. Both are whoever asked's. */
    private static int onto(CommandContext<CommandSourceStack> c, boolean friends) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Block belly = BlockStateArgument.getBlock(c, "belly").getState().getBlock(), feet = BlockStateArgument.getBlock(c, "feet").getState().getBlock();
        if (!Family.fits(belly.defaultBlockState()) || !Family.fits(feet.defaultBlockState())) return 0;
        Vec3 ahead = Vec3.directionFromRotation(0, p.getYRot());
        List<Makeshift> all = Twelve.put(p.level(), new Block[][] {{Blocks.STONE, belly, Blocks.WOOL.white()}, {feet, Blocks.OAK_PLANKS, Blocks.WOOL.white()}}, friends, p.getUUID(), p.position().add(ahead.scale(AHEAD)), p.getYRot() + 180);
        Twelve.climb(all);
        return all.size();
    }

    private static int place(CommandContext<CommandSourceStack> c) {
        int which = IntegerArgumentType.getInteger(c, "which");
        GlobalPos at = Places.crew(c.getSource().getServer(), which);
        if (at == null) return 0;
        c.getSource().sendSuccess(() -> Component.literal(at.dimension().identifier() + " " + at.pos().toShortString()), false);
        return 1;
    }

    private static int placeHere(CommandContext<CommandSourceStack> c) {
        Places.set(c.getSource().getLevel(), IntegerArgumentType.getInteger(c, "which"), BlockPos.containing(c.getSource().getPosition()), c.getSource().getRotation().y, c.getSource().getPlayer());
        return 1;
    }
}
