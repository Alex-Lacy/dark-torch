package darktorch.garden.yard;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * What's played at home once somebody has brought it back: each floor's game (The Yard, section 12), each school's event (section 11), and the two
 * things there are to learn from whoever isn't a child at all (section 10). Anybody can do one who knows it, and whoever sees it done three times does.
 */
final class CampGames {
    private CampGames() {}

    static final String HIGH_JUMP = "high_jump", SWOOP = "swoop";
    /** Blocks: prints in a trail and between them, how far they walk in their sleep, a pebble goes, and a bird thrown from the ground by somebody in the middle. */
    private static final int PRINTS = 6, WALKS = 4;
    private static final double APART = 1.3, PEBBLE = 3, BIRD = 4;
    private static final int POSE = 40;

    static void register() {
        add("camp_keter", Acts.LOOK, CampGames::follow);
        add("camp_chokmah", Poses.SNATCH, (c, level) -> level.isDarkOutside() ? null : Floors.chased(level, c, c.position(), 3.5, 3));
        add("camp_binah", Poses.SKIM, (c, level) -> Floors.skims(c, level, PEBBLE, null));
        add("camp_daat", Poses.COPY, CampGames::copy);
        add("camp_chesed", Acts.SPLASH, CampGames::splashes);
        add("camp_gevurah", Poses.KING, CampGames::king);
        add("camp_tiferet", Poses.STATUE, CampGames::statues);
        add("camp_netzach", Poses.SKIP, (c, level) -> Floors.skips(c, level, Floors.TURNS));
        add("camp_hod", Poses.THROW, CampGames::birds);
        add("camp_yesod", Poses.SLEEPWALK, CampGames::sleepwalks);
        add("camp_malkuth", Poses.KNEAD, CampGames::pies);
        add(School.HILL.trick(), Acts.FEEL, (c, level) -> Plays.slides(c, level, Plays.built(c) + 0.5));
        add(School.POND.trick(), Acts.SPLASH, (c, level) -> Plays.pond(c, level, false));
        add(School.NIGHT.trick(), Acts.PEEK, (c, level) -> HideSeek.night(level) ? HideSeek.choose(c, level, null) : null);
        add(School.RAIN.trick(), Acts.CHEER, (c, level) -> Floors.leaps(c, level, 3, null));
        add(School.FORGE.trick(), Poses.KING, CampGames::king);
        add(School.PAPER.trick(), Poses.THROW, (c, level) -> Floors.birds(c, level, 5, null));
        add(School.OLD.trick(), Acts.COUNT, (c, level) -> HideSeek.choose(c, level, null));
        add(HIGH_JUMP, Acts.CHEER, CampGames::highJump);
        add(SWOOP, Acts.FEEL, CampGames::swoops);
    }

    private static void add(String trick, int looks, Activities.Activity how) {
        Plays.LOOKS.put(trick, looks);
        Activities.Activity a = (c, level) -> {
            if (!c.freed() || !Tricks.known(level, c, trick) || camping(c, level)) return null;
            List<Step> steps = how.choose(c, level);
            if (steps == null) return null;
            steps = new ArrayList<>(steps);
            steps.add(Steps.then(() -> {
                c.did(trick);
                Teach.seen(level, c, trick, c.position(), looks);
            }));
            return steps;
        };
        Plays.ALL.put(trick, a);
        Activities.add(a, 1);
    }

    /** On a visit, at a camp of its own, she plays what's played there: see {@link Camps}. */
    private static boolean camping(YardChild c, ServerLevel level) {
        Life l = c.life() == null ? null : Lives.of(level.getServer()).get(c.life());
        return l != null && l.where() == Life.Where.GUEST && Camps.near(level, c.blockPosition()) != null;
    }

    private static @Nullable YardChild friend(YardChild c, ServerLevel level) {
        return Plays.friends(c, level, Plays.FRIENDS).stream().filter(YardChild::freed).findFirst().orElse(null);
    }

    private static void met(YardChild a, YardChild b) {
        a.met(b);
        b.met(a);
    }

    // ---- The floors' ----

