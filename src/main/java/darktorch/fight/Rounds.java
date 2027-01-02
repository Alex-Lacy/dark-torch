package darktorch.fight;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssMap.Island;
import darktorch.abyss.AbyssMap.Kind;
import darktorch.abyss.Slabs;
import darktorch.abyss.mob.Raven;
import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * Where the Procession walks when nobody's fighting it. There's one to every so much of Gevurah, and each goes round and round the same twenty or
 * so islands. Where it is follows from the world's clock, so it needs no land and no body until somebody comes near it.
 */
public final class Rounds {
    private Rounds() {}

    /** The room each has to itself, across and down, and how far inside that it keeps. */
    public static final int ACROSS = 800, DEEP = 320, INSIDE = 70;
    /** Once round, and how long each of its two rests is, in ticks. */
    public static final int LAP = 24000, REST = 4800;
    private static final int MOST = 20, LEAST = 6;
    private static final double REACH = 45, COMES = 160, GOES = 210;

    /** One round. It may be there and back, in which case it has the same island in it twice. */
    public record Walk(String key, List<Island> islands, long from) {
        private int legs() {
            return (LAP - 2 * REST) / islands.size();
        }

        private int first() {
            return islands.size() / 4;
        }

        private int second() {
            return islands.size() * 3 / 4;
        }

        private long in(long time) {
            return Math.floorMod(time + from, (long) LAP);
        }

        /** Which of them it's on. */
        public int at(long time) {
            long t = in(time);
            for (int k = 0; k < islands.size(); k++) if ((t -= legs() + (rest(k) ? REST : 0)) < 0) return k;
            return islands.size() - 1;
        }

        private boolean rest(int k) {
            return k == first() || k == second();
        }

        /** Whether it's lying still there. */
        public boolean rests(long time) {
            int k = at(time);
            return rest(k) && here(time) > legs() * 0.7 && here(time) < legs() * 0.7 + REST;
        }

        /** How long it has been on this one, and how long until it leaves for the next. */
        public long here(long time) {
            long t = in(time);
            for (int k = 0; k < islands.size(); k++) {
                long d = legs() + (rest(k) ? REST : 0);
                if (t < d) return t;
                t -= d;
            }
            return 0;
        }

        public long leaves(long time) {
            return legs() + (rest(at(time)) ? REST : 0) - here(time);
        }

        public Island get(int k) {
            return islands.get(Math.floorMod(k, islands.size()));
        }

        /** Where in the round an island is, the nearest to a given place in it, or -1. */
        public int of(Island i, int near) {
            int n = islands.size(), best = -1, least = n + 1;
            for (int k = 0; k < n; k++) {
                if (islands.get(k).hash() != i.hash()) continue;
                int d = Math.min(Math.floorMod(k - near, n), Math.floorMod(near - k, n));
                if (d < least) {
                    least = d;
                    best = k;
                }
            }
            return best;
        }
    }

    private static final Walk NONE = new Walk("", List.of(), 0);
    private static final Map<AbyssMap, Map<String, CompletableFuture<Walk>>> WALKS = Collections.synchronizedMap(new WeakHashMap<>());

    private static CompletableFuture<Walk> walk(AbyssMap map, long bx, long by, long bz, boolean now) {
        Map<String, CompletableFuture<Walk>> all = WALKS.computeIfAbsent(map, m -> new ConcurrentHashMap<>());
        String key = bx + "." + by + "." + bz;
        CompletableFuture<Walk> mine = new CompletableFuture<>(), was = all.putIfAbsent(key, mine);
        if (was != null) return was;
        Runnable does = () -> {
            try {
                mine.complete(find(map, key, bx, by, bz));
            } catch (RuntimeException e) {
                mine.complete(NONE);
                throw e;
            }
        };
        if (now) does.run();
        else net.minecraft.util.Util.backgroundExecutor().execute(does);
        return mine;
    }

