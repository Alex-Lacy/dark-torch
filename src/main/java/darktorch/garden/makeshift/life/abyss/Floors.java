package darktorch.garden.makeshift.life.abyss;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Slabs;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.life.Arrivals;
import darktorch.garden.makeshift.life.Bodies;
import darktorch.garden.makeshift.life.Country;
import darktorch.garden.makeshift.life.SomebodyItem;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jspecify.annotations.Nullable;

/** The makeshifts who are to be found on the floors of the Abyss: by a camp's lamp on five of them, on the shore of Binah, and in Keter only three blocks that nobody is in. */
public final class Floors {
    private Floors() {}

    /** The floor of anywhere that isn't in the Abyss. */
    public static final int NOWHERE = -1;
    private static final int EVERY = 20;

    /** Registers and events. Called once, when the mod is made. */
    public static void register(IEventBus modBus) {
        modBus.addListener(FloorTests::onRegister);
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> {
            if (e.getServer().getTickCount() % EVERY == 0) look(e.getServer());
        });
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> Shore.clear());
        NeoForge.EVENT_BUS.addListener(FloorCommands::register);
    }

    /** Once a second: whoever has been left is forgotten first, so that the next lamp can call them again. */
    private static void look(MinecraftServer server) {
        forgets(server);
        for (ServerPlayer p : List.copyOf(server.getPlayerList().getPlayers())) look(p);
    }

    /** Whether somebody comes to one player, where they are just now. */
    static void look(ServerPlayer p) {
        if (!p.isAlive() || p.isSpectator()) return;
        int floor = floor(p.level(), p.position());
        AbyssMap map = floor == NOWHERE ? null : AbyssLight.map(p.level());
        if (map == null) return;
        if (floor == AbyssMap.KETER) {
            KeterStack.look(p, map);
            return;
        }
        Country who = of(floor);
        if (who == null || Arrivals.from(p, who) != null) return;
        if (who == Country.BINAH) Shore.look(p, map);
        else CampLamp.look(p, map, floor, who);
    }

    /** Which floor of the Abyss a place is on, by {@link AbyssMap}'s numbers, or {@link #NOWHERE}. */
    public static int floor(Level level, Vec3 at) {
        return floor(level.dimension(), at);
    }

    private static int floor(ResourceKey<Level> in, Vec3 at) {
        return in == Abyss.LEVEL ? Slabs.slabAt((long) Math.floor(at.x), (long) Math.floor(at.z)) : NOWHERE;
    }

    /** Whose floor that is, or null if nobody is to be found on it. */
    static @Nullable Country of(int floor) {
        return switch (floor) {
            case AbyssMap.CHOKMAH -> Country.CHOKMAH;
            case AbyssMap.BINAH -> Country.BINAH;
            case AbyssMap.CHESED -> Country.CHESED;
            case AbyssMap.GEVURAH -> Country.GEVURAH;
            case AbyssMap.TIFERET -> Country.TIFERET;
            case AbyssMap.YESOD -> Country.YESOD;
            default -> null;
        };
    }

    /** The floor somebody is to be found on, or {@link #NOWHERE}. */
    static int floor(Country who) {
        for (int floor = 0; floor < AbyssMap.FLOORS; floor++) if (of(floor) == who) return floor;
        return NOWHERE;
    }

    // ---- Never stranded ----

    /** Blocks between a wild one from one of the floors and whoever it came to find, before it is as if it had never come. */
    static final double FORGOTTEN = 64;

    static void forgets(MinecraftServer server) {
        for (Record r : new ArrayList<>(Records.book(server).everybody())) {
            if (r.owner != null || r.meant == null || r.home == null || r.from < 0 || r.from >= Country.values().length || floor(Country.values()[r.from]) == NOWHERE) continue;
            ServerPlayer p = server.getPlayerList().getPlayer(r.meant);
            // Someone who isn't playing hasn't gone anywhere.
            if (p == null) continue;
            Makeshift body = Bodies.body(r.id);
            boolean here = p.level().dimension() == (body != null ? body.level().dimension() : r.home.dimension());
            if (here && p.position().distanceTo(body != null ? body.position() : Vec3.atBottomCenterOf(r.home.pos())) < FORGOTTEN) continue;
            forget(server, r);
        }
    }

    static void forget(MinecraftServer server, Record r) {
        Makeshift body = Bodies.body(r.id);
        if (body != null) body.discard();
        Records.forget(server, r);
    }

    // ---- Where they all are ----

    /** Where one somebody is: which one, by its record and its dots; the dimension; the place, or null for one in its owner's pack; and the floor of the Abyss, or {@link #NOWHERE}. */
    public record Whereabouts(UUID id, int dots, ResourceKey<Level> dimension, @Nullable Vec3 at, int floor) {}

    /** Where each of a player's somebodies is, and each wild one they have met that came to find them. In no order. */
    public static List<Whereabouts> where(ServerPlayer p) {
        List<Whereabouts> all = new ArrayList<>();
        for (Record r : Records.book(p.level().getServer()).everybody()) if (p.getUUID().equals(r.owner) || r.owner == null && r.woken && p.getUUID().equals(r.meant)) all.add(where(p, r));
        return all;
    }

    private static Whereabouts where(ServerPlayer p, Record r) {
        if (r.state == Record.POCKETED && SomebodyItem.carries(p, r)) return new Whereabouts(r.id, r.dots, p.level().dimension(), null, floor(p.level(), p.position()));
        Makeshift body = Bodies.body(r.id);
        if (body != null) return new Whereabouts(r.id, r.dots, body.level().dimension(), body.position(), floor(body.level(), body.position()));
        // Its item is lost, or nobody is near enough for it to be up: it will be at home.
        GlobalPos home = r.home == null || r.state == Record.POCKETED && !r.settled ? Bodies.bed(p) : r.home;
        Vec3 at = Vec3.atBottomCenterOf(home.pos());
        return new Whereabouts(r.id, r.dots, home.dimension(), at, floor(home.dimension(), at));
    }
}
