package darktorch.client.fight;

import darktorch.fight.Keeper;
import darktorch.fight.Keeper.Act;
import net.minecraft.util.Mth;

/** The Keeper, put together from blocks until it has a body of its own: a lean beast of horn, whose own horns are a gate. */
final class KeeperBody {
    private KeeperBody() {}

    private static final String HORN = "darktorch:abyss/horn", IVORY = "darktorch:abyss/ivory";

    // how far each leaf is open, neck up, crouch, front legs, back legs, reared
    private static final float[] STANDS = Pose.of(0, 0, 0, 0, 0, 0, 0), CROSSED = Pose.of(-4, -4, -6, 0.1f, -34, 34, 0), CLOSED = Pose.of(-7, -7, 4, 0.35f, -16, 10, 0),
            PARTED = Pose.of(48, 48, -8, 0, -8, 4, 8), SWUNG = Pose.of(0, 74, 0, 0.2f, -10, 14, 0), DOWN = Pose.of(6, 6, 8, 0.9f, -22, 22, 0), OPEN = Pose.of(58, 58, -26, 0, 0, 0, 6);

    static void draw(Rig r, FightState s) {
        Act a = (Act) s.act;
        float walks = Mth.sin(s.walkAnimationPos * 0.6f) * Math.min(1, s.walkAnimationSpeed * 3) * 24, breath = Mth.sin(s.ageInTicks * 0.07f);
        float[] rest = Pose.of(breath * 1.2f, breath * 1.2f, breath, 0, walks, -walks, 0);
        float[] p = switch (a) {
            case CROSSES -> CROSSED;
            case CLOSES -> Pose.mix(PARTED, CLOSED, s.t(0, 2));
            case SWINGS -> Pose.mix(PARTED, SWUNG, s.t(0, 3));
            case ALIGHTS -> Pose.mix(DOWN, Pose.mix(STANDS, DOWN, 0.7f), s.t(6, 16));
            case OPENS -> Pose.mix(DOWN, OPEN, s.t(0, 6));
            case TUSKS -> Pose.mix(rest, Pose.of(12, 12, 18, 0, 0, 0, 0), s.t(5, 25));
            case SHUTS -> Pose.of(2, 2, 30, 0.35f, 28, 30 + breath * 3, 0);
            case ENDS -> Pose.mix(rest, STANDS, s.t(60, 90));
            default -> rest;
        };
        body(r, p, 0xE8FFFFFF, HORN, a == Act.OPENS || a == Act.ENDS ? 1 : 0.25f, a == Act.ENDS ? 1 - s.t(70, 110) : 1);
    }

    /** What it's going to do. It runs there, and then it stands and waits for itself. */
    static void prop(Rig r, FightRenderers.PropState s) {
        int kind = s.state & 7, ran = s.state >> 5;
        boolean lie = (s.state & Keeper.FALSE) != 0, line = (s.state & Keeper.OUTLINE) != 0;
        float t = Math.min(1, s.since / 12), settles = lie ? 0 : (float) Math.exp(-Math.max(0, s.since - 12) * 0.35f) * Math.min(1, s.since / 12);
        float[] p = switch (kind) {
            case Keeper.CROSS -> CROSSED;
            case Keeper.CLOSE -> Pose.mix(PARTED, CLOSED, Mth.clamp((s.since - 10) / 4, 0, 1));
            case Keeper.LEAF -> Pose.mix(PARTED, SWUNG, Mth.clamp((s.since - 10) / 5, 0, 1));
            case Keeper.LIGHT -> Pose.mix(CROSSED, DOWN, t);
            default -> OPEN;
        };
        r.push();
        if (kind == Keeper.CROSS) r.move(0, 0, -ran * (1 - t));
        else if (kind == Keeper.LIGHT) r.move(0, 12 * (1 - t * t), 0);
        else if (kind != Keeper.GATE) r.move(0, 0, -Math.min(ran, 8) * (1 - t));
        // A true one's weight goes into the ground.
        r.size(1 + settles * 0.08f, 1 - settles * 0.14f, 1 + settles * 0.08f);
        int alpha = (int) ((line ? 60 : 165) * Math.min(1, s.since / 6 + 0.3f));
        r.bright(true);
        body(r, p, alpha << 24 | 0xD4DCF4, "white_concrete", kind == Keeper.GATE ? 1 : 0.2f, 1);
        r.pop();
        if (!lie) r.bright(false).tint(0x90000000).box("black_concrete", -1.1, 0.02, -1.9, 1.1, 0.03, 1.9);
        frame(r, Mth.clamp((s.since - (lie ? 4 : 8)) / 16, 0, 1), lie, line);
        r.plain();
    }

