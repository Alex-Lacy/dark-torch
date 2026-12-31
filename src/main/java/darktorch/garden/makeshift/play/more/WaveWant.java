package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.game.Crew;
import darktorch.garden.makeshift.life.Living;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.Learning;
import darktorch.garden.makeshift.play.Noise;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.walk.Held;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The wave: goes to the nearest water, and does there what its feet let it. What floats swims in circles, what sinks kicks at it from the edge,
 * metal walks in and looks up from the bottom, and ice skates over the top. Whoever is near gets splashed, which is a touch and not a knock. It
 * only ever makes specks of water: none is moved, and none freezes.
 */
final class WaveWant extends MarksOneWant {
    WaveWant() {
        super(160, 240);
    }

    private enum How { SWIMS, KICKS, SINKS, SKATES, HOPES }

    /** Ticks at the water, at least even if something of its own is waiting, and blocks a tick swimming and skating. */
    private static final int STAYS = 180, LEAST = 90;
    private static final double SWIMS = 0.06, SKATES = 0.15;
    /** Half of how far across its circle is, where there's room for one. */
    private static final double ROUND = 1;
    private static final int KICK = 34, SPLASH = 40, SPLASHED = 160;
    private static final double REACHES = 3;
    /** How many blocks of water make it worth skating over, how many it looks along, and how many times it goes over. */
    private static final int WIDE = 2, ALONG = 12, OVER = 2;
    /** What it can step up out of the water, and how much of a step a stair takes away. */
    private static final double STEP = 0.6, STAIR = 0.5;
    private static final String WETTED = "wave.splashed";

    private How how = How.HOPES;
    private @Nullable BlockPos water;
    private @Nullable Vec3 stand, from;
    private Vec3 way = Vec3.ZERO;
    private int there, tries, crossed, sprayed, leg;
    private double round;
    /** Whether it has been over the water since it last turned round. */
    private boolean onto;
    private boolean leaving;
    private @Nullable Makeshift wets;

    // ---- Where the water is ----

    private static boolean wet(Level level, BlockPos p) {
        return level.getFluidState(p).is(FluidTags.WATER);
    }

    /** The top of some water, with air on it. */
    private static boolean surface(Level level, BlockPos p) {
        return wet(level, p) && level.getBlockState(p).getCollisionShape(level, p).isEmpty() && !wet(level, p.above()) && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty();
    }

    /** Whether there is water on every side of it too. */
    private static boolean open(Level level, BlockPos p) {
        for (int x = -1; x < 2; x++) for (int z = -1; z < 2; z++) if (!surface(level, p.offset(x, 0, z))) return false;
        return true;
    }

    /** Every top of water near home, the nearest to it first. */
    static List<BlockPos> waters(Makeshift m) {
        List<BlockPos> all = new ArrayList<>();
        BlockPos home = Looking.home(m);
        for (BlockPos p : BlockPos.betweenClosed(home.offset(-Looking.FAR, -Looking.DOWN, -Looking.FAR), home.offset(Looking.FAR, Looking.UP, Looking.FAR))) if (surface(m.level(), p)) all.add(p.immutable());
        all.sort(Comparator.comparingDouble(p -> p.distToCenterSqr(m.position())));
        return all;
    }

    private record Bank(BlockPos stand, BlockPos water) {}

    /** The nearest places to stand beside water, each with the water that is before it. */
    private static List<Bank> banks(Makeshift m, List<BlockPos> waters) {
        List<Bank> all = new ArrayList<>();
        for (BlockPos w : waters) for (Direction d : Direction.Plane.HORIZONTAL) for (int up = 1; up >= 0; up--) {
            BlockPos p = w.relative(d).above(up);
            if (!Looking.stands(m.level(), p)) continue;
            all.add(new Bank(p, w));
            break;
        }
        all.sort(Comparator.comparingDouble(b -> b.stand.distToCenterSqr(m.position())));
        return all;
    }

