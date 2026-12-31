package darktorch.garden.makeshift.game;

import darktorch.garden.makeshift.Knocks;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.doing.Acts;
import darktorch.garden.makeshift.play.Clasps;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Makeshifts standing on one another. The one at the bottom stands on its own feet, and the rest are put where that leaves them, every tick. It
 * leans a degree for each point of sway. Past six of them it is in trouble: whichever of them is the cause shakes, wide-eyed, while the lean grows,
 * and if nothing changes it goes over, and everyone gets up.
 */
public final class Stack {
    /** Every stack there is, on the server. Emptied when it stops. */
    public static final List<Stack> ALL = new ArrayList<>();

    /** Tonight's most. */
    public static final int MOST = 6;
    /** This many, standing this long, are a summit. */
    public static final int SUMMIT = 6, HOLDS = 200;
    /** Ticks after the last climb before it's a height worth writing down, and before they've had enough and get down. */
    private static final int STANDS = 40, ENOUGH = 1200, LONELY = 60;
    /** The summit's three steps, and its bow. */
    public static final int STEP = 16, STEPS = 3, BOW = 44;
    /** Pushed faster than this, one of them shakes the rest, by so much. */
    private static final double PUSHED = 0.1, PUSH_SHAKES = 2.5;
    /** Ticks it is seen to be in trouble before it goes over, how often that is heard, and how far over it has got by the end. */
    public static final int TROUBLE = 30;
    private static final int GROANS = 8;
    private static final float GOING = 9;
    private static final double STEP_FAR = 0.45, LEANS = 0.6;
    /** The mark of a body that has just come down: what it came down with, and when it is up again. */
    public static final String IN = "stack.in", FALLEN = "stack.fallen";
    public static final String NEXT = "climb.next";

    public final ServerLevel level;
    /** Bottom first. */
    public final List<Makeshift> members = new ArrayList<>();
    /** Whoever is on their way up, and whoever is on their way over. */
    @Nullable Makeshift climber;
    final Set<Makeshift> coming = new LinkedHashSet<>();
    @Nullable Crew crew;

    /** Ticks since the last of them got on. */
    int held;
    private int alone, parade = -1;
    private double shake;
    private int shaking;
    private @Nullable Makeshift shaker;
    /** Ticks it has been in trouble, whose fault that is, and whether it is past helping. */
    int troubled;
    @Nullable Makeshift cause;
    private boolean fails;
    /** What another stack's shoving has done to it, and which way that leans it. */
    double shoved;
    float shoves;
    private float lean;
    private boolean over;
    /** Which way it is walking, a tick. */
    Vec3 walks = Vec3.ZERO;

    Stack(Makeshift bottom) {
        level = (ServerLevel) bottom.level();
        ALL.add(this);
        add(bottom, 0);
    }

    public static @Nullable Stack of(Makeshift m) {
        return m.notes.get(IN) instanceof Stack s ? s : null;
    }

    public static boolean fallen(Makeshift m) {
        return m.notes.get(FALLEN) instanceof Fall;
    }

    record Fall(Set<Makeshift> with, long until, Vec3 way) {}

    boolean over() {
        return over;
    }

    int size() {
        return members.size();
    }

    boolean settled() {
        return !over && troubled == 0 && climber == null && held > STANDS && parade < 0;
    }

    List<StackRules.Built> built() {
        return members.stream().map(StackRules.Built::of).toList();
    }

    /** How much it sways, all told. */
    public double sway() {
        return StackRules.sway(built()) + (shaking > 0 ? shake : 0) + shoved;
    }

    void shake(double by, int ticks, Makeshift who) {
        if (shaking <= 0 || by > shake) shaker = who;
        shake = shaking > 0 ? Math.max(shake, by) : by;
        shaking = Math.max(shaking, ticks);
    }

    // ---- Trouble ----

    /** This one can't hold: once it has been seen that it can't, down they come. */
    void fails(Makeshift who) {
        fails = true;
        if (troubled == 0) cause = who;
    }

    /** Whichever adds most to the sway. Where only a shove from outside does, the one that carries the rest. */
    private Makeshift culprit() {
        double[] each = StackRules.strains(built());
        int worst = 0;
        for (int i = 0; i < each.length; i++) {
            if (shaking > 0 && members.get(i) == shaker) each[i] += shake;
            if (each[i] > each[worst]) worst = i;
        }
        return members.get(worst);
    }

