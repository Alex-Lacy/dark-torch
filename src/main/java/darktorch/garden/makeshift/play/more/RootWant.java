package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.Learning;
import darktorch.garden.makeshift.play.Noise;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.walk.Held;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityEvent;
import org.jspecify.annotations.Nullable;

/**
 * The root: finds soft ground, wriggles down into it until only its head shows, and sprouts. Others of its owner's line up, take hold of each other
 * and pull. It takes one of them for every four that it weighs: with enough, out it comes and over they all go; with too few, they give up and sit.
 * On hard ground it taps, and sits. The ground is as it was all the while: it is only drawn lower, and only its head can be touched.
 */
public final class RootWant extends MarksTwoWant {
    /** One to pull for so much of its weight. */
    public static final int EACH_PULLS = 4;
    /** Ticks of pulling until it gives, with enough of them, and until they do. */
    public static final int GIVES = 60, TIRES = 100;
    /** How far off it looks for soft ground, from where it is and from home, and for others. */
    private static final int RANGE = 6;
    private static final double ROAMS = 12, SEES = 10;
    /** The nearest one to it stands this far off, and each of the rest behind the one before. */
    private static final double FIRST = 1.05, BEHIND = 0.75;
    private static final int MOST = 5;
    /** Ticks: getting to its spot; in the ground with nobody pulling, and after they've given up; waiting for the line to form; and altogether. */
    private static final int GETS_TO = 160, STAYS = 220, SMUG = 50, FORMS = 210, LONGEST = 590;
    /** Its head, which is all that shows. */
    private static final EntityDimensions SHOWS = EntityDimensions.scalable(0.45f, 0.5f).withEyeHeight(0.2f);
    /** What it is held as when it is in the ground: nothing else about a makeshift uses it, and both sides know its size by it. */
    static final Pose SUNK = Pose.DIGGING;

    private enum Now { GOING, TAPPING, DOWN, SITTING, PULLED, SAT, OUT }

    private Now now = Now.GOING;
    private int t;
    private @Nullable Vec3 spot;
    private Vec3 line = Vec3.ZERO;
    private List<Makeshift> about = List.of();
    private final List<Makeshift> asked = new ArrayList<>();
    private int seats;

    static void register() {
        NeoForge.EVENT_BUS.addListener((EntityEvent.Size e) -> {
            if (e.getEntity() instanceof Makeshift && e.getPose() == SUNK) e.setNewSize(SHOWS);
        });
    }

    /** How many it takes to have it out. */
    public static int takes(Makeshift m) {
        return Math.max(1, (int) Math.ceil(Knocked.weight(m) / EACH_PULLS));
    }

    @Override
    public boolean wants(Makeshift m) {
        if (!begins(m)) return false;
        spot = soft(m);
        about = others(m, SEES).stream().filter(o -> MarksTwoHerds.may(m, o)).toList();
        return true;
    }

    /** The nearest soft ground that nobody else is standing on. */
    private static @Nullable Vec3 soft(Makeshift m) {
        Vec3 home = m.home == null ? m.position() : m.home;
        for (BlockPos p : BlockPos.withinBoxByManhattanDistance(m.blockPosition(), RANGE, 2, RANGE)) {
            if (!MarksTwoGround.soft(m.level().getBlockState(p.below())) || !MarksTwoGround.stands(m.level(), p)) continue;
            Vec3 at = Vec3.atBottomCenterOf(p);
            if (at.distanceTo(home) > ROAMS || !m.level().getEntitiesOfClass(Makeshift.class, m.getBoundingBox().move(at.subtract(m.position())).inflate(0.2), o -> o != m).isEmpty()) continue;
            return at;
        }
        return null;
    }

    @Override
    public void start(Makeshift m) {
        super.start(m);
        asked.clear();
        seats = 0;
        to(m, spot == null ? Now.TAPPING : Now.GOING, spot == null ? MarksTwoActs.TAPS : 0);
    }

    private void to(Makeshift m, Now next, int act) {
        now = next;
        t = 0;
        if (act != 0) m.act(act);
    }

    @Override
    public void tick(Makeshift m, int ticks) {
        goesOn();
        t++;
        switch (now) {
            case TAPPING -> {
                if (t == 9 || t == 17) Noise.of(m, Makeshift.BELLY, SoundType::getHitSound, 0.45f, 1.4f);
                if (t > MarksTwoActs.LENGTHS.get(MarksTwoActs.TAPS)) over = true;
            }
            case GOING -> goes(m);
            case DOWN -> {
                if (t % 7 == 3) digs(m, 5);
                if (t == MarksTwoActs.LENGTHS.get(MarksTwoActs.PLANTS) - 1) {
                    m.setPos(spot.x, m.getY(), spot.z);
                    to(m, Now.SITTING, MarksTwoActs.PLANTED);
                    lineUp(m);
                }
            }
            case SITTING -> sits(m, ticks);
            case PULLED -> pulled(m);
            case SAT -> {
                if (t > SMUG) out(m);
            }
            case OUT -> {
                if (t > MarksTwoActs.LENGTHS.get(MarksTwoActs.OUT)) over = true;
            }
        }
        if (ticks > LONGEST) over = true;
    }

    private void goes(Makeshift m) {
        boolean there = spot.subtract(m.position()).horizontalDistance() < 0.6 && Math.abs(spot.y - m.getY()) < 0.3;
        if (!there) {
            if (t % 50 == 1) MarksTwoLooking.go(m, spot);
            if (t < GETS_TO) return;
            // Wherever it has got to, if that is soft.
            if (!MarksTwoGround.soft(m.level().getBlockState(m.blockPosition().below())) || !m.onGround()) {
                m.walk().halt(m);
                to(m, Now.TAPPING, MarksTwoActs.TAPS);
                return;
            }
            spot = Vec3.atBottomCenterOf(m.blockPosition());
        }
        m.walk().halt(m);
        m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
        to(m, Now.DOWN, MarksTwoActs.PLANTS);
    }

