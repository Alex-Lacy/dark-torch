package darktorch.client.fight;

import darktorch.fight.Ziz;
import darktorch.fight.Ziz.Act;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** The Ziz, put together out of blocks until it has a body of its own: a storm-grey eagle, thirty-two from tip to tip, with six long feathers that hold the lightning. */
final class ZizBody {
    private ZizBody() {}

    private static final String GREY = "gray_wool", PALE = "light_gray_wool", DARK = "black_wool", WHITE = "white_wool", BEAK = "yellow_terracotta", HORN = "smooth_basalt", EYE = "gold_block", GLOW = "sea_lantern", SLATE = "cyan_terracotta";

    static void read(Ziz e, FightState s) {
        int lit = 0, burnt = 0;
        for (int k = 0; k < 6; k++) {
            lit |= e.lit(k) ? 1 << k : 0;
            burnt |= e.burnt(k) ? 1 << k : 0;
        }
        s.more[0] = lit;
        s.more[1] = burnt;
        s.more[2] = e.lifted();
    }

    private static boolean lit(FightState s, int k) {
        return ((int) s.more[0] >> k & 1) != 0;
    }

    private static boolean burnt(FightState s, int k) {
        return ((int) s.more[1] >> k & 1) != 0;
    }

    static void draw(Rig r, FightState s) {
        float t = s.ageInTicks;
        r.push();
        if (s.is(Act.BROODS) || s.is(Act.TENDS)) sits(r, s, t, 1);
        else if (s.is(Act.SETTLES)) {
            float down = s.t(Ziz.SETTLE - 4, Ziz.SETTLE + 3);
            if (down < 0.5f && s.form == 0) flies(r, s, t, 1.12f);
            else if (s.form == 1 && down < 0.5f) tent(r, s, t);
            else sits(r, s, t, 1);
        } else if (s.is(Act.ENDS)) {
            if (s.age < 44) flies(r, s, t, 1);
            else {
                float low = s.t(60, Ziz.END - 20);
                r.move(0, -0.4 * low, 0);
                sits(r, s, t * (1 - 0.6f * low), 1 - low);
            }
        } else if (s.is(Act.STUNNED) && s.age > 8) crashed(r, s, t);
        else if (s.is(Act.CHANGES)) {
            if (s.age < 28) flies(r, s, t, 1);
            else tent(r, s, t);
        } else if (s.is(Act.DELIVERS)) {
            if (s.age < Ziz.FETCH) tent(r, s, t);
            else flies(r, s, t, 1);
        } else if (s.form == 1 && !s.is(Act.CATCHES) && !s.is(Act.CARRIES) && !s.is(Act.STUNNED)) tent(r, s, t);
        else flies(r, s, t, 1);
        r.pop();
    }

    // ---- On the wing ----

