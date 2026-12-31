package darktorch.garden.yard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Statues (The Yard, section 6). You start it, by crouching with your face to a post or a wall. The children line up behind you and come on
 * by hops, only while you aren't looking at them. Look round at one in the air and she lands, wobbles and sits out. If one gets to you
 * they've won; if they're all out you have. They play it among themselves too, one of them with her face to a post.
 */
public final class Statues {
    /** Ticks crouched with your face to it, to start; how near it has to be; and how level you have to be looking. */
    static final int HIDES = 40;
    private static final double FACING = 1.7;
    private static final float LEVEL = 45;
    /** How far back they line up, and how near is there. */
    private static final double LINE = 12, REACHES = 1, YARD = 17;
    /** How far to each side of straight ahead you can see: to the corners of an ordinary screen and a little over. In degrees. */
    static final double SEES = 62;
    /** How far off a kind one sees somebody who's out, and how near she pats her from. */
    private static final double CONSOLES = 6, BESIDE = 1.8;
    /** The most playing, and in the air at once. */
    private static final int MOST = 5, AT_ONCE = 5, AMONG_THEM = 4;
    /** Ticks: to get lined up in, for all of it, and wobbling. */
    private static final int LINES_UP = 400, ENOUGH = 2400, WOBBLES = 20, CLAPS = 20, PATS = 24;

    /** Whether a player wants it: false for whoever has asked that nobody moves while they aren't looking. */
    public static Predicate<ServerPlayer> wanted = p -> true;

    private static final List<Statues> ALL = new ArrayList<>();
    private static final Map<UUID, Crouch> CROUCHED = new HashMap<>();
    /** About to hop. */
    private static final java.util.Set<YardChild> GOING = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    /** For how long, and where. */
    private record Crouch(int ticks, Vec3 at) {}

    enum End {THEY_WON, YOU_WON, NOBODY}

    /** One of them coming on. */
    static final class Kid {
        final YardChild child;
        final Vec3 mark;
        boolean ready, out, caught, patted;
        private int rests;
        private List<Vec3> way = List.of();
        private Vec3 toward = Vec3.ZERO;
        /** Where the hop she's on ends. */
        private Vec3 lands = Vec3.ZERO;

        Kid(YardChild child, Vec3 mark) {
            this.child = child;
            this.mark = mark;
        }
    }

    private final ServerLevel level;
    /** Whoever has their face to the post: you, or one of them. */
    private final LivingEntity seeker;
    private final Vec3 began;
    private final Vec3 back;
    final List<Kid> kids = new ArrayList<>();
    private boolean on;
    private int t;
    /** One of them hiding her face turns round now and then. */
    private int turns;
    private boolean looking;
    private @Nullable End end;

    private Statues(ServerLevel level, LivingEntity seeker, Direction back) {
        this.level = level;
        this.seeker = seeker;
        this.back = new Vec3(back.getStepX(), 0, back.getStepZ());
        began = seeker.position();
        turns = 60;
    }

    // ---- Starting ----

    /** Asked for every player, every tick. */
    static void crouches(ServerPlayer p) {
        if (!p.isCrouching() || p.isSpectator() || p.isSwinging() || facing(p) == null || of(p) != null) {
            CROUCHED.remove(p.getUUID());
            return;
        }
        Crouch was = CROUCHED.get(p.getUUID());
        Crouch now = new Crouch(was != null && was.at.distanceToSqr(p.position()) < 1.0E-4 ? was.ticks + 1 : 1, p.position());
        CROUCHED.put(p.getUUID(), now);
        if (now.ticks == HIDES && wanted.test(p)) start(p);
    }