    /** The round that a place on Gevurah's map has, or null if nothing walks there. Takes a while the first time. */
    public static @Nullable Walk walk(AbyssMap map, double x, double y, double z) {
        Walk w = walk(map, (long) Math.floor(x / ACROSS), (long) Math.floor(y / DEEP), (long) Math.floor(z / ACROSS), true).join();
        return w == NONE ? null : w;
    }

    /** Whether an island is on one. */
    public static boolean walked(AbyssMap map, Island i) {
        if (i.slab() != AbyssMap.GEVURAH || !free(i) || !inside(i, (long) Math.floor(i.x() / ACROSS), (long) Math.floor(i.y() / DEEP), (long) Math.floor(i.z() / ACROSS))) return false;
        return walk(map, i.x(), i.y(), i.z()) instanceof Walk w && w.of(i, 0) >= 0;
    }

    public static @Nullable Rim rim(Island i) {
        return Procession.rim(i);
    }

    private static boolean inside(Island i, long bx, long by, long bz) {
        return i.x() > bx * ACROSS + INSIDE && i.x() < (bx + 1) * ACROSS - INSIDE && i.z() > bz * ACROSS + INSIDE && i.z() < (bz + 1) * ACROSS - INSIDE && i.y() > by * DEEP + 30 && i.y() < (by + 1) * DEEP - 20;
    }

    /** Nothing else of any size lives on it or stands on it. */
    private static boolean free(Island i) {
        if (i.find() >= 0 || i.kind() == Kind.TRIAL || i.kind() == Kind.FIND || i.kind() == Kind.ARRIVAL || i.kind() == Kind.WELL) return false;
        for (Lairs.Lair l : Lairs.all()) if (l.has(i)) return false;
        return true;
    }

    private static Walk find(AbyssMap map, String key, long bx, long by, long bz) {
        double mx = (bx + 0.5) * ACROSS, mz = (bz + 0.5) * ACROSS, wide = ACROSS * 0.27;
        List<Island> all = map.islands(AbyssMap.GEVURAH, bx * ACROSS, bz * ACROSS, (bx + 1) * ACROSS, (bz + 1) * ACROSS, by * DEEP, (by + 1) * DEEP);
        List<Island> may = new ArrayList<>(all.stream().filter(i -> inside(i, bx, by, bz) && free(i)).toList());
        if (may.size() < LEAST) return NONE;
        long h = new java.util.SplittableRandom(all.stream().mapToLong(Island::hash).reduce(0, (a, b) -> a ^ b)).nextLong();
        double turn = AbyssMap.unit(h, 0) * Math.PI * 2;
        Map<Long, Boolean> ways = new HashMap<>();
        // Out from one side of its room and round the middle of it, always to whichever's most nearly on the way.
        may.sort(java.util.Comparator.comparingDouble(i -> Math.hypot(i.x() - mx - Math.cos(turn) * wide, i.z() - mz - Math.sin(turn) * wide) + Math.abs(i.y() - (by + 0.5) * DEEP)));
        List<Island> best = List.of();
        for (int s = 0; s < Math.min(3, may.size()); s++) {
            Island start = may.get(s);
            List<Island> path = new ArrayList<>(List.of(start));
            Set<Long> been = new HashSet<>(Set.of(start.hash()));
            double gone = 0;
            while (path.size() < MOST) {
                Island at = path.getLast();
                double a = Math.atan2(at.z() - mz, at.x() - mx);
                Island next = null;
                double least = 1.6, by2 = 0;
                List<Island> near = new ArrayList<>(may);
                near.removeIf(o -> been.contains(o.hash()) || !close(at, o));
                Map<Island, double[]> worth = new HashMap<>();
                for (Island o : near) {
                    double on = Math.atan2(Math.sin(Math.atan2(o.z() - mz, o.x() - mx) - a), Math.cos(Math.atan2(o.z() - mz, o.x() - mx) - a));
                    worth.put(o, new double[] {Math.abs(on - 0.4) + Math.abs(Math.hypot(o.x() - mx, o.z() - mz) - wide) / 260 + Math.abs(o.y() - start.y()) / 300, on});
                }
                near.sort(java.util.Comparator.comparingDouble(o -> worth.get(o)[0]));
                for (Island o : near) if (worth.get(o)[0] < least && way(ways, all, at, o)) {
                    next = o;
                    by2 = worth.get(o)[1];
                    break;
                }
                if (next == null) break;
                path.add(next);
                been.add(next.hash());
                gone += by2;
                if (gone > Math.PI * 2 - 1) break;
            }
            if (gone > Math.PI * 1.2 && back(ways, all, may, path, been) instanceof List<Island> home) {
                path.addAll(home);
                best = path;
                break;
            }
            // There and back.
            if (path.size() > best.size() / 2 + 1) {
                best = new ArrayList<>(path);
                for (int k = path.size() - 2; k > 0; k--) best.add(path.get(k));
            }
        }
        return best.size() < LEAST ? NONE : new Walk(key, List.copyOf(best), Math.floorMod(h, (long) LAP));
    }

