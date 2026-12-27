package darktorch.abyss;

import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * One thing made of loose blocks, drawn in measures of its own and then stood on an island at any size and any lean: x to its right, y up from
 * what it stands on, z towards whoever it faces (south, unturned). It can be walked through, so what somebody would lean on wants a real block in it.
 */
final class Model {
    private final Kit k;
    private final double x, y, z, size;
    private final Quaternionf turn;

    /** Where it stands (1 is the top of the ground), how far it's turned from facing south, tipped forward and leaned to its right, and how big it is. */
    Model(Kit k, double x, double y, double z, double yaw, double pitch, double roll, double size) {
        this(k, x, y, z, new Quaternionf().rotationYXZ(rad(yaw), rad(pitch), rad(-roll)), size);
    }

    private Model(Kit k, double x, double y, double z, Quaternionf turn, double size) {
        this.k = k;
        this.x = x;
        this.y = y;
        this.z = z;
        this.turn = turn;
        this.size = size;
    }

    private static float rad(double degrees) {
        return (float) Math.toRadians(degrees);
    }

    /** A part of it with measures of its own again: a wing on a shoulder, a hand on an arm. */
    Model part(double px, double py, double pz, double yaw, double pitch, double roll, double of) {
        Vector3f p = place(px, py, pz);
        return new Model(k, p.x, p.y, p.z, new Quaternionf(turn).rotateY(rad(yaw)).rotateX(rad(pitch)).rotateZ(rad(-roll)), size * of);
    }

    private Vector3f place(double px, double py, double pz) {
        return turn.transform(new Vector3f((float) (px * size), (float) (py * size), (float) (pz * size))).add((float) x, (float) y, (float) z);
    }

    /** A box by its middle and its measures. */
    Model box(double px, double py, double pz, double sx, double sy, double sz, String of) {
        return box(px, py, pz, sx, sy, sz, 0, 0, 0, of);
    }

    /** The same, turned, tipped and leaned about its own middle. */
    Model box(double px, double py, double pz, double sx, double sy, double sz, double yaw, double pitch, double roll, String of) {
        Vector3f p = place(px, py, pz);
        k.turned(p.x, p.y, p.z, of, new Quaternionf(turn).rotateY(rad(yaw)).rotateX(rad(pitch)).rotateZ(rad(-roll)), sx * size, sy * size, sz * size);
        return this;
    }

    /** A straight bar between two places. */
    Model rod(double x0, double y0, double z0, double x1, double y1, double z1, double thick, String of) {
        return blade(x0, y0, z0, x1, y1, z1, thick, thick, 0, of);
    }