    private static void flies(Rig r, FightState s, float t, float fat) {
        boolean spear = s.is(Act.STOOPS) && s.age > 8 || s.is(Act.CATCHES);
        float fold = spear ? s.is(Act.CATCHES) ? 1 : s.t(8, 18) : 0, dive = s.is(Act.STOOPS) ? s.t(Ziz.STOOP - 6, Ziz.STOOP) : s.is(Act.CATCHES) ? 0.7f : 0;
        float beat = s.is(Act.CARRIES) || s.is(Act.DELIVERS) ? 0.42f : s.is(Act.LIFTS) ? 0.5f : 0.16f, flap = Mth.sin(t * beat) * (s.is(Act.CIRCLES) ? 9 : 24) + 8;
        float tip = 0;
        if (s.is(Act.BEATS)) flap = 60 * s.t(6, Ziz.BEAT - 6) - 100 * s.t(Ziz.BEAT - 4, Ziz.BEAT + 2) + 40 * s.t(Ziz.BEAT + 6, Ziz.BEAT + 16);
        else if (s.is(Act.BOLTS)) tip = 34 * s.t(2, 10, 30, 44);
        else if (s.is(Act.FLINCHES)) {
            flap = 30 + Mth.sin(t * 0.8f) * 20;
            tip = Mth.sin(t * 0.7f) * 14;
        }
        r.move(0, 2.4, 0).nod(74 * dive).lean(tip + (s.is(Act.CIRCLES) ? 12 : 0));
        body(r, fat);
        head(r, s, t, new Vec3(0, 0.8, 3.2), s.is(Act.PLUCKS) ? 40 * s.t(2, 14) : 0, s.is(Act.PLUCKS) ? 26 * s.t(2, 14) : 0, 0);
        tail(r, 0);
        boolean grips = s.is(Act.CARRIES) || s.is(Act.DELIVERS);
        for (int k = -1; k < 2; k += 2) {
            r.push().move(0.9 * k, -1.3, -0.2).nod(grips ? 6 : dive > 0 ? -30 : 62).hang(PALE, 0.9, 1.3, 0.9).move(0, -1.2, 0).hang(BEAK, 0.42, 1.1, 0.42).move(0, -1, 0);
            for (int q = -1; q < 2; q++) r.push().turn(q * 34).nod(grips ? 46 : 20).box(HORN, -0.13, -0.14, 0, 0.13, 0.1, 1).pop();
            r.push().nod(-30).box(HORN, -0.13, -0.14, -0.7, 0.13, 0.1, 0).pop().pop();
            wing(r, s, k, flap, fold);
        }
    }

    private static void body(Rig r, float fat) {
        r.push().size(fat, fat, 1);
        r.box(GREY, -1.5, -1.3, -2.6, 1.5, 1.3, 2.4).box(PALE, -1.25, -1.6, -1.8, 1.25, -1.1, 2.6).box(SLATE, -1.1, 1.1, -2.4, 1.1, 1.55, 2).box(PALE, -1.2, -1, 2.2, 1.2, 1.2, 3.2);
        for (int k = 0; k < 4; k++) r.box(k % 2 == 0 ? DARK : GREY, -1.62, -0.9 + k % 2 * 0.3, -2.2 + k * 1.1, 1.62, 0.8, -1.5 + k * 1.1);
        r.pop();
    }

    private static void tail(Rig r, float down) {
        for (int k = -2; k < 3; k++) r.push().move(0.35 * k, 0.4, -2.4).turn(-9 * k).nod(6 + down).box(k % 2 == 0 ? DARK : GREY, -0.5, -0.09, -5, 0.5, 0.09, 0).box(WHITE, -0.42, -0.1, -5.3, 0.42, 0.1, -4.7).pop();
    }

    /** Three joints of it, and three long feathers past the last. */
    private static void wing(Rig r, FightState s, int k, float flap, float fold) {
        r.push().move(1.3 * k, 0.8, 0.8).turn(k * -8 + fold * 76 * k).lean(flap * k * (1 - fold));
        feathers(r, k, 5, 4.4, 0);
        r.move(4.9 * k, 0, 0).turn(k * 10 + fold * 6 * k).lean(flap * 0.5f * k * (1 - fold) - 6 * k);
        feathers(r, k, 4.6, 4, 1);
        r.move(4.5 * k, 0, 0).turn(k * 14).lean(flap * 0.35f * k * (1 - fold));
        feathers(r, k, 2.2, 3.4, 2);
        for (int q = 0; q < 3; q++) {
            int n = (k > 0 ? 0 : 3) + q;
            if (burnt(s, n)) continue;
            r.push().move(2 * k, 0, 0.5 - q * 0.95).turn(k * (6 + 15 * q));
            pinion(r, s, n, k, 5.4 - q * 0.5);
            r.pop();
        }
        r.pop();
    }