    /** Round about in white prints, and a friend with her feet in every one of them. */
    private static @Nullable List<Step> follow(YardChild c, ServerLevel level) {
        YardChild o = friend(c, level);
        List<Vec3> trail = new ArrayList<>();
        Vec3 at = c.position(), way = Vec3.directionFromRotation(0, c.getRandom().nextInt(360));
        for (int i = 0; i < PRINTS; i++) for (int turn : new int[] {25, -40, 70, -90, 130, 180}) {
            Vec3 from = at, w = Aim.turned(way, turn), v = Hops.nearest(level, from.add(w.scale(APART)), 1, x -> Moves.inYard(c, x) && x.distanceTo(from) > 0.8 && trail.stream().allMatch(t -> t.distanceTo(x) > 0.8) && !Moves.taken(level, x, c));
            if (v == null || Hops.hop(level, from, v) == null) continue;
            trail.add(v);
            at = v;
            way = w;
            break;
        }
        if (trail.size() < 3) return null;
        boolean[] done = {false};
        int[] made = {0};
        List<Step> steps = new ArrayList<>();
        if (o != null) steps.add(Steps.then(() -> {
            List<Step> after = new ArrayList<>(List.of(Moves.until(Acts.LOOK, () -> made[0] >= trail.size(), 400)));
            for (Vec3 v : trail.subList(0, trail.size() - 1)) after.add(Floors.ifCan(v, 0, 0.3));
            after.add(Steps.then(() -> {
                done[0] = true;
                met(c, o);
            }));
            after.add(Steps.doing(Acts.GLAD, YardChild.GLADDENS, null));
            o.starts(after, () -> done[0] = true);
        }));
        for (Vec3 v : trail) {
            steps.add(Steps.hopTo(v));
            steps.add(Steps.then(() -> {
                made[0]++;
                long until = level.getGameTime() + 400;
                Scratch.put(level, c, Scratch.Of.PRINT, v, c.getYRot(), () -> done[0] || level.getGameTime() > until, null);
            }));
        }
        steps.add(Moves.until(Acts.WAVE, () -> o == null || done[0] || o.isRemoved(), o == null ? 0 : 300));
        steps.add(Steps.doing(Acts.CLAP, 24, o == null ? null : o.position()));
        return steps;
    }

    /** Whatever the one does, the other does. */
    private static @Nullable List<Step> copy(YardChild c, ServerLevel level) {
        YardChild o = friend(c, level);
        if (o == null) return null;
        List<Integer> poses = new ArrayList<>(List.of(Poses.KING, Poses.STATUE, Acts.CHEER, Acts.WAVE, Acts.SIT, Poses.COPY));
        java.util.Collections.shuffle(poses, new java.util.Random(c.getRandom().nextLong()));
        List<Step> hers = new ArrayList<>(List.of(Steps.doing(Acts.LOOK, 14, c.position()))), steps = new ArrayList<>(List.of(Moves.beside(x -> o.position(), 1.2, 2.4), Steps.then(() -> {
            if (o.free()) o.starts(hers, null);
        })));
        for (int p : poses.subList(0, 3)) {
            steps.add((x, l) -> {
                x.next(List.of(Steps.doing(p, POSE, o.position())));
                return Step.How.DONE;
            });
            hers.add((x, l) -> {
                x.next(List.of(Steps.doing(p, POSE, c.position())));
                return Step.How.DONE;
            });
        }
        hers.add(Steps.doing(Acts.LAUGH, 24, null));
        steps.add(Steps.doing(Acts.LAUGH, 24, null));
        steps.add(Steps.then(() -> met(c, o)));
        return steps;
    }

    /** One and then the other, and there's no arguing with who made the bigger one. */
    private static @Nullable List<Step> splashes(YardChild c, ServerLevel level) {
        List<Step> steps = Plays.pond(c, level, false);
        YardChild o = friend(c, level);
        if (steps == null || o == null) return steps;
        boolean[] done = {false};
        steps.add(Steps.then(() -> {
            List<Step> hers = Plays.pond(o, level, false);
            if (hers == null || !o.free()) {
                done[0] = true;
                return;
            }
            hers.add(Steps.then(() -> done[0] = true));
            hers.add((x, l) -> {
                x.next(List.of(Steps.doing(o.leaning() < c.leaning() ? Acts.CHEER : Acts.CLAP, 32, c.position())));
                return Step.How.DONE;
            });
            o.starts(hers, () -> done[0] = true);
        }));
        steps.add(Moves.until(Acts.IDLE, () -> done[0] || o.isRemoved(), 500));
        steps.add(Steps.doing(c.leaning() <= o.leaning() ? Acts.CHEER : Acts.CLAP, 32, null));
        steps.add(Steps.then(() -> met(c, o)));
        return steps;
    }