    /** Over a true one a pointed arch of horn closes, and over a false one two tusks cross, and it's open at the top. */
    private static void frame(Rig r, float grown, boolean lie, boolean line) {
        String of = lie ? IVORY : HORN;
        int n = (int) Math.ceil(grown * 12);
        r.bright(true).tint((line ? 0x70000000 : 0xFF000000) | (lie ? 0xFFFFFF : 0xF0C89A));
        for (int side = -1; side <= 1; side += 2) for (int k = 0; k < n; k++) {
            double a = k / 12.0, b = (k + 1) / 12.0;
            double x0 = side * across(a, lie), x1 = side * across(b, lie), y0 = a * 7.2, y1 = b * 7.2, w = 0.34 - a * 0.16;
            r.push().move(x0, y0, 0).lean((float) -Math.toDegrees(Math.atan2(x1 - x0, y1 - y0))).box(of, -w / 2, 0, -w / 2, w / 2, Math.hypot(x1 - x0, y1 - y0) + 0.05, w / 2).pop();
        }
    }

    private static double across(double t, boolean lie) {
        return lie ? 2.1 + 0.5 * Math.sin(t * 2.4) - 4.6 * t * t : 2.2 + 0.55 * Math.sin(t * 2.6) - 2.45 * t * t * t;
    }

    private static void body(Rig r, float[] p, int tint, String of, float throat, float lives) {
        int dim = net.minecraft.util.ARGB.scaleRGB(tint, 0.72f);
        r.push().move(0, -p[3], 0).nod(-p[6]);
        for (int side = -1; side <= 1; side += 2) {
            // Long shins, and small feet.
            r.push().move(side * 0.42, 2.7, 1.15).nod(p[4] * (side > 0 ? 1 : 0.8f) - p[3] * 18).tint(tint).hang(of, 0.36, 1.45, 0.46).move(0, -1.4, 0).nod(p[3] * 38).hang(of, 0.24, 1.35, 0.28).move(0, -1.3, 0.05).tint(dim).hang(of, 0.34, 0.2, 0.46).pop();
            r.push().move(side * 0.42, 2.75, -1.25).nod(p[5] * (side > 0 ? 0.8f : 1) + p[3] * 14).tint(tint).hang(of, 0.46, 1.4, 0.62).move(0, -1.35, 0).nod(-p[3] * 32).hang(of, 0.24, 1.45, 0.3).move(0, -1.4, 0.05).tint(dim).hang(of, 0.34, 0.2, 0.46).pop();
        }
        // A deep chest and hardly any belly.
        r.tint(tint).box(of, -0.62, 2.3, 0.2, 0.62, 3.95, 1.75).box(of, -0.46, 2.75, -1, 0.46, 3.65, 0.25).box(of, -0.56, 2.55, -1.85, 0.56, 3.75, -0.9);
        for (int k = 0; k < 4; k++) r.tint(dim).box(of, -0.66, 2.5, 0.35 + k * 0.32, 0.66, 3.7, 0.45 + k * 0.32);
        r.push().move(0, 3.6, -1.8).nod(24).hang(of, 0.12, 1.7, 0.12).pop();
        r.push().move(0, 3.5, 1.35).nod(26 + p[2]).tint(tint).stand(of, 0.62, 1.5, 0.66);
        if (throat > 0) r.push().bright(true).tint(((int) (70 + 185 * throat) << 24) | (throat > 0.9f ? 0xFFE8B8 : 0xE0B888)).box("white_concrete", -0.2, 0.1, 0.34, 0.2, 1.3, 0.37).bright(false).pop();
        r.move(0, 1.35, 0.05).nod(-10 - p[2] * 0.6f).tint(tint).box(of, -0.36, -0.1, -0.35, 0.36, 0.6, 0.5).box(of, -0.22, -0.14, 0.45, 0.22, 0.34, 1.15);
        r.tint(lives > 0.5f ? 0xFFFFFFFF : 0xFF302820).bright(lives > 0.5f).box("white_concrete", -0.385, 0.26, 0.15, -0.36, 0.4, 0.34).box("white_concrete", 0.36, 0.26, 0.15, 0.385, 0.4, 0.34).bright(false);
        // The gate it carries: each leaf goes up straight, and they lean together in a point.
        r.nod(-16);
        for (int side = -1; side <= 1; side += 2) {
            r.push().move(side * 0.3, 0.55, 0).lean(-side * (side > 0 ? p[1] : p[0])).tint(tint);
            for (int k = 0; k < 14; k++) {
                double a = k / 14.0, b = (k + 1) / 14.0, x0 = side * leaf(a), x1 = side * leaf(b), y0 = a * 4.6, y1 = b * 4.6, w = 0.36 - a * 0.22;
                r.push().move(x0, y0, 0).lean((float) -Math.toDegrees(Math.atan2(x1 - x0, y1 - y0))).box(of, -w / 2, 0, -w / 2, w / 2, Math.hypot(x1 - x0, y1 - y0) + 0.04, w / 2).pop();
            }
            r.pop();
        }
        r.pop().pop();
    }

    private static double leaf(double t) {
        return 1.35 * Math.sin(Math.min(1, t * 2.4) * Math.PI / 2) - 1.65 * Math.pow(Math.max(0, t - 0.3) / 0.7, 2.4);
    }
}