    private static void pinion(Rig r, FightState s, int n, int k, double far) {
        boolean on = lit(s, n);
        r.box(DARK, k > 0 ? 0 : -far, -0.08, -0.42, k > 0 ? far : 0, 0.08, 0.42);
        r.bright(on).box(on ? GLOW : PALE, k > 0 ? 0 : -far, -0.12, -0.09, k > 0 ? far : 0, 0.12, 0.09);
        if (on) r.push().tint(0x70BFE8FF).box("white_concrete", k > 0 ? 0 : -far - 0.2, -0.2, -0.52, k > 0 ? far + 0.2 : 0, 0.2, 0.52).plain().pop();
        r.bright(false);
    }

    private static void feathers(Rig r, int k, double far, double deep, int row) {
        r.box(SLATE, k > 0 ? -0.2 : -far, -0.3, -0.4, k > 0 ? far : 0.2, 0.3, 0.7);
        int n = (int) Math.ceil(far / 1.1);
        for (int q = 0; q < n; q++) {
            double x = (q + 0.5) * far / n * k;
            r.push().move(x, 0, -0.2).nod(3 + q % 2 * 2).box((q + row) % 2 == 0 ? GREY : PALE, -0.55, -0.1, -deep + q % 2 * 0.3, 0.55, 0.1, 0).box(DARK, -0.5, -0.11, -deep - 0.5 + q % 2 * 0.3, 0.5, 0.09, -deep + 0.2).pop();
        }
    }

    private static void head(Rig r, FightState s, float t, Vec3 at, float nod, float cock, float open) {
        r.push().move(at.x, at.y, at.z).nod(nod).lean(cock);
        r.box(PALE, -0.8, -0.7, -0.6, 0.8, 0.8, 1.1).box(WHITE, -0.95, -0.55, 0.6, 0.95, 1.05, 2.2).box(SLATE, -1, 0.85, 0.9, 1, 1.15, 2.3);
        // A brow like a worried mother's.
        for (int k = -1; k < 2; k += 2) r.push().bright(true).box(EYE, 0.9 * k - 0.08, 0.2, 1.4, 0.9 * k + 0.08, 0.62, 1.86).bright(false).box(DARK, 0.92 * k - 0.1, 0.32, 1.55, 0.92 * k + 0.1, 0.52, 1.72).move(0.95 * k, 0.66, 1.2).nod(-10).box(DARK, -0.12, 0, 0, 0.12, 0.16, 1.1).pop();
        r.box(BEAK, -0.45, -0.05, 2.2, 0.45, 0.6, 3.2).box(BEAK, -0.3, -0.5, 2.9, 0.3, 0.3, 3.45);
        r.push().move(0, -0.1, 2.1).nod(8 + 24 * open).box(BEAK, -0.36, -0.2, 0, 0.36, 0, 0.9).pop();
        for (int k = 0; k < 5; k++) r.push().move(0.34 * (k - 2), 0.9, 0.5).nod(-34 - 6 * (k % 2)).box(k % 2 == 0 ? GREY : DARK, -0.17, 0, -0.1, 0.17, 1.1, 0.1).pop();
        r.pop();
    }

    // ---- Down ----

    /** Over the nest, twice as wide as it is, with its wings round whoever's in it. */
    private static void sits(Rig r, FightState s, float t, float wide) {
        float breath = 1 + 0.02f * Mth.sin(t * 0.06f);
        r.push().size(breath, 1, breath);
        r.push().move(0, 3.4, 0).size(1.35f, 1.25f, 1.15f);
        body(r, 1.15f);
        r.pop();
        for (int k = 0; k < 18; k++) {
            float a = k * 20;
            if (k == 0 || k == 1 || k == 17) continue;
            // Two rows of it, all stood on end.
            r.push().move(0, 5, 0).turn(a).nod(40).box(k % 3 == 0 ? DARK : k % 2 == 0 ? GREY : PALE, -1.25, -0.15, 1, 1.25, 0.15, 7.2 + k % 2 * 0.5).pop();
            r.push().move(0, 5.4, 0).turn(a + 10).nod(30).box(k % 2 == 0 ? PALE : SLATE, -0.8, -0.15, 1, 0.8, 0.15, 4.4).pop();
        }
        for (int k = 0; k < 6; k++) if (!burnt(s, k)) {
            r.push().move(0, 4.5, 0).turn((k < 3 ? 64 + 22 * k : -64 - 22 * (k - 3)) + 90).nod(0).lean(0);
            r.push().turn(-90).nod(39).move(0, 0.7, 1.4).turn(-90);
            pinion(r, s, k, 1, 6.4);
            r.pop().pop();
        }
        r.pop();
        tailDown(r);
        float look = Mth.sin(t * 0.045f);
        head(r, s, t, new Vec3(0, 4.2, 3), 22 + 5 * look, 14 * look, 0);
    }