    /** One tick of trouble, or of getting over it. True when it is time to fall. */
    private boolean trouble(boolean gives) {
        if (!gives) {
            troubled = Math.max(0, troubled - 2);
            if (troubled == 0 && cause != null) {
                if (cause.act() == GameActs.TROUBLED) cause.act(GameActs.STACKED);
                cause = null;
            }
            return false;
        }
        if (cause == null || !members.contains(cause)) cause = culprit();
        if (cause.act() != GameActs.TROUBLED) cause.act(GameActs.TROUBLED);
        if (troubled % GROANS == 0) sound(cause, SoundKind.HITS, 0.6f + 0.02f * troubled);
        return ++troubled > TROUBLE;
    }

    // ---- Getting on and off ----

    /** Puts one in at that height, and whoever was there goes up. */
    void add(Makeshift m, int at) {
        members.add(at, m);
        coming.remove(m);
        m.notes.put(IN, this);
        m.walk().halt(m);
        m.act(GameActs.STACKED);
        held = 0;
        if (crew == null && size() > 1) {
            if (at > 0) Clasps.touched(m, members.get(at - 1));
            if (at < size() - 1) Clasps.touched(m, members.get(at + 1));
        }
    }

    private static void loose(Makeshift m) {
        m.notes.remove(IN);
        m.setNoGravity(false);
        m.setXRot(0);
        m.fallDistance = 0;
        if (m.act() >= GameActs.STACKED && m.act() <= GameActs.TROUBLED) m.act(Acts.NONE);
    }

    /** They've had enough: each hops down on its own side. */
    void apart() {
        if (over) return;
        over = true;
        long now = level.getGameTime();
        for (int i = 0; i < size(); i++) {
            Makeshift m = members.get(i);
            loose(m);
            m.notes.put(NEXT, now + 600 + i * 40L);
            if (i == 0) continue;
            Vec3 off = Vec3.directionFromRotation(0, m.getYRot() + i * 137).scale(0.16);
            m.setDeltaMovement(off.x, 0.2, off.z);
            m.act(GameActs.CHEER);
        }
        letGo();
    }

    private void letGo() {
        if (climber != null) {
            Vec3 way = heading().scale(0.1);
            loose(climber);
            climber.setDeltaMovement(way.x, 0.1, way.z);
            climber = null;
        }
        coming.clear();
    }

    /** Over it goes. Nobody is hurt, and everybody gets up. */
    public void topple() {
        if (over) return;
        over = true;
        long now = level.getGameTime();
        Vec3 way = heading().scale(lean < 0 ? -1 : 1);
        Set<Makeshift> with = new HashSet<>(members);
        if (climber != null) with.add(climber);
        letGo();
        for (int i = 0; i < size(); i++) {
            Makeshift m = members.get(i);
            loose(m);
            m.notes.put(NEXT, now + 160 + i * 20L);
            sound(m, SoundKind.FALLS, 1);
            if (i == 0) {
                m.act(GameActs.CHEER);
                continue;
            }
            double speed = 0.05 + 0.035 * i;
            Vec3 side = new Vec3(-way.z, 0, way.x).scale((i % 2 == 0 ? 1 : -1) * 0.035);
            m.setDeltaMovement(way.x * speed + side.x, 0.12, way.z * speed + side.z);
            m.notes.put(FALLEN, new Fall(with, now + GameActs.TUMBLES, way));
            m.act(GameActs.TUMBLE);
        }
    }

    private Vec3 heading() {
        return Vec3.directionFromRotation(0, members.isEmpty() ? 0 : members.getFirst().getYRot());
    }

    // ---- Standing ----

    /** Pixels: as it is drawn, how tall its head is, each block below that, and its feet. */
    private static final int HEAD_TALL = 8, EACH_TALL = 6, STUBS = 2;

    public static double tall(Makeshift m) {
        double px = STUBS;
        for (int i = 0; i < 3; i++) if (m.block(i) != null) px += i == Makeshift.HEAD ? HEAD_TALL : EACH_TALL;
        return px / 16;
    }

