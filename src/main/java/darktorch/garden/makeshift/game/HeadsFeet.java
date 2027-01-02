package darktorch.garden.makeshift.game;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssWeather;
import darktorch.abyss.Slabs;
import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** How a makeshift runs in a game of Heads, by its feet, and what it can reach. One for each body that is running. */
final class HeadsFeet {
    /** Ice and wrath: what each keeps of the way it was going each tick, and how hard it pushes the way it wants to. */
    private static final double ICE_KEEPS = 0.88, ICE_PUSHES = 0.08, WRATH_KEEPS = 0.72, WRATH_PUSHES = 0.15;
    /** Glass stands for the last of each of these many ticks, and paper too. */
    private static final int GLASS_ROUND = 20, GLASS_RUNS = 12, PAPER_ROUND = 12, PAPER_RUNS = 6;
    /** Slime's hops, straight up, in blocks a tick: six ticks from one to the next. */
    private static final double HOPS = 0.21;
    /** Stars: degrees they can change course by in a tick, how much slower they go the wrong way, and ticks they can go with nothing under them. */
    private static final float TURNS = 12;
    private static final double WRONG_WAY = 0.2;
    private static final int GLIDES = 20;
    /** Mercy: what it keeps each tick as it stops, which takes it four pixels on, and how far off it must be to set out again. */
    private static final double SLOSHES = 0.51, SETS_OUT = 0.35;
    /** Dream: one time in this many it goes this far wide first, for at most this long. */
    private static final int WANDERS = 4, WANDERS_FOR = 9;
    private static final double WIDE = 1;
    /** How far from where it began each will run. */
    private static final double LEASH = 7, LAUREL_LEASH = 9;
    /** How far to the side it can be and still take a head on its neck, how low, and how high without leaving the ground. */
    private static final double UNDER = 0.8, LEANS_OUT = 1.1, LOW = 0.3, LOOSE_LOW = 0.1;
    static final double REACHES = 1.35;
    /** Going up for a high one: how hard, and how many ticks slime thinks about it first. */
    static final double LEAPS = 0.46;
    private static final int SLIME_LATE = 3;

    /** Which way it is going, for feet that can't stop. */
    private Vec3 going = Vec3.ZERO;
    private int ran, since, aloft, leaping;
    private boolean stopping;
    private double wide;

    /** Blocks a tick its feet can run when they must. Metal hardly can, so it stands and makes you place your shots, and so does night. */
    static double runs(Family feet) {
        return switch (feet) {
            case WOOL, MERCY -> 0.24;
            case DARK -> 0.25;
            case ICE, GLASS -> 0.34;
            case HAY, SLIME -> 0.17;
            case WOOD, STONE, GILT, ASH, DREAM, KINGDOM -> 0.18;
            case METAL -> 0.07;
            case LOOSE -> 0.15;
            case STAR -> 0.20;
            case NIGHT -> 0.12;
            case WRATH -> 0.30;
            case LAUREL -> 0.26;
            case PAPER -> 0.36;
        };
    }

    /** How far to the side of it a head can come down and still be taken. Metal, which won't get to it, leans out for it. */
    static double under(Makeshift m) {
        return m.family(Makeshift.FEET) == Family.METAL ? LEANS_OUT : UNDER;
    }

    /** How far off the ground it must still be. Loose feet heap up under it. */
    static double low(Makeshift m) {
        return m.family(Makeshift.FEET) == Family.LOOSE ? LOOSE_LOW : LOW;
    }

    static double leash(Makeshift m) {
        return m.family(Makeshift.FEET) == Family.LAUREL ? LAUREL_LEASH : LEASH;
    }

    void stands() {
        going = Vec3.ZERO;
        stopping = false;
    }

    /** A head has been hit, and it is going after it. */
    void sets(Makeshift m) {
        since = leaping = 0;
        wide = m.family(Makeshift.FEET) == Family.DREAM && m.getRandom().nextInt(WANDERS) == 0 ? m.getRandom().nextBoolean() ? WIDE : -WIDE : 0;
    }

    /** Whether it goes up for a high one now: wool at once, and slime once it has thought about it. {@code off} and {@code up} are from it to the head. */
    boolean leaps(Makeshift m, double off, double up) {
        Family feet = m.family(Makeshift.FEET);
        boolean high = off < 1.4 && up > 1.6 && up < 3.2;
        if (feet == Family.WOOL) return high && m.onGround();
        if (feet != Family.SLIME) return false;
        if (leaping > 0 ? ++leaping > SLIME_LATE && m.onGround() : high) {
            if (leaping == 0) leaping = 1;
            else {
                leaping = 0;
                return off < 1.4 && up > 1;
            }
        }
        return false;
    }