    @Override
    boolean finds(Makeshift m) {
        List<BlockPos> waters = waters(m);
        water = null;
        stand = null;
        how = How.HOPES;
        if (waters.isEmpty()) return true;
        Family feet = m.family(Makeshift.FEET);
        boolean stilts = m.stilts();
        if (feet == Family.ICE && !stilts && skates(m, waters)) return true;
        if (feet == Family.METAL && !stilts && sinks(m, waters)) return true;
        if (m.walk().floats && (feet != Family.ICE || stilts)) {
            // With water all round it there's room for its circle.
            List<BlockPos> tried = new ArrayList<>(waters.stream().filter(w -> open(m.level(), w)).limit(1).toList());
            tried.add(waters.getFirst());
            BlockPos p = Looking.reached(m, tried, 2);
            if (p != null) {
                round = open(m.level(), p) ? ROUND : 0;
                how = How.SWIMS;
                water = p;
                stand = Vec3.atBottomCenterOf(p);
                return true;
            }
        }
        List<Bank> banks = banks(m, waters);
        BlockPos p = Looking.reached(m, banks.stream().map(Bank::stand).distinct().toList(), 2);
        if (p == null) return true;
        how = How.KICKS;
        water = banks.stream().filter(b -> b.stand.equals(p)).findFirst().get().water;
        stand = Vec3.atBottomCenterOf(p);
        return true;
    }

    /** Off the nearest bank with a fair way of water before it. */
    private boolean skates(Makeshift m, List<BlockPos> waters) {
        for (Bank b : banks(m, waters)) {
            // Level with the bank's top, or it would have to drop onto it.
            if (b.stand.getY() != b.water.getY() + 1) continue;
            Vec3 on = Vec3.atLowerCornerOf(b.water.subtract(b.stand).atY(0));
            int far = 0;
            while (far < ALONG && over(m.level(), b.water.offset((int) on.x * far, 0, (int) on.z * far))) far++;
            if (far < WIDE) continue;
            how = How.SKATES;
            water = b.water;
            way = on;
            stand = Vec3.atBottomCenterOf(b.stand);
            return true;
        }
        return false;
    }

    private static boolean over(Level level, BlockPos p) {
        return surface(level, p);
    }

    /** The bottom of the nearest water it can walk into, and out of again. */
    private boolean sinks(Makeshift m, List<BlockPos> waters) {
        // Where it is over its head if it can, or else whatever is nearest.
        List<BlockPos> lows = new ArrayList<>(waters.stream().map(w -> bottom(m.level(), w)).filter(p -> wet(m.level(), p.above())).limit(1).toList());
        lows.add(bottom(m.level(), waters.getFirst()));
        for (BlockPos low : lows) {
            Path p = Looking.way(m, low);
            if (p == null || !returns(m.level(), p)) continue;
            how = How.SINKS;
            water = low;
            stand = Vec3.atBottomCenterOf(low).with(Direction.Axis.Y, floor(m.level(), low));
            return true;
        }
        return false;
    }

    private static BlockPos bottom(Level level, BlockPos p) {
        while (wet(level, p.below()) && level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty()) p = p.below();
        return p;
    }

    private static double floor(Level level, BlockPos p) {
        var here = level.getBlockState(p).getCollisionShape(level, p);
        if (!here.isEmpty()) return p.getY() + here.max(Direction.Axis.Y);
        var under = level.getBlockState(p.below()).getCollisionShape(level, p.below());
        return p.getY() - 1 + (under.isEmpty() ? 0 : under.max(Direction.Axis.Y));
    }

    /** Whether what can only step up by stairs and slabs could come back the way it went. */
    static boolean returns(Level level, Path p) {
        for (int i = 1; i < p.getNodeCount(); i++) {
            BlockPos a = p.getNodePos(i - 1), b = p.getNodePos(i);
            double up = floor(level, a) - floor(level, b);
            BlockState under = level.getBlockState(a.below()), at = level.getBlockState(a);
            BlockState stair = at.getBlock() instanceof StairBlock ? at : under;
            if (stair.getBlock() instanceof StairBlock && stair.getValue(StairBlock.HALF) == Half.BOTTOM && a.getX() - b.getX() == stair.getValue(StairBlock.FACING).getStepX() && a.getZ() - b.getZ() == stair.getValue(StairBlock.FACING).getStepZ()) up -= STAIR;
            if (up > STEP + 0.01) return false;
        }
        return true;
    }

    // ---- At the water ----

    @Override
    void begin(Makeshift m) {
        there = tries = crossed = sprayed = leg = 0;
        onto = false;
        leaving = false;
        wets = null;
        from = ashore(m);
        if (how == How.HOPES) {
            m.walk().halt(m);
            PlayActs.play(m, MarksOneActs.HOPES);
        } else goes(m, stand);
    }

    private void goes(Makeshift m, Vec3 to) {
        if (!m.walk().going(m) && !Held.still(m) && Looking.go(m, to)) tries++;
    }

