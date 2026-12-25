package darktorch.client.fight;

import darktorch.fight.Atalanta;
import darktorch.fight.Atalanta.Act;
import net.minecraft.util.Mth;

/** Atalanta, put together out of blocks until she has a body of her own. */
final class RunnerBody {
    private RunnerBody() {}

    private static final String SKIN = "stripped_oak_log", CLOTH = "white_terracotta", HAIR = "brown_wool", WOOD = "darktorch:abyss/stripped_laurelwood_log", POINT = "iron_block", APPLE = "gold_block";

    static void read(Atalanta e, FightState s) {
        s.more[0] = e.apples();
        s.more[1] = (float) Math.min(1, Math.hypot(e.getX() - e.xo, e.getZ() - e.zo) * 4);
    }

    static void draw(Rig r, FightState s) {
        float t = s.ageInTicks, go = s.more[1], run = Mth.sin(t * 0.75f) * 52 * go;
        boolean leans = s.is(Act.WAITS), counts = s.is(Act.COUNTS), stops = s.is(Act.TURNS) && go < 0.05f;
        float throwing = s.is(Act.SPEARS) ? -150 * s.t(0, 12) + 190 * s.t(Atalanta.SPEAR - 3, Atalanta.SPEAR + 1) - 40 * s.t(34, 44) : 0;
        float shake = s.is(Act.SHAKES) ? Mth.sin(t * 0.5f) * 26 : 0, kneel = stops ? 1 : 0;
        r.push().move(0, -0.5 * kneel + 0.1 * go * Math.abs(Mth.sin(t * 0.75f)), 0).nod(22 * go);
        if (leans) r.lean(5);
        for (int q = -1; q < 2; q += 2) {
            r.push().move(0.14 * q, 1.15, 0).nod(-run * q - (q > 0 ? 80 * kneel : 0)).hang(SKIN, 0.2, 0.6, 0.22);
            r.move(0, -0.6, 0).nod(Math.max(0, run * q) * 0.9f + 95 * kneel).hang(SKIN, 0.17, 0.58, 0.18).pop();
        }
        r.push().move(0, 1, 0).stand(CLOTH, 0.5, 0.34, 0.32).pop();
        r.push().move(0, 1.25, 0).stand(CLOTH, 0.44, 0.66, 0.28).pop();
        // The hand she carries it in, and the other.
        r.push().move(-0.3, 1.86, 0).nod(leans ? -40 : counts ? -44 - 16 * Math.max(0, Mth.sin(t * 0.3f)) : throwing + run * 0.7f - 14).hang(SKIN, 0.14, 0.72, 0.16);
        r.push().move(0, -0.7, 0).nod(leans || counts ? 40 : 84 * Math.min(1, go * 2) - throwing * 0.4f);
        if (!s.is(Act.SPEARS) || s.age < Atalanta.SPEAR) r.stand(WOOD, 0.07, 2, 0.07).hang(WOOD, 0.07, 0.75, 0.07).move(0, 2, 0).stand(POINT, 0.18, 0.42, 0.05);
        r.pop().pop();
        r.push().move(0.3, 1.86, 0).nod(-run * 0.7f - 14 - 70 * kneel).hang(SKIN, 0.14, 0.72, 0.16);
        if (stops) r.move(0, -0.82, 0).turn(t * 14).stand(APPLE, 0.24, 0.24, 0.24);
        r.pop();
        r.push().move(0, 1.92, 0).nod(-16 * go + (counts ? 24 : 0) + 20 * kneel).turn(shake).stand(SKIN, 0.32, 0.38, 0.32).move(0, 0.2, -0.05).stand(HAIR, 0.36, 0.22, 0.34).move(0, 0.1, -0.2).nod(24 + 50 * go).hang(HAIR, 0.16, 0.6, 0.12).pop();
        // Those she has are in a fold of her shirt.
        for (int k = 0; k < Math.min(4, (int) s.more[0]); k++) r.push().move(0.15 - 0.1 * k, 1.2 + 0.06 * (k % 2), 0.2).stand(APPLE, 0.16, 0.16, 0.16).pop();
        r.pop();
    }

    static void prop(Rig r, FightRenderers.PropState s) {
        switch (s.kind) {
            case "helmet" -> {
                r.push().lean(s.state % 3 * 7 - 7).stand(s.state % 2 == 0 ? "iron_block" : "cut_copper", 0.46, 0.4, 0.46).stand("black_concrete", 0.3, 0.22, 0.48).move(0, 0.38, 0).stand(s.state % 3 == 0 ? "red_wool" : "gray_wool", 0.08, 0.16, 0.5).pop();
            }
            case "ribbon" -> {
                if (s.state == 0) for (int k = 0; k < 4; k++) r.push().move(0, 0.55 - 0.04 * k, 0).turn(k * 90).move(0, 0, 0.53).stand("red_wool", 1.06, 0.12, 0.04).pop();
                if (s.state == 0) r.push().move(0.3, 0.55, 0.56).nod(Mth.sin(s.age * 0.08f) * 14 + 8).hang("red_wool", 0.12, 0.9, 0.03).pop();
            }
            default -> {}
        }
    }
}