    /** One tick of running, headless, by its own feet. */
    void run(Makeshift m, Vec3 to, double hard) {
        Family feet = m.family(Makeshift.FEET);
        ran++;
        since++;
        if (wide != 0) to = aside(m, to);
        Vec3 way = to.subtract(m.position()).multiply(1, 0, 1), v = m.getDeltaMovement();
        double far = way.length(), most = runs(feet) * hard;
        Vec3 straight = far < 0.08 ? Vec3.ZERO : way.normalize().scale(Math.min(most, far));
        double y = v.y;
        switch (feet) {
            case ICE -> slide(m, way, far, most, ICE_KEEPS, ICE_PUSHES * hard);
            case WRATH -> slide(m, way, far, most, WRATH_KEEPS, WRATH_PUSHES * hard);
            case GLASS -> going = ran % GLASS_ROUND >= GLASS_RUNS ? Vec3.ZERO : straight;
            case PAPER -> going = ran % PAPER_ROUND >= PAPER_RUNS ? Vec3.ZERO : straight;
            case NIGHT -> going = rainedOn(m) ? Vec3.ZERO : straight;
            case MERCY -> {
                stopping = stopping ? far < SETS_OUT : far < most;
                going = stopping ? going.scale(SLOSHES) : way.normalize().scale(most);
            }
            case STAR -> {
                if (far < 0.3) going = Vec3.ZERO;
                else {
                    // From a standstill it can go any way. Once it is going it can only come round.
                    float want = course(way), on = going.lengthSqr() < 1e-6 ? want : Mth.approachDegrees(course(going), want, TURNS);
                    going = Vec3.directionFromRotation(0, on).scale(Math.min(most * Math.max(WRONG_WAY, Mth.cos((want - on) * Mth.DEG_TO_RAD)), far));
                    // Over nothing, it goes on as it was.
                    boolean over = overNothing(m, Vec3.ZERO) || overNothing(m, going);
                    aloft = over ? aloft + 1 : 0;
                    if (over && aloft < GLIDES && v.y <= 0) y = 0;
                }
            }
            case SLIME -> {
                going = straight;
                if (m.onGround() && far > 0.4) y = HOPS;
            }
            default -> going = straight;
        }
        if (going.lengthSqr() > 1e-5) Heads.look(m, m.position().add(going.normalize()), 45);
        // Up a step it would have climbed, had it seen it.
        if (m.horizontalCollision && m.onGround() && m.walk().climbs >= 1 && going.lengthSqr() > 1e-4) y = 0.42;
        m.setDeltaMovement(going.x, y, going.z);
    }

    private static boolean overNothing(Makeshift m, Vec3 on) {
        return m.level().noCollision(m, m.getBoundingBox().move(on.x, -0.5, on.z));
    }

    private static float course(Vec3 way) {
        return (float) Math.toDegrees(Math.atan2(-way.x, way.z));
    }

    /** It pushes the way it wants to go, and goes the way it was going. */
    private void slide(Makeshift m, Vec3 way, double far, double most, double keeps, double pushes) {
        going = going.scale(keeps).add(far < 0.05 ? Vec3.ZERO : way.normalize().scale(pushes));
        if (going.length() > most) going = going.normalize().scale(most);
        if (m.horizontalCollision) going = going.scale(0.3);
        if (far < 0.4 && going.length() < 0.06) going = Vec3.ZERO;
    }

    /** To one side of where it should be, and once it is there, or has gone on long enough, where it should. */
    private Vec3 aside(Makeshift m, Vec3 to) {
        Vec3 way = to.subtract(m.position()).multiply(1, 0, 1), beside = to.add(HeadFlight.aside(way, wide));
        if (since <= WANDERS_FOR && way.length() > 0.5 && beside.subtract(m.position()).horizontalDistance() > 0.3) return beside;
        wide = 0;
        return to;
    }

    /** Whether rain is falling on it: the sky's, or in the Abyss the storm's or the drizzle's. */
    static boolean rainedOn(Makeshift m) {
        if (m.level().dimension() != Abyss.LEVEL) return m.level().isRainingAt(BlockPos.containing(m.position()).above());
        AbyssMap map = AbyssLight.map(m.level());
        if (map == null) return false;
        Vec3 v = Slabs.virtual(m.position());
        AbyssWeather.Rain rain = AbyssWeather.on(map, m.level().getGameTime(), v.x, m.getY() + 1, v.z);
        return rain == AbyssWeather.Rain.DRIZZLE || rain == AbyssWeather.Rain.DOWNPOUR;
    }
}
