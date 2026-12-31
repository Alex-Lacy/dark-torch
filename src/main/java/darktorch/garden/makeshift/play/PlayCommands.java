package darktorch.garden.makeshift.play;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import java.util.Comparator;
import java.util.function.ToIntBiFunction;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * More of {@code /darktorch garden_makeshift}, for operators, each for the makeshift nearest to where the command is run: {@code mark}, {@code knock},
 * {@code pat}, {@code perform}, {@code learn}, {@code habit}, {@code befriend} and {@code own}; and {@code stamp}, which gives one.
 */
public final class PlayCommands {
    private PlayCommands() {}

    private static final double NEAR = 16;

    public static void register(RegisterCommandsEvent event) {
        var root = Commands.literal("garden_makeshift").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS));
        LiteralArgumentBuilder<CommandSourceStack> mark = Commands.literal("mark"), stamp = Commands.literal("stamp"), perform = Commands.literal("perform"), learn = Commands.literal("learn");
        for (Mark m : Mark.values()) {
            mark.then(Commands.literal(m.id()).executes(c -> nearest(c.getSource(), (n, s) -> {
                Stamps.mark(n, m);
                return 1;
            })));
            stamp.then(Commands.literal(m == Mark.NONE ? "blank" : m.id()).executes(c -> {
                Player p = c.getSource().getPlayerOrException();
                ItemStack given = new ItemStack(m == Mark.NONE ? Stamps.BLANK.get() : Stamps.CARVED.get(m).get());
                p.getInventory().placeItemBackInInventory(given, net.minecraft.util.Prediction.SERVER_ONLY);
                return 1;
            }));
        }
        for (Move m : Move.values()) {
            perform.then(Commands.literal(m.id()).executes(c -> nearest(c.getSource(), (n, s) -> Learning.perform(n, m) ? 1 : 0)));
            learn.then(Commands.literal(m.id()).executes(c -> nearest(c.getSource(), (n, s) -> {
                Learning.learn(n, m);
                return 1;
            })));
        }
        root.then(mark).then(stamp).then(perform).then(learn)
                // The way the command is facing.
                .then(Commands.literal("knock").then(Commands.argument("strength", FloatArgumentType.floatArg(0, 20)).executes(c -> nearest(c.getSource(), (n, s) -> {
                    Knocked.knock(n, Vec3.directionFromRotation(0, s.getRotation().y), FloatArgumentType.getFloat(c, "strength"), null);
                    return 1;
                }))))
                .then(Commands.literal("pat").executes(c -> {
                    Player p = c.getSource().getPlayerOrException();
                    return nearest(c.getSource(), (n, s) -> {
                        if (!Learning.pat(n, p)) Knocked.pat(n, p);
                        return 1;
                    });
                }))
                .then(Commands.literal("habit").then(Commands.argument("which", IntegerArgumentType.integer(1, Makeshift.HABITS)).executes(c -> nearest(c.getSource(), (n, s) -> {
                    Record r = Records.of(n);
                    r.habit = IntegerArgumentType.getInteger(c, "which") - 1;
                    r.changed();
                    n.born(n.dots(), r.habit);
                    Habits.show(n, r.habit);
                    return 1;
                }))))
                // The two nearest, as if they had played together often. Both must be somebody's.
                .then(Commands.literal("befriend").executes(c -> nearest(c.getSource(), (n, s) -> {
                    var all = n.level().getEntitiesOfClass(Makeshift.class, n.getBoundingBox().inflate(NEAR), o -> o != n);
                    all.sort(Comparator.comparingDouble(o -> o.distanceToSqr(n)));
                    if (all.isEmpty()) return 0;
                    if (Records.of(n).owner == null || Records.of(all.getFirst()).owner == null) return 0;
                    for (int i = 0; i < Records.GRIPS; i++) Clasps.touched(n, all.getFirst());
                    return 1;
                })))
                .then(Commands.literal("own").executes(c -> {
                    Player p = c.getSource().getPlayerOrException();
                    return nearest(c.getSource(), (n, s) -> {
                        Record r = Records.of(n);
                        n.owner = r.owner = p.getUUID();
                        r.changed();
                        return 1;
                    });
                }));
        event.getDispatcher().register(Commands.literal("darktorch").then(root));
    }

    private static int nearest(CommandSourceStack s, ToIntBiFunction<Makeshift, CommandSourceStack> does) {
        Vec3 at = s.getPosition();
        return s.getLevel().getEntitiesOfClass(Makeshift.class, AABB.ofSize(at, NEAR * 2, NEAR * 2, NEAR * 2)).stream().min(Comparator.comparingDouble(m -> m.distanceToSqr(at))).map(m -> does.applyAsInt(m, s)).orElse(0);
    }
}
