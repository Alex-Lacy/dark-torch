package darktorch.garden.makeshift.play.more;

import com.mojang.brigadier.context.CommandContext;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.play.Habits;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.jspecify.annotations.Nullable;

/**
 * More of {@code /darktorch garden_makeshift}, for operators, each for the makeshift nearest to where the command is run: {@code marktwo now} has the
 * nearest one with a puff, fan, laurel, moon or root do what that wants at once; {@code marktwo act <name>} shows one act; {@code marktwo well <what>} has the nearest
 * without a laurel have just done something well; and {@code marktwo clap} has the nearest laurel clap for its owner.
 */
public final class MarksTwoCommands {
    private MarksTwoCommands() {}

    private static final double NEAR = 16;
    private static final List<Mark> OURS = List.of(Mark.PUFF, Mark.FAN, Mark.LAUREL, Mark.MOON, Mark.ROOT);

    public static void register(RegisterCommandsEvent event) {
        var act = Commands.literal("act");
        MarksTwoActs.BY_NAME.forEach((name, n) -> act.then(Commands.literal(name).executes(c -> {
            Makeshift m = nearest(c, o -> true);
            if (m == null) return 0;
            m.walk().halt(m);
            m.act(n);
            return 1;
        })));
        var well = Commands.literal("well");
        for (LaurelFeats.Kind kind : LaurelFeats.Kind.values()) well.then(Commands.literal(kind.name().toLowerCase(java.util.Locale.ROOT)).executes(c -> {
            Makeshift m = nearest(c, o -> o.mark() != Mark.LAUREL);
            if (m == null) return 0;
            LaurelFeats.done(m, m, kind);
            return 1;
        }));
        var root = Commands.literal("marktwo").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(act).then(well)
                .then(Commands.literal("now").executes(c -> {
                    Makeshift m = nearest(c, o -> OURS.contains(o.mark()));
                    if (m == null) return 0;
                    m.notes.put(MarksTwoWant.NOW, true);
                    return 1;
                }))
                .then(Commands.literal("clap").executes(c -> {
                    Makeshift m = nearest(c, o -> o.mark() == Mark.LAUREL);
                    if (m == null || Habits.owner(m) == null) return 0;
                    m.notes.put(LaurelFeats.TO_CLAP, new LaurelFeats.Feat(Habits.owner(m), m.level().getGameTime()));
                    return 1;
                }));
        event.getDispatcher().register(Commands.literal("darktorch").then(Commands.literal("garden_makeshift").then(root)));
    }

    private static @Nullable Makeshift nearest(CommandContext<CommandSourceStack> c, Predicate<Makeshift> which) {
        Vec3 at = c.getSource().getPosition();
        return c.getSource().getLevel().getEntitiesOfClass(Makeshift.class, AABB.ofSize(at, NEAR * 2, NEAR * 2, NEAR * 2), which).stream().min(Comparator.comparingDouble(m -> m.distanceToSqr(at))).orElse(null);
    }
}
