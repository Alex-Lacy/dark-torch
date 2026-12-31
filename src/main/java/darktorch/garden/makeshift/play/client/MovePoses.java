package darktorch.garden.makeshift.play.client;

import static darktorch.garden.makeshift.client.Body.*;
import static darktorch.garden.makeshift.play.client.Hold.*;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.play.Move;

/** The signature moves. Each is done with the weight of whatever body is doing it: what wool throws itself into, copper barely lifts for. */
final class MovePoses {
    private MovePoses() {}

    static void pose(Move move, Body b, float t, Makeshift m) {
        float weight = 0;
        for (int i = 0; i < 3; i++) weight += m.family(i).weight / 3f;
        // From 1 in wool to a tenth in copper.
        float light = (float) Math.pow(Math.max(1, weight), -1.3);
        switch (move) {
            case HOP -> hop(b, t, light);
            case WIGGLE -> wiggle(b, t, light);
            case STOMP -> stomp(b, t, light);
            case TUMBLE -> tumble(b, t, light);
            case ROCK -> {
                b.tip += (7 + 13 * light) * shake(t, 20, 38);
                b.edge = b.tip > 0 ? 3 : -3;
                b.turned[HEAD] += 10 * wave(t / 20) * held(t, 2, 6, 32, 38);
            }
            case SPIN -> {
                // Wool goes three times round and leaves the ground. Copper leans into it, and gets round once.
                float on = held(t, 4, 8, 22, 29);
                int times = light > 0.5f ? 3 : light > 0.11f ? 2 : 1;
                b.squash(1 - (0.06f + 0.12f * light) * held(t, 0, 3, 4, 7));
                b.turn += 360 * times * smooth(part(t, 3, 28));
                b.up += 4 * light * bump(part(t, 5, 25));
                b.gap[HEAD] += 2 * light * on;
                mitts(b, on, 6 + light, 0.5f + 3 * light, 0);
                b.lean -= 5 * on;
                b.tip += 5 * (1 - light) * wave(part(t, 4, 28)) * on;
            }
            case SLINK -> slink(b, t, light);
            case PARADE -> {
                // A heavy one gets to each pose late, and settles into it.
                float late = 3 * (1 - light);
                TemperPoses.posed(b, held(t, 4 + late, 8 + late, 16, 20), 1);
                if (t > 20) TemperPoses.posed(b, held(t, 22 + late, 26 + late, 38, 43), -1);
                b.up += (0.6f + 5 * light) * (bump(part(t, 0, 8)) + bump(part(t, 18, 26)));
                b.squash(1 - 0.1f * (1 - light) * (bump(part(t, 8, 13)) + bump(part(t, 26, 31))));
            }
            case SHADOWBOX -> shadowbox(b, t, light);
            case NOTE -> {
                float on = held(t, 0, 4, 26, 32);
                b.tip += (4 + 8 * light) * wave(t / 16) * on;
                b.up += 3 * light * Math.abs(wave(t / 16)) * on;
                b.pitched[HEAD] -= 14 * on;
                mitts(b, on, 5, 2, 2);
                b.squash(HEAD, 1 + 0.08f * Math.abs(wave(t / 16)) * on);
            }
            case CLIMB -> climbs(b, t, light);
            case HIDE -> {
                float on = held(t, 0, 5, 33, 40);
                // Wool folds up small. Copper can only duck its head.
                b.squash(1 - (0.08f + 0.34f * light) * on);
                b.pitched[HEAD] += 12 * (1 - light) * on;
                covers(b, on);
                // One mitt comes away for a look.
                float peek = held(t, 14, 17, 25, 28);
                b.mittX[0] += 3 * peek;
                b.mittY[0] -= 1.5f * peek;
                b.turned[HEAD] += 12 * peek;
            }
            case STARE -> {
                float left = held(t, 2, 6, 17, 21), right = held(t, 21, 25, 36, 42);
                b.tip += (8 + 9 * light) * (left - right);
                b.edge = b.tip > 0 ? 3 : -3;
                b.lean += 6 * (left + right);
                b.shut = 0;
                b.lookY = 0;
            }
            case REPEAT -> {
                // Something, and then the same thing again, smaller.
                hop(b, t < 20 ? t * 1.2f : 0, 0.8f * light);
                hop(b, t >= 20 ? (t - 20) * 1.2f : 0, 0.4f * light);
                if (t < 20) mitt(b, 0, held(t, 2, 6, 13, 18), 6, 5, 1);
                else mitt(b, 1, held(t, 22, 26, 33, 38), 6, 5, 1);
            }
            case WOBBLE -> PlayPose.flourish(b, t, 1 + 3 * light); // borrowed for now
            case TIPTOE -> PlayPose.flourish(b, t, 1 + 3 * light); // borrowed for now
            case HEAP -> PlayPose.flourish(b, t, 1 + 3 * light); // borrowed for now
            case DUST -> PlayPose.flourish(b, t, 1 + 3 * light); // borrowed for now
            case ORBIT -> PlayPose.flourish(b, t, 1 + 3 * light); // borrowed for now
            case VIGIL -> PlayPose.flourish(b, t, 1 + 3 * light); // borrowed for now
            case SHAKE -> PlayPose.flourish(b, t, 1 + 3 * light); // borrowed for now
            case FUME -> PlayPose.flourish(b, t, 1 + 3 * light); // borrowed for now
            case LAP -> PlayPose.flourish(b, t, 1 + 3 * light); // borrowed for now
            case FILE -> PlayPose.flourish(b, t, 1 + 3 * light); // borrowed for now
            case DOZE -> PlayPose.flourish(b, t, 1 + 3 * light); // borrowed for now
            case STAND -> PlayPose.flourish(b, t, 1 + 3 * light); // borrowed for now
            case SPLASH -> PlayPose.flourish(b, t, 1 + 3 * light); // borrowed for now
            case WARM -> PlayPose.flourish(b, t, 1 + 3 * light); // borrowed for now
            case REGAL -> PlayPose.flourish(b, t, 1 + 3 * light); // borrowed for now
            case CARTWHEEL -> PlayPose.flourish(b, t, 1 + 3 * light); // borrowed for now
            case ROW -> PlayPose.flourish(b, t, 1 + 3 * light); // borrowed for now
            case DRIZZLE -> PlayPose.flourish(b, t, 1 + 3 * light); // borrowed for now
            case PUFF -> PlayPose.flourish(b, t, 1 + 3 * light); // borrowed for now
            case STRUT -> PlayPose.flourish(b, t, 1 + 3 * light); // borrowed for now
            case POSE -> PlayPose.flourish(b, t, 1 + 3 * light); // borrowed for now
            case LEAP -> PlayPose.flourish(b, t, 1 + 3 * light); // borrowed for now
            case PLANT -> PlayPose.flourish(b, t, 1 + 3 * light); // borrowed for now
        }
    }

