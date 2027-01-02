package darktorch.fight;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * The line something long has gone along, and will: a place to every block, and which way is off the rock there. Only its head is moved, by
 * how far along it is. The rest lies wherever the head has been. Both sides keep one, so that nothing of the body has to be sent.
 */
public final class Track {
    /** A place on the face of the rock, and the way out of it. */
    public record At(Vec3 pos, Vec3 up) {}

    private final ArrayList<At> line = new ArrayList<>();
    private int first;

    public int first() {
        return first;
    }

    /** One past the last there is. */
    public int end() {
        return first + line.size();
    }

    public boolean isEmpty() {
        return line.isEmpty();
    }

    /** What's from here on is this, whatever it was. */
    public void put(int from, List<At> more) {
        if (line.isEmpty() || from < first || from > end()) {
            line.clear();
            first = from;
        }
        while (end() > from) line.removeLast();
        line.addAll(more);
    }

    /** Forgets what's further back than this. */
    public void forget(int before) {
        int n = Math.min(before - first, line.size() - 1);
        if (n < 64) return;
        line.subList(0, n).clear();
        first += n;
    }

    public List<At> from(int k) {
        return List.copyOf(line.subList(Math.clamp(k - first, 0, line.size()), line.size()));
    }

    public At point(int k) {
        return line.get(Math.clamp(k - first, 0, line.size() - 1));
    }

    public At at(double s) {
        int k = Mth.floor(s);
        double f = s - k;
        At a = point(k), b = point(k + 1);
        return new At(a.pos.lerp(b.pos, f), a.up.lerp(b.up, f).normalize());
    }

    /** Which way it runs there. */
    public Vec3 way(double s) {
        Vec3 w = at(s + 1).pos.subtract(at(s - 1).pos);
        return w.lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : w.normalize();
    }

    // ---- What has left the line ----

    /**
     * A length of it that's off the rock, in the air: the front of it if {@code length} is over nothing, and the end of it if under. {@code tip}
     * is where the very end of that is when it's all the way out, from where it would be on its line; {@code out} is how far it has gone to it.
     */
    public record Loose(double length, Vec3 tip, double out) {
        public static final Loose NONE = new Loose(0, Vec3.ZERO, 0);
    }

    /** Where {@code joints} of it are, {@code gap} apart, from the head back. */
    public At[] body(double s, int joints, double gap, Loose loose) {
        At[] out = new At[joints];
        for (int k = 0; k < joints; k++) out[k] = at(s - k * gap);
        if (loose.length == 0 || loose.out <= 0) return out;
        boolean tail = loose.length < 0;
        double l = Math.abs(loose.length), from = tail ? s - (joints - 1) * gap + l : s - l, end = tail ? s - (joints - 1) * gap : s;
        At held = at(from);
        Vec3 way = way(from).scale(tail ? -1 : 1), tip = at(end).pos.add(loose.tip), to = tip.subtract(held.pos);
        double far = to.length();
        // It leaves the rock the way it lay, a little lifted, and comes straight by the end of it.
        Vec3 a = way.scale(Math.min(far, l) * 0.7).add(held.up.scale(Math.min(far, l) * 0.35)), b = to.scale(1.1);
        int fine = 32;
        Vec3[] curve = new Vec3[fine + 1];
        double[] long_ = new double[fine + 1];
        for (int k = 0; k <= fine; k++) {
            double t = k / (double) fine, t2 = t * t, t3 = t2 * t;
            curve[k] = held.pos.scale(2 * t3 - 3 * t2 + 1).add(a.scale(t3 - 2 * t2 + t)).add(tip.scale(-2 * t3 + 3 * t2)).add(b.scale(t3 - t2));
            if (k > 0) long_[k] = long_[k - 1] + curve[k].distanceTo(curve[k - 1]);
        }
        // Carried along it without a twist.
        Vec3[] ups = new Vec3[fine + 1];
        Vec3 up = held.up, was = way;
        for (int k = 0; k <= fine; k++) {
            Vec3 w = curve[Math.min(fine, k + 1)].subtract(curve[Math.max(0, k - 1)]);
            w = w.lengthSqr() < 1e-8 ? was : w.normalize();
            up = carry(up, was, w);
            was = w;
            ups[k] = up;
        }
        double w = Mth.clamp(loose.out, 0, 1);
        for (int k = 0; k < joints; k++) {
            double back = tail ? k * gap - ((joints - 1) * gap - l) : l - k * gap;
            if (back <= 0) continue;
            double at = back / l * long_[fine];
            int j = 1;
            while (j < fine && long_[j] < at) j++;
            double f = Mth.clamp((at - long_[j - 1]) / Math.max(1e-6, long_[j] - long_[j - 1]), 0, 1);
            Vec3 p = curve[j - 1].lerp(curve[j], f), u = ups[j - 1].lerp(ups[j], f);
            Vec3 upTo = out[k].up.lerp(u, w);
            out[k] = new At(out[k].pos.lerp(p, w), upTo.lengthSqr() < 1e-4 ? u : upTo.normalize());
        }
        return out;
    }

    /** The same way up, for something that has turned from going one way to going another. */
    static Vec3 carry(Vec3 up, Vec3 from, Vec3 to) {
        Vec3 axis = from.cross(to);
        double sin = axis.length(), cos = from.dot(to);
        if (sin > 1e-6) {
            axis = axis.scale(1 / sin);
            up = up.scale(cos).add(axis.cross(up).scale(sin)).add(axis.scale(axis.dot(up) * (1 - cos)));
        }
        up = up.subtract(to.scale(up.dot(to)));
        return up.lengthSqr() < 1e-6 ? new Vec3(0, 1, 0) : up.normalize();
    }

    /** Evens a rough line out to a place every block, with nothing sharp in it. Its two ends stay where they are. */
    public static List<At> even(List<At> rough, int soft) {
        List<At> out = new ArrayList<>();
        if (rough.size() < 2) return new ArrayList<>(rough);
        double left = 0;
        out.add(rough.getFirst());
        for (int k = 1; k < rough.size(); k++) {
            At a = rough.get(k - 1), b = rough.get(k);
            double l = a.pos.distanceTo(b.pos);
            while (l > 1e-9 && left + l >= 1) {
                double f = (1 - left) / l;
                a = new At(a.pos.lerp(b.pos, f), a.up.lerp(b.up, f));
                out.add(a);
                l = a.pos.distanceTo(b.pos);
                left = 0;
            }
            left += l;
        }
        List<At> even = new ArrayList<>(out.size());
        for (int k = 0; k < out.size(); k++) {
            int r = Math.min(soft, Math.min(k, out.size() - 1 - k));
            Vec3 p = Vec3.ZERO, u = Vec3.ZERO;
            double all = 0;
            for (int j = -r; j <= r; j++) {
                double w = r + 1 - Math.abs(j);
                p = p.add(out.get(k + j).pos.scale(w));
                u = u.add(out.get(k + j).up.scale(w));
                all += w;
            }
            even.add(new At(p.scale(1 / all), u.lengthSqr() < 1e-6 ? out.get(k).up : u.normalize()));
        }
        return even;
    }
}
