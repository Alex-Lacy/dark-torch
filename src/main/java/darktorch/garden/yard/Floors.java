package darktorch.garden.yard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** What a yard child does with each part from the floors of the Abyss (The Yard, section 8). The horns are her own: see {@link YardChild}. */
final class Floors {
    private Floors() {}

    /** Blocks: how far a stone skips, a raven's owner goes off, a frog jumps, a bee flies, a paper bird glides and the glint is chased; and how near friends have to be for a mended toy, a pose, a turn of the vine and a grey apple. */
    static final double SKIPS = 4, OFF = 4, LEAPS = 4, FLIES = 5, GLIDES = 8, CHASED = 5, MENDS = 3, POSES = 3, TURNS = 2, LENDS = 2, NEAR = 1;
    /** Ticks: shut in a shell, and a borrowed build at most. */
    static final int SHUT = 60, LENT = 900;

    /** The trick each part's good for. */
    static final Map<Part, String> TRICKS = new HashMap<>();
    /** Whoever keeps a perch by leaving a raven on it. */
    private static final Map<YardChild, Toy> RAVENS = new WeakHashMap<>();
    private static final Map<YardChild, BlockPos> PIES = new WeakHashMap<>();
    /** Whoever has somebody else's build for a while, till when, and hers. */
    private record Loan(long until, int was) {}

    private static final Map<YardChild, Loan> LOANS = new WeakHashMap<>();

    static void clear() {
        RAVENS.clear();
        PIES.clear();
        LOANS.clear();
    }

    static void register() {
        TRICKS.putAll(Map.of(Part.HOOP, Tricks.HOOP, Part.BOAT, "sail", Part.BELL, "ring", Part.BUCKET, "tip", Part.LEAF_HAT, "glide", Part.POT, "bloom", Part.SCARF, "dark", Part.MASK, "chase", Part.SNAIL, "race", Part.FEATHER, "tickle"));
        TRICKS.put(Part.HORNS, "butt");
        add("prints", Part.ASH_CAP, Acts.LOOK, Floors::prints);
        add("mends", Part.BROKEN_TOY, Acts.PAT, Floors::mends);
        add("night_flight", Part.STAR_WREATH, Acts.FEEL, (c, level) -> level.isDarkOutside() ? flies(c, level, Part.STAR_WREATH) : null);
        add("finds", Part.GLIMMER_BEETLE, Acts.LOOK, (c, level) -> HideSeek.choose(c, level, null));
        add("skims", Part.SKIPPING_STONE, Poses.SKIM, (c, level) -> marked(c, level, Part.SKIPPING_STONE, at -> skims(c, level, SKIPS + c.reach(Part.SKIPPING_STONE), at)));
        add("keeps", Part.RAVEN, Acts.LOOK, Floors::keeps);
        add("lends", Part.GREY_APPLE, Acts.HOLD, Floors::lends);
        add("up", Part.SMALL_SERPENT, Acts.HOLD, Floors::drawnUp);
        add("slick", Part.RAIN_HAT, Acts.SHAKE, Floors::slick);
        add("leap", Part.FROG, Acts.CHEER, (c, level) -> marked(c, level, Part.FROG, at -> leaps(c, level, LEAPS + c.reach(Part.FROG), at)));
        add("catch", Part.TONGS, Acts.REACH, Floors::catches);
        add("poses", Part.GILT_CIRCLET, Poses.STATUE, Floors::poses);
        add("glints", Part.HAND_MIRROR, Acts.AIM, Floors::glints);
        add("turns", Part.SKIPPING_VINE, Poses.SKIP, (c, level) -> skips(c, level, TURNS + c.reach(Part.SKIPPING_VINE)));
        add("carries_flower", Part.BEE, Acts.WAVE, Floors::bees);
        add("soars", Part.PAPER_HAT, Acts.FEEL, (c, level) -> flies(c, level, Part.PAPER_HAT));
        add("throws", Part.PAPER_BIRD, Poses.THROW, (c, level) -> marked(c, level, Part.PAPER_BIRD, at -> birds(c, level, GLIDES + c.reach(Part.PAPER_BIRD), at)));
        add("shuts", Part.SHELL_HAT, Acts.SIT, Floors::shuts);
        add("bowls", Part.MOON_BALL, Acts.ROLL, Floors::bowls);
        add("lamp", Part.MINERS_CANDLE, Acts.PEEK, (c, level) -> HideSeek.night(level) ? HideSeek.choose(c, level, null) : null);
        add("mud_pie", Part.CLOD, Poses.KNEAD, (c, level) -> pie(c, level));
        Activities.add(Floors::without, 1);
    }

    private static void add(String name, Part part, int looks, Activities.Activity what) {
        TRICKS.put(part, name);
        Plays.LOOKS.put(name, looks);
        Plays.add(name, part, 5, what);
    }

    // ---- Common to them ----

    /** One movement, with something happening partway into it. */
    static Step partway(int act, int ticks, int at, Vec3 facing, Runnable what) {
        return new Step() {
            private int t;

            @Override
            public How tick(YardChild c, ServerLevel level) {
                if (t == 0) c.does(act);
                c.faces(facing, 20);
                if (t == at) what.run();
                return ++t < ticks ? How.GOING : How.DONE;
            }
        };
    }

    /** Hops there if there's any way, and stays where she is if not. */
    static Step ifCan(Vec3 at, double least, double most) {
        return (x, l) -> {
            Vec3 to = Moves.near(l, x, at, least, most);
            if (to != null) x.goes(l, to);
            return Step.How.DONE;
        };
    }

    /** With a line where it came down, and the last one scratched out first if she's better than she was. */
    private static @Nullable List<Step> marked(YardChild c, ServerLevel level, Part part, java.util.function.Function<Vec3[], @Nullable List<Step>> how) {
        Vec3[] at = {null};
        List<Step> steps = how.apply(at);
        return steps == null ? null : Plays.marked(c, level, part, steps, () -> at[0]);
    }

    private static Playthings.@Nullable Slide slide(YardChild c, ServerLevel level) {
        return Plays.nearest(c, Plays.things(c, level).first().slides(), Playthings.Slide::base);
    }

    private static Playthings.@Nullable Perch perch(YardChild c, ServerLevel level) {
        return Plays.nearest(c, Plays.things(c, level).first().perches().stream().filter(p -> !Moves.taken(level, p.top(), c) && !kept(c, p.top())).toList(), Playthings.Perch::top);
    }