    /** Up on it, fists on her hips, till somebody has her down off it: if they can. */
    private static @Nullable List<Step> king(YardChild c, ServerLevel level) {
        Playthings.Perch p = Plays.nearest(c, Plays.things(c, level).first().perches().stream().filter(x -> !Moves.taken(level, x.top(), c) && !Floors.kept(c, x.top())).toList(), Playthings.Perch::top);
        Vec3 side = p == null ? null : Plays.nearest(c, p.beside());
        if (side == null) return null;
        return List.of(Steps.goTo(side), Steps.hopTo(p.top()), Steps.then(() -> {
            YardChild o = friend(c, level);
            if (o == null) return;
            for (Vec3 v : p.beside()) {
                if (v.equals(side) && p.beside().size() > 1 || !Moves.reaches(level, o, v)) continue;
                boolean[] had = {false};
                List<Step> hers = new ArrayList<>(Joins.first(o, level, p.top()));
                hers.addAll(List.of(Steps.goTo(v), Floors.partway(Acts.BUTT, 24, 12, p.top(), () -> had[0] = shoves(level, o, c, p)), (x, l) -> {
                    x.next(had[0] ? List.of(Moves.until(Acts.CHEER, () -> !Moves.taken(l, p.top(), x), 60), Steps.hopTo(p.top()), Steps.doing(Poses.KING, 80, null), Steps.hopTo(v)) : List.of(Moves.falls(p.top()), Steps.doing(Acts.LAUGH, 24, p.top())));
                    return Step.How.DONE;
                }));
                o.starts(hers, null);
                return;
            }
        }), Steps.doing(Poses.KING, 200, null), Steps.hopTo(side));
    }

    /** Whether she had her off it. */
    static boolean shoves(ServerLevel level, YardChild by, YardChild on, Playthings.Perch p) {
        met(by, on);
        Hops.Arc off = by.push() > on.hold() ? p.off(level, by.position()) : null;
        if (off == null || on.airborne() || on.position().distanceToSqr(p.top()) > 0.01) return false;
        on.starts(List.of(new Moves.Flight(x -> off.at(), Acts.TUMBLE, 0, by.position()), Moves.falls(null), Steps.doing(Acts.LAUGH, 24, by.position())), null);
        return true;
    }

    /** Dead still on one leg, all of them, and whoever's steadiest is last to go. */
    private static @Nullable List<Step> statues(YardChild c, ServerLevel level) {
        if (level.isDarkOutside()) return null;
        List<YardChild> all = Plays.friends(c, level, Plays.FRIENDS).stream().filter(YardChild::freed).limit(3).toList();
        if (all.isEmpty()) return null;
        int most = all.stream().mapToInt(CampGames::steady).max().orElse(0), mine = steady(c);
        return List.of(Steps.doing(Acts.CLAP, 24, null), Steps.then(() -> {
            for (YardChild o : all) if (o.free()) {
                met(c, o);
                o.starts(still(steady(o), steady(o) >= Math.max(most, mine + 1), c.position()), null);
            }
        }), (x, l) -> {
            x.next(still(mine, mine >= most, null));
            return Step.How.DONE;
        });
    }

    /** The nearer the middle she's built the longer she can keep it up, and careful ones longer. */
    private static int steady(YardChild c) {
        return 60 + 25 * (3 - Math.abs(c.leaning())) + (c.temperament() == Temperament.CAREFUL ? 40 : 0) + c.getId() % 5 * 4;
    }

    private static List<Step> still(int ticks, boolean last, @Nullable Vec3 at) {
        return last ? List.of(Steps.doing(Poses.STATUE, ticks, at), Steps.doing(Acts.CHEER, 32, null)) : List.of(Steps.doing(Poses.STATUE, ticks, at), Steps.doing(Acts.WOBBLE, 20, null), Steps.doing(Acts.SIT, 30, at), Steps.doing(Acts.CLAP, 20, at));
    }

