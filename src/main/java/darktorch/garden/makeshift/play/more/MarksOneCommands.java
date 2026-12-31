package darktorch.garden.makeshift.play.more;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import darktorch.garden.makeshift.Makeshift;
import java.util.Comparator;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * More of {@code /darktorch garden_makeshift}, for operators: {@code wants_now}, for the nearest makeshift to go after what its mark wants without
 * resting first, and {@code rain_wets on} and {@code off}, for the one thing a Rain mark's cloud does to the world.
 */
final class MarksOneCommands {
    private MarksOneCommands() {}

    private static final double NEAR = 16;

    static void register(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.<CommandSourceStack>literal("garden_makeshift").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS));
        root.then(Commands.literal("wants_now").executes(c -> {
            var at = c.getSource().getPosition();
            Makeshift m = c.getSource().getLevel().getEntitiesOfClass(Makeshift.class, AABB.ofSize(at, NEAR * 2, NEAR * 2, NEAR * 2)).stream().min(Comparator.comparingDouble(o -> o.distanceToSqr(at))).orElse(null);
            if (m == null) return 0;
            m.notes.put(MarksOneWant.NOW, true);
            return 1;
        })).then(Commands.literal("rain_wets").then(Commands.literal("on").executes(c -> wets(true))).then(Commands.literal("off").executes(c -> wets(false))));
        event.getDispatcher().register(Commands.<CommandSourceStack>literal("darktorch").then(root));
    }

    private static int wets(boolean on) {
        RainConfig.WETS_FARMLAND.set(on);
        RainConfig.SPEC.save();
        return 1;
    }
}