    /** Down a slide, and what's on her head does the rest: see {@link Costs#flies}. */
    private static @Nullable List<Step> flies(YardChild c, ServerLevel level, Part part) {
        Playthings.Slide s = slide(c, level);
        return s == null ? null : marked(c, level, part, at -> {
            List<Step> steps = new ArrayList<>(Plays.slides(c, level, s, Plays.built(c), null));
            steps.add(steps.size() - 1, Steps.then(() -> at[0] = c.position()));
            return steps;
        });
    }

    // ---- Keter ----

    /** Somebody else looks, and she leaves prints that go the wrong way. With nobody to look, she leaves them for whoever comes by. */
    private static @Nullable List<Step> prints(YardChild c, ServerLevel level) {
        Things.Hide h = Plays.nearest(c, Plays.things(c, level).hides(), Things.Hide::one);
        if (h == null) return null;
        for (YardChild o : Plays.friends(c, level, Plays.FRIENDS)) if (o.freed()) {
            return List.of(Steps.then(() -> o.startsSoon(List.of(Steps.doing(Acts.WAVE, 24, c.position()), (x, l) -> {
                List<Step> game = HideSeek.choose(o, level, c);
                if (game != null) o.next(game);
                return Step.How.DONE;
            }))), Steps.doing(Acts.CHEER, 40, o.position()));
        }
        List<Step> steps = new ArrayList<>(leaves(c, level, h.one(), 3, 600));
        steps.add(Steps.goTo(h.one()));
        steps.add(Steps.doing(Acts.PEEK, 60, Vec3.atBottomCenterOf(h.foot())));
        steps.add(Steps.doing(Acts.LAUGH, 24, null));
        return steps;
    }

    /** White prints, away from somewhere. */
    static List<Step> leaves(YardChild c, ServerLevel level, Vec3 from, int many, int ticks) {
        List<Step> steps = new ArrayList<>();
        Vec3 away = c.position().subtract(from).multiply(1, 0, 1), way = away.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : away.normalize();
        long until = level.getGameTime() + ticks;
        for (int i = 1; i <= many; i++) {
            Vec3 at = Hops.nearest(level, c.position().add(way.scale(1.2 * i)), 1, v -> Moves.inYard(c, v) && !Moves.taken(level, v, c));
            if (at == null) continue;
            steps.add((x, l) -> {
                x.goes(l, at);
                return Step.How.DONE;
            });
            steps.add(Steps.then(() -> Scratch.put(level, c, Scratch.Of.PRINT, at, c.getYRot(), () -> level.getGameTime() > until, null)));
        }
        return steps;
    }

    /** She puts it down, sees to it, and it goes again. */
    private static @Nullable List<Step> mends(YardChild c, ServerLevel level) {
        Things.Sand s = Plays.nearest(c, Plays.things(c, level).sands(), Things.Sand::edge);
        if (s == null) return null;
        Vec3 way = s.middle().subtract(s.edge()).multiply(1, 0, 1).normalize(), at = s.edge().add(way.scale(0.7));
        Toy[] toy = {null};
        int size = c.size(Part.Place.HANDS);
        List<Step> steps = List.of(Steps.goTo(s.edge()), Steps.doing(Acts.REACH, 16, at), Steps.then(() -> {
            c.shows(Part.Place.HANDS, null, 0);
            toy[0] = Toy.part(level, c, Part.BROKEN_TOY, at);
        }), Steps.doing(Poses.KNEAD, 64, at), Steps.then(() -> {
            level.playSound(null, at.x, at.y, at.z, SoundEvents.WOOD_PLACE, net.minecraft.sounds.SoundSource.NEUTRAL, 0.4f, 1.4f);
            Vec3 to = at.add(way.scale(0.8));
            if (Hops.stands(level, to)) toy[0].goes(Moves.along(0.04, List.of(at, to, at)));
            raises(level, at, MENDS + c.reach(Part.BROKEN_TOY));
        }), Steps.doing(Acts.CLAP, 44, at), Steps.doing(Acts.REACH, 16, at), Steps.then(() -> {
            toy[0].discard();
            c.shows(Part.Place.HANDS, Part.BROKEN_TOY, size);
        }), Steps.doing(Acts.GLAD, YardChild.GLADDENS, null));
        return Plays.whole(c, Part.Place.HANDS, Part.BROKEN_TOY, size, () -> {
            if (toy[0] != null) toy[0].discard();
        }, steps);
    }

    /** Whoever has fallen over near it is up again at once. */
    static void raises(ServerLevel level, Vec3 at, double within) {
        for (YardChild o : level.getEntitiesOfClass(YardChild.class, net.minecraft.world.phys.AABB.ofSize(at, 2 * within, 4, 2 * within), o -> o.position().distanceTo(at) <= within && !o.airborne() && o.act() == Acts.TUMBLE)) UP.add(o);
    }

    /** Those who have been told to get up. {@link Moves#falls} asks. */
    private static final java.util.Set<YardChild> UP = java.util.Collections.newSetFromMap(new WeakHashMap<>());

    /** Whether she's to get up now, asked of whoever's lying down; and with a broken toy anywhere near her, she is. */
    static boolean raised(YardChild c, ServerLevel level) {
        return UP.remove(c) || !level.getEntitiesOfClass(YardChild.class, c.getBoundingBox().inflate(MENDS + 3), o -> o != c && o.awake() && o.wears(Part.BROKEN_TOY) && o.distanceTo(c) <= MENDS + o.reach(Part.BROKEN_TOY)).isEmpty();
    }

    // ---- Binah ----

