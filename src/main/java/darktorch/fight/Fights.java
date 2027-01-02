package darktorch.fight;

import com.mojang.brigadier.arguments.StringArgumentType;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssMap.Kind;
import darktorch.abyss.mob.Blows;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.jspecify.annotations.Nullable;

/** Where the later bosses' fights begin, and the command that begins one by hand: {@code /darktorch fight <boss>}. */
public final class Fights {
    private Fights() {}

    public static void register(IEventBus modBus, IEventBus gameBus) {
        FightMobs.register(modBus);
        gameBus.addListener(Fights::commands);
        Lame.register(modBus, gameBus);
        Lairs.register(gameBus);
        Rounds.register(gameBus);
        Arena.register(gameBus);
        Watch.register(gameBus);
        Keeper.register(gameBus);
        Obelus.register(gameBus);
        Hinderer.register(gameBus);
        DistantProxy.register(gameBus);
        LeanKine.register(gameBus);
        Seat.register(gameBus);
        Tally.register(gameBus);
        LampEater.register(gameBus);
        Vintner.register(gameBus);
        FirstCup.register(gameBus);
        Ziz.register(gameBus);
        Swallower.register(gameBus);
        Watcher.register(gameBus);
        FaceOfTheDeep.register(gameBus);
        FeltDark.register(gameBus);
        FrogKing.register(gameBus);
        Glutton.register(gameBus);
        Atalanta.register(gameBus);
        Amanuensis.register(gameBus);
        Wrestler.register(gameBus);
        Concordancer.register(gameBus);
        lairs();
    }