    private static void hop(Body b, float t, float light) {
        for (int k = 0; k < 2; k++) {
            float s = t - k * 14;
            if (s <= 0 || s >= 18) continue;
            float air = part(s, 4, 13), hop = 4 * air * (1 - air);
            b.squash(1 - (0.08f + 0.2f * light) * held(s, 0, 3, 3, 5));
            b.up += 10 * light * hop;
            b.gap[BELLY] += 1.5f * light * hop;
            b.gap[HEAD] += 3 * light * hop;
            for (int i = 0; i < 3; i++) b.squash(i, 1 - 0.3f * light * bump(part(s, 13 + i * 0.8f, 17 + i * 0.5f)));
            mitts(b, Math.max(b.mittOut[0], hop), 6, 3, 0);
        }
    }

    private static void wiggle(Body b, float t, float light) {
        float on = held(t, 0, 4, 28, 35), big = 0.5f + light;
        b.turned[FEET] += 16 * big * wave(t / 9) * on;
        b.turned[BELLY] -= 13 * big * wave(t / 9) * on;
        b.rolled[HEAD] += 9 * big * wave(t / 9 - 0.25f) * on;
        b.squash(1 - 0.08f * on);
        mitts(b, on, 5.5f, 1 + wave(t / 9), 1);
    }

