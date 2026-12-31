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
import net.minecraft.core.particles.BlockParticleOption;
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
    private static final int KNOWS = 14, HAND = 6, HEARS = 8, ADMIRES = 4;

    /** By goat: when it's due, and how many times it has been. */
    private static final Map<UUID, Integer> DUE = new HashMap<>(), TIMES = new HashMap<>();
    /** Goats whose mark shows wherever they land, and those of them that are in the air. */
    private static final Map<Kid, Mark> LANDING = new HashMap<>();
    private static final Set<Kid> ALOFT = new HashSet<>();
    /** Those at home that do as their owner does, and owners who are crouching. */
    private static final Set<Kid> ECHOES = new HashSet<>();
    private static final Set<UUID> CROUCHED = new HashSet<>();
    /** Forked ones that somebody has just petted, and those that spark, because of that or by themselves, with the ticks left of it. */
    private static final Set<Kid> PETTED = new HashSet<>();
    private static final Map<Kid, Integer> SPARKS = new HashMap<>();

    static void clear() {
        DUE.clear();
        TIMES.clear();
        LANDING.clear();
        ALOFT.clear();
        ECHOES.clear();
        CROUCHED.clear();
        PETTED.clear();
        SPARKS.clear();
    }

    /** The pose of that name once there is one, and this one until then. */
    static Kid.@Nullable Act pose(String name, Kid.@Nullable Act until) {
        for (Kid.Act a : Kid.Act.values()) if (a.name().equals(name)) return a;
        return until;
    }

    static @Nullable Mark lead(GoatRecord g) {
        return g.lead < 0 ? null : g.worn.get(Mark.Place.values()[g.lead]);
    }

    // ---- When ----

    /** Every half second. */
    static void pass(MinecraftServer server) {
        Fold fold = Fold.of(server);
        int now = server.getTickCount();
        LANDING.clear();
        ECHOES.clear();
        for (GoatRecord g : fold.goats()) {
            Mark mark = lead(g);
            Views.Body b = fold.views.body(g.id);
            if ((mark == Mark.BURNED || mark == Mark.GEVURAH) && b != null && b.stands()) LANDING.put(b.kid(), mark);
            Kid kid = mark == null ? null : GoatHabits.home(fold, g);
            if (mark == Mark.HOD && kid != null) ECHOES.add(kid);
            if (kid == null) {
                DUE.remove(g.id);
                continue;
            }
            // From when it's over, or one that takes long would begin again at once.
            if (kid.heldBy() instanceof GoatHabits.Routine) DUE.put(g.id, now + between(g, mark));
            int due = DUE.computeIfAbsent(g.id, k -> now + between(g, mark));
            if (now < due || !GoatHabits.bored(kid)) continue;
            if (!begins(kid, mark, false)) DUE.put(g.id, now + AGAIN);
            else {
                if (g.worn(mark) == 2) admired(kid);
                TIMES.merge(g.id, 1, Integer::sum);
                DUE.put(g.id, now + between(g, mark));
            }
        }
        ALOFT.retainAll(LANDING.keySet());
    }

    private static int between(GoatRecord g, Mark mark) {
        int all = BETWEEN + GoatHabits.own(g.id, TIMES.getOrDefault(g.id, 0), BETWEEN);
        // Twice as often once it has ripened.
        return g.worn(mark) > 0 ? all / 2 : all;
    }

    /** One of its flock that's right by it stops to watch. */
    static boolean admired(Kid kid) {
        Fold fold = GoatHabits.fold(kid);
        Kid by = null;
        for (GoatRecord g : fold.of(kid.goat().owner)) if (g != kid.goat() && GoatHabits.home(fold, g) instanceof Kid k && k.level() == kid.level() && k.distanceTo(kid) <= ADMIRES && GoatHabits.bored(k) && (by == null || k.distanceToSqr(kid) < by.distanceToSqr(kid))) by = k;
        if (by == null) return false;
        Kid who = by;
        GoatHabits.Routine.takes("admires", List.of(who), LONGEST).then(() -> {
            who.face(kid);
            who.play(Kid.Act.WATCH);
        }).rests(50);
        return true;
    }

    /** For the camera: at once, whoever's looking. */
    static boolean now(Kid kid) {
        if (kid.heldBy() instanceof GoatHabits.Routine r) r.ends();
        Mark mark = lead(kid.goat());
        return mark != null && GoatHabits.free(kid) && begins(kid, mark, true);
    }

    /** Only what's left behind by hops and hands; it chooses nothing. */
    static void tick(MinecraftServer server) {
        if (server.getTickCount() % 2 == 0) LANDING.forEach((kid, mark) -> {
            if (kid.isRemoved()) return;
            if (kid.hopping()) ALOFT.add(kid);
            else if (ALOFT.remove(kid)) {
                if (mark == Mark.BURNED) embers(kid);
                else dust(kid);
            }
        });
        for (Kid kid : ECHOES) {
            ServerPlayer p = kid.isRemoved() ? null : kid.owner();
            if (p == null) continue;
            if (!p.isCrouching()) CROUCHED.remove(p.getUUID());
            else if (CROUCHED.add(p.getUUID())) echoes(p, false);
        }
        for (GoatHabits.Routine r : GoatHabits.Routine.ALL) if (r.name.equals(Mark.TIFERET.getSerializedName())) follows(r.kids.getFirst());
        // Whoever minds a hand has had their say by now: it's a petting if that's how the goat took it.
        for (Kid kid : PETTED) if (!kid.isRemoved() && (kid.playing() == Kid.Act.GREET || kid.playing() == Kid.Act.PROUD)) {
            // Its fleece stands up.
            if (pose("BRISTLE", null) instanceof Kid.Act up) kid.play(up);
            SPARKS.put(kid, 24);
        }
        PETTED.clear();
        SPARKS.entrySet().removeIf(e -> {
            Kid kid = e.getKey();
            if (kid.isRemoved()) return true;
            // One mote at a time, that glows and fades slowly.
            boolean fleece = kid.playing() == Kid.Act.GREET || kid.playing() == Kid.Act.PROUD || kid.playing() == pose("BRISTLE", null);
            Vec3 at = fleece ? kid.position().add(0, 0.65, 0) : kid.getEyePosition().add(0, 0.3, 0);
            if (e.getValue() % 6 == 0) ((ServerLevel) kid.level()).sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 1, fleece ? 0.2 : 0.08, fleece ? 0.12 : 0.03, fleece ? 0.2 : 0.08, 0.01);
            e.setValue(e.getValue() - 1);
            return e.getValue() <= 0;
        });
    }

    /** The one that stands like a statue turns only its head, after its owner. A body faces the way it goes again every tick, so this has to be said as often. */
    private static void follows(Kid kid) {
        if (kid.isRemoved() || kid.hopping() || kid.playing() != Kid.Act.IDLE || !(GoatHabits.near(kid, KNOWS) instanceof ServerPlayer p)) return;
        Vec3 way = p.position().subtract(kid.position());
        if (way.horizontalDistanceSqr() < 0.01) return;
        float to = (float) (net.minecraft.util.Mth.atan2(-way.x, way.z) * net.minecraft.util.Mth.RAD_TO_DEG);
        kid.setYHeadRot(kid.getYRot() + net.minecraft.util.Mth.clamp(net.minecraft.util.Mth.wrapDegrees(to - kid.getYRot()), -NECK, NECK));
    }

    /** Somebody has jumped, or crouched: any goat of theirs near them that echoes does the same a beat later. */
    static void echoes(ServerPlayer p, boolean jumped) {
        for (Kid kid : ECHOES) {
            if (GoatHabits.near(kid, HEARS) != p || !GoatHabits.free(kid)) continue;
            GoatHabits.Routine r = GoatHabits.Routine.takes("echo", List.of(kid), LONGEST);
            r.then(() -> kid.face(p)).rests(6);
            if (jumped) r.then(() -> spot(kid, Hop.PLAIN));
            // Down on its knees for as long as it takes to see it.
            else r.plays(kid, Kid.Act.WATCH).rests(14);
        }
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
                takes(kid, mark).then(() -> {
                    if (!GoatHabits.hops(kid, Hop.DROP, p -> p.getY() >= from, p -> Math.abs(across(kid, p) - 2) - p.getY() * 3)) spot(kid, Hop.DROP);
                })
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
            case WEBBED -> perches(kid, mark, GoatHabits.seek(kid, 8, p -> Styles.walled(level, p) != null, p -> p.distSqr(kid.standing())));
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
                circles(r, kid, 3, k -> Hop.TWIST);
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
            case WHEEL -> {
                // Three times round, slowly.
                GoatHabits.Routine r = takes(kid, mark);
                float from = kid.getYRot();
                r.then(() -> {
                    for (int t = 1; t <= 3 * CIRCLE; t++) {
                        float turn = from + t * 360f / CIRCLE;
                        r.in(t, () -> kid.setYRot(net.minecraft.util.Mth.wrapDegrees(turn)));
                    }
                }).rests(3 * CIRCLE + 2);
                yield true;
            }
            case CHOKMAH -> {
                // It looks the other way. Its third eye doesn't.
                if (owner == null && !staged) yield false;
                takes(kid, mark).then(() -> {
                    if (owner == null) return;
                    kid.face(owner);
                    kid.setYRot(kid.getYRot() + 150);
                }).rests(80);
                yield true;
            }
            case BINAH -> {
                BlockPos to = GoatHabits.seek(kid, Idle.FOLD, p -> edge(level, p) != null, p -> p.distSqr(kid.standing()));
                if (to == null) yield false;
                GoatHabits.Routine r = takes(kid, mark);
                r.goes(kid, to).then(() -> {
                    if (edge(level, to) instanceof Direction d) kid.setYRot(d.toYRot());
                    kid.play(Kid.Act.WATCH);
                    for (int t = 5; t <= 100; t += 8) r.in(t, () -> level.sendParticles(ParticleTypes.FALLING_WATER, kid.getX(), kid.getY() + 0.45, kid.getZ(), 1, 0.2, 0.02, 0.2, 0));
                }).rests(100);
                yield true;
            }
            case DAAT -> {
                takes(kid, mark).then(() -> spot(kid, Hop.UP)).plays(kid, Kid.Act.PROUD);
                yield true;
            }
            case CHESED -> {
                BlockPos to = GoatHabits.seek(kid, Idle.FOLD, p -> plant(level, p) != null, p -> p.distSqr(kid.standing()));
                if (to == null) yield false;
                GoatHabits.Routine r = takes(kid, mark);
                r.goes(kid, to).then(() -> {
                    if (!(plant(level, to) instanceof Direction d)) return;
                    kid.setYRot(d.toYRot());
                    // On to what's growing there, from as high as its cloud. It's none the wetter for it.
                    Vec3 there = Vec3.atBottomCenterOf(to.above().relative(d));
                    Rains.falls(r, level, there, 100);
                }).rests(100);
                yield true;
            }
            case GEVURAH -> {
                takes(kid, mark).then(() -> spot(kid, Hop.UP)).plays(kid, Kid.Act.PROUD);
                yield true;
            }
            case TIFERET -> {
                boolean sunny = level.isBrightOutside() && !level.isRaining();
                BlockPos to = !sunny && !staged ? null : GoatHabits.seek(kid, Idle.FOLD, p -> level.canSeeSky(p.above()), p -> Math.sqrt(p.distSqr(kid.standing())) - p.getY() * 10);
                if (to == null) yield false;
                GoatHabits.Routine r = takes(kid, mark, STANDS + LONGEST);
                r.goes(kid, to).then(stays(r, kid, STANDS, 3, null));
                yield true;
            }
            case NETZACH -> {
                BlockPos to = GoatHabits.reach(kid, p -> Perches.raised(level, p) && kid.could(p));
                if (to == null) yield false;
                takes(kid, mark).then(() -> {
                    // With no room to fall short in, it teeters.
                    if (!kid.hop(to, 1, Hop.PLAIN)) kid.hop(to, 2, Hop.PLAIN);
                }).then(() -> kid.hop(to, 0, Hop.UP)).then(() -> {
                    if (kid.standing().equals(to)) kid.play(Kid.Act.PROUD);
                });
                yield true;
            }
            case HOD -> {
                // The rest of the time it only waits to be shown.
                if (owner != null) echoes(owner, true);
                yield owner != null && kid.heldBy() != null;
            }
            case YESOD -> {
                if (level.isBrightOutside()) {
                    GoatHabits.Routine r = takes(kid, mark);
                    r.plays(kid, Kid.Act.NAP).then(stays(r, kid, 300, 4, Kid.Act.NAP));
                    yield true;
                }
                GoatHabits.Routine r = takes(kid, mark);
                circles(r, kid, 5, k -> k % 2 == 0 ? Hop.UP : Hop.TWIST);
                r.plays(kid, Kid.Act.PROUD);
                yield true;
            }
            case MALKUTH -> {
                BlockPos to = GoatHabits.seek(kid, Idle.FOLD, p -> level.getBlockState(p).is(BlockTags.DIRT) && !Perches.raised(level, p), p -> p.distSqr(kid.standing()));
                if (to == null) yield false;
                GoatHabits.Routine r = takes(kid, mark);
                r.goes(kid, to).plays(kid, Kid.Act.PAW);
                yield true;
            }
            case STRUCK -> {
                // Between its horns, until somebody puts a hand on it.
                takes(kid, mark).then(() -> SPARKS.put(kid, 24)).rests(30);
                yield true;
            }
        };
    }

    /** Degrees: how far round its head goes. */
    private static final float NECK = 80;
    /** Ticks: one slow turn, and how long it'll stand like a statue. */
    private static final int CIRCLE = 60, STANDS = 600;

    /** Stays just as it is for so long, or until its owner has come this near, and then it greets them. Looks up twice a second. */
    private static Runnable stays(GoatHabits.Routine r, Kid kid, int longest, int near, Kid.@Nullable Act act) {
        return new Runnable() {
            /** Somebody who was there already has to go away first. */
            boolean there = GoatHabits.near(kid, near) != null;
            int been;

            @Override
            public void run() {
                ServerPlayer p = GoatHabits.near(kid, near);
                if (p != null && !there) {
                    kid.face(p);
                    kid.play(Kid.Act.GREET);
                    return;
                }
                there = p != null;
                if ((been += 10) < longest) r.rests(10).then(this);
            }
        };
    }

    /** Up and down again where it is. */
    private static void spot(Kid kid, int style) {
        kid.hop(kid.standing(), 0, style);
    }

    /** Short hops that bring it round about to where it was. */
    private static void circles(GoatHabits.Routine r, Kid kid, int hops, java.util.function.IntUnaryOperator style) {
        double turn = kid.getRandom().nextDouble() * Math.PI * 2;
        for (int k = 0; k < hops; k++) {
            double way = turn + k * Math.PI * 2 / hops;
            int now = style.applyAsInt(k);
            r.then(() -> {
                Vec3 to = kid.position().add(Math.cos(way) * 1.4, 0, Math.sin(way) * 1.4);
                GoatHabits.hops(kid, now, p -> true, p -> Vec3.atBottomCenterOf(p).subtract(to).horizontalDistance() + Math.abs(p.getY() + 1 - to.y));
            });
        }
    }

    /** Which way there's water, or a drop of two or more, for somebody standing here, or null. */
    private static @Nullable Direction edge(ServerLevel level, BlockPos p) {
        for (Direction d : Direction.Plane.HORIZONTAL) if (level.getFluidState(p.relative(d)).is(net.minecraft.tags.FluidTags.WATER)) return d;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            boolean open = true;
            for (int k = 1; k >= -1; k--) {
                BlockPos by = p.relative(d).above(k);
                open &= level.getBlockState(by).getCollisionShape(level, by).isEmpty();
            }
            if (open) return d;
        }
        return null;
    }

    /** Which way something's growing, for somebody standing here, or null. */
    private static @Nullable Direction plant(ServerLevel level, BlockPos p) {
        for (Direction d : Direction.Plane.HORIZONTAL) if (Styles.grows(level.getBlockState(p.above().relative(d)))) return d;
        return null;
    }

    private static GoatHabits.Routine takes(Kid kid, Mark mark) {
        return takes(kid, mark, LONGEST);
    }

    private static GoatHabits.Routine takes(Kid kid, Mark mark, int longest) {
        return GoatHabits.Routine.takes(mark.getSerializedName(), List.of(kid), longest);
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
            if (Styles.walled(level, at) instanceof Direction d) kid.setYRot(d.getOpposite().toYRot());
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
                // Flat on its belly by the time it stops.
                if (kid.standing().equals(on) && kid.hop(end, 0, Hop.PLAIN) && pose("SLIDE", null) instanceof Kid.Act flat) kid.play(flat);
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

    /** How light it is there, and less than nothing in the dark torches' own dark. */
    private static double gloom(ServerLevel level, BlockPos p) {
        return level.getMaxLocalRawBrightness(p.above()) - (DarknessField.of(level).darknessIgnoring(p.getX(), p.getY() + 1, p.getZ(), -1) > 0 ? 8 : 0);
    }

    // ---- What's seen of it ----

    /** A few by its feet, that lie where they fell. */
    private static void embers(Kid kid) {
        ((ServerLevel) kid.level()).sendParticles(ParticleTypes.SMALL_FLAME, kid.getX(), kid.getY() + 0.05, kid.getZ(), 4, 0.18, 0.02, 0.18, 0);
    }

    /** A ring of whatever it has come down on. */
    private static void dust(Kid kid) {
        ServerLevel level = (ServerLevel) kid.level();
        BlockParticleOption of = new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(kid.standing()));
        for (int k = 0; k < 14; k++) {
            double a = k * Math.PI / 7;
            level.sendParticles(of, kid.getX() + Math.cos(a) * 0.45, kid.getY() + 0.08, kid.getZ() + Math.sin(a) * 0.45, 0, Math.cos(a), 0.25, Math.sin(a), 0.16);
        }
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
