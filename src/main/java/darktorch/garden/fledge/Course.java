package darktorch.garden.fledge;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A whole way that a bird goes, sent once when it sets off. Everybody works out for themselves where on it the bird is, from the game time it began, so that a
 * dive is as smooth as the screen it's on.
 *
 * @param start the game time it began
 * @param ticks how long it is
 * @param every ticks between one point and the next
 * @param beats what it does on the way, if that changes; empty if it's all one thing
 * @param aim who it comes down to, or null
 */
public record Course(long start, int ticks, int every, List<Vec3> points, List<Beat> beats, @Nullable Aim aim) {
    /** From this tick on it does this. */
    record Beat(int tick, Act act) {}

    /**
     * Whose fist a bird comes to.
     *
     * @param at where that fist was when it set off. It follows the fist from there
     * @param opens the tick its wings snap wide, which is when a press begins to be right
     * @param closes the tick from which a press is too late
     * @param catchable it would land. One that only flies past somebody never opens its wings
     */
    public record Aim(UUID who, Vec3 at, int opens, int closes, Manoeuvre how, boolean catchable) {}

    /** Where something is so far (0 to 1) along a way. */
    interface Path {
        Vec3 at(double t);
    }

    static Course of(long start, int ticks, Path path, List<Beat> beats, @Nullable Aim aim) {
        int every = ticks <= FINE ? 1 : 2;
        List<Vec3> points = new ArrayList<>();
        for (int t = 0; ; t += every) {
            points.add(path.at(Math.min(1, (double) t / ticks)));
            if (t >= ticks) break;
        }
        return new Course(start, ticks, every, points, beats, aim);
    }

    /** Ways no longer than this are sent tick by tick, and longer ones every other tick. */
    private static final int FINE = 100;

    public Vec3 at(double tick) {
        tick = Math.clamp(tick, 0, ticks);
        int i = Math.min((int) (tick / every), points.size() - 2);
        if (i < 0) return points.getFirst();
        double from = i * every, to = Math.min(ticks, from + every);
        return between(point(i - 1), points.get(i), points.get(i + 1), point(i + 2), (tick - from) / (to - from));
    }

    private Vec3 point(int i) {
        return points.get(Math.clamp(i, 0, points.size() - 1));
    }

    /** A smooth curve through b and c. */
    static Vec3 between(Vec3 a, Vec3 b, Vec3 c, Vec3 d, double t) {
        double t2 = t * t, t3 = t2 * t;
        return a.scale(-0.5 * t3 + t2 - 0.5 * t).add(b.scale(1.5 * t3 - 2.5 * t2 + 1)).add(c.scale(-1.5 * t3 + 2 * t2 + 0.5 * t)).add(d.scale(0.5 * t3 - 0.5 * t2));
    }

    /** What it's doing by now, or null if that's one thing all the way. */
    @Nullable Beat beat(double tick) {
        Beat now = null;
        for (Beat b : beats) if (now == null || b.tick <= tick) now = b;
        return now;
    }

    /** The tick its wings snap wide on the way, or would if whoever it comes to could catch it; or 0 if it isn't that kind of way. */
    int opens() {
        if (aim != null && aim.opens > 0) return aim.opens;
        for (Beat b : beats) if (b.act == Act.FLARE) return b.tick;
        return 0;
    }

    static final StreamCodec<RegistryFriendlyByteBuf, Course> CODEC = StreamCodec.of((buf, c) -> {
        buf.writeVarLong(c.start);
        buf.writeVarInt(c.ticks);
        buf.writeVarInt(c.every);
        Vec3 first = c.points.getFirst();
        Vec3.STREAM_CODEC.encode(buf, first);
        buf.writeVarInt(c.points.size());
        for (Vec3 p : c.points) {
            buf.writeFloat((float) (p.x - first.x));
            buf.writeFloat((float) (p.y - first.y));
            buf.writeFloat((float) (p.z - first.z));
        }
        buf.writeVarInt(c.beats.size());
        for (Beat b : c.beats) {
            buf.writeVarInt(b.tick);
            buf.writeVarInt(b.act.ordinal());
        }
        buf.writeBoolean(c.aim != null);
        if (c.aim == null) return;
        UUIDUtil.STREAM_CODEC.encode(buf, c.aim.who);
        Vec3.STREAM_CODEC.encode(buf, c.aim.at);
        buf.writeVarInt(c.aim.opens);
        buf.writeVarInt(c.aim.closes);
        buf.writeVarInt(c.aim.how.ordinal());
        buf.writeBoolean(c.aim.catchable);
    }, buf -> {
        long start = buf.readVarLong();
        int ticks = buf.readVarInt(), every = buf.readVarInt();
        Vec3 first = Vec3.STREAM_CODEC.decode(buf);
        int n = buf.readVarInt();
        List<Vec3> points = new ArrayList<>();
        for (int i = 0; i < n; i++) points.add(first.add(buf.readFloat(), buf.readFloat(), buf.readFloat()));
        int m = buf.readVarInt();
        List<Beat> beats = new ArrayList<>();
        for (int i = 0; i < m; i++) beats.add(new Beat(buf.readVarInt(), Named.at(Act.values(), buf.readVarInt())));
        Aim aim = buf.readBoolean() ? new Aim(UUIDUtil.STREAM_CODEC.decode(buf), Vec3.STREAM_CODEC.decode(buf), buf.readVarInt(), buf.readVarInt(), Named.at(Manoeuvre.values(), buf.readVarInt()), buf.readBoolean()) : null;
        return new Course(start, ticks, every, points, beats, aim);
    });
}