    /** Where someone standing on this one would have their feet. */
    Vec3 on(int i) {
        Vec3 at = members.getFirst().position(), way = heading();
        for (int k = 0; k <= i && k < size(); k++) {
            double a = Math.toRadians(leans(k));
            at = at.add(way.scale(Math.sin(a) * tall(members.get(k)))).add(0, Math.cos(a) * tall(members.get(k)), 0);
        }
        return at;
    }

    /** A bow bends more the higher up it is. A sway takes the whole of it over like a pole. */
    private float leans(int i) {
        return parade >= STEP * STEPS ? lean * (i + 1) / size() * 1.4f : lean;
    }

    void tick() {
        if (over) return;
        for (int i = size() - 1; i >= 0; i--) {
            Makeshift m = members.get(i);
            if (!m.isRemoved() && !m.headOut()) continue;
            if (i == 0 && size() > 1) {
                members.remove(0);
                topple();
                return;
            }
            members.remove(i);
            if (!m.isRemoved()) loose(m);
        }
        if (members.isEmpty()) {
            over = true;
            letGo();
            return;
        }
        if (climber != null && (climber.isRemoved() || climber.notes.get(Climb.ON) != this)) climber = null;
        coming.removeIf(m -> m.isRemoved() || m.notes.get(Climb.ON) != this);
        held++;
        if (shaking > 0) shaking--;
        if (size() == 1 && crew == null) {
            alone = coming.isEmpty() && climber == null ? alone + 1 : 0;
            if (alone > LONELY) {
                over = true;
                loose(members.getFirst());
                return;
            }
        }
        if (climber != null) held = 0;
        double sway = sway();
        // Shoved, it leans away; and it leans in to shove.
        float to = parade >= STEP * STEPS ? 0 : (float) (Math.min(sway, 12) * (shoved > 0 ? -1 : 1)) + shoves;
        boolean gives = fails || sway > StackRules.TOPPLES;
        // Going, it goes on the way it leans, a degree at a time.
        if (gives) to = (lean < 0 || shoved > 0 ? -1 : 1) * Math.max(Math.abs(lean), GOING * troubled / TROUBLE);
        lean += Math.clamp(to - lean, -(float) LEANS, (float) LEANS);
        if (trouble(gives)) {
            topple();
            return;
        }
        if (held == STANDS && size() > 1) written();
        if (crew == null) summit();
        if (over) return;
        stand();
        if (crew == null && held > ENOUGH) apart();
    }

