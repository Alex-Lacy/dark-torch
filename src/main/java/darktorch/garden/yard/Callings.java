package darktorch.garden.yard;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssBlocks;
import darktorch.darkness.DarknessField;
import darktorch.garden.yard.Raising.Tally;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * What only a child of a calling can do (The Yard, section 18 D), whether it's her own or was handed down to her; and further, if it's both. A flyer glides
 * from any perch, a pond child skips across water, a minder carries anybody (see {@link Plays#piggyback}) and teaches in one showing (see {@link Teach}), and
 * a traveller leads her friends through the dark, plays a camp's game twice, and waves at a lamp. None of them is a trick, and none can be taught.
 */
final class Callings {
    private Callings() {}

    /** Blocks a glide and a skip go, and how far if it goes further; and how many skips. */
    static final double GLIDES = 6, SKIPS = 6, FURTHER = 10;
    static final int TOUCHES = 3, MORE_TOUCHES = 5;
    private static final int SKIP_TICKS = 8;
    /** Blocks off a lamp she waves at it from. */
    static final int LAMP = 32;

    static void register() {
        Plays.add("move_glide", null, 4, (c, level) -> c.has(Tally.AIR) ? glides(c, level, c.further(Tally.AIR) ? FURTHER : GLIDES) : null);
        Plays.add("move_skip", null, 4, (c, level) -> c.has(Tally.WATER) ? skips(c, level, c.further(Tally.WATER)) : null);
        Plays.add("move_lead", null, 4, (c, level) -> c.has(Tally.AWAY) ? leads(c, level, c.further(Tally.AWAY) ? 2 : 1) : null);
    }

    static void clear() {
        LED.clear();
        LOST.clear();
        WAVED.clear();
        PLAYED.clear();
    }

    // ---- A flyer ----

    /** Up on a perch, arms out, and off it on the wind. */
    static @Nullable List<Step> glides(YardChild c, ServerLevel level, double far) {
        for (Playthings.Perch p : Plays.things(c, level).first().perches().stream().filter(p -> !Moves.taken(level, p.top(), c) && !Floors.kept(c, p.top())).sorted(Comparator.comparingDouble(p -> p.top().distanceToSqr(c.position()))).limit(4).toList()) {
            for (Vec3 side : p.beside().stream().sorted(Comparator.comparingDouble(v -> v.distanceToSqr(c.position()))).toList()) {
                if (p.top().y - side.y < 0.95 || !c.gets(level, side)) continue;
                Vec3 to = off(c, level, p.top(), new Vec3(p.top().x, side.y, p.top().z), far);
                if (to == null) break;
                return new ArrayList<>(List.of(Steps.goTo(side), Steps.hopTo(p.top()), Steps.doing(Acts.FEEL, 24, to), Moves.flies(x -> Moves.glide(x.position(), to), Acts.FEEL), Steps.doing(Acts.GLAD, YardChild.GLADDENS, null)));
            }
        }
        return null;
    }

    /** The furthest place she can come down on, whichever way. */
    static @Nullable Vec3 off(YardChild c, ServerLevel level, Vec3 top, Vec3 foot, double far) {
        Vec3 best = null;
        for (int i = 0; i < 8; i++) {
            Vec3 v = Moves.lands(level, c, top, Vec3.directionFromRotation(0, 45 * i), foot, 2, far);
            if (v != null && (best == null || v.distanceTo(foot) > best.distanceTo(foot) + 0.1)) best = v;
        }
        return best;
    }

    // ---- A pond child ----

    /** Over the top of the water from one bank to the other, touching it on the way. */
    static @Nullable List<Step> skips(YardChild c, ServerLevel level, boolean further) {
        for (Things.Pond p : Plays.things(c, level).ponds()) {
            Vec3[] way = across(c, level, p, further ? FURTHER : SKIPS, further ? MORE_TOUCHES : TOUCHES);
            if (way != null) return new ArrayList<>(List.of(Steps.goTo(way[0]), Steps.doing(Acts.AIM, 20, way[1]), new Skims(way[0], way[1], p.water().getFirst().getY() + 0.9, further ? MORE_TOUCHES : TOUCHES), Steps.doing(Acts.CHEER, 32, null)));
        }
        return null;
    }

    /** From where to where, with nothing but water between: the widest she can manage. */
    static Vec3 @Nullable [] across(YardChild c, ServerLevel level, Things.Pond p, double far, int touches) {
        Vec3[] best = null;
        for (Vec3 from : p.bank().stream().sorted(Comparator.comparingDouble(v -> v.distanceToSqr(c.position()))).toList()) {
            for (Vec3 to : p.bank()) {
                double d = to.subtract(from).horizontalDistance();
                // From the middle of one bank to the middle of the other is a block more than the water.
                if (d < 2.4 || d > far + 1.05 || best != null && d <= best[1].subtract(best[0]).horizontalDistance() + 0.1 || Moves.taken(level, to, c)) continue;
                boolean wet = true;
                for (double k = 0.8; k < d - 0.7 && wet; k += 0.25) wet = p.holds(from.lerp(to, k / d));
                // Aslant, she'd catch on the corner of the bank.
                if (wet && Hops.stands(level, to) && Moves.clear(level, over(from, to, p.water().getFirst().getY() + 0.9, touches)) && c.gets(level, from)) best = new Vec3[] {from, to};
            }
            if (best != null) return best;
        }
        return null;
    }

    /** Where she touches the water, from 1; the banks are at either end. */
    private static Vec3 touch(Vec3 from, Vec3 to, double top, int touches, int i) {
        if (i <= 0) return from;
        if (i > touches) return to;
        // Out from under the banks, where there's room for her on the water.
        double d = to.subtract(from).horizontalDistance(), at = 1 + (d - 2) * (touches == 1 ? 0.5 : (i - 1) / (double) (touches - 1));
        return from.lerp(to, at / d).multiply(1, 0, 1).add(0, top, 0);
    }

    private static Vec3[] over(Vec3 from, Vec3 to, double top, int touches) {
        List<Vec3> way = new ArrayList<>(List.of(from));
        for (int i = 0; i <= touches; i++) {
            Vec3[] hop = Moves.arc(touch(from, to, top, touches, i), touch(from, to, top, touches, i + 1), i == 0 ? 0.7 : 0.45, SKIP_TICKS);
            for (int k = 1; k < hop.length; k++) way.add(hop[k]);
        }
        return way.toArray(Vec3[]::new);
    }

    private static final class Skims implements Step {
        private final Step flies;
        private final Vec3 from, to;
        private final int touches;
        private final double top;
        private int t;

        Skims(Vec3 from, Vec3 to, double top, int touches) {
            this.from = from;
            this.to = to;
            this.top = top;
            this.touches = touches;
            flies = Moves.flies(over(from, to, top, touches), Acts.HOP, SKIP_TICKS);
        }

        private Vec3 touch(int i) {
            return Callings.touch(from, to, top, touches, i);
        }

        @Override
        public boolean moving() {
            return flies.moving();
        }

        @Override
        public How tick(YardChild c, ServerLevel level) {
            How how = flies.tick(c, level);
            if (++t % SKIP_TICKS == 0 && t / SKIP_TICKS <= touches && how == How.GOING) {
                Plays.splash(level, touch(t / SKIP_TICKS).add(0, -0.8, 0), 1);
                level.playSound(null, c.getX(), c.getY(), c.getZ(), SoundEvents.PLAYER_SPLASH, net.minecraft.sounds.SoundSource.NEUTRAL, 0.15f, 1.5f);
            }
            return how;
        }
    }

    // ---- A traveller ----

    /** Whoever's going through the dark behind somebody who knows the way, or is the one who does. */
    private static final Set<YardChild> LED = Collections.newSetFromMap(new WeakHashMap<>());

    static boolean led(YardChild c) {
        if (!LED.contains(c)) return false;
        if (c.playing() == YardChild.Play.GAME) return true;
        LED.remove(c);
        return false;
    }

    /** As dark as a dark torch makes it by day, or anywhere unlit at night. */
    static boolean black(ServerLevel level, Vec3 at) {
        BlockPos p = BlockPos.containing(at.x, at.y + 0.1, at.z);
        return level.getBrightness(LightLayer.BLOCK, p) < YardChild.LIT && (!Arrival.day(level) || level.getBrightness(LightLayer.SKY, p) < YardChild.LIT);
    }

    /** By the mitten, into the dark at one side and out at the other. Only by a dark torch, or where the yard isn't lit at night: nothing about it's changed. */
    static @Nullable List<Step> leads(YardChild c, ServerLevel level, int most) {
        List<YardChild> friends = Plays.friends(c, level, Plays.FRIENDS).stream().filter(YardChild::freed).limit(most).toList();
        if (friends.isEmpty()) return null;
        Vec3[] way = through(c, level);
        // With no dark to be had, she draws what makes it.
        if (way == null) return c.getRandom().nextInt(3) == 0 ? wants(c, level) : null;
        // Nobody's taken further from home than she goes.
        friends = friends.stream().filter(o -> Moves.inYard(o, way[0]) && Moves.inYard(o, way[1])).toList();
        if (friends.isEmpty()) return null;
        return leads(c, friends, way);
    }

    /** These ones, whatever they're at, or null if there's no dark to be had. */
    static @Nullable List<Step> leads(YardChild c, ServerLevel level, List<YardChild> friends) {
        Vec3[] way = through(c, level);
        return way == null ? null : leads(c, friends, way);
    }

    private static List<Step> leads(YardChild c, List<YardChild> friends, Vec3[] way) {
        List<Step> steps = new ArrayList<>();
        List<Vec3> trail = new ArrayList<>();
        List<YardChild> all = friends;
        YardChild first = friends.getFirst();
        boolean[] there = {false};
        steps.add(Moves.beside(x -> first.position(), 0.8, 1.8));
        steps.add(Plays.now(() -> {
            LED.add(c);
            trail.add(c.position());
            for (int i = 0; i < all.size(); i++) {
                YardChild o = all.get(i);
                if (o.isRemoved()) continue;
                int behind = i;
                List<Step> follows = List.of(Steps.doing(Acts.HOLD, 16, c.position()), new Follows(c, trail, 0, behind, there), out(way[1]), Steps.doing(Acts.GLAD, YardChild.GLADDENS, null), Steps.then(() -> {
                    LED.remove(o);
                    if (there[0]) {
                        c.met(o);
                        o.met(c);
                    }
                }));
                if (o.starts(follows, () -> {
                    LED.remove(o);
                    LOST.put(o, new Lost(way[1], 10));
                })) LED.add(o);
            }
        }));
        steps.add(Steps.doing(Acts.HOLD, 24, first.position()));
        for (Vec3 to : way) steps.add((x, in) -> {
            List<Vec3> hops = Hops.route(in, x.position(), to, Moves.home(x), List.of(), x.hops(), v -> true);
            if (hops == null) return Step.How.REFUSED;
            List<Step> on = new ArrayList<>();
            for (Vec3 h : hops) {
                on.add(Steps.hopTo(h));
                on.add(Plays.now(() -> trail.add(h)));
                // She doesn't go on till they've caught up.
                on.add(Moves.until(Acts.LOOK, () -> all.stream().allMatch(o -> !led(o) || o.position().distanceTo(x.position()) < 2.6 * (1 + all.indexOf(o))), 50));
            }
            x.next(on);
            return Step.How.DONE;
        });
        steps.add(Plays.now(() -> {
            there[0] = true;
            LED.remove(c);
        }));
        steps.add(Steps.doing(Acts.CHEER, 32, null));
        return steps;
    }

    /** Out where she's brought them, clear of the dark, if there's room. */
    private static Step out(Vec3 to) {
        return (c, level) -> {
            for (double far = 1; far <= 3; far++) for (int turn = 0; turn < 360; turn += 45) {
                Vec3 at = Hops.nearest(level, to.add(Vec3.directionFromRotation(0, turn).scale(far)), 1, v -> !black(level, v) && Moves.inYard(c, v) && !Moves.taken(level, v, c));
                if (at != null && c.goes(level, at)) return Step.How.DONE;
            }
            return Step.How.DONE;
        };
    }

    /** Whoever was cut short on the way through, and where she was being taken: nobody's left in the dark. */
    private static final Map<YardChild, Lost> LOST = new WeakHashMap<>();

    /** Where to, and how many times she'll still try. With no way out at all, she isn't at it for ever. */
    private record Lost(Vec3 to, int tries) {}

    static boolean lost(YardChild c) {
        return LOST.containsKey(c);
    }

    static void tick(ServerLevel level) {
        if (LOST.isEmpty()) return;
        for (YardChild o : List.copyOf(LOST.keySet())) {
            if (o.level() != level) continue;
            if (o.isRemoved() || !black(level, o.position())) LOST.remove(o);
            else if (o.free()) {
                Lost was = LOST.get(o);
                Vec3 to = was.to;
                if (was.tries == 0) {
                    LOST.remove(o);
                    continue;
                }
                LOST.put(o, new Lost(to, was.tries - 1));
                if (o.starts(List.of(out(to), Steps.doing(Acts.GLAD, YardChild.GLADDENS, null)), () -> LED.remove(o))) LED.add(o);
            }
        }
    }

    /** One hop behind whoever leads, or two, in her very steps. */
    private record Follows(YardChild lead, List<Vec3> trail, int next, int behind, boolean[] there) implements Step {
        @Override
        public How tick(YardChild c, ServerLevel level) {
            if (lead.isRemoved() || !there[0] && !LED.contains(lead)) return How.DONE;
            // The last of her steps are hers to stand in.
            if (next >= trail.size() - 1 - behind) return there[0] ? How.DONE : How.GOING;
            Vec3 to = trail.get(next);
            Follows on = new Follows(lead, trail, next + 1, behind, there);
            if (Hops.hop(level, c.position(), to) != null) c.next(List.of(Steps.hopTo(to), on));
            else {
                // She wasn't where they set off from: by whatever way there is.
                c.next(List.of(on));
                c.goes(level, to);
            }
            return How.DONE;
        }

        @Override
        public boolean waits() {
            return true;
        }
    }

    /** Somewhere in the dark, and somewhere light on the far side of it. */
    static Vec3 @Nullable [] through(YardChild c, ServerLevel level) {
        Vec3 home = Moves.home(c);
        List<Vec3> dark = new ArrayList<>(), light = new ArrayList<>();
        for (int x = -14; x <= 14; x += 2) for (int z = -14; z <= 14; z += 2) {
            Vec3 v = Hops.nearest(level, home.add(x, 0, z), 1, q -> true);
            if (v == null || !Moves.inYard(c, v)) continue;
            if (black(level, v)) dark.add(v);
            // With room for them all to be out of it.
            else if (Direction.Plane.HORIZONTAL.stream().noneMatch(d -> black(level, v.add(2.5 * d.getStepX(), 0, 2.5 * d.getStepZ())))) light.add(v);
        }
        if (dark.isEmpty()) return null;
        // At night it's all dark: then it's into what a torch makes, if there is one, and out of that.
        java.util.function.ToIntFunction<Vec3> made = v -> DarknessField.of(level).at(BlockPos.containing(v.x, v.y + 0.1, v.z)) > 0 ? 0 : 1;
        if (light.isEmpty()) dark.stream().filter(v -> made.applyAsInt(v) == 1).forEach(light::add);
        // Well into it, if there's enough of it, and not just round the edge.
        dark.sort(Comparator.comparingInt(made).thenComparingDouble(v -> v.distanceToSqr(c.position()) + (Direction.Plane.HORIZONTAL.stream().allMatch(d -> black(level, v.add(2.5 * d.getStepX(), 0, 2.5 * d.getStepZ()))) ? 0 : 1000)));
        for (Vec3 in : dark.subList(0, Math.min(8, dark.size()))) {
            Vec3 way = in.subtract(c.position()).multiply(1, 0, 1).normalize();
            Vec3 out = light.stream().filter(v -> v.subtract(in).multiply(1, 0, 1).normalize().dot(way) > 0.7).min(Comparator.comparingDouble(v -> v.distanceToSqr(in))).orElse(null);
            // All dark beyond, as in a yard with one lamp: she brings them back round.
            if (out == null) out = light.stream().min(Comparator.comparingDouble(v -> v.distanceToSqr(in))).orElse(home);
            if (Hops.route(level, c.position(), in, home, List.of(), c.hops(), v -> true) != null && Hops.route(level, in, out, home, List.of(), c.hops(), v -> true) != null) return new Vec3[] {in, out};
        }
        return null;
    }

    private static @Nullable List<Step> wants(YardChild c, ServerLevel level) {
        if (Plays.asked(c) != null) return null;
        Vec3 at = Plays.ground(c, level);
        if (at == null) return null;
        long until = level.getGameTime() + 1200;
        return List.of(Moves.beside(x -> at, 0.8, 1.6), Plays.now(() -> {
            Vec3 way = at.subtract(c.position());
            Scratch.put(level, c, Scratch.Of.TORCH, at, Math.round((float) Math.toDegrees(Math.atan2(-way.x, way.z)) / 90) * 90, () -> level.getGameTime() > until, null);
        }), Steps.doing(Acts.DRAW, Scratch.DRAWS, at), Steps.doing(Acts.TEACH, 30, at));
    }

    /** How many times each has played at the camp she's visiting now. */
    private record Played(Life.Spot visit, int times) {}

    private static final Map<Life, Played> PLAYED = new WeakHashMap<>();

    /** Whether she'd play a camp's game though she knows it: a traveller does, till she's played it twice. */
    static boolean again(YardChild c, Life l) {
        return c.has(Tally.AWAY) && times(l) < 2;
    }

    private static int times(Life l) {
        Played p = PLAYED.get(l);
        return p == null || p.visit != l.visit ? 0 : p.times;
    }

    static void played(Life l) {
        PLAYED.put(l, new Played(l.visit, times(l) + 1));
    }

    /** The last lamp waved at from each back. */
    private static final Map<UUID, BlockPos> WAVED = new HashMap<>();

    /** Every two seconds, for whoever's in the Abyss: a traveller on their back waves at a Vigil Lamp they could see themselves. Never toward one that's hidden. */
    static void lamps(ServerPlayer p) {
        Carry.Carried on = p.level().dimension() == Abyss.LEVEL ? Carry.looks(p) : null;
        if (on == null) return;
        Life l = Lives.of(p.level().getServer()).get(on.id());
        if (l == null || !l.raised.has(Tally.AWAY)) return;
        BlockPos lamp = seen(p);
        if (lamp == null || lamp.equals(WAVED.put(p.getUUID(), lamp))) return;
        Carry.shows(p, l, Acts.WAVE);
    }

    static @Nullable BlockPos seen(ServerPlayer p) {
        BlockPos lamp = Camps.light(p.level(), p.blockPosition(), LAMP, s -> s.is(AbyssBlocks.VIGIL_LAMP.get()));
        if (lamp == null) return null;
        BlockHitResult hit = p.level().clip(new ClipContext(p.getEyePosition(), Vec3.atCenterOf(lamp), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, p));
        return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().equals(lamp) ? lamp : null;
    }
}
