package darktorch.garden.makeshift.play;

import darktorch.ModParticles;
import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.MakeshiftParticles;
import darktorch.garden.makeshift.walk.Held;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * What a touch does to a makeshift, by its belly: a hand, a nudge, another makeshift, a thrown head and a fall are all answered from here. A
 * knocked one slides as far as the ground lets it and knocks what it meets with what is left, less a fifth. Walls, players and mobs end it, and
 * nothing but a makeshift is ever moved.
 */
public final class Knocked {
    private Knocked() {}

    /** Less than this isn't felt. */
    private static final float FELT = 0.6f;
    /** What gets through each time it is passed on. */
    private static final float PASSES = 0.8f;
    /** Blocks a tick: anything moved at all, for each point of strength, and never more than. */
    private static final double SPEED = 0.12, SPEED_EACH = 0.06, FASTEST = 0.8, SPENT = 0.025;
    /** Added for each block it drops, and lost for each it climbs. */
    private static final double DOWNHILL = 0.14, UPHILL = 0.1;
    private static final float HALF = 0.5f, METAL_RETURNS = 0.25f;
    /** Ticks before the blocks of a split one reach what they hit. */
    private static final int SKITTER = 5;
    /** How far to each side they go, in degrees. */
    private static final float SPLITS = 50;
    /** How far behind a dark one the knock still finds something. */
    private static final double THROUGH = 3;
    /** A fall shorter than this is only a step. */
    private static final double FALL = 2;
    /** Ticks into its answer that hay sneezes, to a hand and to a knock, and how many stalks fly. */
    private static final int PATTED = 8, STAGGERED = 18, STALKS = 10;
    private static final String SLIDE = "slide", SPLIT = "split", HIGHEST = "highest";

    /** A knock on its way: {@code strength} is what it set out with. */
    private static final class Slide {
        final Vec3 way;
        final float strength;
        final double began;
        final boolean ice;
        final Set<Integer> met = new HashSet<>();
        final @Nullable Entity by;
        double speed, y;
        int t;

        Slide(Vec3 way, float strength, double speed, boolean ice, @Nullable Entity by, double y) {
            this.way = way;
            this.strength = strength;
            this.speed = began = speed;
            this.ice = ice;
            this.by = by;
            this.y = y;
        }

        float left() {
            return (float) (strength * Math.sqrt(Math.min(1, speed / began)));
        }
    }

    private record Split(Vec3 way, float each, long lands, @Nullable Entity by) {}

    public static boolean sliding(Makeshift m) {
        return m.notes.containsKey(SLIDE);
    }

    public static void knock(Makeshift hit, Vec3 along, float strength, @Nullable Entity by) {
        Makeshift hitter = by instanceof Makeshift b && b != hit && b.distanceTo(hit) < 2.5 ? b : null;
        answer(hit, along, strength, hitter, by);
    }

