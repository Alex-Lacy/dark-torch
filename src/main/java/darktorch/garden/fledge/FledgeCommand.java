package darktorch.garden.fledge;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import java.util.Locale;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** /darktorch garden_fledge: for operators, to set a loft up and see what its records say. */
final class FledgeCommand {
    private FledgeCommand() {}

    static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("darktorch").then(Commands.literal("garden_fledge").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("home").executes(FledgeCommand::home))
                .then(Commands.literal("give").then(Commands.literal("flier").executes(c -> give(c, Stage.FLIER))).then(Commands.literal("egg").executes(c -> give(c, Stage.EGG))))
                .then(Commands.literal("release").executes(FledgeCommand::release))
                .then(Commands.literal("arrive").executes(FledgeCommand::arrive))
                .then(Commands.literal("status").executes(FledgeCommand::status))
                .then(Commands.literal("clear").executes(FledgeCommand::clear))));
    }

    private static Lofts lofts(CommandContext<CommandSourceStack> c) {
        return Lofts.of(c.getSource().getServer());
    }

    private static void say(CommandContext<CommandSourceStack> c, String key, Object... with) {
        c.getSource().sendSuccess(() -> Component.translatable("commands.darktorch.garden_fledge." + key, with), false);
    }

    private static int fail(CommandContext<CommandSourceStack> c, String key, Object... with) {
        c.getSource().sendFailure(Component.translatable("commands.darktorch.garden_fledge." + key, with));
        return 0;
    }

    private static Component name(Enum<?> e) {
        return Component.translatable("garden_fledge.darktorch." + e.getClass().getSimpleName().toLowerCase(Locale.ROOT) + "." + e.name().toLowerCase(Locale.ROOT));
    }

    private static int home(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        lofts(c).loft(p.getUUID()).home = GlobalPos.of(p.level().dimension(), p.blockPosition());
        lofts(c).setDirty();
        say(c, "home", p.blockPosition().toShortString());
        return 1;
    }

    private static int give(CommandContext<CommandSourceStack> c, Stage stage) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Loft loft = lofts(c).loft(p.getUUID());
        if (loft.carried(stage) != null) return fail(c, "give.already", name(stage));
        loft.add(stage, Where.CARRIED);
        lofts(c).setDirty();
        lofts(c).sling(p);
        say(c, "give", name(stage));
        return 1;
    }

    private static int release(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Bird bird = lofts(c).loft(p.getUUID()).carried(Stage.FLIER);
        if (bird == null || !lofts(c).release(p, bird)) return fail(c, "release.none");
        say(c, "release", bird.flightLeft);
        return 1;
    }

    private static int arrive(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        int n = 0;
        for (Bird b : lofts(c).loft(c.getSource().getPlayerOrException().getUUID()).birds) {
            if (b.where != Where.FLYING) continue;
            b.flightLeft = 0;
            n++;
        }
        lofts(c).setDirty();
        say(c, "arrive", n);
        return n;
    }

    private static int status(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Loft loft = lofts(c).loft(p.getUUID());
        if (loft.home == null) say(c, "status.homeless");
        for (Bird b : loft.birds) say(c, b.changedUnseen ? "status.bird.unseen" : "status.bird", b.order + 1, name(b.stage), name(b.where), b.flightLeft);
        List<FledgeBird> bodies = Lofts.bodies(p.getUUID());
        say(c, "status.bodies", loft.birds.size(), bodies.size());
        return bodies.size();
    }

    /** Takes every bird away, and the trip. Home stays where it is. */
    private static int clear(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Loft loft = lofts(c).loft(p.getUUID());
        int n = loft.birds.size();
        loft.birds.clear();
        loft.trip = new Trip();
        loft.nextOrder = 0;
        lofts(c).setDirty();
        Lofts.discard(p.getUUID());
        lofts(c).sling(p);
        say(c, "clear", n);
        return n;
    }
}