    /** From the end of it to the start, through islands it hasn't been on. */
    private static @Nullable List<Island> back(Map<Long, Boolean> ways, List<Island> all, List<Island> may, List<Island> path, Set<Long> been) {
        Island from = path.getLast(), to = path.getFirst();
        Map<Island, Island> came = new HashMap<>();
        Deque<Island> todo = new ArrayDeque<>(List.of(from));
        came.put(from, from);
        int asked = 0;
        while (!todo.isEmpty() && asked < 60) {
            Island at = todo.poll();
            if (close(at, to) && way(ways, all, at, to)) {
                List<Island> out = new ArrayList<>();
                for (Island i = at; i != from; i = came.get(i)) out.addFirst(i);
                return out;
            }
            for (Island o : may) {
                // Never further from home than it was.
                if (came.containsKey(o) || been.contains(o.hash()) || !close(at, o) || Math.hypot(o.x() - to.x(), o.z() - to.z()) > Math.hypot(at.x() - to.x(), at.z() - to.z()) + 30) continue;
                asked++;
                if (!way(ways, all, at, o)) continue;
                came.put(o, at);
                todo.add(o);
            }
        }
        return null;
    }

    private static boolean close(Island a, Island b) {
        return Math.hypot(a.x() - b.x(), a.z() - b.z()) < (a.r() + b.r()) * 1.15 + REACH && Math.abs(a.y() - b.y()) < REACH + 30;
    }

    private static boolean way(Map<Long, Boolean> ways, List<Island> all, Island a, Island b) {
        return ways.computeIfAbsent(a.hash() ^ b.hash(), k -> {
            Rim r = Procession.rim(a), s = r == null ? null : Procession.rim(b);
            if (s == null) return false;
            List<Island> about = all.stream().filter(i -> Math.hypot(i.x() - (a.x() + b.x()) / 2, i.z() - (a.z() + b.z()) / 2) < 190 && Math.abs(i.y() - (a.y() + b.y()) / 2) < 90).toList();
            return r.to(s, about, REACH) != null;
        });
    }

    // ---- In the world ----

    private static final Map<String, WeakReference<Procession>> HERE = new HashMap<>();
    /** What was left of one that somebody ran from, and until when it stays hurt. */
    private record Worn(double left, long until) {}

    private static final Map<String, Worn> WORN = new HashMap<>();