    private static void tailDown(Rig r) {
        r.push().move(0, 2.4, -0.6);
        tail(r, 14);
        r.pop();
    }

    /** On the crag with its wings and its tail shut round the whole of the summit. */
    private static void tent(Rig r, FightState s, float t) {
        float shut = s.is(Act.CHANGES) ? s.t(56, 78) : 1, shake = s.is(Act.BOLTS) ? Mth.sin(t * 2.4f) * 2.2f * (1 - s.t(26, 40)) : 0;
        double sits = Ziz.CRAG;
        r.push().move(0, 2.4, 0).nod(-14);
        body(r, 1.1f);
        r.pop();
        for (int k = -1; k < 2; k += 2) r.push().move(0.9 * k, 1.3, 0.4).nod(-8).hang(PALE, 0.9, 1, 0.9).move(0, -0.9, 0).hang(BEAK, 0.45, 1.1, 0.45).move(0, -1, 0).box(HORN, -0.5, -0.3, -0.2, 0.5, 0, 1).pop();
        // Thirty-six long feathers to the edge of everything.
        int n = 36;
        for (int k = 0; k < n; k++) {
            float a = k * 360f / n;
            // Daylight's behind its head.
            boolean front = a < 16 || a > 344;
            int side = a > 0 && a < 180 ? 1 : 2;
            float up = ((int) s.more[2] & side) != 0 ? lift(s) : 0;
            // Each of its six takes up one place in it, and leaves a gap there when it's gone.
            int own = k % 6 == 3 ? k / 6 : -1;
            if (own >= 0 && burnt(s, own)) continue;
            double out = 12.4, top = 5.4, fall = top + sits + (front ? -3 : 0.2);
            double open = Math.toDegrees(Math.atan2(fall, out)), len = Math.hypot(fall, out);
            float nod = (float) Mth.lerp(shut, -20, open) - up * 62 + (k % 2) * 1.5f + shake * (k % 2 * 2 - 1);
            r.push().move(0, top, 0).turn(a).nod(nod);
            r.box(k % 3 == 0 ? SLATE : k % 2 == 0 ? GREY : PALE, -0.75, -0.12, 0.8, 0.75, 0.12, len * 0.55).box(k % 2 == 0 ? DARK : GREY, -1.12, -0.1, len * 0.5, 1.12, 0.1, len);
            if (own >= 0 && lit(s, own)) r.bright(true).box(GLOW, -0.12, -0.2, 1, 0.12, 0.16, len).bright(false);
            r.pop();
        }
        boolean rolls = s.is(Act.ROLLS), delivers = s.is(Act.DELIVERS);
        if (rolls) {
            // The neck goes back in an S, and then out along the ledge, and lies there.
            float back = s.t(0, 14), go = s.t(Ziz.ROLL - 4, Ziz.ROLL), home = s.t(Ziz.ROLL + 34, Ziz.ROLL + 44);
            Vec3 rest = new Vec3(0, 3.4, 4), drawn = new Vec3(2.4, 1, 3), lies = new Vec3(0, -sits + 0.8, 7.4);
            Vec3 at = rest.lerp(drawn, back * (1 - go)).lerp(lies, go * (1 - home));
            neck(r, new Vec3(0, 3, 2), at);
            head(r, s, t, at, 10 * (1 - go) + 8, go > 0 && home < 1 ? 18 : -20 * back, go);
            return;
        }
        Vec3 at = new Vec3(Mth.sin(t * 0.03f) * 0.5, 3 - 0.8 * s.t(0, 20) * (s.is(Act.PLUCKS) ? 1 : 0), 4.2);
        neck(r, new Vec3(0, 3, 2), at);
        head(r, s, t, at, 30 + (delivers ? -40 * s.t(4, 20) : 0), s.is(Act.PLUCKS) ? 28 * s.t(2, 14) : Mth.sin(t * 0.05f) * 8, s.is(Act.CHANGES) ? s.t(30, 38, 60, 70) : 0);
    }