    private static void stomp(Body b, float t, float light) {
        for (int k = 0; k < 2; k++) {
            float s = t - k * 16, up = Body.out(part(s, 0, 7)), down = part(s, 8, 10);
            if (s <= 0 || s >= 18) continue;
            b.up += (4 + 3 * light) * (up - (s > 8 ? down * down : 0));
            b.tip += (k == 0 ? 4 : -4) * up * (1 - down);
            b.gap[HEAD] += 1.6f * bump(part(s, 10, 14));
            b.gap[BELLY] += 0.6f * bump(part(s, 10, 13));
        }
    }

    /** Its feet shoot out to one side, the rest comes down where they were, and they shoot back in under it. */
    private static void tumble(Body b, float t, float light) {
        if (t >= 38) return;
        float gone = Body.out(part(t, 2, 8)) * (1 - part(t, 24, 29)), drop = part(t, 4, 8), lift = part(t, 26, 30), down = drop * drop * (1 - Body.out(lift));
        b.apart = true;
        float stubs = STUB * (1 - part(t, 0, 2) + part(t, 34, 37));
        b.stub = stubs;
        b.x[FEET] = 13 * gone;
        b.turned[FEET] = 90 * gone;
        b.bottom[FEET] = stubs + 2 * bump(part(t, 2, 8));
        float pop = (3 + 4 * light) * bump(part(t, 27, 35));
        b.bottom[BELLY] = stubs + SIZE[FEET] * (1 - down) + pop + bump(part(t, 8, 12));
        b.bottom[HEAD] = b.bottom[BELLY] + SIZE[BELLY] + 1.3f * bump(part(t, 9, 14)) + pop * 0.6f;
        b.turned[HEAD] = -14 * held(t, 8, 12, 22, 27);
    }

    private static void slink(Body b, float t, float light) {
        float on = held(t, 0, 5, 28, 35);
        for (int i = 0; i < 3; i++) {
            b.squash(i, 1 - 0.45f * on * (0.6f + 0.4f * light));
            b.x[i] += 5 * wave(t / 18 - i * 0.14f) * on;
        }
        b.stub *= 1 - on;
        b.turned[HEAD] += 20 * wave(t / 18 - 0.4f) * on;
    }

    private static void shadowbox(Body b, float t, float light) {
        float up = held(t, 0, 4, 31, 36);
        float left = bump(part(t, 4, 8)) + bump(part(t, 16, 20)), right = bump(part(t, 10, 14)) + 1.4f * bump(part(t, 23, 29));
        mitt(b, 0, up, 3, 2.5f, 4.5f + 5 * left);
        mitt(b, 1, up, 3, 2.5f, 4.5f + 5 * right);
        b.turned[BELLY] += -12 * left + 12 * right;
        // Each punch takes a heavy one with it. A light one dances about.
        b.lean += (3 + 6 * (1 - light)) * (left + right);
        b.x[HEAD] += 1.2f * wave(t / 12) * up;
        b.up += (0.3f + 3 * light) * Math.abs(wave(t / 12)) * up;
    }

    private static void climbs(Body b, float t, float light) {
        float on = held(t, 0, 4, 33, 40), left = 0.5f + 0.5f * wave(t / 16), right = 1 - left;
        mitt(b, 0, on, 3, 1 + 9 * left, 5);
        mitt(b, 1, on, 3, 1 + 9 * right, 5);
        b.tip += 5 * (left - right) * on;
        b.stubUp[0] += 1.5f * right * on;
        b.stubUp[1] += 1.5f * left * on;
        b.squash(1 + 0.07f * on - 0.12f * (1 - light) * Math.abs(wave(t / 16)) * on);
        b.up += 4 * light * Math.abs(wave(t / 16)) * on;
        b.lookY = Math.max(b.lookY, on);
        b.pitched[HEAD] -= 10 * on;
    }
}
