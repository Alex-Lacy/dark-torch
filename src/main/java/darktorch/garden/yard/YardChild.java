package darktorch.garden.yard;

import darktorch.abyss.kin.Quiet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A small stone child, still up to her waist in her own uncut block (The Yard, sections 2 and 4). She gets about by {@link Hops} and nothing
 * else, plays on what {@link Playthings} finds, and comes out of her block the first time she goes down a slide. Nothing can hurt or move
 * her. She can never be stuck: whatever goes wrong, she's at home again.
 */
public final class YardChild extends Quiet {
    /** What she's doing, in the order her renderer lists its movements. */
    public static final int IDLE = 0, HOP = 1, SLIDE = 2, FREE = 3, BUTT = 4, TUMBLE = 5, GLAD = 6, LOOK = 7, SIT = 8;
    /** What she wears on her head. */
    public static final int BARE = 0, HORNS = 1;

    /** What she can be set on doing. */
    public enum Play {SLIDE, PERCH, BUTT, WANDER, HOME}

    /** Ticks: crouched before a hop and squashed after, getting nowhere before she's put back home, for her empty block to show, and how long a movement lasts. */
    static final int CROUCH = 3, SQUASH = 3, STUCK = 200, SHOWS = 3, FREES = 24, BUTTS = 12, LANDS = 6, TUMBLES = 32, GLADDENS = 18, LOOKS = 24, SITS = 8, STAYS = 100, BORED = 100;
    /** Degrees a tick, and how many times she looks for another way before she gives it up. */
    private static final float TURNS = 45;
    private static final int GIVES_UP = 3;

    private static final EntityDataAccessor<Boolean> FREED = SynchedEntityData.defineId(YardChild.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> HEAD = SynchedEntityData.defineId(YardChild.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> HOP_TICKS = SynchedEntityData.defineId(YardChild.class, EntityDataSerializers.INT);

    /** Where she is as far as she knows. If she's anywhere else, somebody has put her there. */
    private @Nullable Vec3 spot;
    private @Nullable Vec3 home;
    private @Nullable Play play;
    /** Where the plaything she's set on is, so that two don't go for one. */
    private @Nullable Vec3 playsAt;
    private final Deque<Step> steps = new ArrayDeque<>();
    /** Her own block while she's coming out of it, which she may be inside of. */
    private @Nullable BlockPos leaving;
    private @Nullable BlockPos obstacle;
    private int progress, refused, bored = BORED;

    // On the client: what she was doing before this, and how far the slope under her tips her.
    private int was, wasSince, now, nowSince;
    private float lean, leanO;

    public YardChild(EntityType<? extends Animal> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        setNoGravity(true);
    }

    // ---- What she is ----

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FREED, false);
        builder.define(HEAD, BARE);
        builder.define(HOP_TICKS, CROUCH + Hops.LEAST + SQUASH);
    }

    /** Out of her block, for good. */
    public boolean freed() {
        return entityData.get(FREED);
    }

    public void freed(boolean is) {
        entityData.set(FREED, is);
    }

    public int head() {
        return entityData.get(HEAD);
    }

    public void head(int part) {
        entityData.set(HEAD, part);
    }

    public @Nullable Vec3 home() {
        return home;
    }

    /** What she's set on doing, or null. */
    public @Nullable Play playing() {
        return play;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("freed", freed());
        output.putInt("head", head());
        output.storeNullable("yard_home", Vec3.CODEC, home);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        freed(input.getBooleanOr("freed", false));
        head(input.getIntOr("head", BARE));
        home = input.read("yard_home", Vec3.CODEC).orElse(null);
        setNoGravity(true);
    }