    /** Whose goes furthest: the lighter the better. */
    private static @Nullable List<Step> birds(YardChild c, ServerLevel level) {
        YardChild o = friend(c, level);
        Vec3 mine = thrown(c, level);
        if (mine == null) return null;
        Toy[] bird = {null};
        boolean[] done = {o == null};
        double[] hers = {0};
        List<Step> steps = new ArrayList<>(Floors.throwing(c, level, mine, bird));
        double far = mine.distanceTo(c.position());
        if (o != null) {
            steps.add(Steps.then(() -> {
                Vec3 to = o.free() ? thrown(o, level) : null;
                if (to == null) {
                    done[0] = true;
                    return;
                }
                hers[0] = to.distanceTo(o.position());
                Toy[] its = {null};
                List<Step> her = new ArrayList<>(Floors.throwing(o, level, to, its));
                her.add(Steps.then(() -> done[0] = true));
                her.add(Steps.doing(hers[0] > far ? Acts.CHEER : Acts.CLAP, 32, null));
                her.add(Floors.ifCan(to, 0.3, 1.6));
                her.add(Steps.then(() -> its[0].discard()));
                o.starts(her, () -> done[0] = true);
                met(c, o);
            }));
            steps.add(Moves.until(Acts.IDLE, () -> done[0] || o.isRemoved(), 200));
        }
        steps.add((x, l) -> {
            x.next(List.of(Steps.doing(far >= hers[0] ? Acts.CHEER : Acts.CLAP, 32, null)));
            return Step.How.DONE;
        });
        steps.add(Floors.ifCan(mine, 0.3, 1.6));
        steps.add(Steps.doing(Acts.REACH, 16, mine));
        steps.add(Steps.then(() -> bird[0].discard()));
        return steps;
    }

    private static @Nullable Vec3 thrown(YardChild c, ServerLevel level) {
        for (double d = BIRD + 0.5 * c.leaning(); d >= 1.5; d -= 0.5) for (int i = 0; i < 8; i++) {
            Vec3 v = Hops.nearest(level, c.position().add(Vec3.directionFromRotation(0, c.getYRot() + (i + 1) / 2 * (i % 2 == 0 ? 45 : -45)).scale(d)), 1, x -> Moves.inYard(c, x) && x.distanceTo(c.position()) > 1);
            if (v != null && Moves.clear(level, Moves.glide(c.position().add(0, 1, 0), v.add(0, 0.05, 0)))) return v;
        }
        return null;
    }

    /** All in a line with their arms out, and not one of them awake; or so they'd have you think. */
    private static @Nullable List<Step> sleepwalks(YardChild c, ServerLevel level) {
        List<YardChild> all = Plays.friends(c, level, Plays.FRIENDS).stream().filter(YardChild::freed).limit(3).toList();
        for (int far : new int[] {0, 3, 5}) for (Direction d : Direction.Plane.HORIZONTAL) for (Direction from : Direction.Plane.HORIZONTAL) {
            Vec3 first = Hops.nearest(level, c.position().add(from.getStepX() * far, 0, from.getStepZ() * far), 0, v -> true), way = new Vec3(d.getStepX(), 0, d.getStepZ());
            if (first == null || !Moves.inYard(c, first.add(way.scale(WALKS)))) continue;
            boolean flat = true;
            for (int i = -all.size(); i <= WALKS && flat; i++) flat = Hops.stands(level, first.add(way.scale(i)));
            if (!flat || !Moves.clear(level, Moves.along(0.1, List.of(first.subtract(way.scale(all.size())), first.add(way.scale(WALKS)))))) continue;
            boolean[] off = {false};
            int[] here = {0};
            BiFunction<Vec3, YardChild, Step> walks = (at, who) -> Moves.flies(Moves.along(0.05, List.of(at, at.add(way.scale(WALKS)))), Poses.SLEEPWALK, 32);
            List<Step> steps = new ArrayList<>(List.of(Steps.then(() -> {
                for (int i = 0; i < all.size(); i++) {
                    YardChild o = all.get(i);
                    Vec3 at = first.subtract(way.scale(i + 1));
                    if (!o.free()) here[0]++;
                    else o.starts(List.of(Steps.goTo(at), Steps.then(() -> here[0]++), Moves.until(Acts.IDLE, () -> off[0], 300), walks.apply(at, o), Steps.doing(Acts.LAUGH, 24, null), Steps.then(() -> met(c, o))), () -> here[0]++);
                }
            }), Steps.goTo(first), Moves.until(Acts.IDLE, () -> here[0] >= all.size(), 200)));
            steps.add(Steps.then(() -> off[0] = true));
            steps.add(walks.apply(first, c));
            steps.add(Steps.doing(Acts.LAUGH, 24, null));
            return steps;
        }
        return null;
    }

