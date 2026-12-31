package darktorch.garden.goat;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import darktorch.abyss.AbyssMap;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/** /darktorch garden_goat: for trying it out. */
final class GoatCommands {
    private GoatCommands() {}

    static void register(CommandDispatcher<CommandSourceStack> to) {
        to.register(Commands.literal("darktorch").then(Commands.literal("garden_goat").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("new").executes(c -> make(c.getSource())))
                .then(Commands.literal("send").executes(c -> send(c.getSource(), AbyssMap.BINAH))
                        .then(Commands.argument("floor", IntegerArgumentType.integer(0, AbyssMap.MALKUTH)).executes(c -> send(c.getSource(), IntegerArgumentType.getInteger(c, "floor")))))
                .then(Commands.literal("call").executes(c -> call(c.getSource())))
                .then(Commands.literal("list").executes(c -> list(c.getSource())))
                .then(Commands.literal("count").executes(c -> {
                    int n = living(c.getSource().getServer(), null);
                    c.getSource().sendSuccess(() -> Component.literal("Goat bodies in every world: " + n), false);
                    return n;
                }))));
    }

    /** How many bodies there really are, counted in the worlds and not taken from what {@link Views} thinks. All of them, or one goat's. */
    static int living(MinecraftServer server, @org.jspecify.annotations.Nullable UUID goat) {
        int n = 0;
        for (ServerLevel level : server.getAllLevels()) for (Entity e : level.getAllEntities()) if (e instanceof Kid k && k.isAlive() && (goat == null || goat.equals(k.of()))) n++;
        return n;
    }

    private static int make(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer p = source.getPlayerOrException();
        Fold fold = Fold.of(source.getServer());
        int n = fold.of(p.getUUID()).size() + 1;
        // Until the blanket is read from the owner's skin, three colours that are at least theirs alone.
        int h = p.getUUID().hashCode();
        GoatRecord g = new GoatRecord(UUID.randomUUID(), p.getUUID(), p.getGameProfile().name(), "Goat " + n, GlobalPos.of(p.level().dimension(), p.blockPosition()), new int[] {h & 0xFFFFFF, h * 31 & 0xFFFFFF, h * 961 & 0xFFFFFF});
        fold.add(g);
        source.sendSuccess(() -> Component.literal(g.name + " is at home at " + g.post.pos().toShortString()), false);
        return 1;
    }

    private static int send(CommandSourceStack source, int floor) throws CommandSyntaxException {
        ServerPlayer p = source.getPlayerOrException();
        if (!Floors.CAMPED.contains(floor)) {
            source.sendFailure(Component.literal("There are no camps with a Vigil Lamp on that floor"));
            return 0;
        }
        Fold fold = Fold.of(source.getServer());
        GoatRecord g = fold.of(p.getUUID()).stream().filter(r -> r.home() && r.post.dimension() == p.level().dimension()).min(Comparator.comparingDouble(r -> r.post.pos().distSqr(p.blockPosition()))).orElse(null);
        if (g == null) {
            source.sendFailure(Component.literal("None of your goats is at home in this world"));
            return 0;
        }
        fold.send(g, floor);
        source.sendSuccess(() -> Component.literal(g.name + " has gone down to " + AbyssMap.floorKey(floor)), false);
        return 1;
    }

    private static int call(CommandSourceStack source) throws CommandSyntaxException {
        Fold fold = Fold.of(source.getServer());
        List<GoatRecord> away = fold.of(source.getPlayerOrException().getUUID()).stream().filter(g -> !g.home()).toList();
        away.forEach(fold::call);
        source.sendSuccess(() -> Component.literal("Called home: " + away.size()), false);
        return away.size();
    }

    private static int list(CommandSourceStack source) {
        var goats = Fold.of(source.getServer()).goats();
        for (GoatRecord g : goats) source.sendSuccess(() -> Component.literal(g.name + " of " + g.ownerName + ": " + (g.home() ? "home at " + g.post.pos().toShortString() : "away on " + AbyssMap.floorKey(g.floor)) + ", bodies " + living(source.getServer(), g.id)), false);
        return goats.size();
    }
}