    /** A flat bar between two places: how wide, how thick, and how far it's turned about its own length. */
    Model blade(double x0, double y0, double z0, double x1, double y1, double z1, double wide, double thick, double about, String of) {
        Vector3f d = new Vector3f((float) (x1 - x0), (float) (y1 - y0), (float) (z1 - z0)), p = place((x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2);
        double len = d.length();
        k.turned(p.x, p.y, p.z, of, new Quaternionf(turn).mul(new Quaternionf().rotationTo(new Vector3f(0, 1, 0), d.normalize())).rotateY(rad(about)), wide * size, len * size, thick * size);
        return this;
    }

    /** Bars through a row of places, three numbers to each, from one thickness to another. */
    Model line(double from, double to, String of, double... at) {
        int n = at.length / 3 - 1;
        for (int j = 0; j < n; j++) rod(at[j * 3], at[j * 3 + 1], at[j * 3 + 2], at[j * 3 + 3], at[j * 3 + 4], at[j * 3 + 5], from + (to - from) * (n < 2 ? 0 : j / (n - 1.0)), of);
        return this;
    }

    /** Part of a hoop that lies flat, from one angle to another (0 is to its right, 90 is towards you). */
    Model hoop(double px, double py, double pz, double r, double from, double to, int parts, double thick, double tall, String of) {
        double each = (to - from) / parts;
        for (int j = 0; j < parts; j++) {
            double a = Math.toRadians(from + each * (j + 0.5));
            box(px + Math.cos(a) * r, py, pz + Math.sin(a) * r, thick, tall, 2 * r * Math.tan(Math.toRadians(Math.abs(each)) / 2) + thick * 0.35, -Math.toDegrees(a), 0, 0, of);
        }
        return this;
    }

    /** Something round, of three boxes. */
    Model globe(double px, double py, double pz, double wide, String of) {
        for (int j = 0; j < 3; j++) box(px, py, pz, wide * (j == 0 ? 1 : 0.74), wide * (j == 1 ? 1 : 0.74), wide * (j == 2 ? 1 : 0.74), of);
        return this;
    }

    // ---- Things that more than one floor has ----

    /** A feather a measure long, standing on its quill with its flat to you, and bending to its right at the tip. */
    /** A feather a measure long, standing on its quill with its flat to you, and bending to its right at the tip. {@code parts} is how many barbs to a side. */
    static void feather(Model m, double wide, int parts, String vane, String tip, String shaft) {
        for (int j = 0; j < 6; j++) m.rod(0.16 * j * j / 36, j / 6.0, 0, 0.16 * (j + 1) * (j + 1) / 36, (j + 1) / 6.0, 0, 0.03 - 0.004 * j, shaft);
        for (int j = 0; j < parts; j++) for (int side = -1; side <= 1; side += 2) {
            // Barbs, that lean up along the shaft and close over one another; one has parted.
            double t = 0.2 + 0.78 * j / (parts - 1.0), full = Math.sin(Math.PI * Math.pow((t - 0.12) / 0.92, 0.7)), w = wide * full * (side < 0 ? 1 : 0.7), x = 0.16 * t * t, each = 0.78 / parts;
            if (side > 0 && j == parts / 3) continue;
            m.blade(x, t - each, 0, x + side * w, t - each + 0.05 + w * 0.8, 0.004 * (j % 2), each * 1.75, 0.014, 0, t > 0.8 ? tip : vane);
        }
    }

    /** A book lying open, a measure across, on its back: covers, two swells of pages, and lines on them. */
    static void openBook(Model m, String cover, String page, String ink) {
        for (int side = -1; side <= 1; side += 2) {
            m.box(side * 0.26, 0.03, 0, 0.52, 0.04, 0.72, 0, 0, side * -4, cover);
            for (int j = 0; j < 3; j++) m.box(side * (0.24 - j * 0.02), 0.075 + j * 0.03, 0, 0.46 - j * 0.05, 0.035, 0.64 - j * 0.012, 0, 0, side * (-3 + j * 4), page);
            if (ink != null) for (int j = 0; j < 5; j++) m.box(side * 0.22, 0.158, -0.22 + j * 0.1, j == 4 ? 0.16 : 0.3, 0.012, 0.028, 0, 0, side * 5, ink);
        }
        m.box(0, 0.03, 0, 0.07, 0.05, 0.72, cover);
    }

    /** One boot a measure long, its toe towards you. */
    static void boot(Model m, String leather, String sole, double tall) {
        m.box(0, 0.05, 0, 0.36, 0.1, 1, sole).box(0, 0.2, 0.18, 0.34, 0.22, 0.6, leather).box(0, 0.17, 0.42, 0.38, 0.17, 0.22, leather).box(0, 0.1 + tall / 2, -0.26, 0.34, tall, 0.42, leather).box(0, 0.08 + tall, -0.26, 0.4, 0.1, 0.48, sole)
                .box(0, 0.14, -0.4, 0.37, 0.18, 0.24, sole);
        for (int j = 0; j < 3; j++) m.box(0, 0.32 + j * 0.1, 0.0 - j * 0.04, 0.24, 0.03, 0.05, 0, 25, j % 2 * 24 - 12, sole);
    }

    /** Somebody in a robe on their knees, a measure from the ground to the top of the head, with hands together. {@code head} is null for none. */
    static void kneeling(Model m, double bow, String robe, String skin, String hood) {
        m.box(0, 0.12, -0.12, 0.5, 0.24, 0.66, robe).box(0, 0.1, -0.44, 0.4, 0.14, 0.24, robe);
        Model b = m.part(0, 0.2, -0.06, 0, bow, 0, 1);
        b.box(0, 0.2, 0, 0.4, 0.42, 0.26, robe).box(0, 0.4, 0, 0.5, 0.12, 0.26, robe);
        for (int side = -1; side <= 1; side += 2) b.rod(side * 0.25, 0.42, 0, side * 0.24, 0.2, 0.14, 0.14, robe).rod(side * 0.24, 0.22, 0.12, side * 0.04, 0.32, 0.36, 0.12, robe);
        b.box(0, 0.36, 0.38, 0.09, 0.18, 0.09, 0, 20, 0, skin);
        Model h = b.part(0, 0.46, 0.02, 0, bow * 0.7, 0, 1);
        h.box(0, 0.14, 0.03, 0.22, 0.25, 0.22, skin);
        if (hood != null) h.box(0, 0.17, -0.05, 0.3, 0.3, 0.2, hood).box(0, 0.3, 0.03, 0.28, 0.06, 0.28, hood).box(-0.14, 0.14, 0.03, 0.04, 0.26, 0.2, hood).box(0.14, 0.14, 0.03, 0.04, 0.26, 0.2, hood);
    }

    /** A rowing boat a measure long, prow towards you, sitting on its keel: ribs, planks that curve in to both ends, and thwarts. */
    static void boat(Model m, String plank, String trim, boolean seats) {
        int n = 7;
        for (int side = -1; side <= 1; side += 2) for (int j = 0; j < n; j++) {
            double a = -0.5 + j / (double) n, b = -0.5 + (j + 1) / (double) n;
            double wa = hull(a), wb = hull(b), ha = rise(a), hb = rise(b);
            for (int row = 0; row < 3; row++) {
                double in = 0.45 + row * 0.275, y = 0.05 + row * 0.085;
                m.blade(side * wa * in, y + ha * row / 2, a, side * wb * in, y + hb * row / 2, b, 0.028, 0.1, 0, row == 2 ? trim : plank);
            }
            m.box(side * (wa + wb) * 0.11, 0.02, (a + b) / 2, (wa + wb) * 0.24, 0.03, 1.04 / n, plank);
        }
        m.rod(0, 0, 0.44, 0, 0.36, 0.53, 0.05, trim).rod(0, 0, -0.44, 0, 0.32, -0.52, 0.05, trim);
        if (seats) for (int j = -1; j <= 1; j++) m.box(0, 0.17, j * 0.24, hull(j * 0.24) * 1.7, 0.03, 0.09, trim);
    }

    private static double hull(double z) {
        return 0.19 * Math.sqrt(Math.max(0, 1 - Math.pow(Math.abs(z) / 0.5, 2.4))) + 0.012;
    }

    private static double rise(double z) {
        return 0.5 * z * z;
    }

    /** A bell a measure high with its loop, its mouth at the bottom. */
    /** A bell a measure high with its loop, its mouth at the bottom. */
    static void bell(Model m, String metal, String band) {
        double[] r = {0.42, 0.37, 0.32, 0.285, 0.265, 0.25, 0.23, 0.18};
        for (int j = 0; j < 8; j++) for (int q = 0; q < 2; q++) m.box(0, 0.05 + j * 0.1, 0, r[j] * 1.85, 0.102 - q * 0.002, r[j] * 1.85, q * 45, 0, 0, j == 0 || j == 5 ? band : metal);
        m.rod(-0.07, 0.82, 0, -0.07, 0.97, 0, 0.05, band).rod(0.07, 0.82, 0, 0.07, 0.97, 0, 0.05, band).rod(-0.09, 0.97, 0, 0.09, 0.97, 0, 0.05, band).globe(0, -0.03, 0, 0.13, band);
    }

    /** Somebody in a long robe, standing, a measure high, with their arms down. */
    static void robed(Model m, String robe, String hood, String skin) {
        m.box(0, 0.2, 0, 0.36, 0.4, 0.28, robe).box(0, 0.05, 0, 0.42, 0.1, 0.34, robe).box(0, 0.55, 0, 0.3, 0.34, 0.2, robe).box(0, 0.7, 0, 0.36, 0.08, 0.2, robe).box(0, 0.84, 0.01, 0.15, 0.17, 0.15, skin);
        m.box(0, 0.86, -0.04, 0.21, 0.22, 0.14, hood).box(0, 0.95, 0.01, 0.2, 0.05, 0.2, hood).box(-0.09, 0.84, 0.02, 0.03, 0.2, 0.15, hood).box(0.09, 0.84, 0.02, 0.03, 0.2, 0.15, hood);
    }

    /** A cradle on rockers, three measures and a half long, with its hood at the back. */
    static void cradle(Model m, String wood, String log, String blanket) {
        m.box(0, 0.75, 0, 1.9, 0.2, 3.6, wood);
        for (int side = -1; side <= 1; side += 2) m.box(side * 1.1, 1.4, 0, 0.18, 1.5, 3.6, 0, 0, side * 14, wood).line(0.26, 0.26, log, -1.5, 0.4, side * 1.4, -0.8, 0.1, side * 1.4, 0, 0, side * 1.4, 0.8, 0.1, side * 1.4, 1.5, 0.4, side * 1.4).rod(side * 0.8, 0.1, 1.4, side * 0.8, 0.8, 1.4, 0.2, log).rod(side * 0.8, 0.1, -1.4, side * 0.8, 0.8, -1.4, 0.2, log);
        m.box(0, 1.5, 1.8, 2.2, 1.6, 0.18, wood).box(0, 2, -1.8, 2.4, 2.6, 0.18, wood);
        for (int j = -1; j <= 1; j++) m.box(j * 0.95, 3.25 - Math.abs(j) * 0.3, -1.1, 1, 0.18, 1.6, 0, 0, j * 30, wood);
        m.box(0, 1.2, 0.3, 1.8, 0.7, 2.7, "white_wool").box(0, 1.62, 0.6, 2, 0.2, 2.1, blanket).box(0, 1.7, -1.1, 1.3, 0.5, 0.8, "white_wool");
    }

    /** A long coat on a peg, two measures and a half wide, its collar at the top and its back to the wall. */
    static void coat(Model m, String cloth, String trim, String button) {
        m.box(0, -0.12, 0, 2.3, 0.3, 0.7, cloth).box(0, 0.08, 0, 1, 0.34, 0.6, trim).box(0, -1.4, 0, 1.9, 2.4, 0.6, cloth);
        for (int side = -1; side <= 1; side += 2) m.box(side * 0.56, -3.1, 0, 1.2, 1.7, 0.66, 0, 0, side * -7, cloth).rod(side * 1.1, -0.2, 0, side * 1.6, -2.4, 0.16, 0.6, cloth).rod(side * 1.52, -2.1, 0.14, side * 1.62, -2.6, 0.18, 0.7, trim).box(side * 0.24, -0.7, 0.32, 0.34, 1.1, 0.06, 0, 0, side * 14, trim);
        for (int j = 0; j < 4; j++) m.globe(0, -1.3 - j * 0.55, 0.32, 0.17, button);
        m.box(0, -2.1, 0, 2, 0.24, 0.7, trim);
    }

    /** A balance: a post, a beam that tips by so many degrees, and two pans on chains, four measures and a half from end to end. The pans' insides are at the places it gives back: x and y of the left one, then of the right. */
    static double[] scales(Model m, double tall, double tip, String post, String metal) {
        double c = Math.cos(Math.toRadians(tip)) * 2.6, s = Math.sin(Math.toRadians(tip)) * 2.6;
        m.rod(0, 0, 0, 0, tall, 0, 0.4, post).box(0, 0.2, 0, 1.6, 0.4, 1.6, post).box(0, 0.5, 0, 1, 0.3, 1, metal).globe(0, tall + 0.3, 0, 0.6, metal).rod(-c, tall + s, 0, c, tall - s, 0, 0.26, metal);
        double[] out = new double[4];
        for (int side = -1; side <= 1; side += 2) {
            double x = side * c, y = tall - side * s;
            for (int j = 0; j < 3; j++) m.rod(x, y, 0, x + Math.cos(j * 2.094 + 0.5) * 0.95, y - 2, Math.sin(j * 2.094 + 0.5) * 0.95, 0.07, metal);
            for (int q = 0; q < 2; q++) m.box(x, y - 2.1, 0, 1.75, 0.12 - q * 0.004, 1.75, q * 45, 0, 0, metal);
            m.hoop(x, y - 2, 0, 1.05, 0, 360, 10, 0.12, 0.24, metal);
            out[side + 1] = x;
            out[side + 2] = y - 2.03;
        }
        return out;
    }

    /** A sword a measure long, standing on its point with its flat to you. */
    static void sword(Model m, String blade, String guard, String grip) {
        m.box(0, 0.4, 0, 0.085, 0.62, 0.025, blade).box(0, 0.4, 0, 0.03, 0.6, 0.036, "light_gray_concrete").box(0, 0.085, 0, 0.06, 0.06, 0.024, 0, 0, 45, blade).box(0, 0.73, 0, 0.36, 0.05, 0.07, guard).box(-0.18, 0.71, 0, 0.05, 0.09, 0.075, guard).box(0.18, 0.71, 0, 0.05, 0.09, 0.075, guard)
                .box(0, 0.85, 0, 0.05, 0.2, 0.05, grip).globe(0, 0.97, 0, 0.09, guard);
    }

    /** Chain links in a row through places, as thick as wire: every other one is turned. {@code odd} is the block of link number {@code at}, if there is one. */
    static void chain(Model m, double size, String metal, String odd, int at, double... p) {
        int n = p.length / 3 - 1, k = 0;
        for (int j = 0; j < n; j++) {
            double dx = p[j * 3 + 3] - p[j * 3], dy = p[j * 3 + 4] - p[j * 3 + 1], dz = p[j * 3 + 5] - p[j * 3 + 2], len = Math.sqrt(dx * dx + dy * dy + dz * dz);
            int links = Math.max(1, (int) Math.round(len / (size * 1.45)));
            for (int l = 0; l < links; l++, k++) {
                double t = (l + 0.5) / links, pitch = Math.toDegrees(Math.acos(dy / len)), yaw = Math.toDegrees(Math.atan2(dx, dz));
                Model q = m.part(p[j * 3] + dx * t, p[j * 3 + 1] + dy * t, p[j * 3 + 2] + dz * t, yaw, pitch, 0, size).part(0, 0, 0, k % 2 * 90, 0, 0, 1);
                String of = k == at && odd != null ? odd : metal;
                q.box(-0.38, 0, 0, 0.24, 1.5, 0.24, of).box(0.38, 0, 0, 0.24, 1.5, 0.24, of).box(0, 0.88, 0, 0.8, 0.26, 0.24, of).box(0, -0.88, 0, 0.8, 0.26, 0.24, of);
            }
        }
    }
}
