package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.Noise;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.walk.Held;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A night belly saves every knock it is given, and its head rises a little for each. A pat lets them all go as one, the way it was facing. What
 * has been saved is on the body only, and is gone when that is.
 */
public final class NightStore {
    private NightStore() {}

    public static final float MOST = 12;
    /** How far its head rises, in pixels. */
    public static final int HIGHEST = 3;
    /** Ticks after a pat that it lets go, and how far off it still finds somebody. */
    public static final int NODS = 8;
    private static final double REACH = 3;
    private static final String STORE = "night store", GOES = "night lets go", FACED = "night faced";

    private record Store(float strength, int knocks, int flags) {}

    /** A knock about to be let go: when, and which way. */
    private record Goes(long at, float yaw) {}

    public static float stored(Makeshift m) {
        return m.notes.get(STORE) instanceof Store s ? s.strength : 0;
    }

    /** What the knocks it has saved had been through. */
    static int flags(Makeshift m) {
        return m.notes.get(STORE) instanceof Store s ? s.flags : 0;
    }

    public static void knocked(Makeshift m, Vec3 way, float strength, @Nullable Makeshift hitter) {
        keep(m, strength, FamiliesOneFlags.of(m, hitter, way));
    }

    static void keep(Makeshift m, float strength, int flags) {
        Store s = m.notes.get(STORE) instanceof Store had ? had : new Store(0, 0, 0);
        s = new Store(Math.min(MOST, s.strength + strength), s.knocks + 1, s.flags | flags);
        m.notes.put(STORE, s);
        FamiliesOneSent.risen(m, Math.min(HIGHEST, s.knocks));
        Noise.sing(m, 2 + 3 * Math.min(HIGHEST, s.knocks), 0.6f);
    }

    /** The hand that pats it turns it round first. It goes the way it was looking before that. */
    static void patted(Makeshift m) {
        if (stored(m) <= 0 || m.notes.containsKey(GOES)) return;
        float yaw = m.notes.get(FACED) instanceof Float f ? f : m.yBodyRot;
        m.notes.put(GOES, new Goes(m.level().getGameTime() + NODS, yaw));
        Knocked.turn(m, Vec3.directionFromRotation(0, yaw));
        m.walk().halt(m);
        Held.hold(m, 26);
        PlayActs.play(m, FamiliesOne.LETS_GO);
    }

    static void tick(Makeshift m) {
        if (m.family(Makeshift.BELLY) != Family.NIGHT) {
            m.notes.remove(STORE);
            m.notes.remove(GOES);
            FamiliesOneSent.risen(m, 0);
            return;
        }
        if (m.notes.get(GOES) instanceof Goes g) {
            if (m.level().getGameTime() >= g.at) {
                m.notes.remove(GOES);
                lets(m, Vec3.directionFromRotation(0, g.yaw));
            }
            return;
        }
        m.notes.put(FACED, m.yBodyRot);
    }

    private static void lets(Makeshift m, Vec3 way) {
        if (!(m.notes.remove(STORE) instanceof Store s)) return;
        FamiliesOneSent.risen(m, 0);
        Noise.of(m, Makeshift.BELLY, SoundType::getBreakSound, 1, 0.6f);
        ((ServerLevel) m.level()).sendParticles(ParticleTypes.POOF, m.getX() + way.x * 0.5, m.getY() + 0.6, m.getZ() + way.z * 0.5, 4 + (int) s.strength, 0.1, 0.1, 0.1, 0.04);
        FamiliesOneFlags.give(m, s.flags);
        Makeshift next = FamiliesOneKnocks.ahead(m, way, REACH);
        if (next == null) return;
        FamiliesOneFlags.give(next, s.flags);
        Knocked.knock(next, way, s.strength, m);
    }
}
