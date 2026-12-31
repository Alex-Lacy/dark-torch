package darktorch.garden.yard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The Old School, once they've been beaten (The Yard, section 11): now and then one or two of them drop in for a while by day, to play with whoever's there, and show them things. */
final class OldFriends {
    private OldFriends() {}

    /** Ticks: how long they stay, at least how long till they're back and as much again by chance, to hop off in, and between looks. */
    static final int STAYS = 3600;
    private static final int AWAY = 6000, LEAVES = 400;
    static final int EVERY = 100;
    private static final double NEAR = 24;

    private static final class Visit {
        final List<YardChild> who = new ArrayList<>();
        Vec3 edge = Vec3.ZERO;
        long until, next;
    }

    private static final Map<UUID, Visit> ALL = new HashMap<>();

    static void clear() {
        ALL.clear();
    }

    static List<YardChild> here(UUID owner) {
        Visit v = ALL.get(owner);
        return v == null ? List.of() : v.who;
    }

    static void tick(ServerLevel level) {
        long now = level.getGameTime();
        for (ServerPlayer p : level.players()) {
            Visit v = ALL.computeIfAbsent(p.getUUID(), k -> {
                Visit first = new Visit();
                first.next = now + AWAY / 4 + level.getRandom().nextInt(AWAY);
                return first;
            });
            if (v.who.isEmpty() && now >= v.next && Arrival.day(level)) comes(p);
        }
        for (Map.Entry<UUID, Visit> e : ALL.entrySet()) {
            Visit v = e.getValue();
            if (v.who.isEmpty() || v.who.getFirst().level() != level) continue;
            boolean day = FieldDay.of(e.getKey()) != null, off = now > v.until + LEAVES;
            // They know when they'd be in the way.
            if (day || now > v.until || !Arrival.day(level)) for (YardChild c : v.who) if (!c.entityTags().contains("garden_yard_off")) {
                c.addTag("garden_yard_off");
                c.startsSoon(List.of(Steps.doing(Acts.WAVE, 24, null), Floors.ifCan(v.edge, 0, 3), Steps.doing(Acts.WAVE, 24, null), Steps.then(() -> goes(level, c))));
                if (now <= v.until) v.until = now;
            }
            if (off) v.who.forEach(c -> goes(level, c));
            v.who.removeIf(YardChild::isRemoved);
            if (v.who.isEmpty()) v.next = now + AWAY + level.getRandom().nextInt(AWAY);
        }
    }

    private static void goes(ServerLevel level, YardChild c) {
        if (c.isRemoved()) return;
        c.puff(level);
        c.discard();
    }

    /** They've had enough of it for today. */
    static void leave(UUID owner) {
        Visit v = ALL.get(owner);
        if (v != null) v.until = 0;
    }

    /** False if they've not been beaten yet, or there's nobody at home to see. */
    static boolean comes(ServerPlayer p) {
        ServerLevel level = p.level();
        Life.Spot yard = Lives.of(level.getServer()).yard(p.getUUID());
        if (FieldDays.of(level.getServer()).sheet(p.getUUID()).won() < School.values().length || yard == null || yard.dimension() != level.dimension() || p.position().distanceTo(yard.at()) > NEAR || FieldDay.of(p.getUUID()) != null || !here(p.getUUID()).isEmpty()) return false;
        List<YardChild> theirs = FieldDay.theirs(level, p.getUUID());
        Vec3 edge = theirs.isEmpty() ? null : edge(level, yard.at(), theirs.getFirst().position());
        if (edge == null) return false;
        Visit v = ALL.computeIfAbsent(p.getUUID(), k -> new Visit());
        v.edge = edge;
        v.until = level.getGameTime() + STAYS;
        int many = 1 + level.getRandom().nextInt(2);
        for (int i = 0; i < many; i++) {
            YardChild c = Yard.CHILD.get().create(level, EntitySpawnReason.COMMAND);
            c.addTag(Tricks.PASSING);
            Vec3 at = i == 0 ? edge : Hops.nearest(level, edge, 3, x -> x.distanceTo(edge) > 0.8);
            c.snapTo(at == null ? edge : at, 0, 0);
            c.freed(true);
            c.face(2);
            c.leaning(School.OLD.lean);
            Part wears = School.OLD.wears.get((i + level.getRandom().nextInt(School.OLD.wears.size())) % School.OLD.wears.size());
            c.wear(wears.place, wears, Part.LARGEST);
            c.temperament(Temperament.values()[level.getRandom().nextInt(Temperament.values().length)]);
            c.setData(FieldDay.STONE, School.OLD.ordinal() + 1);
            c.livesAt(yard.at());
            level.addFreshEntity(c);
            v.who.add(c);
            YardChild to = theirs.get(i % theirs.size());
            c.starts(List.of(Steps.doing(Acts.IDLE, 4 + 14 * i, null), Floors.ifCan(to.position(), 1, 3), Steps.doing(Acts.WAVE, 24, to.position())), null);
        }
        return true;
    }

    /** Somewhere at the edge of the yard with a way in to there, out of sight if there's anywhere like that. */
    static @Nullable Vec3 edge(ServerLevel level, Vec3 yard, Vec3 near) {
        for (int i = 0; i < 32; i++) {
            Vec3 way = Vec3.directionFromRotation(0, i * 45 + (i >= 16 ? 22 : 0)).scale(i % 16 >= 8 ? 10 : 14);
            Vec3 v = Hops.nearest(level, yard.add(way), 2, x -> true);
            if (v == null || i < 16 && Arrival.seen(level, v)) continue;
            Vec3 there = Hops.nearest(level, near, 3, x -> x.distanceTo(near) > 1);
            if (there != null && Hops.route(level, v, there, yard, List.of()) != null) return v;
        }
        return null;
    }
}
