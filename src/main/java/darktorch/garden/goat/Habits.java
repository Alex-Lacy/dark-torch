package darktorch.garden.goat;

import darktorch.darkness.DarknessField;
import darktorch.ModParticles;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** What the mark that leads makes a goat do now and then, at home with nothing on. None of it makes a sound of its own, and nothing it leaves is more than a look. */
final class Habits {
    private Habits() {}

    /** Ticks between one time and the next: at least this, and up to as much again. Then how soon it looks again if it can't just now. */
    private static final int BETWEEN = 400, AGAIN = 60;
    /** Ticks into a sneeze that it comes out, and that a habit can take in all. */
    private static final int SNEEZES = 16, LONGEST = 600;
    /** Blocks: how near its owner has to be to be hopped up to or looked at, and to have a hand worth mouthing. */
    private static final int KNOWS = 14, HAND = 6;

    /** By goat: when it's due, and how many times it has been. */
    private static final Map<UUID, Integer> DUE = new HashMap<>(), TIMES = new HashMap<>();
    /** Goats led by their embers, and those of them that are in the air. */
    private static final Set<Kid> BURNING = new HashSet<>(), ALOFT = new HashSet<>();
    /** Forked ones that somebody has just petted, and those that spark because of it, with the ticks left of that. */
    private static final Set<Kid> PETTED = new HashSet<>();
    private static final Map<Kid, Integer> SPARKS = new HashMap<>();

    static void clear() {
        DUE.clear();
        TIMES.clear();
        BURNING.clear();
        ALOFT.clear();
        PETTED.clear();
        SPARKS.clear();
    }

    static @Nullable Mark lead(GoatRecord g) {
        return g.lead < 0 ? null : g.worn.get(Mark.Place.values()[g.lead]);
    }

    // ---- When ----

    /** Every half second. */
    static void pass(MinecraftServer server) {
        Fold fold = Fold.of(server);
        int now = server.getTickCount();
        BURNING.clear();
        for (GoatRecord g : fold.goats()) {
            Mark mark = lead(g);
            Views.Body b = fold.views.body(g.id);
            if (mark == Mark.BURNED && b != null && b.stands()) BURNING.add(b.kid());
            Kid kid = mark == null ? null : GoatHabits.home(fold, g);
            if (kid == null) {
                DUE.remove(g.id);
                continue;
            }
            int due = DUE.computeIfAbsent(g.id, k -> now + between(g.id));
            if (now < due || !GoatHabits.bored(kid)) continue;
            if (!begins(kid, mark, false)) DUE.put(g.id, now + AGAIN);
            else {
                TIMES.merge(g.id, 1, Integer::sum);
                DUE.put(g.id, now + between(g.id));
            }
        }
        ALOFT.retainAll(BURNING);
    }

    private static int between(UUID id) {
        return BETWEEN + GoatHabits.own(id, TIMES.getOrDefault(id, 0), BETWEEN);
    }

    /** For the camera: at once, whoever's looking. */
    static boolean now(Kid kid) {
        if (kid.heldBy() instanceof GoatHabits.Routine r) r.ends();
        Mark mark = lead(kid.goat());
        return mark != null && GoatHabits.free(kid) && begins(kid, mark, true);
    }

    /** Only what's left behind by hops and hands; it chooses nothing. */
    static void tick(MinecraftServer server) {
        if (server.getTickCount() % 2 == 0) for (Kid kid : BURNING) {
            if (kid.isRemoved()) continue;
            if (kid.hopping()) ALOFT.add(kid);
            else if (ALOFT.remove(kid)) embers(kid);
        }
        // Whoever minds a hand has had their say by now: it's a petting if that's how the goat took it.
        for (Kid kid : PETTED) if (!kid.isRemoved() && (kid.playing() == Kid.Act.GREET || kid.playing() == Kid.Act.PROUD)) SPARKS.put(kid, 24);
        PETTED.clear();
        SPARKS.entrySet().removeIf(e -> {
            Kid kid = e.getKey();
            if (kid.isRemoved()) return true;
            // One mote at a time, that glows and fades slowly.
            if (e.getValue() % 6 == 0) ((ServerLevel) kid.level()).sendParticles(ParticleTypes.END_ROD, kid.getX(), kid.getY() + 0.65, kid.getZ(), 1, 0.2, 0.12, 0.2, 0.01);
            e.setValue(e.getValue() - 1);
            return e.getValue() <= 0;
        });
    }

    /** Its owner's empty hand. */
    static void petted(ServerPlayer p, Kid kid) {
        GoatRecord g = kid.goat();
        if (g != null && lead(g) == Mark.STRUCK && g.owner.equals(p.getUUID()) && !kid.busy()) PETTED.add(kid);
    }

    // ---- What ----