    static void register(IEventBus bus) {
        bus.addListener(Rounds::tick);
        bus.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e) -> {
            HERE.clear();
            WORN.clear();
            WALKS.clear();
        });
    }

    static void worn(String key, double left, long until) {
        WORN.put(key, new Worn(left, until));
    }

    /** The one that walks a round, if it has a body now. */
    public static @Nullable Procession here(String key) {
        WeakReference<Procession> p = HERE.get(key);
        return p == null || p.get() == null || p.get().isRemoved() ? null : p.get();
    }

    private static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Abyss.LEVEL || level.getGameTime() % 20 != 7) return;
        boolean peace = level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL;
        for (WeakReference<Procession> w : List.copyOf(HERE.values())) if (w.get() instanceof Procession p && !p.isRemoved() && p.level() == level && !p.roused() && !p.isDeadOrDying()) {
            if (peace || !level.isPositionEntityTicking(p.blockPosition()) || level.players().stream().noneMatch(q -> !q.isSpectator() && near(p, q))) p.discard();
        }
        if (peace) return;
        Set<String> seen = new HashSet<>();
        AbyssMap map = AbyssLight.map(level);
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || Slabs.slabAt((long) Math.floor(p.getX()), (long) Math.floor(p.getZ())) != AbyssMap.GEVURAH) continue;
            Vec3 v = Slabs.virtual(p.position());
            for (long bx = (long) Math.floor((v.x - COMES) / ACROSS); bx <= Math.floor((v.x + COMES) / ACROSS); bx++)
                for (long bz = (long) Math.floor((v.z - COMES) / ACROSS); bz <= Math.floor((v.z + COMES) / ACROSS); bz++)
                    for (long by = (long) Math.floor((v.y - COMES) / DEEP); by <= Math.floor((v.y + COMES) / DEEP); by++) {
                        Walk w = walk(map, bx, by, bz, false).getNow(NONE);
                        if (w != NONE && seen.add(w.key)) comes(level, w, v, p.position().subtract(v));
                    }
        }
    }

    private static boolean near(Procession p, ServerPlayer q) {
        for (int k = 0; k < Procession.PLATES; k += 13) if (p.getParts()[k].distanceToSqr(q) < GOES * GOES) return true;
        return false;
    }

    /** If somebody's near where it is, it's there, and they didn't see it come. */
    private static void comes(ServerLevel level, Walk w, Vec3 v, Vec3 off) {
        long now = level.getGameTime();
        int k = w.at(now);
        Island i = w.get(k);
        // The crows know before it's there.
        Island next = w.leaves(now) < 260 ? w.get(k + 1) : i;
        if (w.leaves(now) < 260 || w.here(now) < 300) for (Raven r : level.getEntitiesOfClass(Raven.class, AABB.ofSize(new Vec3(next.x(), next.y() + 8, next.z()).add(off), next.r() * 2.2, 50, next.r() * 2.2))) r.scared();
        if (here(w.key) != null || Lairs.Ledger.of(level).away("procession/" + w.key)) return;
        if (Math.hypot(i.x() - v.x, i.z() - v.z) - i.r() > COMES || Math.abs(i.y() - v.y) > COMES) return;
        Rim r = Procession.rim(i);
        if (r == null) return;
        Procession.Land land = Procession.land(level, new Vec3(i.x(), i.y(), i.z()).add(off));
        if (land == null) return;
        boolean rests = w.rests(now);
        for (int t = 0; t < 12; t++) {
            double at = r.length() * (t / 12.0), in = rests || t % 2 == 0 ? Rim.UNDER : Rim.LIP;
            if (unseen(level, r, at, in, off)) {
                Procession p = FightMobs.PROCESSION.get().create(level, EntitySpawnReason.TRIGGERED);
                if (p == null || !p.put(land, i, at, in, 1)) return;
                p.walks(w);
                if (WORN.get(w.key) instanceof Worn o && o.until > now) p.hurtAlready(o.left, o.until);
                p.lair("procession/" + w.key);
                level.addFreshEntity(p);
                HERE.put(w.key, new WeakReference<>(p));
                return;
            }
        }
    }

    /** Whether all of it could be there and nobody would see it. */
    private static boolean unseen(ServerLevel level, Rim r, double at, double in, Vec3 off) {
        for (int k = 0; k <= Procession.LONG; k += 9) {
            Vec3 a = r.at(at - k, in).pos().add(off);
            if (!level.isPositionEntityTicking(BlockPos.containing(a))) return false;
            Vec3 o = a.add(0, in < 0 ? -1.5 : 1.5, 0);
            for (ServerPlayer p : level.players()) {
                double d = p.getEyePosition().distanceTo(o);
                if (p.isSpectator() || d > 260) continue;
                if (d < 24) return false;
                if (level.clip(new ClipContext(p.getEyePosition(), o, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, p)).getType() == HitResult.Type.MISS) return false;
            }
        }
        return true;
    }
}
