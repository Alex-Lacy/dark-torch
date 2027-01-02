package darktorch.garden.makeshift.play.more;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import java.util.Comparator;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * More of {@code /darktorch garden_makeshift}, for operators, each for the nearest one it can be done to: {@code cloud <ticks>} keeps night feet
 * rained on, {@code store <strength>} loads a night belly, {@code head_right <true|false>} turns a glass one's head, and {@code prints <steps>}
 * leaves a trail of ash the way the command faces.
 */
public final class FamiliesOneCommands {
    private FamiliesOneCommands() {}

    private static final double NEAR = 16;

    static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("darktorch").then(Commands.literal("garden_makeshift").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("cloud").then(Commands.argument("ticks", IntegerArgumentType.integer(0, 72000)).executes(c -> nearest(c.getSource(), m -> m.family(Makeshift.FEET) == Family.NIGHT,
                        m -> FamiliesOneSky.cloudFor(m, IntegerArgumentType.getInteger(c, "ticks"))))))
                .then(Commands.literal("store").then(Commands.argument("strength", FloatArgumentType.floatArg(0, NightStore.MOST)).executes(c -> nearest(c.getSource(), m -> m.family(Makeshift.BELLY) == Family.NIGHT,
                        m -> NightStore.keep(m, FloatArgumentType.getFloat(c, "strength"), 0)))))
                .then(Commands.literal("head_right").then(Commands.argument("on", BoolArgumentType.bool()).executes(c -> nearest(c.getSource(), m -> m.family(Makeshift.BELLY) == Family.GLASS,
                        m -> FamiliesOneSent.right(m, BoolArgumentType.getBool(c, "on"))))))
                .then(Commands.literal("prints").then(Commands.argument("steps", IntegerArgumentType.integer(1, 20)).executes(c -> {
                    Vec3 way = Vec3.directionFromRotation(0, c.getSource().getRotation().y), from = c.getSource().getPosition();
                    float yaw = c.getSource().getRotation().y;
                    return nearest(c.getSource(), m -> m.family(Makeshift.FEET) == Family.ASH, m -> {
                        for (int i = 0; i < IntegerArgumentType.getInteger(c, "steps"); i++) AshPrints.leave(m, from.add(way.scale(i)), yaw);
                    });
                })))));
    }

    private static int nearest(CommandSourceStack s, Predicate<Makeshift> which, Consumer<Makeshift> does) {
        Vec3 at = s.getPosition();
        var m = s.getLevel().getEntitiesOfClass(Makeshift.class, AABB.ofSize(at, NEAR * 2, NEAR * 2, NEAR * 2), which).stream().min(Comparator.comparingDouble(o -> o.distanceToSqr(at)));
        m.ifPresent(does);
        return m.isPresent() ? 1 : 0;
    }
}