    /** Takes it, or false if there's nothing for that mark to do here just now. */
    private static boolean begins(Kid kid, Mark mark, boolean staged) {
        ServerLevel level = (ServerLevel) kid.level();
        ServerPlayer owner = GoatHabits.near(kid, KNOWS);
        // It stands still for somebody who has come right up to it, but for the habits that are meant for them.
        if (!staged && mark != Mark.MAULED && mark != Mark.HUNGRY && owner != null && kid.distanceTo(owner) < 4.5 && looks(owner, kid, 0.85)) return false;
        return switch (mark) {
            case BURNED -> {
                GoatHabits.Routine r = takes(kid, mark);
                r.then(() -> sneezes(r, kid, false));
                yield true;
            }
            case BLASTED -> {
                GoatHabits.Routine r = takes(kid, mark);
                r.plays(kid, Kid.Act.SWELL).then(() -> sneezes(r, kid, true));
                yield true;
            }
            case DROWNED -> {
                BlockPos by = owner == null || !owner.onGround() ? null : beside(kid, owner);
                if (by == null && !staged) yield false;
                GoatHabits.Routine r = takes(kid, mark);
                if (by != null) r.goes(kid, by).then(() -> kid.face(owner));
                r.then(() -> {
                    kid.play(Kid.Act.SHAKE_DRY);
                    for (int t = 7; t <= 25; t += 3) r.in(t, () -> level.sendParticles(ParticleTypes.SPLASH, kid.getX(), kid.getY() + 0.6, kid.getZ(), 7, 0.35, 0.2, 0.35, 0.1));
                });
                yield true;
            }
            case FROZEN -> slides(kid, mark);
            case MAULED -> {
                if (!staged && (owner == null || !looks(owner, kid, 0.95) || !owner.hasLineOfSight(kid))) yield false;
                takes(kid, mark).then(() -> {
                    if (owner != null) kid.face(owner);
                    kid.play(Kid.Act.PLAY_DEAD);
                });
                yield true;
            }
            case FELL -> {
                int from = kid.standing().getY();
                // Up as high as it can, or else only over, and down again.
                takes(kid, mark).then(() -> GoatHabits.hops(kid, Hop.DROP, p -> p.getY() >= from, p -> Math.abs(across(kid, p) - 2) - p.getY() * 3))
                        .rests(10).then(() -> GoatHabits.hops(kid, Hop.DROP, p -> true, p -> Math.abs(across(kid, p) - 2) + p.getY() * 3));
                yield true;
            }
            case SHOT -> {
                BlockPos from = kid.standing();
                takes(kid, mark).then(() -> GoatHabits.hops(kid, Hop.LONG, p -> !p.equals(from), p -> Math.abs(p.getY() - from.getY()) - across(kid, p))).plays(kid, Kid.Act.PROUD);
                yield true;
            }
            case THROWN -> perches(kid, mark, GoatHabits.seek(kid, 6, p -> Perches.raised(level, p), p -> p.distSqr(kid.standing())));
            case PRICKED -> perches(kid, mark, GoatHabits.seek(kid, 8, p -> level.getBlockState(p).is(BlockTags.FENCES) || level.getBlockState(p).is(BlockTags.WALLS), p -> p.distSqr(kid.standing())));
            case WEBBED -> perches(kid, mark, GoatHabits.seek(kid, 8, p -> walled(level, p) != null, p -> p.distSqr(kid.standing())));
            case DARK -> {
                BlockPos to = GoatHabits.seek(kid, Idle.FOLD, p -> true, p -> gloom(level, p) + Math.sqrt(p.distSqr(kid.standing())) * 0.05);
                if (to == null) yield false;
                takes(kid, mark).goes(kid, to).then(() -> {
                    if (GoatHabits.near(kid, 32) instanceof ServerPlayer p) kid.face(p);
                }).rests(60);
                yield true;
            }
            case DIZZY -> {
                GoatHabits.Routine r = takes(kid, mark);
                double turn = kid.getRandom().nextDouble() * Math.PI * 2;
                for (int k = 0; k < 3; k++) {
                    double way = turn + k * Math.PI * 2 / 3;
                    r.then(() -> {
                        Vec3 to = kid.position().add(Math.cos(way) * 1.4, 0, Math.sin(way) * 1.4);
                        GoatHabits.hops(kid, Hop.TWIST, p -> true, p -> Vec3.atBottomCenterOf(p).subtract(to).horizontalDistance() + Math.abs(p.getY() + 1 - to.y));
                    });
                }
                yield true;
            }
            case HUNGRY -> {
                ServerPlayer p = GoatHabits.near(kid, HAND);
                if (!staged && (p == null || p.getMainHandItem().isEmpty())) yield false;
                takes(kid, mark).then(() -> {
                    if (p != null) kid.face(p);
                    kid.play(Kid.Act.MUNCH);
                }).rests(50);
                yield true;
            }
            case SCULKED -> {
                takes(kid, mark).plays(kid, Kid.Act.WATCH).rests(80);
                yield true;
            }
            // Struck waits for a hand. The wheel and what the Abyss leaves have none of their own yet; Chesed's cloud goes with it anyway.
            default -> false;
        };
    }

