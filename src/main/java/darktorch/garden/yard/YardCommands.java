package darktorch.garden.yard;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Comparator;
import java.util.Locale;
import java.util.function.ObjIntConsumer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.jspecify.annotations.Nullable;

/** /darktorch garden_yard, for trying things out and for filming. Each is about the nearest child. */
final class YardCommands {
    private YardCommands() {}

    static void register(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> yard = Commands.literal("garden_yard").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS));
        yard.then(spawns("child", false).then(spawns("in_block", false)).then(spawns("freed", true)));
        LiteralArgumentBuilder<CommandSourceStack> play = Commands.literal("play"), give = Commands.literal("give"), temperament = Commands.literal("temperament");
        for (YardChild.Play p : new YardChild.Play[] {YardChild.Play.SLIDE, YardChild.Play.PERCH, YardChild.Play.BUTT}) play.then(Commands.literal(p.name().toLowerCase(Locale.ROOT)).executes(c -> play(c.getSource(), p)));
        for (Part p : Part.values())
            give.then(Commands.literal(p.id()).executes(c -> give(c.getSource(), p, 1)).then(Commands.argument("times", IntegerArgumentType.integer(1, Part.MOST)).executes(c -> give(c.getSource(), p, IntegerArgumentType.getInteger(c, "times")))));
        for (Temperament t : Temperament.values()) temperament.then(Commands.literal(t.name().toLowerCase(Locale.ROOT)).executes(c -> {
            YardChild child = nearest(c.getSource(), false);
            if (child != null) child.temperament(t);
            return child == null ? 0 : done(c.getSource());
        }));
        yard.then(play).then(give).then(temperament).then(number("lean", -3, 3, YardChild::leaning)).then(number("face", 0, 2, YardChild::face));
        yard.then(Commands.literal("home").executes(YardCommands::home)).then(Commands.literal("carry").executes(YardCommands::carry)).then(Commands.literal("down").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            return Carry.down(p, c.getSource().getPosition()) ? done(c.getSource()) : 0;
        }));
        event.getDispatcher().register(Commands.literal("darktorch").then(yard));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> number(String word, int least, int most, ObjIntConsumer<YardChild> sets) {
        return Commands.literal(word).then(Commands.argument("n", IntegerArgumentType.integer(least, most)).executes(c -> {
            YardChild child = nearest(c.getSource(), false);
            if (child != null) sets.accept(child, IntegerArgumentType.getInteger(c, "n"));
            return child == null ? 0 : done(c.getSource());
        }));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> spawns(String word, boolean freed) {
        return Commands.literal(word).executes(c -> spawn(c.getSource(), freed, null)).then(Commands.literal("horns").executes(c -> spawn(c.getSource(), freed, Part.HORNS)));
    }

    /** Whoever asks is her owner. */
    private static int spawn(CommandSourceStack from, boolean freed, @Nullable Part head) {
        ServerPlayer owner = from.getPlayer();
        if (owner == null) {
            Yard.child(from.getLevel(), from.getPosition(), from.getRotation().y, freed, head);
            return Command.SINGLE_SUCCESS;
        }
        Lives lives = Lives.of(from.getServer());
        Life l = lives.found(from.getLevel(), from.getPosition(), owner.getUUID(), freed);
        YardChild c = lives.body(l);
        if (c != null) c.faces(c.position().add(net.minecraft.world.phys.Vec3.directionFromRotation(0, from.getRotation().y)), 360);
        if (c != null && head != null) c.wear(head.place, head, 1);
        return Command.SINGLE_SUCCESS;
    }

    private static @Nullable YardChild nearest(CommandSourceStack from, boolean horned) {
        YardChild c = from.getLevel().getEntitiesOfClass(YardChild.class, AABB.ofSize(from.getPosition(), 64, 64, 64), x -> x.isAlive() && (!horned || x.wears(Part.HORNS))).stream()
                .min(Comparator.comparingDouble(x -> x.distanceToSqr(from.getPosition()))).orElse(null);
        if (c == null) from.sendFailure(Component.translatable("command.darktorch.garden_yard.nobody"));
        return c;
    }

    private static int done(CommandSourceStack from) {
        from.sendSuccess(() -> Component.translatable("command.darktorch.garden_yard.done"), false);
        return Command.SINGLE_SUCCESS;
    }

    private static int play(CommandSourceStack from, YardChild.Play what) {
        YardChild c = nearest(from, what == YardChild.Play.BUTT);
        if (c == null) return 0;
        if (!c.play(from.getLevel(), what)) {
            from.sendFailure(Component.translatable("command.darktorch.garden_yard.nothing", what.name().toLowerCase(Locale.ROOT)));
            return 0;
        }
        from.sendSuccess(() -> Component.translatable("command.darktorch.garden_yard.off"), false);
        return Command.SINGLE_SUCCESS;
    }

    private static int give(CommandSourceStack from, Part part, int times) {
        ServerLevel level = from.getLevel();
        YardChild c = nearest(from, false);
        Life l = c == null ? null : Lives.of(level.getServer()).get(c.life());
        if (l == null) return 0;
        Gifts.given(level, c, l, part, times);
        return done(from);
    }

    private static int home(CommandContext<CommandSourceStack> c) {
        YardChild child = nearest(c.getSource(), false);
        if (child == null) return 0;
        Life l = Lives.of(c.getSource().getServer()).get(child.life());
        if (l != null) Lives.of(c.getSource().getServer()).goesHome(l);
        else child.placeHome(c.getSource().getLevel());
        return done(c.getSource());
    }

    private static int carry(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        YardChild child = nearest(c.getSource(), false);
        Lives lives = Lives.of(c.getSource().getServer());
        Life l = child == null ? null : lives.get(child.life());
        return l != null && Carry.lift(lives, p, l, false) ? done(c.getSource()) : 0;
    }
}