    // ---- Nothing hurts or moves her ----

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurtServer(level, source, amount);
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
        return !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || super.isInvulnerableTo(level, source);
    }

    @Override
    public int dies() {
        return 1;
    }

    @Override
    public boolean causeFallDamage(double distance, float much, DamageSource source) {
        return false;
    }

    @Override
    public boolean canBeSeenAsEnemy() {
        return false;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return false;
    }

    @Override
    public boolean ignoreExplosion(Explosion explosion) {
        return true;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public boolean canFallInLove() {
        return false;
    }

    @Override
    public void setInLove(@Nullable Player player) {}

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean canUsePortal(boolean ridden) {
        return false;
    }

    @Override
    public boolean startRiding(Entity on, boolean force, boolean tell) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public void push(Entity other) {}

    @Override
    public void push(double x, double y, double z) {}

    @Override
    protected void pushEntities() {}

    @Override
    public void knockback(double power, double x, double z, DamageSource source, float damage, boolean comesFromEffect) {}

    /** She's where her hops put her: nothing falls, shoves or carries her. */
    @Override
    public void travel(Vec3 input) {}

    @Override
    public void move(MoverType type, Vec3 by) {}

    // ---- Each tick ----

    @Override
    protected void step(ServerLevel level) {
        setDeltaMovement(Vec3.ZERO);
        if (spot == null || spot.distanceToSqr(position()) > 1.0E-4) settle(level);
        if (stuck(level)) return;
        if (steps.isEmpty()) {
            if (play != null) finished();
            if (!Hops.stands(level, position())) {
                refuse(level);
                return;
            }
            progress = tickCount;
            if (act() != IDLE) act(IDLE);
            if (--bored <= 0) choose(level);
            return;
        }
        Step s = steps.peek();
        switch (s.tick(level)) {
            case GOING -> {}
            case DONE -> {
                steps.remove(s);
                progress = tickCount;
            }
            case REFUSED -> refuse(level);
        }
    }

    /** The guard against ever being stuck, asked before anything else she does. True if she had to be put back home. */
    private boolean stuck(ServerLevel level) {
        if (Hops.inTheWay(level, Hops.box(position()), leaving) == null && tickCount - progress <= STUCK) return false;
        placeHome(level);
        return true;
    }

    /** Whether any of her is inside a block. */
    public boolean inside() {
        return Hops.inTheWay(level(), Hops.box(position()), leaving) != null;
    }

    /** She's been put somewhere, by whoever made her or moved her: that's home. */
    private void settle(ServerLevel level) {
        stop();
        spot = position();
        if (home == null || tickCount > 1) {
            Vec3 near = Hops.nearest(level, position(), 4, v -> true);
            home = near == null ? position() : near;
        }
        progress = tickCount;
    }

    private void stop() {
        steps.clear();
        play = null;
        playsAt = null;
        leaving = null;
        obstacle = null;
        refused = 0;
        bored = BORED + random.nextInt(BORED);
    }

    private void finished() {
        stop();
    }

    /** Back at home at once, or as near to it as there's room, whatever has been built there. */
    public void placeHome(ServerLevel level) {
        stop();
        puff(level);
        Vec3 to = home == null ? position() : home;
        List<Vec3> taken = others(level);
        Vec3 at = Hops.nearest(level, to, 4, v -> taken.stream().allMatch(t -> t.distanceToSqr(v) > 0.4));
        // Nowhere near it at all: on top of whatever's there now.
        if (at == null) at = new Vec3(Mth.floor(to.x) + 0.5, level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(to.x), Mth.floor(to.z)), Mth.floor(to.z) + 0.5);
        put(at);
        puff(level);
        progress = tickCount;
        act(IDLE);
    }

    private void puff(ServerLevel level) {
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Yard.PLINTH.get().defaultBlockState()), getX(), getY() + 0.4, getZ(), 12, 0.2, 0.3, 0.2, 0.02);
    }

    private void put(Vec3 at) {
        setPos(at);
        spot = position();
        setOnGround(true);
        resetFallDistance();
    }

    private void face(Vec3 to, float most) {
        turn(to, most);
        setYHeadRot(getYRot());
    }

    // ---- What to do ----

    /** Something of her own choosing. */
    private void choose(ServerLevel level) {
        bored = BORED + random.nextInt(BORED);
        List<Play> what = new ArrayList<>(List.of(Play.SLIDE, Play.SLIDE, Play.PERCH, Play.WANDER));
        if (head() == HORNS) what.add(0, Play.BUTT);
        while (!what.isEmpty()) {
            Play p = head() == HORNS && what.contains(Play.BUTT) ? Play.BUTT : what.get(random.nextInt(what.size()));
            if (play(level, p)) return;
            what.removeIf(p::equals);
        }
    }

    /** Sets her on doing something now, instead of whatever she was. False if there's nothing here to do it on, or no way to it. */
    public boolean play(ServerLevel level, Play what) {
        if (airborne()) return false;
        if (spot == null) settle(level);
        stop();
        progress = tickCount;
        if (!plan(level, what)) {
            stop();
            return false;
        }
        play = what;
        return true;
    }

    /** In the middle of a hop, a slide or a fall. */
    private boolean airborne() {
        return !steps.isEmpty() && steps.peek().moving();
    }

    /** Works out the steps of it from where she is. */
    private boolean plan(ServerLevel level, Play what) {
        Vec3 from = position(), home = this.home == null ? from : this.home;
        List<Vec3> taken = others(level);
        switch (what) {
            case SLIDE -> {
                for (Playthings.Slide s : near(Playthings.round(level, home).slides(), Playthings.Slide::base)) {
                    if (claimed(level, s.head())) continue;
                    // Already on it, she goes on up from there.
                    int on = -1;
                    for (int i = 0; i < s.steps().size(); i++) if (s.steps().get(i).distanceToSqr(from) < 0.01) on = i;
                    if (on < 0 && !go(level, from, s.base(), home, taken)) continue;
                    for (int i = on + 1; i < s.steps().size(); i++) steps.add(new Hop(s.steps().get(i)));
                    steps.add(new Slides(s));
                    playsAt = s.head();
                    return true;
                }
            }
            case PERCH -> {
                for (Playthings.Perch p : near(Playthings.round(level, home).perches(), Playthings.Perch::top)) {
                    if (claimed(level, p.top()) || taken.stream().anyMatch(t -> t.distanceToSqr(p.top()) < 0.2)) continue;
                    for (Vec3 side : near(p.beside(), v -> v)) {
                        if (!go(level, from, side, home, taken)) continue;
                        steps.add(new Hop(p.top()));
                        steps.add(new Doing(LOOK, LOOKS, null));
                        steps.add(new Doing(IDLE, STAYS, null));
                        steps.add(new Hop(side));
                        playsAt = p.top();
                        return true;
                    }
                }
            }
            case BUTT -> {
                if (head() != HORNS) return false;
                for (Playthings.Perch p : near(Playthings.round(level, home).perches(), Playthings.Perch::top)) for (YardChild on : near(level)) {
                    if (on.airborne() || on.position().distanceToSqr(p.top()) > 0.01) continue;
                    for (Vec3 side : near(p.beside(), v -> v)) {
                        if (p.off(level, side) == null || !go(level, from, side, home, taken)) continue;
                        on.waits();
                        steps.add(new Doing(IDLE, 4, p.top()));
                        steps.add(new Butts(p, on));
                        steps.add(new Doing(GLAD, GLADDENS, null));
                        return true;
                    }
                }
            }
            case WANDER -> {
                for (int i = 0; i < 6; i++) {
                    Vec3 to = Hops.nearest(level, home.add(random.nextInt(9) - 4, 0, random.nextInt(9) - 4), 1, v -> true);
                    if (to != null && go(level, from, to, home, taken)) return true;
                }
            }
            case HOME -> {
                return go(level, from, home, home, taken);
            }
        }
        return false;
    }

    /** Adds the hops there. */
    private boolean go(ServerLevel level, Vec3 from, Vec3 to, Vec3 home, List<Vec3> taken) {
        List<Vec3> way = Hops.route(level, from, to, home, taken);
        if (way == null) return false;
        for (Vec3 v : way) steps.add(new Hop(v));
        return true;
    }

    private <T> List<T> near(List<T> of, java.util.function.Function<T, Vec3> where) {
        return of.stream().sorted(Comparator.comparingDouble(t -> where.apply(t).distanceToSqr(position()))).toList();
    }

    private List<YardChild> near(ServerLevel level) {
        return level.getEntitiesOfClass(YardChild.class, getBoundingBox().inflate(2 * Playthings.REACH), c -> c != this && c.isAlive());
    }

    /** Where the others are. */
    private List<Vec3> others(ServerLevel level) {
        return near(level).stream().map(Entity::position).toList();
    }

    private boolean claimed(ServerLevel level, Vec3 at) {
        return near(level).stream().anyMatch(c -> c.playsAt != null && c.playsAt.distanceToSqr(at) < 0.01);
    }

    /**
     * She can't do the next thing. She gets to where she can stand, looks at what stopped her and finds another way; if there's none she goes
     * home, by hops if they'll take her and at once if not.
     */
    private void refuse(ServerLevel level) {
        Play wanted = play;
        BlockPos at = obstacle;
        int times = refused + 1;
        if (!Hops.stands(level, position())) {
            // Left hanging, by a floor that's gone or a slide that's shut under her: down to the nearest place she can hop to.
            Vec3 to = Hops.nearest(level, position().add(0, -0.5, 0), 4, v -> Hops.hop(level, position(), v) != null);
            if (to == null || times > GIVES_UP) {
                placeHome(level);
                return;
            }
            steps.clear();
            steps.add(new Hop(to));
        } else {
            steps.clear();
            steps.add(new Doing(LOOK, LOOKS, at == null ? null : Vec3.atCenterOf(at)));
        }
        // What she does about it is worked out once she's looked.
        steps.add(new Again(wanted == null ? Play.HOME : wanted));
        refused = times;
        obstacle = null;
    }

    private void waits() {
        if (steps.peek() instanceof Doing d && d.what == IDLE) d.ticks += STUCK;
    }

    /** Knocked off a perch. */
    private void tumble(Hops.Arc off, Vec3 from) {
        stop();
        steps.add(new Tumbles(off, from));
    }

    // ---- The steps she does it in ----

    private enum How {GOING, DONE, REFUSED}

    private abstract static class Step {
        int t;

        abstract How tick(ServerLevel level);

        /** Off the ground, and not to be interrupted. */
        boolean moving() {
            return false;
        }
    }

    /** One hop: a crouch, the arc and a squash. If something gets in the way after she's left the ground, she goes back the way she came. */
    private final class Hop extends Step {
        private final Vec3 to;
        private Hops.@Nullable Arc arc;
        private int crouch, i, landed, waited;
        private boolean back;

        Hop(Vec3 to) {
            this.to = to;
        }

        @Override
        boolean moving() {
            return arc != null;
        }

        @Override
        How tick(ServerLevel level) {
            Vec3 way = to.subtract(position());
            if (arc == null) {
                if (way.lengthSqr() < 1.0E-4) return How.DONE;
                if (others(level).stream().anyMatch(o -> o.distanceToSqr(to) < 0.3)) {
                    // Somebody's there. She waits for them a little.
                    if (act() != IDLE) act(IDLE);
                    return ++waited > 40 ? How.REFUSED : How.GOING;
                }
                arc = Hops.hop(level, position(), to);
                if (arc == null || !Hops.stands(level, to)) {
                    arc = null;
                    obstacle = Hops.refusal(level, position(), to);
                    return How.REFUSED;
                }
                float round = way.horizontalDistanceSqr() < 1.0E-4 ? 0 : Math.abs(Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-way.x, way.z)) - getYRot()));
                crouch = Math.max(CROUCH, Mth.ceil(round / TURNS));
                entityData.set(HOP_TICKS, crouch + arc.ticks() + SQUASH);
                act(HOP);
            }
            if (t < crouch) {
                face(way, TURNS);
                t++;
                return How.GOING;
            }
            if (landed > 0) return ++landed <= SQUASH ? How.GOING : back ? How.REFUSED : How.DONE;
            Vec3 next = arc.at()[back ? i - 1 : i + 1];
            BlockPos hit = Hops.between(level, position(), next, null);
            if (hit != null) {
                obstacle = hit;
                if (back) {
                    placeHome(level);
                    return How.GOING;
                }
                if (i == 0) return How.REFUSED;
                back = true;
                return How.GOING;
            }
            put(next);
            i += back ? -1 : 1;
            if (i == (back ? 0 : arc.ticks())) {
                landed = 1;
                playSound(SoundEvents.STONE_STEP, 0.4f, 1.1f + random.nextFloat() * 0.3f);
            }
            return How.GOING;
        }
    }

    /** She turns at the top, sits, and goes down it. The first time, she comes out of her block at the foot. */
    private final class Slides extends Step {
        private final Playthings.Slide slide;
        private Hops.@Nullable Arc path;
        private int i;

        Slides(Playthings.Slide slide) {
            this.slide = slide;
        }

        @Override
        boolean moving() {
            return path != null;
        }

        @Override
        How tick(ServerLevel level) {
            Vec3 way = new Vec3(slide.down().getStepX(), 0, slide.down().getStepZ());
            if (path == null) {
                if (t++ == 0) act(SIT);
                face(way, TURNS / 2);
                if (t <= SITS) return How.GOING;
                path = slide.path(level, !freed());
                if (path == null) {
                    obstacle = BlockPos.containing(slide.head().add(way));
                    return How.REFUSED;
                }
                act(SLIDE);
            }
            BlockPos hit = Hops.between(level, position(), path.at()[i + 1], null);
            if (hit != null) {
                obstacle = hit;
                return How.REFUSED;
            }
            put(path.at()[++i]);
            if (i % 5 == 1) playSound(SoundEvents.STONE_STEP, 0.25f, 0.7f);
            if (i < path.ticks()) return How.GOING;
            steps.add(freed() ? new Doing(GLAD, GLADDENS, null) : new Frees(slide.down()));
            return How.DONE;
        }
    }

    /** She stands up out of her block and lands on her own two feet beside it. */
    private final class Frees extends Step {
        private final Direction way;
        private Hops.@Nullable Arc out;

        Frees(Direction way) {
            this.way = way;
        }

        @Override
        boolean moving() {
            return true;
        }

        @Override
        How tick(ServerLevel level) {
            if (t == 0) {
                BlockPos here = blockPosition();
                Hops.Tops tops = new Hops.Tops(level, here.getY() - 3, here.getY() + 1);
                List<Vec3> taken = others(level);
                for (int far = 1; far <= 2 && out == null; far++) for (Direction d : List.of(way, way.getClockWise(), way.getCounterClockWise(), way.getOpposite())) {
                    BlockPos p = here.relative(d, far);
                    for (Vec3 at : tops.in(p.getX(), p.getZ())) if (out == null && taken.stream().allMatch(o -> o.distanceToSqr(at) > 0.4)) out = Hops.hop(level, position(), at);
                }
                BlockState state = level.getBlockState(here);
                // Only where it's flat, and there's nothing there to lose; and never with no way for her out of it.
                if (out != null && state.canBeReplaced() && state.getFluidState().isEmpty() && Math.abs(getY() - here.getY()) < 0.01) {
                    leaving = here;
                    level.setBlockAndUpdate(here, Yard.PLINTH.get().defaultBlockState());
                }
            }
            // The block she leaves has to be drawn before the one round her goes.
            int i = t++ - SHOWS;
            if (i < 0) return How.GOING;
            if (i == 0) {
                freed(true);
                playSound(SoundEvents.STONE_BREAK, 0.6f, 1.2f);
                puff(level);
                act(FREE);
            }
            if (out != null && i < out.ticks()) {
                if (Hops.between(level, position(), out.at()[i + 1], leaving) != null) {
                    placeHome(level);
                    return How.GOING;
                }
                put(out.at()[i + 1]);
            } else leaving = null;
            return i + 1 < FREES ? How.GOING : How.DONE;
        }
    }

    /** One movement where she is, for a while, turned to something if it's given. */
    private final class Doing extends Step {
        private final int what;
        private final @Nullable Vec3 at;
        private int ticks;

        Doing(int what, int ticks, @Nullable Vec3 at) {
            this.what = what;
            this.ticks = ticks;
            this.at = at;
        }

        @Override
        How tick(ServerLevel level) {
            if (t == 0) act(what);
            if (at != null) face(at.subtract(position()), TURNS / 2);
            if (!Hops.stands(level, position())) return How.REFUSED;
            // Staying put on purpose isn't being stuck.
            progress = tickCount;
            return ++t < ticks ? How.GOING : How.DONE;
        }
    }

    /** Works it out again, after she's looked at what stopped her. */
    private final class Again extends Step {
        private final Play what;

        Again(Play what) {
            this.what = what;
        }

        @Override
        How tick(ServerLevel level) {
            int times = refused;
            steps.clear();
            playsAt = null;
            play = what;
            if (times < GIVES_UP && what != Play.HOME && plan(level, what)) return How.DONE;
            steps.clear();
            playsAt = null;
            play = Play.HOME;
            if (times > 2 * GIVES_UP || !plan(level, Play.HOME)) placeHome(level);
            return How.DONE;
        }
    }

    /** Her horns, and whoever's on the perch. */
    private final class Butts extends Step {
        private final Playthings.Perch perch;
        private final YardChild on;

        Butts(Playthings.Perch perch, YardChild on) {
            this.perch = perch;
            this.on = on;
        }

        @Override
        How tick(ServerLevel level) {
            if (t == 0) act(BUTT);
            face(perch.top().subtract(position()), TURNS);
            if (t == LANDS) {
                if (!on.isAlive() || on.airborne() || on.position().distanceToSqr(perch.top()) > 0.01) return How.REFUSED;
                Hops.Arc off = perch.off(level, position());
                if (off == null) return How.REFUSED;
                on.tumble(off, position());
                playSound(SoundEvents.STONE_HIT, 1, 0.8f);
            }
            return ++t < BUTTS ? How.GOING : How.DONE;
        }
    }

    /** Over like a skittle, off the far side, a rock or two, and up again. */
    private final class Tumbles extends Step {
        private final Hops.Arc off;
        private final Vec3 from;

        Tumbles(Hops.Arc off, Vec3 from) {
            this.off = off;
            this.from = from;
        }

        @Override
        boolean moving() {
            return true;
        }

        @Override
        How tick(ServerLevel level) {
            if (t == 0) {
                // She goes over backwards, whichever way she was looking.
                face(from.subtract(position()), 360);
                act(TUMBLE);
            }
            if (t < off.ticks()) {
                if (Hops.between(level, position(), off.at()[t + 1], null) != null) {
                    placeHome(level);
                    return How.GOING;
                }
                put(off.at()[t + 1]);
                if (t + 1 == off.ticks()) playSound(SoundEvents.STONE_HIT, 0.7f, 1.2f);
            }
            return ++t < TUMBLES ? How.GOING : How.DONE;
        }
    }

    // ---- For her renderer ----

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide()) return;
        if (since() != nowSince || act() != now) {
            was = now;
            wasSince = nowSince;
            now = act();
            nowSince = since();
        }
        leanO = lean;
        double along = Math.hypot(getX() - xo, getZ() - zo);
        float to = act() == SLIDE && along > 0.01 ? (float) Mth.clamp(Math.atan2(yo - getY(), along), 0, 1) : 0;
        lean += (to - lean) * 0.5f;
    }

    /** What she was doing before what she's doing now, and the tick that began. */
    public int was() {
        return was;
    }

    public int wasSince() {
        return wasSince;
    }

    /** How long this hop takes, crouch and squash and all. */
    public int hopTicks() {
        return entityData.get(HOP_TICKS);
    }

    /** How steep it is where she's sliding, in radians. */
    public float lean(float partial) {
        return Mth.lerp(partial, leanO, lean);
    }
}