    /** {@code hitter} is the makeshift that ran into it, if one did, which some bellies send back where it came from. */
    private static void answer(Makeshift m, Vec3 along, float strength, @Nullable Makeshift hitter, @Nullable Entity by) {
        if (!(m.level() instanceof ServerLevel level) || strength < FELT) return;
        Vec3 way = along.multiply(1, 0, 1);
        way = way.lengthSqr() < 1.0e-6 ? Vec3.directionFromRotation(0, m.yBodyRot) : way.normalize();
        if (hitter != null) Clasps.touched(hitter, m);
        m.walk().halt(m);
        Held.hold(m, 30);
        // It turns to be pushed straight back, or straight on: from behind, a heavy head goes over first.
        boolean on = way.dot(Vec3.directionFromRotation(0, m.yBodyRot)) > 0.3;
        if (PlayActs.free(m)) turn(m, on ? way : way.reverse());
        PlayActs.play(m, on ? PlayActs.KNOCKED_ON : PlayActs.KNOCKED);
        Family belly = m.family(Makeshift.BELLY);
        sound(level, m, belly, strength);
        switch (belly) {
            case WOOL -> back(hitter, m, way, strength * PASSES, by);
            case METAL -> back(hitter, m, way, strength * METAL_RETURNS, by);
            case STONE -> m.notes.put(SPLIT, new Split(way, strength / 3, level.getGameTime() + SKITTER, by));
            case DARK -> through(level, m, way, strength * PASSES, by);
            case HAY, WOOD, GILT -> launch(m, way, strength * HALF, false, hitter, by);
            case ICE -> launch(m, way, strength, true, hitter, by);
            case SLIME -> darktorch.garden.makeshift.play.more.SlimeCatch.knocked(m, way, hitter);
            case GLASS -> darktorch.garden.makeshift.play.more.GlassHead.knocked(m, strength, hitter, by, Knocked::launch);
            case LOOSE -> darktorch.garden.makeshift.play.more.LooseSlump.knocked(m, way, strength / PASSES, hitter, by, Knocked::launch, Knocked::slips);
            case ASH -> darktorch.garden.makeshift.play.more.AshSpread.knocked(m, way, strength, hitter, by, Knocked::answer);
            case STAR -> darktorch.garden.makeshift.play.more.StarDrift.knocked(m, way, strength, hitter, by, Knocked::answer);
            case NIGHT -> darktorch.garden.makeshift.play.more.NightStore.knocked(m, way, strength, hitter);
            // -
            // -
            case MERCY -> darktorch.garden.makeshift.play.more.MercyForgives.knocked(m, way, hitter, by, o -> sound(level, o, o.family(Makeshift.BELLY), 1));
            case WRATH -> { if (!darktorch.garden.makeshift.play.more.WrathAnswers.knocked(m, way, hitter, by)) m.notes.put(SPLIT, new Split(way, strength / 3, level.getGameTime() + SKITTER, by)); }
            case LAUREL -> { darktorch.garden.makeshift.play.more.LaurelReturns.knocked(m); launch(m, way, strength * HALF, false, hitter, by); }
            case PAPER -> darktorch.garden.makeshift.play.more.PaperCarried.blown(m, way, strength, hitter, by, Knocked::answer);
            case DREAM -> darktorch.garden.makeshift.play.more.PaperCarried.asleep(m, way, strength, hitter, by, Knocked::answer);
            case KINGDOM -> darktorch.garden.makeshift.play.more.KingdomStands.knocked(m, way);
        }
    }

    private static void back(@Nullable Makeshift hitter, Makeshift from, Vec3 way, float strength, @Nullable Entity by) {
        if (hitter == null || strength < FELT) return;
        turn(hitter, way);
        PlayActs.play(hitter, PlayActs.KNOCKED);
        launch(hitter, way.reverse(), strength, slips(hitter), from, by);
    }

    private static boolean slips(Makeshift m) {
        Family f = m.family(Makeshift.BELLY);
        return f == Family.ICE
                || f == Family.GLASS
                // -
                // -
                ;
    }

    private static void launch(Makeshift m, Vec3 way, float strength, boolean ice, @Nullable Makeshift off, @Nullable Entity by) {
        if (strength < FELT) return;
        m.walk().halt(m);
        Slide s = new Slide(way, strength, Math.min(FASTEST, SPEED + SPEED_EACH * strength), ice, by, m.getY());
        // Whoever knocked it is still touching it.
        if (off != null) s.met.add(off.getId());
        m.notes.put(SLIDE, s);
    }

    /** To whatever stands behind it, unless there's a wall or somebody else between. */
    private static void through(ServerLevel level, Makeshift m, Vec3 way, float strength, @Nullable Entity by) {
        Makeshift next = first(level, m, way, THROUGH, Set.of());
        if (next != null) {
            Clasps.touched(m, next);
            answer(next, way, strength, null, by);
        }
    }