    private static float lift(FightState s) {
        if (!s.is(Act.GATHERS)) return 0.75f;
        int at = s.more[2] == 3 ? Ziz.BOTH : Ziz.GATHER;
        return s.t(2, at - 5) - 0.9f * s.t(at - 4, at + 1) + 0.65f * s.t(at + 4, at + 14);
    }

    private static void neck(Rig r, Vec3 from, Vec3 to) {
        Vec3 d = to.subtract(from);
        for (int k = 0; k < 5; k++) {
            Vec3 at = from.add(d.scale((k + 0.3) / 5));
            r.push().move(at.x, at.y + Math.sin(Math.PI * (k + 0.5) / 5) * 0.5, at.z).turn((float) Math.toDegrees(Math.atan2(d.x, d.z))).nod((float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())));
            r.round(k % 2 == 0 ? PALE : GREY, 1.7 - k * 0.08, 1.7 - k * 0.08, d.length() / 4.4).pop();
        }
    }

    /** Down on the ledge, with one wing under it. */
    private static void crashed(Rig r, FightState s, float t) {
        float up = s.t(56, 70), heave = Mth.sin(t * 0.2f) * 3;
        r.push().move(0, 1.5 + up, 0).lean(16 * (1 - up)).nod(6);
        body(r, 1);
        head(r, s, t, new Vec3(0, -0.2 + up, 3.2), 26 * (1 - up) + heave, -20 * (1 - up), 0.5f * (1 - up));
        tail(r, 0);
        wing(r, s, 1, -8 + heave + 20 * up, 0);
        wing(r, s, -1, 26 - heave, 0.25f * (1 - up));
        r.pop();
    }

    // ---- What's round it ----

    static void prop(Rig r, FightRenderers.PropState s) {
        switch (s.kind) {
            case "eye" -> {
                // The wall of the storm. It doesn't come in while the bird's sitting there.
                float t = s.age;
                int n = 34;
                for (int row = 0; row < 6; row++) for (int k = 0; k < n; k++) {
                    int h = Math.floorMod(k * 7919 + row * 104729 + k * row * 31, 17);
                    float a = (k + row % 2 * 0.5f) * 360f / n + t * (0.4f - row * 0.05f);
                    double out = 25 + h * 0.22 + Math.abs(row - 2) * 1.1, big = 1 + h % 5 * 0.16;
                    int grey = 92 + h * 5 - row * 9;
                    r.push().turn(a).move(0, 0.5 + row * 5.2 + Mth.sin(t * 0.03f + k * 1.3f) * 1.4, out).nod(h - 8).lean(h * 2 - 16).tint(0x78000000 | grey << 16 | grey + 7 << 8 | grey + 18).round("white_wool", 6.4 * big, 6.2 * big, 2.6).pop();
                }
                r.plain();
            }
            case "shaft" -> {
                float in = Math.min(1, s.since / 10);
                for (int k = 0; k < 2; k++) r.push().turn(k * 45).tint(0x38CFE6FF).bright(true).box("white_concrete", -1.4 * in, 0, -1.4 * in, 1.4 * in, 16, 1.4 * in).pop();
                r.plain();
            }
            default -> {}
        }
    }
}