    /** Six that have stood ten seconds take three steps as one and bow, and keep a star for it. */
    private void summit() {
        if (parade < 0) {
            if (size() < SUMMIT || held != HOLDS) return;
            parade = 0;
            for (Makeshift m : members) {
                if (Crew.member(m)) continue;
                Record r = Records.of(m);
                r.star = true;
                r.changed();
            }
        }
        if (parade < STEP * STEPS) {
            walks = heading().scale(STEP_FAR / STEP);
            if (parade % STEP == STEP - 1) for (Makeshift m : members) sound(m, SoundKind.STEPS, 1);
        } else {
            walks = Vec3.ZERO;
            int b = parade - STEP * STEPS;
            if (b == BOW / 2) for (Makeshift m : members) {
                m.star(true);
                level.sendParticles(ParticleTypes.WAX_OFF, m.getX(), m.getY() + 1.1, m.getZ(), 4, 0.25, 0.1, 0.25, 0.2);
            }
            if (b == BOW / 2) level.playSound(null, members.getLast().blockPosition(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.NEUTRAL, 1.2f, 1);
            lean = 24 * Mth.sin(Mth.PI * Math.min(1, b / (float) BOW));
            if (b >= BOW) {
                parade = -1;
                held = HOLDS + 1;
                return;
            }
        }
        parade++;
    }

    /** Parading or bowing. */
    boolean parading() {
        return parade >= 0;
    }

    private void written() {
        for (Makeshift m : members) {
            if (Crew.member(m)) continue;
            Record r = Records.of(m);
            if (size() > r.tallestStack) {
                r.tallestStack = size();
                r.changed();
            }
            if (m.owner == null) continue;
            Records.Finds f = Records.finds(level, m.owner);
            if (size() > f.tallestStack) {
                f.tallestStack = size();
                f.changed();
            }
        }
    }

    /** Everyone where they belong. */
    private void stand() {
        Makeshift bottom = members.getFirst();
        // A knock moves none of them off their feet, but they all feel it.
        for (Makeshift m : members) if (m.getDeltaMovement().horizontalDistance() > PUSHED && held > 2) shake(PUSH_SHAKES, 40, m);
        bottom.getNavigation().stop();
        bottom.setDeltaMovement(walks.x, bottom.getDeltaMovement().y, walks.z);
        if (bottom.act() == Acts.NONE) bottom.act(GameActs.STACKED);
        float yaw = bottom.getYRot();
        bottom.yBodyRot = bottom.yHeadRot = yaw;
        bottom.setXRot(leans(0));
        for (int i = 1; i < size(); i++) {
            Makeshift m = members.get(i);
            Vec3 at = on(i - 1);
            // Someone let in below lifts the rest, not in one go.
            Vec3 from = m.position();
            double up = at.y - from.y;
            m.setPos(at.x, Math.abs(up) > 0.3 && Math.abs(up) < 3 ? from.y + up * 0.35 : at.y, at.z);
            m.setNoGravity(true);
            m.setDeltaMovement(Vec3.ZERO);
            m.getNavigation().stop();
            m.setOnGround(true);
            m.fallDistance = 0;
            m.setYRot(yaw);
            m.yBodyRot = m.yHeadRot = yaw;
            m.setXRot(leans(i));
            if (m.act() == Acts.NONE) m.act(GameActs.STACKED);
        }
    }

    // ---- What a belly does to one who steps on it ----

    /** Whether one holds on to the other. */
    public static boolean friends(Makeshift a, Makeshift b) {
        if (Crew.member(a) || Crew.member(b) || a.record == null || b.record == null) return false;
        return Records.grips(a, b);
    }

    enum SoundKind { FALLS, STEPS, HITS }

    public static void sound(Makeshift m, SoundKind kind, float pitch) {
        BlockState b = m.block(kind == SoundKind.STEPS ? Makeshift.FEET : Makeshift.BELLY);
        if (b == null) return;
        SoundEvent s = switch (kind) {
            case FALLS -> b.getSoundType().getFallSound();
            case STEPS -> b.getSoundType().getStepSound();
            case HITS -> b.getSoundType().getHitSound();
        };
        m.level().playSound(null, m.getX(), m.getY() + 0.5, m.getZ(), s, SoundSource.NEUTRAL, 0.9f, pitch);
    }

    void sneeze(Makeshift m) {
        m.act(GameActs.SNEEZE);
        shake(2, 40, m);
        BlockState b = m.block(Makeshift.BELLY);
        if (b != null) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, b), m.getX(), m.getY() + 0.7, m.getZ(), 14, 0.3, 0.15, 0.3, 0.08);
        level.playSound(null, m.getX(), m.getY() + 0.6, m.getZ(), SoundEvents.PANDA_SNEEZE, SoundSource.NEUTRAL, 0.6f, 1.5f);
    }

    /** One that has come down: it lies a moment, then it is up. What it comes down on, if that wasn't falling too, is knocked. */
    public static void falling(Makeshift m, Fall f, long now) {
        boolean landed = m.notes.containsKey("stack.landed");
        if (m.onGround() && !landed && now > f.until - GameActs.TUMBLES + 2) {
            m.notes.put("stack.landed", true);
            sound(m, SoundKind.FALLS, 0.8f);
            for (Makeshift o : m.level().getEntitiesOfClass(Makeshift.class, m.getBoundingBox().inflate(0.5), o -> !f.with.contains(o) && !o.isRemoved()))
                Knocks.knock(o, f.way, StackRules.Built.of(m).weight() / 3f, m);
        }
        if (m.onGround()) {
            Vec3 v = m.getDeltaMovement();
            m.setDeltaMovement(v.x * 0.6, v.y, v.z * 0.6);
        }
        m.fallDistance = 0;
        if (now < f.until) return;
        m.notes.remove(FALLEN);
        m.notes.remove("stack.landed");
        if (m.act() == GameActs.TUMBLE) m.act(Acts.NONE);
    }

    // ---- All of them ----

    public static void tick(ServerLevel level) {
        for (Stack s : List.copyOf(ALL)) if (s.level == level) {
            s.tick();
            if (s.over) ALL.remove(s);
        }
    }
}