    @Override
    void does(Makeshift m, int t) {
        if (how == How.HOPES) {
            if (m.act() != MarksOneActs.HOPES) over = true;
            return;
        }
        if (leaving) {
            leaves(m);
            return;
        }
        if (there == 0 && !arrives(m, t)) return;
        if (there > 0 && Learning.performing(m)) return;
        there++;
        if (m.act() == MarksOneActs.SPRAYS) {
            if ((int) m.into(0) == MarksOneActs.SPRAYED && wets != null) splashes(m, wets);
            return;
        }
        if (how != How.SKATES && there >= sprayed && somebody(m) instanceof Makeshift o) {
            if (m.act() == MarksOneActs.KICKS || !PlayActs.play(m, MarksOneActs.SPRAYS)) return;
            sprayed = there + SPLASH;
            wets = o;
            Knocked.turn(m, to(m, o.position()));
            return;
        }
        switch (how) {
            case SWIMS -> swims(m);
            case KICKS -> kicks(m);
            case SINKS -> looksUp(m);
            case SKATES -> skates(m);
            default -> {}
        }
        if ((there >= STAYS || there >= LEAST && late(m)) && how != How.SKATES) {
            leaving = true;
            if (m.act() == MarksOneActs.PADDLES || m.act() == MarksOneActs.UNDER) m.act(0);
            if (!m.isInWater()) over = true;
        }
    }

    private boolean arrives(Makeshift m, int t) {
        double far = to(m, stand).horizontalDistance();
        boolean at = switch (how) {
            case SWIMS -> m.isInWater() && far < 1.3;
            case SINKS -> m.isInWater() && far < 0.7 && Math.abs(m.getY() - stand.y) < 0.6;
            default -> far < 0.7 && Math.abs(m.getY() - stand.y) < 0.6;
        };
        if (at) {
            m.walk().halt(m);
            if (how == How.SWIMS) specks(m, ParticleTypes.SPLASH, m.position().add(0, 0.6, 0), 16, 0.3, 0.1);
            return true;
        }
        if (t % 10 == 9) goes(m, stand);
        if (late(m) || tries > 6) over = true;
        return false;
    }

    /** Round and round, about where it got in. */
    private void swims(Makeshift m) {
        if (!m.isInWater()) {
            over = true;
            return;
        }
        Vec3 out = to(m, stand).reverse();
        double r = out.length();
        out = r < 0.05 ? new Vec3(1, 0, 0) : out.normalize();
        way = new Vec3(-out.z, 0, out.x).add(out.scale(Math.clamp((round - r) * 2, -1, 1))).normalize();
        drives(m, way, SWIMS);
        turn(m, way, 12);
        keeps(m, MarksOneActs.PADDLES);
        if (there % 12 == 0) {
            specks(m, ParticleTypes.SPLASH, m.position().add(0, 0.6, 0).subtract(way.scale(0.3)), 3, 0.15, 0.05);
            if (there % 24 == 0) Noise.make(m, SoundEvents.GENERIC_SWIM, 0.25f, 1.5f);
        }
    }

    private void kicks(Makeshift m) {
        Vec3 at = Vec3.atBottomCenterOf(water).add(0, 0.9, 0);
        turn(m, to(m, at), 20);
        if (m.act() == MarksOneActs.KICKS) {
            if ((int) m.into(0) != MarksOneActs.KICKED) return;
            Vec3 toe = m.position().add(to(m, at).normalize().scale(0.6));
            specks(m, ParticleTypes.SPLASH, new Vec3(toe.x, at.y + 0.1, toe.z), 14, 0.2, 0.15);
            Noise.make(m, SoundEvents.GENERIC_SPLASH, 0.25f, 1.6f - 0.08f * m.family(Makeshift.FEET).weight);
        } else if (there % KICK == 5) PlayActs.play(m, MarksOneActs.KICKS);
        else if (m.act() == 0) keeps(m, 0);
    }

    private void looksUp(Makeshift m) {
        keeps(m, MarksOneActs.UNDER);
        if (there % 5 == 0) specks(m, ParticleTypes.BUBBLE, m.position().add(0, 1.2, 0), 1, 0.12, 0.05);
        if (there % 45 == 1) Noise.make(m, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, 0.4f, 0.8f);
    }