    /** One each, and a friend's beside it. Only play: they're gone once everybody has had a look. */
    private static @Nullable List<Step> pies(YardChild c, ServerLevel level) {
        Things.Sand s = Plays.nearest(c, Plays.things(c, level).sands(), Things.Sand::edge);
        if (s == null) return null;
        YardChild o = friend(c, level);
        return List.of(Steps.goTo(s.edge()), Steps.then(() -> {
            if (o != null && o.free()) {
                met(c, o);
                o.starts(List.of(Moves.beside(x -> c.position(), 0.9, 2), (x, l) -> {
                    x.next(pie(x, l));
                    return Step.How.DONE;
                }), null);
            }
        }), (x, l) -> {
            x.next(pie(x, l));
            return Step.How.DONE;
        });
    }

    private static List<Step> pie(YardChild c, ServerLevel level) {
        Vec3 at = c.position().add(Vec3.directionFromRotation(0, c.getYRot()).scale(0.6));
        Toy[] pie = {null};
        return List.of(Steps.doing(Poses.KNEAD, 96, at), Steps.then(() -> {
            pie[0] = Toy.part(level, c, Part.CLOD, at);
            pie[0].lasts(100);
        }), Steps.doing(Acts.PAT, 24, at), Steps.doing(Acts.CLAP, 40, at));
    }

    // ---- From you, and from an owl ----

    /** From as high up as there is by the pond, and in. */
    private static @Nullable List<Step> highJump(YardChild c, ServerLevel level) {
        Things t = Plays.things(c, level);
        for (Things.Climb k : t.climbs()) if (Costs.climbs(c) && Moves.reaches(level, c, k.foot())) for (Things.Pond p : t.ponds()) {
            Vec3 in = p.floor(k.top());
            if (in.subtract(k.top()).horizontalDistance() > 4) continue;
            if (!Moves.clear(level, Moves.arc(k.top(), in.add(0, 0.2, 0), 1, 16))) continue;
            List<Step> steps = new ArrayList<>(List.of(Steps.goTo(k.foot()), Plays.up(k), Steps.doing(Acts.WAVE, 24, in)));
            steps.addAll(Plays.into(c, level, p, in, true, 1, 16));
            return steps;
        }
        // Nothing to jump from: as high as she can off the bank.
        return Plays.pond(c, level, false, true);
    }

    /** Off something high with her arms out, and down over the grass without a sound. */
    private static @Nullable List<Step> swoops(YardChild c, ServerLevel level) {
        Things t = Plays.things(c, level);
        List<Vec3> tops = new ArrayList<>();
        List<List<Step>> ups = new ArrayList<>();
        for (Things.Climb k : t.climbs()) if (Costs.climbs(c) && Moves.reaches(level, c, k.foot())) {
            tops.add(k.top());
            ups.add(List.of(Steps.goTo(k.foot()), Plays.up(k)));
        }
        for (Playthings.Perch p : t.first().perches()) if (!Moves.taken(level, p.top(), c) && !Floors.kept(c, p.top())) for (Vec3 side : p.beside()) if (Moves.reaches(level, c, side)) {
            tops.add(p.top());
            ups.add(List.of(Steps.goTo(side), Steps.hopTo(p.top())));
            break;
        }
        for (int i = 0; i < tops.size(); i++) {
            Vec3 top = tops.get(i), to = null;
            for (double d = 5; d >= 2 && to == null; d--) for (int w = 0; w < 8 && to == null; w++) {
                Vec3 v = Hops.nearest(level, new Vec3(top.x, c.getY(), top.z).add(Vec3.directionFromRotation(0, w * 45).scale(d)), 1, x -> Moves.inYard(c, x) && x.y < top.y && !Moves.taken(level, x, c));
                if (v != null && Moves.clear(level, Moves.glide(top, v))) to = v;
            }
            if (to == null) continue;
            Vec3 lands = to;
            List<Step> steps = new ArrayList<>(ups.get(i));
            steps.add(Steps.doing(Acts.LOOK, 24, lands));
            steps.add(Moves.flies(x -> Moves.glide(x.position(), lands), Acts.FEEL));
            steps.add(Steps.doing(Acts.GLAD, YardChild.GLADDENS, null));
            return steps;
        }
        return null;
    }
}