    /** Which islands have which boss. */
    private static void lairs() {
        Lairs.add("great_boar", FightMobs.GREAT_BOAR, AbyssMap.NETZACH, Kind.HEDGES, 0, 0.35, 26, Lairs::open);
        Lairs.thing("stone_child", FightMobs.STONE_CHILD, AbyssMap.BINAH, Kind.WEEPING, 0.2);
        // On an island that stands in the sea.
        Lairs.add("weeping_mother", FightMobs.WEEPING_MOTHER, AbyssMap.BINAH, Kind.NIGHT, 0, 0.065, 22, (level, i) -> i.y() != AbyssMap.SEA_Y + 3 ? null : new Vec3(Math.floor(i.x()) + 0.5, Math.floor(i.y()) + 1, Math.floor(i.z()) + 0.5));
        // Its Court, wherever one of Keter's widest islets has room for it.
        Lairs.add("watcher", FightMobs.WATCHER, AbyssMap.KETER, Kind.ISLET, 0, 0.12, 27, (level, i) -> new Vec3(Math.floor(i.x()) + 0.5, Math.floor(i.y()) + 1, Math.floor(i.z()) + 0.5));
        Lairs.lobby("obelus", FightMobs.OBELUS, 0.35);
        // The ink mill is set down on the floor of a great hall, a step up from it.
        Lairs.hall("molten_calf", FightMobs.MOLTEN_CALF, 0, 0.3, 2);
        Lairs.hall("amanuensis", FightMobs.AMANUENSIS, 0.3, 0.3, 0);
        Lairs.add("hinderer_stacks", FightMobs.HINDERER, AbyssMap.CHOKMAH, Kind.STACKS, 0, 0.5, 0, Lairs::open);
        // In the middle of every library, round its lectern.
        Lairs.add("concordancer", FightMobs.CONCORDANCER, AbyssMap.CHOKMAH, Kind.STACKS, 0, 1, 0, (level, i) -> new Vec3(Math.floor(i.x()) + 0.5, Math.floor(i.y()) + 1, Math.floor(i.z()) + 0.5));
        Lairs.add("hinderer_wheel", FightMobs.HINDERER, AbyssMap.CHOKMAH, Kind.WHEEL, 0, 0.13, 0, Lairs::open);
        Lairs.add("lean_kine", FightMobs.LEAN_KINE, AbyssMap.YESOD, Kind.GRANARIES, 0, 0.12, 0, (level, i) -> new Vec3(Math.floor(i.x()) + 0.5, Math.floor(i.y()) + 1, Math.floor(i.z()) + 0.5));
        // On a hill of its own, away from the mills that are only mills.
        Lairs.add("mill_giant", FightMobs.MILL_GIANT, AbyssMap.YESOD, Kind.MOONROCK, 0, 0.017, 20, (level, i) -> new Vec3(Math.floor(i.x()) + 0.5, Math.floor(i.y()) + 1 + MillGiant.MOUND, Math.floor(i.z()) + 0.5));
        // His bridge runs south from one of the ordinary islands, and he's on it at the full Moon.
        Lairs.add("white_knight", FightMobs.WHITE_KNIGHT, AbyssMap.YESOD, Kind.MOONROCK, 0.03, 0.028, 14, WhiteKnight::place);
        Lairs.building("lord_of_the_vintage", FightMobs.VINTNER, AbyssMap.NETZACH, "netzach_great_press", 1);
        Lairs.building("astrologer", FightMobs.ASTROLOGER, AbyssMap.CHOKMAH, "chokmah_observatory", 1);
        // His way in is on the south side, and something sits in it.
        Lairs.building("hinderer_door", FightMobs.HINDERER, AbyssMap.CHOKMAH, "chokmah_observatory", new Vec3(0, 1, 16));
        // His pool is most of a small meadow island.
        Lairs.add("frog_king", FightMobs.FROG_KING, AbyssMap.CHESED, Kind.MEADOW, 0, 0.055, 18, (level, i) -> new Vec3(Math.floor(i.x()) + 0.5, Math.floor(i.y()) + 1, Math.floor(i.z()) + 0.5));
        // A walled garden on one of the ordinary garden islands.
        Lairs.add("ladon", FightMobs.LADON, AbyssMap.NETZACH, Kind.GARDEN, 0, 0.0075, 24, (level, i) -> new Vec3(Math.floor(i.x()) + 0.5, Math.floor(i.y()) + 1, Math.floor(i.z()) + 0.5));
        // The course takes the whole of a wide one.
        Lairs.add("atalanta", FightMobs.ATALANTA, AbyssMap.NETZACH, Kind.GARDEN, 0.02, 0.015, 50, (level, i) -> new Vec3(Math.floor(i.x()) + 0.5, Math.floor(i.y()) + 1, Math.floor(i.z()) + 0.5));
        Lairs.add("victors_general", FightMobs.GENERAL, AbyssMap.NETZACH, Kind.GARDEN, 0.07, 0.009, 0, (level, i) -> new Vec3(Math.floor(i.x()) + 0.5, Math.floor(i.y()) + 1, Math.floor(i.z()) + 0.5));
        Lairs.add("argus", FightMobs.ARGUS, AbyssMap.CHOKMAH, Kind.DUST, 0.04, 0.013, 20, (level, i) -> new Vec3(Math.floor(i.x()) + 0.5, Math.floor(i.y()) + 1, Math.floor(i.z()) + 0.5));
        // A field of palled mounds, on ground the Swallower's towers don't stand on.
        Lairs.add("coverer", FightMobs.COVERER, AbyssMap.BINAH, Kind.NIGHT, 0.5, 0.025, 17, (level, i) -> i.y() == AbyssMap.SEA_Y + 3 ? null : new Vec3(Math.floor(i.x()) + 0.5, Math.floor(i.y()) + 1, Math.floor(i.z()) + 0.5));
        // Every burial mound has one, and its chamber is made wide enough for it.
        Lairs.add("felt_dark", FightMobs.FELT_DARK, AbyssMap.BINAH, Kind.BARROW, 0, 0.75, 0, (level, i) -> new Vec3(Math.floor(i.x()) + 0.5, Math.floor(i.y()) + 1, Math.floor(i.z()) + 0.5));
        // The ball takes the place of a small island of dust, and its crown stands eight over the ground.
        Lairs.add("great_beetle", FightMobs.GREAT_BEETLE, AbyssMap.CHOKMAH, Kind.DUST, 0, 0.012, 14, (level, i) -> new Vec3(Math.floor(i.x()) + 0.5, Math.floor(i.y()) + 9, Math.floor(i.z()) + 0.5));
        // A tower by itself on dry ground, never one that stands in the sea.
        Lairs.add("swallower", FightMobs.SWALLOWER, AbyssMap.BINAH, Kind.NIGHT, 0.3, 0.027, 17, (level, i) -> i.y() == AbyssMap.SEA_Y + 3 ? null : new Vec3(Math.floor(i.x()) + 0.5, Math.floor(i.y()) + 1, Math.floor(i.z()) + 0.5));
        // Three crystals in a ring, on the same kind of ground as the spire but never the same island.
        Lairs.add("chashmalim", FightMobs.CHASHMALIM, AbyssMap.CHESED, Kind.SCAR, 0.12, 0.057, 14, Lairs::open);
        // Its spire stands on ground the storms have been over already.
        Lairs.add("ziz", FightMobs.ZIZ, AbyssMap.CHESED, Kind.SCAR, 0, 0.05, 14, (level, i) -> new Vec3(Math.floor(i.x()) + 0.5, Math.floor(i.y()) + 1 + Ziz.HIGH, Math.floor(i.z()) + 0.5));
        // A keeper's yard: one lamp with shutters, and one bed.
        Lairs.add("lamp_eater", FightMobs.LAMP_EATER, AbyssMap.YESOD, Kind.MOONROCK, 0.11, 0.022, 24, (level, i) -> new Vec3(Math.floor(i.x()) + 0.5, Math.floor(i.y()) + 1, Math.floor(i.z()) + 0.5));
        // A dial floor with a cold hearth on it, and moonstone round it.
        Lairs.add("moon_man", FightMobs.MOON_MAN, AbyssMap.YESOD, Kind.MOONROCK, 0.16, 0.022, 26, (level, i) -> new Vec3(Math.floor(i.x()) + 0.5, Math.floor(i.y()) + 1, Math.floor(i.z()) + 0.5));
        // A beam out over nothing, from one of the ordinary islands.
        Lairs.add("separator", FightMobs.SEPARATOR, AbyssMap.GEVURAH, Kind.SCORCHED, 0, 0.019, 16, Separator::place);
        // The floor of his forge is a block above the lava he stands in the middle of.
        Lairs.add("smith", FightMobs.SMITH, AbyssMap.GEVURAH, Kind.SLAG, 0, AbyssMap.SMITHIES, 0, (level, i) -> new Vec3(Math.floor(i.x()) + 0.5, Math.floor(i.y()) + 1, Math.floor(i.z()) + 0.5));
    }