    /** Flat over the pond, and everybody it goes by is splashed. what: for the camp's game a pebble does. */
    static @Nullable List<Step> skims(YardChild c, ServerLevel level, double far, Vec3 @Nullable [] mark) {
        Things.Pond p = Plays.nearest(c, Plays.things(c, level).ponds(), Things.Pond::shallows);
        Vec3 bank = p == null ? null : Plays.nearest(c, p.bank().stream().filter(b -> Moves.reaches(level, c, b)).toList());
        if (bank == null) return null;
        double top = p.water().getFirst().getY() + 0.9;
        Vec3 from = p.floor(bank).multiply(1, 0, 1).add(0, top, 0);
        List<Vec3> best = List.of(from);
        for (BlockPos w : p.water()) {
            Vec3 to = Vec3.atBottomCenterOf(w).multiply(1, 0, 1).add(0, top, 0), way = to.subtract(from);
            if (way.lengthSqr() < 0.1) continue;
            List<Vec3> line = Plays.straight(p, from, from.add(way.normalize().scale(far)));
            if (line.getLast().distanceTo(from) > best.getLast().distanceTo(from) + 0.01) best = line;
        }
        if (best.size() < 2) return null;
        Vec3 ends = best.getLast();
        // As many skips as there's a block and a bit for, each lower than the last.
        int skips = Math.max(1, (int) Math.round(ends.distanceTo(from) / 1.2));
        List<Vec3> way = new ArrayList<>(List.of(Moves.arc(bank.add(0, 0.6, 0), from, 0.1, 4)));
        for (int i = 0; i < skips; i++) {
            Vec3[] hop = Moves.arc(from.lerp(ends, i / (double) skips), from.lerp(ends, (i + 1) / (double) skips), 0.4 / (i + 1), 5);
            for (int k = 1; k < hop.length; k++) way.add(hop[k]);
        }
        Toy[] stone = {null};
        int size = c.size(Part.Place.HANDS);
        boolean hers = c.wears(Part.SKIPPING_STONE);
        List<Step> steps = new ArrayList<>(List.of(Steps.goTo(bank), Steps.doing(Acts.AIM, 24, ends), partway(Poses.SKIM, Poses.THROWS, Poses.LETS_GO, ends, () -> {
            // It isn't in her mitten as well.
            if (hers) c.shows(Part.Place.HANDS, null, 0);
            stone[0] = Toy.part(level, c, Part.SKIPPING_STONE, way.getFirst());
            stone[0].goes(way.toArray(Vec3[]::new));
        }), follows(stone, 5, v -> {
            level.sendParticles(ParticleTypes.SPLASH, v.x, v.y + 0.1, v.z, 12, 0.15, 0.05, 0.15, 0.1);
            level.playSound(null, v.x, v.y, v.z, SoundEvents.GENERIC_SPLASH, net.minecraft.sounds.SoundSource.NEUTRAL, 0.12f, 1.8f);
            for (YardChild o : Plays.about(level, v, 1.5, c)) if (o.free()) o.starts(List.of(Steps.doing(Acts.SHAKE, 16, null), Steps.doing(Acts.LAUGH, 24, c.position())), null);
        }), Steps.then(() -> {
            Plays.splash(level, ends.add(0, -1, 0), 1);
            stone[0].discard();
            if (mark != null) mark[0] = c.position();
        }), Steps.doing(Acts.GLAD, YardChild.GLADDENS, null)));
        if (!hers) return steps;
        // There's another like it at the water's edge.
        steps.add(Steps.doing(Acts.REACH, 16, from));
        steps.add(Steps.then(() -> c.shows(Part.Place.HANDS, Part.SKIPPING_STONE, size)));
        return Plays.whole(c, Part.Place.HANDS, Part.SKIPPING_STONE, size, () -> {
            if (stone[0] != null) stone[0].discard();
        }, steps);
    }

    /** She watches it go, and something happens every so often where it's got to. */
    static Step follows(Toy[] toy, int every, Consumer<Vec3> what) {
        return new Step() {
            private int t;

            @Override
            public How tick(YardChild c, ServerLevel level) {
                if (toy[0] == null || toy[0].isRemoved() || toy[0].there()) return How.DONE;
                if (t++ == 0) c.does(Acts.IDLE);
                c.faces(toy[0].position(), 20);
                if (t % every == 0) what.accept(toy[0].position());
                return t > 300 ? How.DONE : How.GOING;
            }

            @Override
            public boolean waits() {
                return true;
            }
        };
    }

    /** It sits on the perch and keeps it for her while she's off seeing something else. */
    private static @Nullable List<Step> keeps(YardChild c, ServerLevel level) {
        Playthings.Perch p = perch(c, level);
        Vec3 side = p == null ? null : Plays.nearest(c, p.beside());
        if (side == null) return null;
        double far = OFF + c.reach(Part.RAVEN);
        Vec3 off = null;
        for (int i = 0; i < 16 && off == null; i++) {
            Vec3 v = Hops.nearest(level, p.top().add(Vec3.directionFromRotation(0, i * 45).scale(i < 8 ? far : far - 1)), 1, x -> Moves.inYard(c, x) && x.distanceTo(p.top()) <= far + 0.5 && !Moves.taken(level, x, c));
            if (v != null && Moves.reaches(level, c, v)) off = v;
        }
        if (off == null) return null;
        Vec3 there = off;
        int size = c.size(Part.Place.RIDER);
        List<Step> steps = List.of(Steps.goTo(side), Steps.hopTo(p.top()), Steps.doing(Acts.LOOK, YardChild.LOOKS, null), Steps.hopTo(side), Steps.then(() -> {
            c.shows(Part.Place.RIDER, null, 0);
            Toy r = Toy.part(level, c, Part.RAVEN, p.top());
            RAVENS.put(c, r);
        }), Steps.goTo(there), Steps.doing(Acts.LOOK, YardChild.LOOKS, null), Steps.doing(Acts.WAVE, 24, p.top()), Steps.doing(Acts.IDLE, 60, null), Steps.goTo(side), Steps.then(() -> back(c, size)), Steps.hopTo(p.top()),
                Steps.doing(Acts.CHEER, 32, null), Steps.doing(Acts.SIT, 100, null), Steps.hopTo(side));
        return Plays.whole(c, Part.Place.RIDER, Part.RAVEN, size, () -> back(c, 0), steps);
    }

    private static void back(YardChild c, int size) {
        Toy r = RAVENS.remove(c);
        if (r != null) r.discard();
        if (size > 0) c.shows(Part.Place.RIDER, Part.RAVEN, size);
    }

    /** Whether a raven's keeping that perch, for anybody but her. */
    static boolean kept(YardChild c, Vec3 top) {
        for (Map.Entry<YardChild, Toy> e : RAVENS.entrySet()) if (e.getKey() != c && !e.getValue().isRemoved() && e.getValue().level() == c.level() && e.getValue().position().distanceToSqr(top) < 0.01) return true;
        return false;
    }

    // ---- Da'at ----

