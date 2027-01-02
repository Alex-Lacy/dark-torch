package darktorch.garden.makeshift.life.abyss;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Countries;
import darktorch.abyss.Slabs;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.life.Arrivals;
import darktorch.garden.makeshift.life.Country;
import darktorch.garden.makeshift.life.Living;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.jspecify.annotations.Nullable;

/** Under {@code /darktorch garden_makeshift floor}, for operators: goes to where a floor's somebody is to be found, just out of its lamp's reach, as if they had never met. In Keter, the three blocks can be put there once more. */
public final class FloorCommands {
    private FloorCommands() {}

    /** How wide the search for a camp begins, and where it gives up, in blocks. */
    private static final int FIRST = 300, LAST = 4800;
    /** Blocks from a camp's lamp, or from the middle of an island, that an operator is put. */
    private static final double LEAST = CampLamp.FOUND + 2, MOST = 15, ANYWHERE = 0;
    private static final double RING = 9;
    /** How much higher or lower ground is looked for, in the order it is. */
    private static final int[] LEVELS = {0, 4, -4, 8, -8, 12, 16};

    public static void register(RegisterCommandsEvent event) {
        var floor = Commands.literal("floor");
        for (int f = 0; f < AbyssMap.FLOORS; f++) {
            Country who = Floors.of(f);
            if (who != null) floor.then(Commands.literal(who.name().toLowerCase(Locale.ROOT)).executes(c -> meets(c, who)).then(Commands.literal("here").executes(c -> here(c, who))));
        }
        floor.then(Commands.literal("keter").executes(FloorCommands::keter));
        event.getDispatcher().register(Commands.literal("darktorch").then(Commands.literal("garden_makeshift").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(floor)));
    }

    /** As if they had never met. One that is theirs already stays theirs, and another can come. */
    static void unmeets(ServerPlayer p, Country who) {
        var server = p.level().getServer();
        for (Record r : List.copyOf(Records.book(server).everybody())) {
            if (r.from != who.ordinal() || !p.getUUID().equals(r.meant)) continue;
            if (r.owner == null) Floors.forget(server, r);
            else {
                r.meant = null;
                r.changed();
            }
        }
    }

    private static int meets(CommandContext<CommandSourceStack> c, Country who) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        ServerLevel abyss = c.getSource().getServer().getLevel(Abyss.LEVEL);
        int floor = Floors.floor(who);
        AbyssMap map = abyss == null ? null : AbyssLight.map(abyss);
        AbyssMap.Island i = map == null ? null : nearest(map, floor, p);
        if (i == null) return unmade(c);
        unmeets(p, who);
        return goes(c, p, abyss, Lands.middle(i), who == Country.BINAH ? ANYWHERE : LEAST);
    }

    /** Where they stand: only by a lamp of the right floor, or on its shore, as it would have been. */
    private static int here(CommandContext<CommandSourceStack> c, Country who) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        if (Floors.of(Floors.floor(p.level(), p.position())) != who) return none(c);
        unmeets(p, who);
        Shore.clear();
        Floors.look(p);
        return Arrivals.from(p, who) != null ? 1 : none(c);
    }

    private static int keter(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        ServerLevel abyss = c.getSource().getServer().getLevel(Abyss.LEVEL);
        if (abyss == null) return unmade(c);
        AbyssMap map = AbyssLight.map(abyss);
        AbyssMap.Island ring = map.islands(AbyssMap.KETER, 0, 0, 0, 0, Slabs.MIN_Y, Slabs.MAX_Y).stream().filter(i -> i.kind() == AbyssMap.Kind.ARRIVAL).findFirst().orElse(null);
        if (ring == null) return unmade(c);
        KeterStack.Kept.of(c.getSource().getServer()).stands(false);
        return goes(c, p, abyss, Lands.middle(ring), RING);
    }

    private static int none(CommandContext<CommandSourceStack> c) {
        c.getSource().sendFailure(Component.literal("Nobody is to be found here."));
        return 0;
    }

    private static int unmade(CommandContext<CommandSourceStack> c) {
        c.getSource().sendFailure(Component.literal("There is no such place in this world."));
        return 0;
    }

    /** The nearest camp on a floor, or the nearest plain island of the shore. */
    static AbyssMap.@Nullable Island nearest(AbyssMap map, int floor, ServerPlayer p) {
        Vec3 from = Floors.floor(p.level(), p.position()) == floor ? Slabs.virtual(p.position()) : new Vec3(0, Slabs.LAND_MAX_Y, 0);
        for (int reach = FIRST; reach <= LAST; reach *= 2) {
            var best = map.islands(floor, from.x - reach, from.z - reach, from.x + reach, from.z + reach, Slabs.MIN_Y, Slabs.MAX_Y).stream().filter(i -> floor == AbyssMap.BINAH ? shore(map, i) : i.kind() == AbyssMap.Kind.CAMP)
                    .min(Comparator.comparingDouble(i -> new Vec3(i.x(), i.y(), i.z()).distanceToSqr(from)));
            if (best.isPresent()) return best.get();
        }
        return null;
    }

    private static boolean shore(AbyssMap map, AbyssMap.Island i) {
        return i.kind() == AbyssMap.Kind.NIGHT && i.form() == AbyssMap.Form.PLAIN && !Shore.mourned(i) && Countries.at(map, AbyssMap.BINAH, i.x(), i.y(), i.z()) == Countries.BINAH_SHORE;
    }

    /** To solid ground that far from something, turned to it. */
    private static int goes(CommandContext<CommandSourceStack> c, ServerPlayer p, ServerLevel level, Vec3 to, double least) {
        BlockPos at = ground(level, to, least, MOST);
        if (at == null) return none(c);
        Vec3 stands = Vec3.atBottomCenterOf(at);
        p.teleport(new TeleportTransition(level, stands, Vec3.ZERO, Living.towards(stands, to), 0, TeleportTransition.DO_NOTHING));
        return 1;
    }

    /** Solid ground so far from something. What is built on an island, or its own shape, may leave none at its level. */
    static @Nullable BlockPos ground(ServerLevel level, Vec3 by, double least, double most) {
        BlockPos middle = BlockPos.containing(by);
        int wide = (int) most;
        for (int cx = middle.getX() - wide >> 4; cx <= middle.getX() + wide >> 4; cx++) for (int cz = middle.getZ() - wide >> 4; cz <= middle.getZ() + wide >> 4; cz++) level.getChunk(cx, cz);
        for (int up : LEVELS) {
            BlockPos at = Arrivals.spot(level, middle.above(up), least, most, q -> 0);
            if (at != null) return at;
        }
        return null;
    }
}