    /** Puts a boss somewhere, facing a way. It waits there for its fight. */
    public static <T extends Fight<?>> @Nullable T place(ServerLevel level, net.minecraft.world.entity.EntityType<T> type, Vec3 at, float yaw) {
        T boss = type.create(level, EntitySpawnReason.TRIGGERED);
        if (boss == null) return null;
        boss.snapTo(at.x, at.y, at.z, yaw, 0);
        boss.yBodyRot = boss.yHeadRot = yaw;
        boss.home(at, yaw);
        level.addFreshEntity(boss);
        return boss;
    }

    private static void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("darktorch").then(Commands.literal("fight").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.argument("boss", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(FightMobs.BOSSES.keySet(), b)).executes(c -> begin(c.getSource(), StringArgumentType.getString(c, "boss"))))));
    }

    /** Twelve blocks in front of whoever asked, facing them, with everybody near in the fight. */
    private static int begin(CommandSourceStack from, String name) {
        var type = FightMobs.BOSSES.get(name);
        if (type == null) {
            from.sendFailure(Component.literal("No such fight: " + name));
            return 0;
        }
        Vec3 at = from.getPosition().add(Vec3.directionFromRotation(0, from.getRotation().y).scale(12));
        Fight<?> boss = place(from.getLevel(), type.get(), Fight.ground(from.getLevel(), at), from.getRotation().y + 180);
        if (boss == null) return 0;
        if (boss.arena() != null) boss.arena().now(from.getLevel(), net.minecraft.core.BlockPos.containing(boss.position()));
        for (ServerPlayer p : from.getLevel().players()) if (p.distanceTo(boss) < 48 && Blows.fair(p)) boss.join(p);
        boss.begins(from.getLevel());
        return 1;
    }
}
