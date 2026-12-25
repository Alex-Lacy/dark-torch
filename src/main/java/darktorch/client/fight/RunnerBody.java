package darktorch.client.fight;

import darktorch.client.AtalantaAnimations;
import darktorch.client.AtalantaModel;
import darktorch.fight.Atalanta;
import darktorch.fight.Atalanta.Act;
import net.minecraft.util.Mth;

/** Atalanta, and what's set out along her course. */
final class RunnerBody {
    private RunnerBody() {}

    private static final int KNEEL = 34, SKID = 14;

    static final Played.Look<Atalanta> LOOK = new Played.Look<Atalanta>("netzach/atalanta", AtalantaModel::createBodyLayer).sized(1.05, 0.5)
            .stands(AtalantaAnimations.IDLE, AtalantaAnimations.RUN, 1)
            .on(Act.COUNTS, s -> s.form > 0, AtalantaAnimations.KNOCK, 1, 0.3).on(Act.RUNS, s -> s.age < 5, AtalantaAnimations.SET, 1, 0.8).on(Act.RUNS, AtalantaAnimations.RUN).on(Act.STEPS, AtalantaAnimations.RUN)
            .on(Act.TURNS, s -> s.more[0] == 1, AtalantaAnimations.SKID).on(Act.TURNS, s -> s.more[0] == 2, AtalantaAnimations.KNEEL).on(Act.TURNS, AtalantaAnimations.RUN)
            .on(Act.SPEARS, AtalantaAnimations.THROW, Atalanta.SPEAR, 0.85).on(Act.SHAKES, AtalantaAnimations.STOP)
            .on(Act.GREETS, s -> s.age < 28, AtalantaAnimations.RUN).on(Act.GREETS, AtalantaAnimations.LOST, 28, 0)
            .reads(RunnerBody::read).shape((p, s) -> {
                p.apply("spear").visible = !s.is(Act.SPEARS) || s.age < Atalanta.SPEAR;
                p.apply("apple").visible = s.is(Act.TURNS) && s.more[0] == 2 || s.is(Act.GREETS) && s.age > 28;
            });

    /** Going aside for an apple is three things, however long it takes her: there, down on one knee with it, and back. */
    private static void read(Atalanta e, FightState s) {
        s.more[0] = 0;
        if (!s.is(Act.TURNS)) return;
        float all = e.turning(), left = 0.35f * all - s.age, t = s.age / all;
        if (left > 0 && left < SKID * 0.7f) {
            s.more[0] = 1;
            s.age = SKID - left / 0.7f;
        } else if (left <= 0 && t < 0.65f) {
            s.more[0] = 2;
            s.age = Mth.clamp((t - 0.35f) / 0.3f * KNEEL, 3, KNEEL);
        }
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