    /** A bite each, and her friend's built like her till she's done one thing with it. */
    private static @Nullable List<Step> lends(YardChild c, ServerLevel level) {
        Things.Flowers f = Plays.nearest(c, Plays.things(c, level).flowers(), x -> Vec3.atCenterOf(x.one()));
        Vec3 by = f == null || c.leaning() == 0 ? null : Plays.nearest(c, f.beside());
        YardChild o = by == null ? null : Plays.friends(c, level, Plays.FRIENDS).stream().filter(x -> x.freed() && x.leaning() != c.leaning()).findFirst().orElse(null);
        if (o == null) return null;
        double near = LENDS + c.reach(Part.GREY_APPLE);
        return List.of(Steps.goTo(by), Steps.then(() -> o.startsSoon(List.of(Moves.beside(x -> c.position(), 0.9, near), Steps.doing(Acts.HOLD, 60, c.position())))),
                Steps.until(Acts.HOLD, () -> o.isRemoved() || !o.airborne() && o.distanceTo(c) <= near + 0.2, 160), Steps.doing(Acts.HOLD, 24, o.position()), Steps.then(() -> {
                    if (o.isRemoved()) return;
                    builds(o, c.leaning(), level.getGameTime() + LENT);
                    c.met(o);
                    o.met(c);
                    o.puff(level);
                    Vec3 v = o.position();
                    level.playSound(null, v.x, v.y, v.z, SoundEvents.GENERIC_EAT, net.minecraft.sounds.SoundSource.NEUTRAL, 0.4f, 1.3f);
                    List<Step> plays = new ArrayList<>(List.of(Steps.doing(Acts.LOOK, YardChild.LOOKS, null), Steps.doing(Acts.LAUGH, 24, c.position())));
                    plays.add((x, l) -> {
                        // Whatever only somebody built that way can do.
                        for (String s : x.leaning() == -3 ? List.of("cannonball") : x.leaning() == 3 ? List.of("fence_walk", "long_glide") : x.leaning() == 0 ? List.of("piggyback") : List.of("wet_slide", "climb", "pond")) {
                            List<Step> game = Plays.ALL.get(s).choose(x, l);
                            if (game == null) continue;
                            x.next(game);
                            break;
                        }
                        return Step.How.DONE;
                    });
                    plays.add(Steps.then(() -> returns(o)));
                    o.startsSoon(plays);
                }), Steps.doing(Acts.CLAP, 40, null));
    }

    /** Only how she looks, and what comes of it: nothing that's kept of her is changed. */
    private static void builds(YardChild o, int lean, long until) {
        int was = o.leaning();
        looks(o, lean);
        LOANS.putIfAbsent(o, new Loan(until, was));
    }

    private static void looks(YardChild o, int lean) {
        Life l = o.life() == null || !(o.level() instanceof ServerLevel s) ? null : Lives.of(s.getServer()).get(o.life());
        if (l == null) {
            o.leaning(lean);
            return;
        }
        int hers = l.lean;
        l.lean = lean;
        o.dress(l);
        l.lean = hers;
    }

    /** What she's really built like, whoever's she has now. */
    static int own(YardChild c) {
        Loan l = LOANS.get(c);
        return l == null ? c.leaning() : l.was;
    }

    private static void returns(YardChild o) {
        Loan l = LOANS.remove(o);
        if (l == null || o.isRemoved()) return;
        Life of = o.life() == null || !(o.level() instanceof ServerLevel s) ? null : Lives.of(s.getServer()).get(o.life());
        // She may have been given something meanwhile, so it's what's written of her that counts.
        if (of != null) o.dress(of);
        else o.leaning(l.was);
        if (o.level() instanceof ServerLevel s) o.puff(s);
    }

    /** Drawn up the side of something two high, to sit on top of it. In a game of hide and seek it's the last place anybody looks. */
    private static @Nullable List<Step> drawnUp(YardChild c, ServerLevel level) {
        for (Things.Hide h : Plays.things(c, level).hides()) {
            Vec3 foot = Plays.nearest(c, List.of(h.one(), h.other())), top = Vec3.atBottomCenterOf(h.foot()).add(0, 2, 0);
            if (!Hops.stands(level, top) || !Moves.reaches(level, c, foot)) continue;
            Vec3[] way = Moves.along(0.1, List.of(foot, new Vec3(foot.x, top.y + 0.02, foot.z), top));
            if (!Moves.clear(level, way)) continue;
            for (YardChild o : Plays.friends(c, level, Plays.FRIENDS)) if (o.freed() && o.getRandom().nextBoolean()) return prints(c, level);
            return List.of(Steps.goTo(foot), Steps.doing(Acts.HOLD, 16, top), Moves.flies(x -> way, Acts.HOLD), Steps.doing(Acts.SIT, 80, null), Steps.doing(Acts.WAVE, 24, null), Steps.hopTo(foot), Steps.doing(Acts.GLAD, YardChild.GLADDENS, null));
        }
        return null;
    }

    // ---- Chesed ----