    /** Over the top of it to the far side, and back. Specks come off its feet, and no ice is made. */
    private void skates(Makeshift m) {
        Vec3 ahead = m.position().add(way.scale(0.45));
        BlockPos below = BlockPos.containing(ahead.x, stand.y - 0.5, ahead.z);
        boolean wall = m.horizontalCollision || !m.level().getBlockState(below.above()).getCollisionShape(m.level(), below.above()).isEmpty();
        boolean off = !over(m.level(), below), was = over(m.level(), BlockPos.containing(m.getX(), stand.y - 0.5, m.getZ()));
        leg++;
        onto |= was;
        // It never got as far as the water.
        if (!onto && leg > KICK) {
            over = true;
            return;
        }
        // As far as it goes: a wall, the other side, or a side with nothing on it.
        if (leg > 3 && onto && (wall || off && (!was || !Looking.stands(m.level(), below.above())))) {
            leg = 0;
            onto = false;
            crossed++;
            way = way.reverse();
            if (crossed >= OVER) {
                over = true;
                return;
            }
        }
        if (m.act() == 0) PlayActs.play(m, MarksOneActs.SKATES);
        turn(m, way, 45);
        m.setDeltaMovement(way.x * SKATES, was || m.getY() < stand.y ? Math.clamp(stand.y - m.getY(), -0.1, 0.1) : m.getDeltaMovement().y, way.z * SKATES);
        if (there % 3 == 0) {
            specks(m, new BlockParticleOption(ParticleTypes.BLOCK, m.block(Makeshift.FEET)), m.position().add(0, 0.05, 0), 2, 0.1, 0.02);
            if (was) specks(m, ParticleTypes.SPLASH, m.position().subtract(way.scale(0.3)), 2, 0.1, 0.02);
        }
        if (there % 20 == 1) Noise.of(m, Makeshift.FEET, SoundType::getStepSound, 0.4f, 1.5f);
    }

    /** Out again, to where it came from. */
    private void leaves(Makeshift m) {
        Vec3 back = to(m, from);
        // Right out, and not only onto the first step.
        if (!m.isInWater() && m.onGround() && (back.length() < 1 || !m.walk().going(m))) over = true;
        // As near as its way takes it can be short of the edge. Then it makes for a little beyond.
        else goes(m, tries % 2 == 0 || back.length() < 0.05 ? from : from.add(back.normalize()));
    }

    // ---- And whoever is near ----

    /** The one near enough that has been dry longest. */
    private static @Nullable Makeshift somebody(Makeshift m) {
        long now = m.level().getGameTime();
        Makeshift best = null;
        long least = now - SPLASHED;
        for (Makeshift o : m.level().getEntitiesOfClass(Makeshift.class, m.getBoundingBox().inflate(REACHES), o -> o != m && o.distanceTo(m) <= REACHES && touched(o) && m.hasLineOfSight(o))) {
            long at = o.notes.get(WETTED) instanceof Long l ? l : Long.MIN_VALUE / 2;
            if (at >= least) continue;
            least = at;
            best = o;
        }
        return best;
    }

    /** Whether it would feel a splash: not in its sleep, nor in a game, nor one of a crew. */
    private static boolean touched(Makeshift o) {
        return !Crew.member(o) && !Living.asleep(o) && !Living.busy(o) && PlayActs.idle(o) && !Knocked.sliding(o) && darktorch.garden.makeshift.game.Stack.of(o) == null;
    }

    private static void splashes(Makeshift m, Makeshift o) {
        Vec3 a = m.position().add(0, 0.7, 0), b = o.position().add(0, 0.7, 0);
        for (int i = 1; i <= 5; i++) specks(m, ParticleTypes.SPLASH, a.lerp(b, i / 5.0), 4, 0.12, 0.1);
        specks(m, ParticleTypes.FALLING_WATER, b.add(0, 0.6, 0), 5, 0.2, 0);
        Noise.make(m, SoundEvents.GENERIC_SPLASH, 0.3f, 1.4f);
        if (touched(o)) gentle(o, m.position());
    }

    /** A touch and no more: it answers as it would a hand, stays where it is, and passes nothing on. */
    static void gentle(Makeshift hit, Vec3 from) {
        Knocked.turn(hit, from.subtract(hit.position()));
        if (!PlayActs.play(hit, PlayActs.PAT)) return;
        hit.notes.put(WETTED, hit.level().getGameTime());
        hit.walk().halt(hit);
        Held.hold(hit, 20);
        Noise.of(hit, Makeshift.BELLY, SoundType::getHitSound, 0.45f, 1);
    }
}