    /** The first makeshift that way, if nothing else is before it. */
    private static @Nullable Makeshift first(ServerLevel level, Makeshift m, Vec3 way, double far, Set<Makeshift> but) {
        Vec3 from = m.position().add(0, 0.5, 0), to = from.add(way.scale(far));
        HitResult wall = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, m));
        if (wall.getType() != HitResult.Type.MISS) to = wall.getLocation();
        Entity nearest = null;
        double least = Double.MAX_VALUE;
        for (Entity e : level.getEntities(m, new AABB(from, to).inflate(0.5), e -> e instanceof LivingEntity && !e.isSpectator() && !but.contains(e))) {
            AABB box = e.getBoundingBox().inflate(0.2);
            double d = box.contains(from) ? 0 : box.clip(from, to).map(from::distanceTo).orElse(Double.MAX_VALUE);
            if (d < least) {
                least = d;
                nearest = e;
            }
        }
        return nearest instanceof Makeshift n ? n : null;
    }

    // ---- Every tick ----

    public static void tick(Makeshift m) {
        ServerLevel level = (ServerLevel) m.level();
        fall(m);
        sneezes(m);
        if (m.notes.get(SPLIT) instanceof Split s && level.getGameTime() >= s.lands) {
            m.notes.remove(SPLIT);
            split(level, m, s);
        }
        if (m.notes.get(SLIDE) instanceof Slide s && !slide(level, m, s)) {
            m.notes.remove(SLIDE);
            m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
        }
    }

    private static void split(ServerLevel level, Makeshift m, Split s) {
        double far = Ground.skitters(level, m.position()) / 16 + 0.4;
        Set<Makeshift> met = new HashSet<>();
        for (float side : new float[] {0, SPLITS, -SPLITS}) {
            Vec3 way = s.way.yRot((float) Math.toRadians(side));
            Makeshift next = first(level, m, way, far, met);
            if (next == null) continue;
            met.add(next);
            Clasps.touched(m, next);
            answer(next, way, s.each, null, s.by);
        }
    }

    /** False once it's spent. */
    private static boolean slide(ServerLevel level, Makeshift m, Slide s) {
        double dropped = s.y - m.getY();
        s.y = m.getY();
        if (dropped > 0.01) s.speed = Math.min(FASTEST, s.speed + dropped * DOWNHILL);
        else if (dropped < -0.01) s.speed += dropped * UPHILL;
        if (s.t++ > 0 && m.horizontalCollision) {
            Noise.of(m, Makeshift.BELLY, SoundType::getHitSound, 0.6f, 0.9f);
            return false;
        }
        if (m.isInWater()) {
            if (!m.walk().floats) return false;
            s.speed *= 0.9;
        } else if (m.onGround()) {
            float keeps = Ground.keeps(level, m.position());
            s.speed *= s.ice ? Ground.keepsOnIce(keeps) : keeps;
        }
        if (s.speed < SPENT) return false;
        List<Entity> met = level.getEntities(m, m.getBoundingBox().expandTowards(s.way.scale(s.speed)).inflate(0.03), e -> e instanceof LivingEntity && !e.isSpectator() && !s.met.contains(e.getId()));
        for (Entity e : met) {
            Vec3 to = e.position().subtract(m.position()).multiply(1, 0, 1);
            if (to.dot(s.way) <= 0) continue;
            if (!(e instanceof Makeshift next)) return false;
            // Struck off centre, it goes off to the side.
            Vec3 way = to.normalize().add(s.way).normalize();
            float left = s.left() * PASSES;
            m.notes.remove(SLIDE);
            m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
            answer(next, way, left, m, s.by);
            // Sent back, it is sliding again already.
            return m.notes.get(SLIDE) instanceof Slide;
        }
        m.setDeltaMovement(s.way.x * s.speed, m.getDeltaMovement().y, s.way.z * s.speed);
        return true;
    }

    private static void fall(Makeshift m) {
        double y = m.getY(), highest = m.notes.get(HIGHEST) instanceof Double d ? d : y;
        if (m.ride().lengthSquared() > 0 || m.isInWater()) highest = y;
        if (!m.onGround()) {
            m.notes.put(HIGHEST, Math.max(highest, y));
            return;
        }
        m.notes.put(HIGHEST, y);
        if (highest - y < FALL) return;
        // It lands as its belly would, and whatever it lands on is knocked with all its weight.
        PlayActs.play(m, PlayActs.KNOCKED);
        sound((ServerLevel) m.level(), m, m.family(Makeshift.BELLY), 4);
        for (Makeshift under : m.level().getEntitiesOfClass(Makeshift.class, m.getBoundingBox().inflate(0.3), o -> o != m)) answer(under, under.position().subtract(m.position()), weight(m), null, m);
    }

    public static float weight(Makeshift m) {
        float all = 0;
        for (int i = 0; i < 3; i++) if (m.block(i) != null) all += m.family(i).weight;
        return all;
    }

    public static void turn(Makeshift m, Vec3 way) {
        float yaw = (float) Math.toDegrees(Math.atan2(-way.x, way.z));
        m.setYRot(yaw);
        m.yBodyRot = m.yHeadRot = yaw;
    }

    // ---- A hand ----

    public static void pat(Makeshift m, Player p) {
        turn(m, p.position().subtract(m.position()));
        if (!PlayActs.play(m, PlayActs.PAT)) return;
        ServerLevel level = (ServerLevel) m.level();
        m.walk().halt(m);
        Held.hold(m, 20);
        sound(level, m, m.family(Makeshift.BELLY), 1);
    }

    /** A hay belly's answer comes out a moment after the touch: sooner to a hand than to a knock, which it has to stagger from first. */
    private static void sneezes(Makeshift m) {
        Family belly = m.family(Makeshift.BELLY);
        boolean sneezes = belly == Family.HAY
                // -
                // -
                ;
        if (!sneezes) return;
        int out = m.act() == PlayActs.PAT ? PATTED : m.act() == PlayActs.KNOCKED || m.act() == PlayActs.KNOCKED_ON ? STAGGERED : -1;
        if ((int) m.into(0) != out) return;
        Noise.make(m, SoundEvents.PANDA_SNEEZE, 0.6f, 1.4f);
        if (belly == Family.HAY) straw(m);
        else puff(m, new BlockParticleOption(ParticleTypes.BLOCK, m.block(Makeshift.BELLY)));
    }

    /** Broken straw, out in front of its face. */
    public static void straw(Makeshift m) {
        puff(m, MakeshiftParticles.STRAW);
    }

    private static void puff(Makeshift m, ParticleOptions of) {
        Vec3 way = Vec3.directionFromRotation(0, m.yBodyRot), from = m.position().add(way.x * 0.35, 1.0, way.z * 0.35);
        var random = m.getRandom();
        // Each sent alone, so that they all go the way it sneezed.
        for (int i = 0; i < STALKS; i++)
            ((ServerLevel) m.level()).sendParticles(of, from.x, from.y, from.z, 0, way.x * 0.22 + random.nextGaussian() * 0.05, 0.05 + random.nextDouble() * 0.08, way.z * 0.22 + random.nextGaussian() * 0.05, 1);
    }

    private static void sound(ServerLevel level, Makeshift m, Family belly, float strength) {
        float loud = Math.min(1, 0.35f + strength * 0.08f);
        Vec3 at = m.position();
        switch (belly) {
            case WOOL -> {
                Noise.of(m, Makeshift.BELLY, SoundType::getHitSound, loud, 0.8f);
                Noise.make(m, SoundEvents.SLIME_BLOCK_FALL, loud * 0.4f, 1.6f);
            }
            case HAY -> {
                // The breath. The sneeze comes when it's seen to.
                Noise.of(m, Makeshift.BELLY, SoundType::getStepSound, loud, 1.4f);
            }
            case METAL -> {
                Noise.of(m, Makeshift.BELLY, SoundType::getHitSound, loud, 1);
                Noise.make(m, SoundEvents.BELL_BLOCK, loud * 0.5f, 1.5f);
            }
            case DARK -> {
                Noise.of(m, Makeshift.BELLY, SoundType::getBreakSound, loud * 0.6f, 0.7f);
                level.sendParticles(ModParticles.SOOT.get(), at.x, at.y + 0.5, at.z, 14, 0.2, 0.3, 0.2, 0.02);
            }
            case STONE -> Noise.of(m, Makeshift.BELLY, SoundType::getPlaceSound, loud, 0.9f);
            case WOOD -> Noise.of(m, Makeshift.BELLY, SoundType::getPlaceSound, loud, 1.1f);
            case ICE -> Noise.of(m, Makeshift.BELLY, SoundType::getStepSound, loud, 1.5f);
            case GILT -> Noise.of(m, Makeshift.BELLY, SoundType::getHitSound, loud, 1.3f);
            case SLIME -> darktorch.garden.makeshift.play.more.FamiliesOneSounds.touched(m, belly, loud);
            case GLASS -> darktorch.garden.makeshift.play.more.FamiliesOneSounds.touched(m, belly, loud);
            case LOOSE -> darktorch.garden.makeshift.play.more.FamiliesOneSounds.touched(m, belly, loud);
            case ASH -> darktorch.garden.makeshift.play.more.FamiliesOneSounds.touched(m, belly, loud);
            case STAR -> darktorch.garden.makeshift.play.more.FamiliesOneSounds.touched(m, belly, loud);
            case NIGHT -> darktorch.garden.makeshift.play.more.FamiliesOneSounds.touched(m, belly, loud);
            // -
            // -
            case MERCY -> darktorch.garden.makeshift.play.more.FamiliesTwoBeats.sound(m, belly, loud);
            case WRATH -> darktorch.garden.makeshift.play.more.FamiliesTwoBeats.sound(m, belly, loud);
            case LAUREL -> darktorch.garden.makeshift.play.more.FamiliesTwoBeats.sound(m, belly, loud);
            case PAPER -> darktorch.garden.makeshift.play.more.FamiliesTwoBeats.sound(m, belly, loud);
            case DREAM -> darktorch.garden.makeshift.play.more.FamiliesTwoBeats.sound(m, belly, loud);
            case KINGDOM -> darktorch.garden.makeshift.play.more.FamiliesTwoBeats.sound(m, belly, loud);
        }
    }
}