    /** It drips all the way down, and whoever's next goes further for it. */
    private static @Nullable List<Step> slick(YardChild c, ServerLevel level) {
        Playthings.Slide s = slide(c, level);
        if (s == null) return null;
        List<Step> steps = new ArrayList<>(Plays.slides(c, level, s, Plays.built(c), () -> c.playSound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, 0.6f, 1.2f)));
        steps.add(Steps.then(() -> {
            Plays.lifts(level, s, Plays.SLICK + c.reach(Part.RAIN_HAT));
            for (Vec3 v : s.steps()) level.sendParticles(ParticleTypes.SPLASH, v.x, v.y + 0.2, v.z, 10, 0.3, 0.05, 0.3, 0.05);
        }));
        steps.add(Steps.doing(Acts.SHAKE, 16, null));
        return steps;
    }

    /** From one side of the pond right over it to the other. If it's too wide she comes down in the middle. */
    static @Nullable List<Step> leaps(YardChild c, ServerLevel level, double far, Vec3 @Nullable [] mark) {
        for (Things.Pond p : Plays.things(c, level).ponds()) for (Vec3 bank : p.bank().stream().sorted(Comparator.comparingDouble(v -> v.distanceToSqr(c.position()))).toList()) {
            Vec3 way = p.floor(bank).subtract(bank).multiply(1, 0, 1);
            if (way.lengthSqr() < 0.01 || !Moves.reaches(level, c, bank)) continue;
            way = way.normalize();
            // As far as she can, so long as there's water under her and she's over it.
            Vec3 lands = null;
            for (double d = far; d >= 2 && lands == null; d -= 0.25) {
                Vec3 v = Hops.nearest(level, bank.add(way.scale(d)), 0, x -> true);
                if (v == null) v = bank.add(way.scale(d));
                if (p.holds(v) || !Hops.stands(level, v) || Moves.taken(level, v, c) || !Moves.inYard(c, v)) continue;
                if (Moves.clear(level, Moves.arc(bank, v, 1.1, 16))) lands = v;
            }
            if (lands == null) continue;
            Vec3 to = lands;
            return List.of(Steps.goTo(bank), Steps.doing(Acts.AIM, 24, to), Moves.flies(x -> Moves.arc(x.position(), to, 1.1, 16), Acts.GLAD), Steps.then(() -> {
                c.playSound(SoundEvents.FROG_LONG_JUMP, 0.4f, 1.4f);
                if (mark != null) mark[0] = c.position();
            }), Steps.doing(Acts.CHEER, 32, bank));
        }
        List<Step> in = Plays.pond(c, level, false);
        if (in != null) in.add(1, Steps.doing(Acts.CHEER, 16, null));
        return in;
    }

    // ---- Gevurah ----

    /** She stands by the gate, and any hoop that comes near goes back where it came from. With none about she rolls one with whoever has it. */
    private static @Nullable List<Step> catches(YardChild c, ServerLevel level) {
        Gate g = Plays.things(c, level).gates().stream().findFirst().orElse(null);
        if (g == null) return null;
        Vec3 way = g.through(), side = new Vec3(g.along().getStepX(), 0, g.along().getStepZ());
        Vec3 by = null;
        for (double d : new double[] {2, -2, 3, -3}) {
            Vec3 v = Hops.nearest(level, g.middle().add(way.scale(d)).add(side.scale(g.gap() / 2.0 + 0.4)), 1, x -> !Moves.taken(level, x, c));
            if (v != null && by == null && Moves.reaches(level, c, v)) by = v;
        }
        if (by == null) return null;
        YardChild o = Plays.friends(c, level, Plays.FRIENDS).stream().filter(x -> x.wears(Part.HOOP) && HoopGame.of(x) == null).findFirst().orElse(null);
        Vec3 there = by;
        return List.of(Steps.goTo(there), Steps.then(() -> {
            if (o != null && HoopGame.at(level, g) == null) HoopGame.start(level, o, g, null);
        }), new Step() {
            private int t, sent;

            @Override
            public How tick(YardChild x, ServerLevel l) {
                if (t++ % 40 == 0) x.does(Acts.AIM);
                x.faces(g.middle(), 12);
                RollingHoop h = near(x, l);
                if (h != null) {
                    sends(x, h);
                    x.next(List.of(Steps.doing(Acts.REACH, 8, h.position()), Steps.doing(Acts.CHEER, 24, h.position())));
                    return How.DONE;
                }
                return t > 400 ? How.DONE : How.GOING;
            }

            @Override
            public boolean waits() {
                return true;
            }
        });
    }

    private static @Nullable RollingHoop near(YardChild c, ServerLevel level) {
        double within = NEAR + c.reach(Part.TONGS);
        return level.getEntitiesOfClass(RollingHoop.class, c.getBoundingBox().inflate(within), h -> !h.flat() && h.roll() != null && h.roll().speed().length() > 0.05 && h.position().distanceTo(c.position()) <= within + 0.3).stream().findFirst().orElse(null);
    }

    /** Back the way it came, as fast. */
    static void sends(YardChild c, RollingHoop h) {
        h.rolls(h.roll().speed().scale(-1));
        c.playSound(SoundEvents.ANVIL_HIT, 0.2f, 1.6f);
    }

    // ---- Tiferet ----

    /** She stands up there as if she'd been carved so, and everybody near does the same. */
    private static @Nullable List<Step> poses(YardChild c, ServerLevel level) {
        Playthings.Perch p = perch(c, level);
        Vec3 side = p == null ? null : Plays.nearest(c, p.beside());
        if (side == null) return null;
        List<Step> steps = new ArrayList<>(List.of(Steps.goTo(side), Steps.hopTo(p.top())));
        for (int act : new int[] {Poses.KING, Poses.STATUE, Acts.CHEER}) {
            steps.add(Steps.then(() -> copied(c, level, act, 60, POSES + c.reach(Part.GILT_CIRCLET))));
            steps.add(Steps.doing(act, 64, null));
        }
        steps.add(Steps.hopTo(side));
        steps.add(Steps.doing(Acts.GLAD, YardChild.GLADDENS, null));
        return steps;
    }

    /** Everybody near who isn't busy does as she does, a moment after. */
    static void copied(YardChild c, ServerLevel level, int act, int ticks, double within) {
        for (YardChild o : Plays.about(level, c.position(), within, c)) if (o.free()) {
            o.starts(List.of(Steps.doing(Acts.LOOK, 8, c.position()), Steps.doing(act, ticks - 12, c.position())), null);
            c.met(o);
            o.met(c);
        }
    }

    /** Where the light off the glass falls, and somebody after it. */
    private static @Nullable List<Step> glints(YardChild c, ServerLevel level) {
        Things.Sand s = level.isDarkOutside() ? null : Plays.nearest(c, Plays.things(c, level).sands(), Things.Sand::edge);
        YardChild o = s == null ? null : Plays.friends(c, level, Plays.FRIENDS).stream().filter(YardChild::freed).findFirst().orElse(null);
        if (o == null) return null;
        return List.of(Steps.goTo(s.edge()), Steps.doing(Acts.AIM, 16, s.middle()), Steps.then(() -> {
            List<Step> after = chased(level, o, s.middle(), CHASED + c.reach(Part.HAND_MIRROR), 4);
            if (after == null) return;
            c.met(o);
            o.met(c);
            o.startsSoon(after);
        }), Steps.doing(Acts.AIM, 200, s.middle()), Steps.doing(Acts.LAUGH, 24, null));
    }

    /** A spot of light that's always somewhere else by the time she gets there, till it isn't. */
    static @Nullable List<Step> chased(ServerLevel level, YardChild who, Vec3 round, double within, int times) {
        List<Step> steps = new ArrayList<>();
        Vec3 last = round;
        for (int i = 0; i < times; i++) {
            Vec3 from = last, at = null;
            for (int k = 0; k < 12 && at == null; k++) {
                Vec3 v = Hops.nearest(level, round.add((who.getRandom().nextDouble() * 2 - 1) * within, 0, (who.getRandom().nextDouble() * 2 - 1) * within), 1, x -> Moves.inYard(who, x) && x.distanceTo(round) <= within && x.distanceTo(from) > 1.4 && !Moves.taken(level, x, who));
                if (v != null && Hops.route(level, from, v, Moves.home(who), List.of()) != null) at = v;
            }
            if (at == null) continue;
            Vec3 to = last = at;
            steps.add(Steps.then(() -> glint(level, to)));
            steps.add(Steps.doing(Acts.LOOK, 10, to));
            steps.add((x, l) -> {
                x.goes(l, to);
                return Step.How.DONE;
            });
            steps.add(partway(Poses.SNATCH, Poses.THROWS, 6, to, () -> glint(level, to)));
        }
        if (steps.isEmpty()) return null;
        steps.add(Steps.doing(Acts.CLAP, 20, null));
        return steps;
    }

    private static void glint(ServerLevel level, Vec3 at) {
        level.sendParticles(ParticleTypes.END_ROD, at.x, at.y + 0.1, at.z, 5, 0.08, 0.02, 0.08, 0.005);
    }

    // ---- Netzach ----

    /** She turns it, and they jump it. Then it catches her own foot. */
    static @Nullable List<Step> skips(YardChild c, ServerLevel level, double within) {
        Things.Sand s = Plays.nearest(c, Plays.things(c, level).sands(), Things.Sand::middle);
        if (s == null) return null;
        List<YardChild> all = Plays.friends(c, level, Plays.FRIENDS).stream().limit(3).toList();
        List<Step> steps = new ArrayList<>(List.of(Steps.goTo(s.middle()), Steps.then(() -> {
            for (YardChild o : all) if (o.free()) {
                List<Step> joins = new ArrayList<>(Joins.first(o, level, s.middle()));
                joins.add(Moves.beside(x -> c.position(), 0.9, within));
                for (int i = 0; i < 6; i++) joins.add(Steps.doing(Poses.SKIP, Poses.TURN, c.position()));
                joins.add(Steps.doing(Acts.LAUGH, 24, c.position()));
                o.starts(joins, null);
                c.met(o);
                o.met(c);
            }
        })));
        steps.add(Steps.doing(Acts.WAVE, 24, null));
        steps.add(Steps.doing(Poses.SKIP, 12 * Poses.TURN, null));
        double trips = c.cost(Part.Cost.TRIPS);
        if (trips > 0) steps.add(Steps.doing(Acts.TUMBLE, Math.max(YardChild.TUMBLES, (int) (20 * trips)), null));
        steps.add(Steps.doing(Acts.LAUGH, 24, null));
        return steps;
    }

    /** A flower, and it's off over everybody's heads with it to somebody a good way off. */
    private static @Nullable List<Step> bees(YardChild c, ServerLevel level) {
        Things.Flowers f = Plays.nearest(c, Plays.things(c, level).flowers(), x -> Vec3.atCenterOf(x.one()));
        Vec3 by = f == null ? null : Plays.nearest(c, f.beside());
        double far = FLIES + c.reach(Part.BEE);
        YardChild o = by == null ? null : Plays.friends(c, level, 2 * Plays.FRIENDS).stream().filter(x -> x.position().distanceTo(by) <= far).max(Comparator.comparingDouble(x -> x.position().distanceTo(by))).orElse(null);
        if (o == null) return null;
        Toy[] it = {null, null};
        int size = c.size(Part.Place.RIDER);
        List<Step> steps = List.of(Steps.goTo(by), Steps.then(() -> o.startsSoon(List.of(Steps.until(Acts.IDLE, () -> it[0] != null && it[0].there(), 200), Steps.doing(Acts.GLAD, 40, by)))), Steps.doing(Acts.REACH, 16, Vec3.atBottomCenterOf(f.one())), Steps.then(() -> {
            Vec3 from = Vec3.atBottomCenterOf(f.one()).add(0, 0.6, 0), to = o.position().add(0, 1.15, 0);
            c.shows(Part.Place.RIDER, null, 0);
            Vec3[] way = Moves.arc(from, to, 0.8, 20 + (int) (4 * from.distanceTo(to)));
            it[0] = Toy.flower(level, c, f.kind(), 0.6);
            it[0].lets(from);
            it[0].goes(way);
            it[1] = Toy.part(level, c, Part.BEE, from);
            it[1].goes(java.util.Arrays.stream(way).map(v -> v.add(0, 0.3, 0)).toArray(Vec3[]::new));
            c.playSound(SoundEvents.BEE_LOOP, 0.3f, 1.4f);
        }), follows(it, 20, v -> {}), Steps.then(() -> {
            it[1].goes(Moves.along(0.2, List.of(it[1].position(), c.position().add(0, 1.3, 0))));
            c.met(o);
            o.met(c);
        }), Steps.doing(Acts.WAVE, 40, o.position()), Steps.then(() -> {
            it[0].discard();
            it[1].discard();
            c.shows(Part.Place.RIDER, Part.BEE, size);
        }), Steps.doing(Acts.GLAD, YardChild.GLADDENS, null));
        return Plays.whole(c, Part.Place.RIDER, Part.BEE, size, () -> {
            for (Toy t : it) if (t != null) t.discard();
        }, steps);
    }

    // ---- Hod ----

    /** Off the top of the climb with it, over the whole yard. A kind friend brings it back if there's one; if not she goes for it. */
    static @Nullable List<Step> birds(YardChild c, ServerLevel level, double far, Vec3 @Nullable [] mark) {
        Things.Climb k = Costs.climbs(c) ? Plays.nearest(c, Plays.things(c, level).climbs(), Things.Climb::foot) : null;
        if (k == null || !Moves.reaches(level, c, k.foot())) return null;
        Vec3 foot = new Vec3(k.top().x, k.foot().y, k.top().z), lands = null;
        for (double d = far; d >= 3 && lands == null; d -= 0.5) for (int i = 0; i < 8 && lands == null; i++) {
            Vec3 v = Hops.nearest(level, foot.add(Vec3.directionFromRotation(0, i * 45).scale(d)), 1, x -> x.distanceTo(foot) <= far);
            if (v != null && Moves.clear(level, Moves.glide(k.top().add(0, 1, 0), v.add(0, 0.1, 0)))) lands = v;
        }
        if (lands == null) return null;
        Vec3 to = lands;
        Toy[] bird = {null};
        int size = c.size(Part.Place.HANDS);
        boolean hers = c.wears(Part.PAPER_BIRD);
        List<Step> steps = new ArrayList<>(List.of(Steps.goTo(k.foot()), Plays.up(k)));
        steps.addAll(throwing(c, level, to, bird));
        steps.add(Steps.then(() -> {
            if (mark != null) mark[0] = to;
        }));
        steps.add(k.landing() != null ? Steps.hopTo(k.landing()) : Moves.flies(Moves.along(0.12, k.way().reversed()), Acts.HOP, 9));
        steps.add(fetched(c, level, bird, to));
        steps.add(Steps.then(() -> {
            bird[0].discard();
            if (hers) c.shows(Part.Place.HANDS, Part.PAPER_BIRD, size);
        }));
        steps.add(Steps.doing(Acts.GLAD, YardChild.GLADDENS, null));
        return hers ? Plays.whole(c, Part.Place.HANDS, Part.PAPER_BIRD, size, () -> {
            if (bird[0] != null) bird[0].discard();
        }, steps) : steps;
    }

    /** Up over her shoulder, and away. */
    static List<Step> throwing(YardChild c, ServerLevel level, Vec3 to, Toy[] bird) {
        return List.of(Steps.doing(Acts.AIM, 20, to), partway(Poses.THROW, Poses.THROWS, Poses.LETS_GO, to, () -> {
            if (c.wears(Part.PAPER_BIRD)) c.shows(Part.Place.HANDS, null, 0);
            Vec3 from = c.position().add(0, 1, 0);
            bird[0] = Toy.part(level, c, Part.PAPER_BIRD, from);
            bird[0].goes(Moves.glide(from, to.add(0, 0.05, 0)));
            c.playSound(SoundEvents.BOOK_PAGE_TURN, 0.5f, 1.4f);
        }), follows(bird, 20, v -> {}));
    }

    /** Somebody kind runs and gets it for her, and she waits; or she goes herself. */
    static Step fetched(YardChild c, ServerLevel level, Toy[] what, Vec3 at) {
        return (x, l) -> {
            for (YardChild o : Plays.friends(c, level, 2 * Plays.FRIENDS)) if (o.temperament() == Temperament.KIND && o.freed() && Moves.near(level, o, at, 0.3, 1.6) != null) {
                boolean[] here = {false};
                o.starts(List.of(Moves.beside(y -> at, 0.3, 1.6), Steps.doing(Acts.REACH, 16, at), Steps.then(() -> {
                    if (what[0] != null) what[0].over(o, 1.1);
                }), Moves.beside(y -> c.position(), 0.8, 1.9), Steps.doing(Acts.HOLD, 16, c.position()), Steps.then(() -> {
                    here[0] = true;
                    o.did("fetch");
                    o.met(c);
                    c.met(o);
                })), () -> here[0] = true);
                x.next(List.of(Moves.until(Acts.WAVE, () -> here[0] || o.isRemoved(), 400)));
                return Step.How.DONE;
            }
            x.next(List.of(ifCan(at, 0.3, 1.6), Steps.doing(Acts.REACH, 16, at)));
            return Step.How.DONE;
        };
    }

    // ---- Yesod ----

    /** Right down inside it, and there's nothing anybody can do. They find that out. */
    private static @Nullable List<Step> shuts(YardChild c, ServerLevel level) {
        Playthings.Perch p = perch(c, level);
        Vec3 side = p == null ? null : Plays.nearest(c, p.beside());
        if (side == null) return null;
        int shut = SHUT + (int) (20 * c.reach(Part.SHELL_HAT));
        boolean[] here = {false}, in = {false};
        return List.of(Steps.goTo(side), Steps.hopTo(p.top()), Steps.then(() -> {
            for (Vec3 v : p.beside()) for (YardChild o : Plays.friends(c, level, Plays.FRIENDS)) {
                if (v.equals(side) || !Moves.reaches(level, o, v)) continue;
                o.starts(List.of(Steps.goTo(v), Steps.then(() -> here[0] = true), Moves.until(Acts.IDLE, () -> in[0], 60), Steps.doing(Acts.BUTT, 20, p.top()), Steps.then(() -> {
                    c.met(o);
                    o.met(c);
                }), Moves.falls(null), Steps.doing(Acts.LAUGH, 24, p.top())), () -> here[0] = true);
                return;
            }
            here[0] = true;
        }), Moves.until(Poses.KING, () -> here[0], 160), Steps.then(() -> {
            in[0] = true;
            c.braces(shut);
            c.playSound(SoundEvents.SHULKER_BOX_CLOSE, 0.4f, 1.4f);
        }), Steps.doing(Acts.SIT, shut, null), Steps.then(() -> c.playSound(SoundEvents.SHULKER_BOX_OPEN, 0.4f, 1.4f)), Steps.doing(Acts.LAUGH, 24, null), Steps.hopTo(side));
    }

    /** Down the slide it goes, and over goes whoever's at the bottom of it. Then she comes down after. */
    private static @Nullable List<Step> bowls(YardChild c, ServerLevel level) {
        Playthings.Slide s = slide(c, level);
        if (s == null) return null;
        Toy[] ball = {null};
        int size = c.size(Part.Place.HANDS);
        Vec3 way = new Vec3(s.down().getStepX(), 0, s.down().getStepZ());
        List<Step> steps = new ArrayList<>(List.of(Steps.goTo(s.base())));
        s.steps().forEach(v -> steps.add(Steps.hopTo(v)));
        steps.add(partway(Acts.ROLL, 14, 5, s.foot(), () -> {
            c.shows(Part.Place.HANDS, null, 0);
            Hops.Arc arc = s.path(level, false);
            List<Vec3> all = new ArrayList<>(List.of(s.head()));
            if (arc != null) all = new ArrayList<>(List.of(arc.at()));
            // And a little way on over the flat.
            Vec3 on = all.getLast();
            while (all.getLast().distanceTo(on) < 1 && Hops.stands(level, all.getLast().add(way.scale(0.15)))) all.add(all.getLast().add(way.scale(0.15)));
            ball[0] = Toy.part(level, c, Part.MOON_BALL, s.head());
            ball[0].goes(all.toArray(Vec3[]::new));
        }));
        steps.add(follows(ball, 6, v -> {
            c.playSound(SoundEvents.STONE_STEP, 0.4f, 0.6f);
            for (YardChild o : Plays.about(level, s.foot(), NEAR + c.reach(Part.MOON_BALL), c)) if (!o.airborne() && v.distanceTo(o.position()) < 1.6 + c.reach(Part.MOON_BALL) && o.act() != Acts.TUMBLE && o.act() != Acts.LAUGH) {
                o.startsSoon(List.of(Moves.falls(null), Steps.doing(Acts.LAUGH, 24, c.position())));
                c.met(o);
                o.met(c);
            }
        }));
        steps.add(Steps.doing(Acts.LAUGH, 24, s.foot()));
        List<Step> down = Plays.slides(c, level, s, Plays.built(c), null);
        steps.addAll(down.subList(1 + s.steps().size(), down.size()));
        steps.add((x, l) -> {
            Vec3 to = ball[0] == null || ball[0].isRemoved() ? null : Moves.near(l, x, ball[0].position(), 0, 1.8);
            if (to != null) x.goes(l, to);
            return Step.How.DONE;
        });
        steps.add(Steps.doing(Acts.REACH, 16, null));
        steps.add(Steps.then(() -> {
            if (ball[0] != null) ball[0].discard();
            c.shows(Part.Place.HANDS, Part.MOON_BALL, size);
        }));
        return Plays.whole(c, Part.Place.HANDS, Part.MOON_BALL, size, () -> {
            if (ball[0] != null) ball[0].discard();
        }, steps);
    }

    // ---- Malkuth ----

    /** The nearest place to there with room for it, and nobody in it. */
    private static @Nullable BlockPos turnsOut(YardChild c, ServerLevel level, Vec3 by) {
        BlockPos at = null;
        double far = NEAR + c.reach(Part.CLOD);
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(by).offset(-3, 0, -3), BlockPos.containing(by).offset(3, 0, 3))) {
            Vec3 v = Vec3.atBottomCenterOf(p);
            double d = v.subtract(by).horizontalDistance();
            if (d < 0.9 || d > far + 0.45 || !level.getBlockState(p).isAir() || !level.getBlockState(p.above()).isAir() || !Things.bare(level.getBlockState(p.below())) || !Hops.stands(level, v) || Moves.taken(level, v, c) || !Jobs.mayTake(level, c, p)) continue;
            if (at == null || d < Vec3.atBottomCenterOf(at).distanceTo(by)) at = p.immutable();
        }
        return at;
    }

    /** Patted flat and turned out by her, for anybody to sit on. One each: the last one goes when she makes another. */
    static @Nullable List<Step> pie(YardChild c, ServerLevel level) {
        for (Things.Sand s : Plays.things(c, level).sands()) {
            Vec3 by = Moves.near(level, c, s.middle(), 0.8, 2.5);
            if (by == null) continue;
            BlockPos at = turnsOut(c, level, by);
            if (at == null) continue;
            BlockPos to = at;
            Vec3 on = Vec3.atBottomCenterOf(at);
            return List.of(Steps.goTo(by), Steps.doing(Poses.KNEAD, 96, on), Steps.doing(Acts.PAT, 30, on), Steps.then(() -> {
                level.playSound(null, on.x, on.y, on.z, SoundEvents.MUD_PLACE, net.minecraft.sounds.SoundSource.NEUTRAL, 0.6f, 1);
                BlockPos out = to;
                if (!level.getBlockState(to).isAir() || !level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(to), e -> !(e instanceof Scratch)).isEmpty()) {
                    // Somebody has come and stood there while she was at it.
                    out = turnsOut(c, level, by);
                    if (out == null || !level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(out), e -> !(e instanceof Scratch)).isEmpty()) return;
                }
                BlockPos before = PIES.put(c, out);
                if (before != null && level.getBlockState(before).getBlock() instanceof MudPie) level.removeBlock(before, false);
                MudPie.put(level, out);
            }), Steps.doing(Acts.CLAP, 24, on), Steps.doing(Acts.GLAD, YardChild.GLADDENS, null));
        }
        return null;
    }

    // ---- Without it ----

    /** She knows how it goes, and hasn't got the thing it takes: she goes to do it all the same, and bounces off (section 9). */
    static @Nullable List<Step> without(YardChild c, ServerLevel level) {
        List<Part> all = new ArrayList<>();
        for (Map.Entry<Part, String> e : TRICKS.entrySet()) if (!c.wears(e.getKey()) && (c.gifts(e.getKey()) > 0 || Tricks.known(level, c, e.getValue()))) all.add(e.getKey());
        if (all.isEmpty()) return null;
        return without(c, level, all.get(c.getRandom().nextInt(all.size())));
    }

    static @Nullable List<Step> without(YardChild c, ServerLevel level, Part part) {
        Vec3 at = place(c, level, part);
        if (at == null) return null;
        return List.of(Moves.beside(x -> at, 0.6, 1.9), Steps.doing(Plays.LOOKS.getOrDefault(TRICKS.get(part), part == Part.HORNS ? Acts.BUTT : Acts.ROLL), 20, at), Moves.falls(null),
                Steps.doing(part.place == Part.Place.HANDS ? Acts.HOLD : Acts.FEEL, 24, null), Steps.doing(Acts.LAUGH, 24, null));
    }

    /** Where she'd do it. */
    static @Nullable Vec3 place(YardChild c, ServerLevel level, Part part) {
        Things t = Plays.things(c, level);
        return switch (part) {
            case HOOP, TONGS -> t.gates().isEmpty() ? null : t.gates().getFirst().middle();
            case BOAT, SKIPPING_STONE, FROG -> t.ponds().isEmpty() ? null : t.ponds().getFirst().bank().getFirst();
            case BUCKET, LEAF_HAT, STAR_WREATH, RAIN_HAT, PAPER_HAT, MOON_BALL -> t.first().slides().isEmpty() ? null : t.first().slides().getFirst().base();
            case HORNS, FEATHER, RAVEN, GILT_CIRCLET, SHELL_HAT -> t.first().perches().isEmpty() ? null : t.first().perches().getFirst().top();
            case SNAIL, BROKEN_TOY, HAND_MIRROR, SKIPPING_VINE, CLOD -> t.sands().isEmpty() ? null : t.sands().getFirst().middle();
            case MASK, SCARF, ASH_CAP, GLIMMER_BEETLE, SMALL_SERPENT, MINERS_CANDLE -> t.hides().isEmpty() ? null : t.hides().getFirst().one();
            case POT, GREY_APPLE, BEE -> t.flowers().isEmpty() ? null : Vec3.atBottomCenterOf(t.flowers().getFirst().one());
            case PAPER_BIRD -> t.climbs().isEmpty() ? null : t.climbs().getFirst().foot();
            case BELL -> c.position();
        };
    }

    // ---- Each tick ----

    static void tick(ServerLevel level, List<YardChild> all) {
        long now = level.getGameTime();
        for (YardChild c : List.copyOf(LOANS.keySet())) if (c.level() == level && (now > LOANS.get(c).until || c.playing() == null && !c.airborne())) returns(c);
        // Up there before they saw it: it has them down again.
        for (YardChild c : all) if (c.playing() != null && !c.airborne() && kept(c, c.position())) {
            Playthings.Perch p = Plays.things(c, level).first().perches().stream().filter(x -> x.top().distanceToSqr(c.position()) < 0.01).findFirst().orElse(null);
            Vec3 down = p == null ? null : Plays.nearest(c, p.beside());
            if (down == null) continue;
            c.playSound(SoundEvents.PARROT_IMITATE_PHANTOM, 0.3f, 0.8f);
            c.starts(List.of(Steps.doing(Acts.WOBBLE, 12, null), Steps.hopTo(down), Steps.doing(Acts.LAUGH, 24, c.position())), null);
        }
        RAVENS.entrySet().removeIf(e -> {
            if (e.getKey().level() != level || !e.getKey().isRemoved() && e.getKey().playing() == YardChild.Play.GAME) return false;
            e.getValue().discard();
            return true;
        });
    }
}