    /** Which side of what they've got their face to they're on, or null if it isn't a post or a wall. */
    static @Nullable Direction facing(LivingEntity p) {
        if (Math.abs(p.getXRot()) > LEVEL) return null;
        Vec3 eye = p.getEyePosition(), look = Vec3.directionFromRotation(0, p.getYRot());
        BlockHitResult hit = p.level().clip(new ClipContext(eye, eye.add(look.scale(FACING)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        if (hit.getType() != HitResult.Type.BLOCK) {
            // A fence is lower than a face: at chest height, then.
            Vec3 chest = p.position().add(0, 0.7, 0);
            hit = p.level().clip(new ClipContext(chest, chest.add(look.scale(FACING)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
            if (hit.getType() != HitResult.Type.BLOCK) return null;
        }
        BlockPos at = hit.getBlockPos();
        boolean solid = Gate.post(p.level(), at) || p.level().getBlockState(at).isFaceSturdy(p.level(), at, hit.getDirection());
        return solid && hit.getDirection().getAxis().isHorizontal() ? Direction.fromYRot(p.getYRot()).getOpposite() : null;
    }

    /** With every child who's near enough and has nothing better to do. Null if there are none. */
    public static @Nullable Statues start(ServerPlayer p) {
        if (of(p) != null) return null;
        List<YardChild> all = p.level().getEntitiesOfClass(YardChild.class, AABB.ofSize(p.position(), 2 * YARD, 18, 2 * YARD),
                c -> c.freed() && c.awake() && !c.airborne() && Jobs.asked(c) && c.isAlive() && inYard(c, p.position()));
        Direction way = facing(p);
        return begin((ServerLevel) p.level(), p, way == null ? Direction.fromYRot(p.getYRot()).getOpposite() : way, all, MOST);
    }

    private static boolean inYard(YardChild c, Vec3 at) {
        Vec3 home = c.home() == null ? c.position() : c.home();
        return Math.abs(home.x - at.x) <= YARD && Math.abs(home.z - at.z) <= YARD;
    }

    private static @Nullable Statues begin(ServerLevel level, LivingEntity seeker, Direction back, List<YardChild> all, int most) {
        Statues s = new Statues(level, seeker, back);
        Vec3 along = new Vec3(back.getStepZ(), 0, -back.getStepX());
        List<Vec3> marks = new ArrayList<>();
        // The shy ones have the ends of the line.
        for (YardChild c : all.stream().sorted(Comparator.comparingDouble(x -> x.distanceToSqr(seeker))).limit(most).sorted(Comparator.comparingInt(x -> x.temperament() == Temperament.SHY ? 1 : 0)).toList()) {
            int n = marks.size();
            double side = (n + 1) / 2 * 1.6 * (n % 2 == 0 ? 1 : -1);
            Vec3 home = c.home() == null ? c.position() : c.home(), mark = null;
            // Twelve back, or as near to it as there's room for.
            for (double far = LINE; far >= 5 && mark == null; far--) {
                Vec3 want = s.began.add(s.back.scale(far)).add(along.scale(side));
                mark = Hops.nearest(level, want, 1, v -> marks.stream().allMatch(m -> m.distanceTo(v) > 0.9) && Math.abs(v.x - home.x) <= Hops.REACH && Math.abs(v.z - home.z) <= Hops.REACH);
                if (mark != null && Hops.route(level, c.position(), mark, home, List.of()) == null) mark = null;
            }
            if (mark == null) continue;
            marks.add(mark);
            s.kids.add(new Kid(c, mark));
        }
        if (s.kids.isEmpty()) return null;
        ALL.add(s);
        for (Kid k : s.kids) {
            // Lining up is the time for whatever she's like. Once it's on nobody stirs but to hop.
            List<Step> joins = new ArrayList<>();
            // Among themselves, they wait for whoever has to sit this out to come down.
            if (seeker instanceof YardChild) joins.add(Steps.doing(Acts.CHEER, 16, seeker.position()));
            joins.addAll(Joins.first(k.child, level, seeker.position()));
            joins.add(s.new Creeps(k));
            k.child.starts(joins, () -> s.leaves(k));
        }
        s.note(0.6f);
        return s;
    }

    /** Among themselves: one of them hides her face, and the rest come on. For {@link Activities}. */
    static @Nullable List<Step> choose(YardChild child, ServerLevel level) {
        Vec3 home = child.home() == null ? child.position() : child.home();
        if (ALL.stream().anyMatch(s -> s.level == level && s.began.distanceTo(home) < 24)) return null;
        // Off altogether for whoever wants nobody moving behind them.
        if (child.owner() != null && level.getPlayerByUUID(child.owner()) instanceof ServerPlayer p && !wanted.test(p)) return null;
        List<YardChild> others = level.getEntitiesOfClass(YardChild.class, child.getBoundingBox().inflate(YARD, 6, YARD), c -> c != child && c.freed() && c.free());
        if (others.size() < 2) return null;
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(home).offset(-10, 0, -10), BlockPos.containing(home).offset(10, 0, 10))) {
            if (!Gate.post(level, p)) continue;
            for (Direction d : Direction.Plane.HORIZONTAL) {
                Vec3 by = Vec3.atBottomCenterOf(p.relative(d));
                // Room for the rest to come on over.
                if (!Hops.stands(level, by) || Hops.nearest(level, by.add(d.getStepX() * 8, 0, d.getStepZ() * 8), 1, v -> true) == null) continue;
                BlockPos post = p.immutable();
                return List.of(Steps.goTo(by), Steps.then(() -> {
                    List<YardChild> free = others.stream().filter(YardChild::free).toList();
                    Statues s = free.size() < 2 ? null : begin(level, child, d, free, AMONG_THEM);
                    if (s != null) child.next(List.of(s.new Hides(post)));
                }));
            }
        }
        return null;
    }

    /** Whether she's in one. */
    static boolean in(YardChild c) {
        return ALL.stream().anyMatch(s -> s.seeker == c || s.kids.stream().anyMatch(k -> k.child == c));
    }

    /** Whether she's in one with a player looking round at her. */
    static boolean withPlayer(YardChild c) {
        return ALL.stream().anyMatch(s -> !(s.seeker instanceof YardChild) && s.kids.stream().anyMatch(k -> k.child == c));
    }

    static @Nullable Statues of(LivingEntity seeker) {
        for (Statues s : ALL) if (s.seeker == seeker) return s;
        return null;
    }

    // ---- Looking ----

    /** Whether somebody with their eyes there and looking that way could see any of her. */
    static boolean sees(Level level, LivingEntity who, Vec3 look, YardChild child) {
        Vec3 eye = who.getEyePosition(), at = child.position().add(0, Hops.TALL / 2, 0).subtract(eye);
        if (at.length() > 1 && at.normalize().dot(look) < Math.cos(SEES * Mth.DEG_TO_RAD)) return false;
        Vec3 side = new Vec3(-at.z, 0, at.x);
        side = side.lengthSqr() < 1.0E-6 ? Vec3.ZERO : side.normalize().scale(Hops.WIDE / 2);
        for (Vec3 p : new Vec3[] {child.position().add(0, 0.95, 0), child.position().add(0, 0.5, 0), child.position().add(0, 0.1, 0), child.position().add(side).add(0, 0.7, 0), child.position().subtract(side).add(0, 0.7, 0)})
            if (level.clip(new ClipContext(eye, p, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, who)).getType() == HitResult.Type.MISS) return true;
        return false;
    }

    private boolean sees(YardChild c) {
        // One of them sees nothing with her face hidden.
        if (seeker instanceof YardChild s) return looking && sees(level, s, Vec3.directionFromRotation(0, s.getYRot()), c);
        return sees(level, seeker, seeker.getLookAngle(), c);
    }

    /** How far round she is from where they're looking, in degrees. */
    private double round(YardChild c) {
        if (seeker instanceof YardChild && !looking) return 180;
        Vec3 look = seeker instanceof YardChild s ? Vec3.directionFromRotation(0, s.getYRot()) : seeker.getLookAngle();
        return Math.toDegrees(Math.acos(Mth.clamp(c.position().subtract(seeker.position()).multiply(1, 0, 1).normalize().dot(look.multiply(1, 0, 1).normalize()), -1, 1)));
    }

    // ---- Each tick ----

    static void tick(ServerLevel level) {
        GOING.removeIf(c -> c.isRemoved() || c.level() == level && c.airborne());
        for (Statues s : List.copyOf(ALL)) if (s.level == level) s.tick();
    }

    static void clear() {
        ALL.clear();
        CROUCHED.clear();
    }

    private void tick() {
        t++;
        kids.removeIf(k -> k.child.isRemoved());
        if (seeker.isRemoved() || !seeker.isAlive() || seeker.level() != level || kids.isEmpty() || t > ENOUGH || seeker.position().distanceTo(began) > 2 * YARD) {
            ends(End.NOBODY);
            return;
        }
        if (!on && (kids.stream().allMatch(k -> k.ready) || t > LINES_UP)) {
            on = true;
            note(1);
        }
        for (Kid k : kids) {
            // On her way through the air, or about to be, when they looked round.
            if (!on || k.out || k.caught || !k.child.airborne() || k.child.position().distanceToSqr(k.lands) < 1.0E-4 || !sees(k.child)) continue;
            k.caught = true;
        }
        if (on && kids.stream().allMatch(k -> k.out)) ends(End.YOU_WON);
    }

    private void leaves(Kid k) {
        // She couldn't get any further, or she's been called away.
        if (end == null) kids.remove(k);
    }

    private void note(float pitch) {
        level.playSound(null, seeker.getX(), seeker.getY(), seeker.getZ(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.NEUTRAL, 0.4f, pitch);
    }

    void ends(End how) {
        if (end != null) return;
        end = how;
        // Before it's over, so that it's known whose game it was.
        if (on) kids.forEach(k -> k.child.did("statues"));
        if (on && seeker instanceof YardChild s) s.did("statues");
        ALL.remove(this);
        if (how == End.NOBODY) return;
        note(how == End.THEY_WON ? 1.5f : 0.8f);
        if (how == End.THEY_WON) level.playSound(null, seeker.getX(), seeker.getY(), seeker.getZ(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.NEUTRAL, 0.35f, 1.5f);
    }

    @Nullable End end() {
        return end;
    }

    boolean on() {
        return on;
    }

    // ---- What they do ----

    /** Coming on, a hop at a time. Between hops it's her turn to think again. */
    private final class Creeps implements Step {
        private final Kid k;
        private boolean still;

        Creeps(Kid k) {
            this.k = k;
        }

        @Override
        public boolean waits() {
            return true;
        }

        @Override
        public How tick(YardChild c, ServerLevel level) {
            if (end != null) {
                if (end == End.THEY_WON) c.next(List.of(Steps.doing(Acts.CLAP, CLAPS, seeker.position()), Steps.doing(Acts.GLAD, YardChild.GLADDENS, seeker.position())));
                else if (end == End.YOU_WON) c.next(List.of(Steps.doing(Acts.WAVE, 24, seeker.position())));
                return How.DONE;
            }
            GOING.remove(c);
            if (k.caught && !k.out) {
                k.out = true;
                c.next(List.of(Steps.doing(Acts.WOBBLE, WOBBLES, null), new Creeps(k)));
                return How.DONE;
            }
            if (k.out) {
                if (!still) c.does(Acts.SIT);
                still = true;
                return How.GOING;
            }
            if (on && there(c.position())) {
                ends(End.THEY_WON);
                return How.GOING;
            }
            if (!still) c.does(Acts.STILL);
            still = true;
            // Not a finger while they're looking.
            if (sees(c)) {
                k.rests = Math.max(k.rests, careful() ? 12 : 2);
                return How.GOING;
            }
            if (!k.ready && c.position().distanceToSqr(k.mark) < 0.01) k.ready = true;
            if (k.ready && !on || --k.rests > 0) return How.GOING;
            // A careful one stops well before they've come round to her. A bold one leaves it late.
            if (on && round(c) < SEES + (careful() ? 55 : c.temperament() == Temperament.BOLD ? 5 : 25)) return How.GOING;
            // Whoever else is about counts too: somebody may still be on her way down a slide.
            // So does whoever has said she'll go this very tick, and hasn't yet.
            if (level.getEntitiesOfClass(YardChild.class, AABB.ofSize(began, 48, 20, 48), o -> o.airborne() || GOING.contains(o)).size() >= AT_ONCE) return How.GOING;
            Kid down = on && c.temperament() == Temperament.KIND ? kids.stream().filter(o -> o.out && !o.patted && o.child.act() == Acts.SIT && o.child.distanceTo(c) < CONSOLES).min(Comparator.comparingDouble(o -> o.child.distanceToSqr(c))).orElse(null) : null;
            if (down != null && down.child.distanceTo(c) < BESIDE) {
                down.patted = true;
                c.met(down.child);
                c.next(List.of(new Pats(down.child), new Creeps(k)));
                return How.DONE;
            }
            Vec3 next = down == null ? null : toward(c, down.child);
            if (next == null) next = next(c, on ? seeker.position() : k.mark);
            if (next == null) {
                k.rests = 20;
                return How.GOING;
            }
            k.rests = careful() ? 8 + c.getRandom().nextInt(14) : c.temperament() == Temperament.BOLD ? 1 + c.getRandom().nextInt(4) : 3 + c.getRandom().nextInt(10);
            k.lands = next;
            GOING.add(c);
            c.next(List.of(Steps.hopTo(next), new Creeps(k)));
            return How.DONE;
        }

        /** Within a block of them, from her side to theirs. */
        private boolean there(Vec3 at) {
            return Hops.box(at).inflate(REACHES).intersects(seeker.getBoundingBox());
        }

        private boolean careful() {
            return k.child.temperament() == Temperament.CAREFUL || k.child.temperament() == Temperament.SHY;
        }

        /** One hop of the way to somebody who's out. */
        private @Nullable Vec3 toward(YardChild c, YardChild to) {
            Vec3 by = Moves.near(level, c, to.position(), 0.7, BESIDE - 0.1);
            List<Vec3> way = by == null ? null : Hops.route(level, c.position(), by, c.home() == null ? c.position() : c.home(), kids.stream().filter(o -> o != k).map(o -> o.child.position()).toList());
            if (way == null || way.isEmpty() || Hops.hop(level, c.position(), way.getFirst()) == null) return null;
            k.way = List.of();
            return way.getFirst();
        }

        private @Nullable Vec3 next(YardChild c, Vec3 to) {
            List<Vec3> taken = kids.stream().filter(o -> o != k).map(o -> o.child.position()).toList();
            if (k.way.isEmpty() || k.toward.distanceTo(to) > 1) {
                Vec3 end = on ? Hops.nearest(level, to, 2, v -> v.distanceTo(to) > 0.8 && there(v) && taken.stream().allMatch(o -> o.distanceTo(v) > 0.7)) : to;
                List<Vec3> way = end == null ? null : Hops.route(level, c.position(), end, c.home() == null ? c.position() : c.home(), taken);
                if (way == null || way.isEmpty()) return null;
                k.way = new ArrayList<>(way);
                k.toward = to;
            }
            Vec3 v = k.way.removeFirst();
            // Somebody's there now, or something is. She thinks again.
            if (taken.stream().anyMatch(o -> o.distanceToSqr(v) < 0.5) || !Hops.stands(level, v) || Hops.hop(level, c.position(), v) == null) {
                k.way = List.of();
                return null;
            }
            return v;
        }
    }

    /** There, there. She leaves off as soon as they look. */
    private final class Pats implements Step {
        private final YardChild who;
        private int t;

        Pats(YardChild who) {
            this.who = who;
        }

        @Override
        public boolean waits() {
            return true;
        }

        @Override
        public How tick(YardChild c, ServerLevel level) {
            if (end != null || who.isRemoved() || sees(c)) return How.DONE;
            if (t == 0) c.does(Acts.PAT);
            c.faces(who.position(), 30);
            return ++t < PATS ? How.GOING : How.DONE;
        }
    }

    /** One of them with her face to the post, looking round now and then. */
    private final class Hides implements Step {
        private final BlockPos post;
        private boolean begun;

        Hides(BlockPos post) {
            this.post = post;
        }

        @Override
        public boolean waits() {
            return true;
        }

        @Override
        public How tick(YardChild c, ServerLevel level) {
            if (end != null) {
                if (end != End.NOBODY) c.next(List.of(Steps.doing(end == End.YOU_WON ? Acts.GLAD : Acts.CLAP, CLAPS, kids.isEmpty() ? null : kids.getFirst().child.position())));
                return How.DONE;
            }
            if (!begun) c.does(Acts.COUNT);
            begun = true;
            if (--turns <= 0) {
                looking = !looking;
                c.does(looking ? Acts.STILL : Acts.COUNT);
                turns = looking ? 24 : 35 + c.getRandom().nextInt(50);
                if (looking) c.playSound(SoundEvents.STONE_STEP, 0.4f, 1.6f);
            }
            c.faces(looking ? c.position().add(back.scale(5)) : Vec3.atCenterOf(post), 45);
            return How.GOING;
        }
    }
}