    private static GoatHabits.Routine takes(Kid kid, Mark mark) {
        return GoatHabits.Routine.takes(mark.getSerializedName(), List.of(kid), LONGEST);
    }

    /** Up onto somewhere of its mark's own kind, to be admired there. The thrown ones butt the air first. */
    private static boolean perches(Kid kid, Mark mark, @Nullable BlockPos to) {
        ServerLevel level = (ServerLevel) kid.level();
        // With nothing of that kind here, any perch does.
        if (to == null) to = GoatHabits.seek(kid, 6, p -> Perches.raised(level, p), p -> p.distSqr(kid.standing()));
        if (to == null) return false;
        BlockPos at = to;
        GoatHabits.Routine r = takes(kid, mark).goes(kid, at);
        if (mark == Mark.WEBBED) r.then(() -> {
            // Its back to the wall.
            if (walled(level, at) instanceof Direction d) kid.setYRot(d.getOpposite().toYRot());
        });
        if (mark == Mark.THROWN) r.plays(kid, Kid.Act.BUTT);
        r.plays(kid, Kid.Act.PROUD);
        return true;
    }

    /** A hop, and then one block more the same way, low. */
    private static boolean slides(Kid kid, Mark mark) {
        ServerLevel level = (ServerLevel) kid.level();
        BlockPos from = kid.standing(), middle = GoatHabits.fold(kid).views.anchor(kid);
        if (middle == null) return false;
        List<Direction> ways = new ArrayList<>(Direction.Plane.HORIZONTAL.stream().toList());
        java.util.Collections.rotate(ways, kid.getRandom().nextInt(4));
        for (int far = 2; far >= 1; far--) for (Direction d : ways) {
            BlockPos on = from.relative(d, far), end = on.relative(d);
            if (!Perches.within(end, middle, Idle.FOLD) || !Perches.stands(level, on) || !Perches.stands(level, end)) continue;
            takes(kid, mark).then(() -> kid.hop(on, 0, Hop.PLAIN)).then(() -> {
                if (kid.standing().equals(on)) kid.hop(end, 0, Hop.PLAIN);
            });
            return true;
        }
        return false;
    }

    /** Somewhere right by its owner, but not under their feet, or null. */
    private static @Nullable BlockPos beside(Kid kid, ServerPlayer p) {
        BlockPos on = Follow.support(p);
        return on == null ? null : GoatHabits.seek(kid, KNOWS, q -> !q.equals(on) && q.closerThan(on, 2) && Math.abs(q.getY() - on.getY()) <= 1, q -> q.distSqr(kid.standing()));
    }

    private static double across(Kid kid, BlockPos p) {
        return Vec3.atBottomCenterOf(p).subtract(kid.position()).horizontalDistance();
    }

    private static boolean looks(ServerPlayer p, Kid kid, double how) {
        return p.getViewVector(1).dot(kid.getEyePosition().subtract(p.getEyePosition()).normalize()) > how;
    }

    private static @Nullable Direction walled(ServerLevel level, BlockPos p) {
        for (Direction d : Direction.Plane.HORIZONTAL) if (level.getBlockState(p.above().relative(d)).isFaceSturdy(level, p.above().relative(d), d.getOpposite())) return d;
        return null;
    }

    /** How light it is there, and less than nothing in the dark torches' own dark. */
    private static double gloom(ServerLevel level, BlockPos p) {
        return level.getMaxLocalRawBrightness(p.above()) - (DarknessField.of(level).darknessIgnoring(p.getX(), p.getY() + 1, p.getZ(), -1) > 0 ? 8 : 0);
    }

    // ---- What's seen of it ----

    /** A few by its feet, that lie where they fell. */
    private static void embers(Kid kid) {
        ((ServerLevel) kid.level()).sendParticles(ParticleTypes.SMALL_FLAME, kid.getX(), kid.getY() + 0.05, kid.getZ(), 4, 0.18, 0.02, 0.18, 0);
    }

    private static void sneezes(GoatHabits.Routine r, Kid kid, boolean soot) {
        kid.play(Kid.Act.SNEEZE);
        r.in(SNEEZES, () -> {
            ServerLevel level = (ServerLevel) kid.level();
            Vec3 at = GoatHabits.nose(kid), ahead = GoatHabits.ahead(kid), side = ahead.cross(new Vec3(0, 1, 0));
            if (soot) {
                level.sendParticles(ModParticles.SOOT.get(), at.x, at.y, at.z, 14, 0.12, 0.1, 0.12, 0.015);
                return;
            }
            // One ring, that widens as it goes.
            for (int k = 0; k < 12; k++) {
                double a = k * Math.PI / 6;
                Vec3 out = side.scale(Math.cos(a)).add(0, Math.sin(a), 0), from = at.add(out.scale(0.12)), way = out.add(ahead);
                level.sendParticles(ParticleTypes.SMOKE, from.x, from.y, from.z, 0, way.x, way.y, way.z, 0.04);
            }
        });
    }
}