    // ---- The line ----

    /** Which way they stand, one behind another: whichever has room for most of them, those they are nearest to first. */
    private void lineUp(Makeshift m) {
        if (about.isEmpty()) return;
        Vec3 first = MarksTwoGround.flat(about.getFirst().position().subtract(spot));
        if (first == Vec3.ZERO) first = new Vec3(1, 0, 0);
        int want = Math.min(MOST, about.size());
        for (int round : new int[] {0, 45, -45, 90, -90, 135, -135, 180}) {
            Vec3 way = first.yRot((float) Math.toRadians(round));
            int room = 0;
            while (room < want && MarksTwoGround.stands(m.level(), seat(way, room))) room++;
            if (room <= seats) continue;
            seats = room;
            line = way;
            if (room == want) break;
        }
        asked.addAll(about.subList(0, seats));
        seats = 0;
    }

    private Vec3 seat(Vec3 way, int i) {
        return spot.add(way.scale(FIRST + BEHIND * i));
    }

    private void sits(Makeshift m, int ticks) {
        // They come one by one, as often as it may ask the way for them.
        if (!asked.isEmpty() && MarksTwoLooking.left(m) > 0) {
            Makeshift o = asked.removeFirst();
            if (MarksTwoHerds.may(m, o) && MarksTwoLooking.asks(m) && MarksTwoPart.give(m, o, seat(line, seats), MarksTwoActs.HOLDS_ON, line.reverse(), LONGEST - ticks) != null) {
                with.add(o);
                seats++;
            }
        }
        int there = there();
        boolean all = asked.isEmpty() && there == with.size();
        if (there > 0 && (all && t > 20 || t > FORMS)) {
            to(m, Now.PULLED, MarksTwoActs.TUGGED);
            // Whoever hasn't come by now needn't.
            for (Makeshift o : List.copyOf(with)) if (!(MarksTwoPart.of(o) instanceof MarksTwoPart p) || !p.there(o)) {
                with.remove(o);
                MarksTwoPart.drop(o);
            }
            pull(m, MarksTwoActs.TUGS);
            return;
        }
        if (with.isEmpty() && asked.isEmpty() ? t > STAYS || Learning.late(m) && t > STAYS / 3 : t > FORMS) out(m);
    }

    private void pull(Makeshift m, int act) {
        for (Makeshift o : with) if (MarksTwoPart.of(o) instanceof MarksTwoPart p) p.act = act;
    }

    private void pulled(Makeshift m) {
        boolean enough = there() >= takes(m);
        if (t % 20 == 10) {
            digs(m, 3);
            for (Makeshift o : with) Noise.of(o, Makeshift.FEET, SoundType::getHitSound, 0.3f, 1.2f);
        }
        if (enough && t >= GIVES) {
            for (Makeshift o : with) falls(m, o, MarksTwoActs.FALLS);
            with.clear();
            digs(m, 14);
            Noise.make(m, SoundEvents.BUNDLE_REMOVE_ONE, 1, 0.7f);
            out(m);
        } else if (t >= TIRES) {
            for (Makeshift o : with) falls(m, o, MarksTwoActs.TIRED);
            with.clear();
            to(m, Now.SAT, MarksTwoActs.PLANTED);
        }
    }

    /** Over it goes, or down it sits, and it is its own again. */
    private static void falls(Makeshift m, Makeshift o, int act) {
        MarksTwoPart.drop(o);
        if (!PlayActs.play(o, act)) return;
        o.walk().halt(o);
        Held.hold(o, MarksTwoActs.LENGTHS.get(act));
        Noise.of(o, Makeshift.BELLY, SoundType::getFallSound, 0.5f, 1.1f);
    }

    private void out(Makeshift m) {
        to(m, Now.OUT, MarksTwoActs.OUT);
        digs(m, 8);
        Noise.of(m, Makeshift.BELLY, SoundType::getPlaceSound, 0.8f, 1.2f);
    }

    /** Some of the ground flies up. Only to look at: it is all still there. */
    static void digs(Makeshift m, int bits) {
        BlockPos under = m.blockPosition().below();
        BlockState b = m.level().getBlockState(under);
        if (b.isAir()) return;
        ((ServerLevel) m.level()).sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, b), m.getX(), m.getY() + 0.1, m.getZ(), bits, 0.2, 0.05, 0.2, 0.05);
        SoundType s = b.getSoundType(m.level(), under, m);
        Noise.make(m, s.getHitSound(), 0.4f * s.getVolume(), 0.8f * s.getPitch());
    }

    /** Every tick, for every makeshift. In the ground only its head can be touched, and whatever takes it up brings all of it back at once. */
    static void tick(Makeshift m) {
        boolean sunk = MarksTwoActs.planted(m.act());
        if (sunk == (m.getPose() == SUNK)) {
            if (sunk) m.setDeltaMovement(0, Math.min(0, m.getDeltaMovement().y), 0);
            return;
        }
        m.setPose(sunk ? SUNK : Pose.STANDING);
        if (!sunk && m.act() != MarksTwoActs.OUT) digs(m, 6);
    }

    @Override
    public void stop(Makeshift m) {
        super.stop(m);
        if (MarksTwoActs.planted(m.act())) m.act(0);
        now = Now.GOING;
    }
}
