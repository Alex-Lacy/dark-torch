package darktorch.garden.makeshift.game;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Plays Heads as somebody at a keyboard could, for the tests: it stands still and only looks and clicks. It sees everything a few ticks late,
 * guesses from that where the head is by now, turns no faster than a wrist, is off by a few degrees, and a click only counts if the head really is
 * under its crosshair and within its reach. It hits up and away from the body, as far as it can while the head is still under the crosshair.
 */
public final class HeadsBot {
    /** Ticks late it sees things: this, or up to so many more, afresh for each flight. */
    private static final int LATE = 6, LATER = 2;
    /** Degrees: how far out its aim is, one swing in three further, and how fast it turns. */
    private static final double OUT = 3, WRIST = 35;
    /** How far a hand reaches in survival. */
    private static final double REACH = 3;
    /** How near it lets the head come before it swings, and how much that varies. Then the ticks between one swing and the next. */
    private static final double SWINGS = 2.1, VARIES = 0.7;
    private static final int AGAIN = 4;
    /** Where it tries to send it: up this many degrees, and this far to one side of the body or the other. */
    private static final double UP = 28, ASIDE = 16;

    private record Seen(@Nullable HeadFlight head, boolean coming, int flight, Vec3 body) {}

    final ServerPlayer p;
    final Makeshift m;
    private final Random random;
    private final Deque<Seen> seen = new ArrayDeque<>();
    /** The flight it is watching, and the last it hit back, which it needn't be told of. */
    private int late = LATE, flight = -1, answered = -1, wait;
    private double yawOut, pitchOut, swings, side = 1;
    int swung, hit;

    HeadsBot(ServerPlayer p, Makeshift m, long seed) {
        this.p = p;
        this.m = m;
        random = new Random(seed);
    }

    public static HeadsBot of(ServerPlayer p, Makeshift m, long seed) {
        return new HeadsBot(p, m, seed);
    }

    private void newAim() {
        yawOut = random.nextGaussian() * OUT;
        pitchOut = random.nextGaussian() * OUT;
        swings = SWINGS + random.nextDouble() * VARIES;
    }

    int points() {
        Record r = Records.of(m);
        return r.headsWon + r.headsLost;
    }

    /** Once a tick. */
    public void tick() {
        ThrownHead h = Heads.of(m);
        seen.addFirst(h == null ? new Seen(null, false, -1, m.position()) : new Seen(h.ahead(), h.doing() == ThrownHead.FLYING && h.last == null, flight(h), m.position()));
        while (seen.size() > LATE + LATER + 1) seen.removeLast();
        Seen s = seen.stream().skip(Math.min(late, seen.size() - 1)).findFirst().orElseThrow();
        Vec3 eye = p.getEyePosition();
        wait--;
        if (!s.coming || h == null || s.flight == answered) {
            turn(angles(m.getEyePosition().subtract(eye)));
            return;
        }
        if (s.flight != flight) {
            flight = s.flight;
            late = LATE + random.nextInt(LATER + 1);
            wait = 0;
            newAim();
            side = random.nextBoolean() ? 1 : -1;
        }
        // Where it will have got to by now.
        HeadFlight f = s.head.copy();
        for (int i = 0; i < late; i++) f.step();
        Vec3 head = f.at.add(0, h.getBbHeight() / 2, 0);
        Vec3 to = head.subtract(eye);
        double far = to.length();
        double[] at = angles(to), want = angles(s.body.subtract(eye).multiply(1, 0, 1));
        want[0] += side * ASIDE;
        want[1] = -UP;
        double room = Math.toDegrees(Math.atan((h.getBbWidth() / 2 + h.getPickRadius()) / Math.max(0.5, far))) * 0.8;
        at[0] += Math.clamp(Mth.wrapDegrees(want[0] - at[0]), -room, room) + yawOut;
        at[1] = Math.clamp(at[1] + Math.clamp(want[1] - at[1], -room, room) + pitchOut, -90, 90);
        turn(at);
        if (far > swings || wait > 0) return;
        wait = AGAIN;
        click(h);
        newAim();
    }

    private static int flight(ThrownHead h) {
        return h.getId() * 1000 + h.throwsSoFar();
    }

    private void click(ThrownHead h) {
        swung++;
        Vec3 eye = p.getEyePosition();
        AABB box = h.getBoundingBox().inflate(h.getPickRadius());
        if (!h.isPickable() || h.last != null || !box.contains(eye) && box.clip(eye, eye.add(p.getLookAngle().scale(REACH))).isEmpty()) return;
        hit++;
        answered = flight(h);
        p.attack(h);
    }

    /** Which way that is, as a player looks: yaw, pitch. */
    private static double[] angles(Vec3 way) {
        return new double[] {Math.toDegrees(Math.atan2(-way.x, way.z)), Math.toDegrees(-Math.atan2(way.y, way.horizontalDistance()))};
    }

    private void turn(double[] to) {
        p.setYRot((float) (p.getYRot() + Math.clamp(Mth.wrapDegrees(to[0] - p.getYRot()), -WRIST, WRIST)));
        p.setXRot((float) (p.getXRot() + Math.clamp(to[1] - p.getXRot(), -WRIST, WRIST)));
        p.setYHeadRot(p.getYRot());
    }
}
